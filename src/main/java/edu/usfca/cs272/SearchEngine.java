package edu.usfca.cs272;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.server.Server;

/**
 * Launches servlet for searching
 */
public class SearchEngine {
	/** Default port to run server **/
	private static final int DEFAULT_PORT = 8080;

	/** The log4j2 logger. */
	private static final Logger log = LogManager.getLogger();

	/**
	 * Launches web server
	 * 
	 * @param results query processor to use
	 * @throws Exception if unable to start web server
	 */
	public void run(ThreadedQueryProcessor results) throws Exception {
		Server server = new Server(DEFAULT_PORT);
		ServletContextHandler handler = new ServletContextHandler();

		log.debug("Adding post_search");
		handler.addServlet(new SearchEngineServlet(results), "/");

		// Tells server which handlers to use
		server.setHandler(handler);

		server.start();
		server.join();
	}
}
