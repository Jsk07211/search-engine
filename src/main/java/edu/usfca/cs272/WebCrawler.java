package edu.usfca.cs272;

import java.net.URI;
import java.util.HashSet;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import edu.usfca.edu.utils.WorkQueue;

/**
 * Given a seed URI, crawls web server. Follows redirects and returns HTML
 * content if possible
 */
public class WebCrawler {
	/** Default number of pages to download **/
	private static final int DEFAULT_CRAWLS = 1;

	/** Default number of redirects allowed **/
	private static final int MAX_REDIR = 3;

	/** Tracks visited weppages **/
	private final HashSet<URI> visited;

	/** Maximum number of pages to be crawled **/
	private int maxCrawls;

	/** The work queue that will handle all of the tasks. */
	private final WorkQueue tasks;

	/** object that tracks data for a directory of files or a single file **/
	private final ThreadSafeInvertedIndex tracker;

	/** The log4j2 logger. */
	private static final Logger log = LogManager.getLogger();

	/**
	 * Initializes the webcrawler
	 * 
	 * @param tasks   the work queue that will handle all of the tasks
	 * @param tracker object that tracks data for a directory of files or a single
	 *                file
	 */
	public WebCrawler(WorkQueue tasks, ThreadSafeInvertedIndex tracker) {
		this.visited = new HashSet<>();
		this.maxCrawls = DEFAULT_CRAWLS;
		this.tasks = tasks;
		this.tracker = tracker;
	}

	/**
	 * Adds given link to work queue if it has not been visited before
	 * 
	 * @param link URI of webpage to download
	 */
	public void traversePage(URI link) {
		link = LinkFinder.clean(link);

		synchronized (visited) {
			if (!visited.add(link)) {
				return;
			}
		}

		log.debug("Running Link #{}: {}", visited.size(), link.toString());
		tasks.execute(new Task(link));
	}

	/**
	 * Adds webpage contents to an inverted index given a seed URI
	 * 
	 * @param seed      starting URI
	 * @param maxCrawls maximum number of pages to be crawled
	 */
	public void crawl(URI seed, int maxCrawls) {
		try {
			setMaxCrawls(maxCrawls);
			traversePage(seed);
		} finally {
			tasks.finish();
		}
	}

	/**
	 * Sets the maximum number of pages to be crawled
	 * 
	 * @param maxCrawls maximum number of pages to be crawled
	 */
	private void setMaxCrawls(int maxCrawls) {
		this.maxCrawls = maxCrawls > 0 ? maxCrawls : DEFAULT_CRAWLS;
	}

	/**
	 * Downloads a single page of HTML content and adds to inverted index
	 */
	private class Task implements Runnable {
		/** Webpage link */
		private final URI link;

		/**
		 * Downloads a single page of HTML content and adds to inverted index
		 * 
		 * @param link link to webpage
		 * 
		 */
		private Task(URI link) {
			this.link = link;
		}

		@Override
		public void run() {
			// Immediately attempt fetch HTML upon running
			String html = HtmlFetcher.fetch(link, MAX_REDIR);

			if (html != null) {
				// Get links
				html = HtmlCleaner.stripBlockElements(html);

				synchronized (visited) {
					if (visited.size() < maxCrawls) {
						// Only start getting more URIs if crawl limit is not reached
						for (URI uri : LinkFinder.listUris(link, html)) {
							log.debug("Checking Link: {}", uri.toString());
							traversePage(uri);

							if (visited.size() >= maxCrawls) {
								// Crawl limit reached; stop traversing webpages
								break;
							}
						}
					}
				}

				// Parse HTML contents
				html = HtmlCleaner.stripTags(html);
				html = HtmlCleaner.stripEntities(html);
				var stems = FileStemmer.listStems(html);

				// Add HTML contents to inverted index
				InvertedIndex local = new InvertedIndex();
				local.addWords(stems, link.toString());
				tracker.addAll(local);
			}
		}
	}
}
