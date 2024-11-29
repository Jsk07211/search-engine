package edu.usfca.cs272;

import java.net.URI;

/**
 * Given a seed URI, crawls web server. Follows redirects and returns HTML
 * content if possible
 */
public class WebCrawler {
	/** Default number of redirects allowed **/
	private static int MAX_REDIR = 3;

	/** Starting URI **/
	private final URI seed;

	/** object that tracks data for a directory of files or a single file **/
	private final ThreadSafeInvertedIndex tracker;

	/**
	 * Initializes the webcrawler
	 * 
	 * @param seed    starting URI
	 * @param tracker object that tracks data for a directory of files or a single
	 *                file
	 */
	public WebCrawler(URI seed, ThreadSafeInvertedIndex tracker) {
		this.seed = seed;
		this.tracker = tracker;
	}

	/**
	 * Downloads a single page of HTML content
	 */
	public void parsePage() {
		URI cleanLink = LinkFinder.clean(seed);

		String html = HtmlFetcher.fetch(cleanLink, MAX_REDIR);

		if (html != null) {
			html = HtmlCleaner.stripHtml(html);
			var stems = FileStemmer.listStems(html);
			tracker.addWords(stems, cleanLink.toString());
		}
	}
}
