package edu.usfca.cs272;

import java.nio.file.Path;
import java.util.List;

import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.ContextHandler;
import org.eclipse.jetty.server.handler.ResourceHandler;
import org.eclipse.jetty.util.resource.Resource;
import org.eclipse.jetty.util.resource.ResourceFactory;

/**
 * Launches servlet for searching
 */
public class SearchEngine {
	/** Default port to run server **/
	private static final int DEFAULT_PORT = 8080;

	/** Port to launch web server **/
	private final int port;

	/**
	 * Initialises search engine
	 * 
	 * @param port port number to use
	 */
	public SearchEngine(int port) {
		this.port = port > -1 ? port : DEFAULT_PORT;
	}

	/**
	 * Launches web server
	 * 
	 * @param results query processor to use
	 * @throws Exception if unable to start web server
	 */
	public void run(ThreadedQueryProcessor results) throws Exception {
		Server server = new Server(port);

		// Context for files
		ResourceHandler resourceHandler = new ResourceHandler();
		resourceHandler.setDirAllowed(true);
		Path basePath = Path.of("input").toAbsolutePath().normalize();
		Resource baseResource = ResourceFactory.of(resourceHandler).newResource(basePath);
		resourceHandler.setBaseResource(baseResource);

		ContextHandler resourceContext = new ContextHandler(resourceHandler, "/input");

		// Context for search
		ServletContextHandler searchContext = new ServletContextHandler();
		searchContext.addServlet(new SearchEngineServlet(results), "/");

		// Tells server which handlers to use
		List<Handler> handlers = List.of(resourceContext, searchContext);
		Handler.Sequence sequence = new Handler.Sequence(handlers);
		server.setHandler(sequence);

		server.start();
		server.join();
	}
}
