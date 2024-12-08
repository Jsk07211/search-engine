package edu.usfca.cs272;

import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.server.Handler;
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
	 * @throws Exception if unable to start web server
	 */
	public void run() throws Exception {
		Server server = new Server(DEFAULT_PORT);
		Handler handler = createSearchEngineHandler("/");

		// Tells server which handlers to use
		server.setHandler(handler);

		server.start();
		server.join();
	}

	/**
	 * Creates a handler for the search engine servlet
	 * 
	 * @param path context path to use
	 * @return handler for search engine
	 * @throws IOException if template does not exist for search engine servlet
	 */
	public Handler createSearchEngineHandler(String path) throws IOException {
		ServletContextHandler handler = new ServletContextHandler();
		handler.setContextPath(path);

		handler.addServlet(new SearchEngineServlet(), "/");

		return handler;
	}
}
