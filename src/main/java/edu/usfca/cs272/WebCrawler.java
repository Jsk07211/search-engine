package edu.usfca.cs272;

import java.net.URI;
import java.util.HashSet;

import edu.usfca.edu.utils.MultiReaderLock;
import edu.usfca.edu.utils.WorkQueue;

/**
 * Given a seed URI, crawls web server. Follows redirects and returns HTML
 * content if possible
 */
public class WebCrawler {
	/** The lock object to use */
	private MultiReaderLock lock;

	/** Set of visited URIs */
	private final HashSet<URI> visited;

	/** Starting URI **/
	private final URI seed;

	/** The work queue that will handle all of the tasks. */
	private final WorkQueue tasks;

	/**
	 * Initializes the webcrawler
	 * 
	 * @param seed  starting URI
	 * @param tasks the work queue that will handle all of the tasks
	 */
	// TODO: Should have threadsafe inverted index because it populates that with
	// the html text stuff - for project 4.1
	public WebCrawler(URI seed, WorkQueue tasks) {
		lock = new MultiReaderLock();
		visited = new HashSet<>();
		this.seed = seed;
		this.tasks = tasks;
	}
}
