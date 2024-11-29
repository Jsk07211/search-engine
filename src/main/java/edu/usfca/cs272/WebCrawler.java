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
		this.tasks = tasks;
		this.tracker = tracker;
	}

	/**
	 * Downloads webpages given a starting URI
	 * 
	 * @param seed starting URI
	 */
	public void parsePages(URI seed) {
		URI cleanLink = LinkFinder.clean(seed);

		// TODO: readLock
		while (visited.size() < maxCrawls) {

			if (visited.add(cleanLink)) {
				tasks.execute(new Task(cleanLink));
			}
		}

		tasks.finish();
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

			URI cleanLink = LinkFinder.clean(link);

			String html = HtmlFetcher.fetch(cleanLink, MAX_REDIR);

			if (html != null) {
				html = HtmlCleaner.stripHtml(html);
				var stems = FileStemmer.listStems(html);
				local.addWords(stems, cleanLink.toString());
			}

			// TODO: use @LinkFinder@ uniqueURIs
			// TODO: See if can add to visited set based on maxCrawls - visited.size()

			tracker.addAll(local, link.toString());
		}
	}
}
