package edu.usfca.cs272;

import java.net.URI;
import java.util.HashSet;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import edu.usfca.edu.utils.MultiReaderLock;
import edu.usfca.edu.utils.WorkQueue;

/**
 * Given a seed URI, crawls web server. Follows redirects and returns HTML
 * content if possible
 */
public class WebCrawler {
	/** Default number of pages to download **/
	private static int DEFAULT_CRAWLS = 1;

	/** Default number of redirects allowed **/
	private static int MAX_REDIR = 3;

	/** The lock object to use */
	private final MultiReaderLock lock;

	/** Tracks visited weppages **/
	private final HashSet<URI> visited;

	/** Maximum number of pages to be crawled **/
	private final int maxCrawls;

	/** Current number of pages crawled **/
	private int crawlCount;

	/** The work queue that will handle all of the tasks. */
	private final WorkQueue tasks;

	/** object that tracks data for a directory of files or a single file **/
	private final ThreadSafeInvertedIndex tracker;

	/** The log4j2 logger. */
	private static final Logger log = LogManager.getLogger();

	/**
	 * Initializes the webcrawler
	 * 
	 * @param maxCrawls maximum number of pages to be crawled
	 * @param tasks     the work queue that will handle all of the tasks
	 * @param tracker   object that tracks data for a directory of files or a single
	 *                  file
	 */
	public WebCrawler(int maxCrawls, WorkQueue tasks, ThreadSafeInvertedIndex tracker) {
		this.lock = new MultiReaderLock();
		this.visited = new HashSet<>();
		this.maxCrawls = maxCrawls > 0 ? maxCrawls : DEFAULT_CRAWLS;
		this.crawlCount = 0;
		this.tasks = tasks;
		this.tracker = tracker;
	}

	/**
	 * Downloads webpages given a starting URI
	 * 
	 * @param seed starting URI
	 */
	public void parsePages(URI seed) {
		// We always visit the starting URI
		URI cleanLink = LinkFinder.clean(seed);
		tasks.execute(new Task(cleanLink));

		while (crawlCount < maxCrawls)
			;

		tasks.finish();
	}

	/**
	 * @param link
	 * @return
	 */
	private boolean addVisit(URI link) {
		lock.writeLock().lock();

		try {
//			crawlCount += 1;
			return visited.add(link);
		} finally {
			lock.writeLock().unlock();
		}
	}

	/**
	 * Downloads a single page of HTML content
	 */
	private class Task implements Runnable {
		/** Name of file */
		private final URI link;

		/**
		 * Downloads a single page of HTML content and adds to inverted index
		 * 
		 * @param link URI to webpage
		 * 
		 */
		private Task(URI link) {
			this.link = link;
		}

		@Override
		public void run() {
			if (visited.contains(link)) {
				log.debug("Repeated {}... Skipping...", link);
			} else {
				log.debug("Running {}", link);

				addVisit(link);

				InvertedIndex local = new InvertedIndex();

				String html = HtmlFetcher.fetch(link, MAX_REDIR);

				if (html != null) {
					addTasks(html);

					html = HtmlCleaner.stripHtml(html);
					var stems = FileStemmer.listStems(html);
					local.addWords(stems, link.toString());
				}

				tracker.addAll(local, link.toString());
			}
		}

		/**
		 * Gets links from a given webpage and adds them to the download queue
		 * 
		 * @param html source webpage for links
		 */
		private void addTasks(String html) {
			var toVisit = LinkFinder.listUris(link, html);

			int upperBound = toVisit.size();

//			lock.readLock().lock();
//
//			try {
//				// TODO: Logic is wrong but test not passing otherwise
//				upperBound = Integer.max(upperBound, maxCrawls - crawlCount);
//			} finally {
//				lock.readLock().unlock();
//			}

			for (URI link : toVisit.subList(0, upperBound)) {
				tasks.execute(new Task(link));
			}
		}
	}
}
