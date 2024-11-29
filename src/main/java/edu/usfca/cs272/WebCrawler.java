package edu.usfca.cs272;

import java.net.URI;
import java.util.ArrayList;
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
		addVisit(LinkFinder.clean(cleanLink));
		tasks.execute(new Task(cleanLink));

		while (crawlCount < maxCrawls)
			;

		tasks.finish();
	}

	/**
	 * Adds URI to visited list
	 * 
	 * @param link URI to webpage
	 * @return true if URI has not been visited, otherwise false
	 */
	private boolean addVisit(URI link) {
		lock.writeLock().lock();

		try {
			if (visited.add(link)) {
				crawlCount += 1;
				return true;
			}
			return false;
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
			log.debug("Running {}", link);

			InvertedIndex local = new InvertedIndex();

			String html = HtmlFetcher.fetch(link, MAX_REDIR);

			if (html != null) {
				log.debug("Adding links...");
				addTasks(html);

				html = HtmlCleaner.stripHtml(html);
				var stems = FileStemmer.listStems(html);
				local.addWords(stems, link.toString());
			}

			tracker.addAll(local, link.toString());
		}

		/**
		 * Gets links from a given webpage and adds them to the download queue
		 * 
		 * @param html source webpage for links
		 */
		private void addTasks(String html) {
			ArrayList<URI> uris = LinkFinder.listUris(link, html);
			ArrayList<URI> toVisit = new ArrayList<>();

			lock.writeLock().lock();

			try {
				for (URI uri : uris) {
					if (crawlCount < maxCrawls) {
						if (addVisit(uri)) {
							toVisit.add(uri);
						}
					}
				}
			} finally {
				lock.writeLock().unlock();
			}

			for (URI visit : toVisit) {
				tasks.execute(new Task(visit));
			}
		}
	}
}
