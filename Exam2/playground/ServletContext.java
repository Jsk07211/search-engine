package playground;

import java.io.IOException;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.ContextHandler;
import org.eclipse.jetty.server.handler.DefaultHandler;

@SuppressWarnings("javadoc")
public class ServletContext {
	/** The hard-coded port to run this server. */
	public static final int PORT = 8080;

	/**
	 * The logger to use (Jetty is configured via the pom.xml to use Log4j2 as well)
	 */
	public static Logger log = LogManager.getLogger();

	public static Handler createGreetingHandler() throws IOException {
		ServletContextHandler handler = new ServletContextHandler();
		handler.setContextPath("/handler");

		// If we use the class, constructor does not get called
		handler.addServlet(HelloServlet.class, "/hello");
//		handler.addServlet(new ServletHolder(new GoodbyeServlet()), "/");

//		If I had instance variables in my class, I need to invoke the constructor:
//		ServletHolder holder = new ServletHolder(new HelloServlet());

		return handler;
	}

	public static Handler createByeHandler() throws IOException {
		ServletContextHandler handler = new ServletContextHandler();
		// Figure this out; URL redirect interferes when we set context path to anything
		// else
		handler.setContextPath("/");
		// If we use the class, constructor does not get called
		handler.addServlet(new ServletHolder(new GoodbyeServlet()), "/");

		return handler;
	}

	public static Handler createDefaultHandler() {
		DefaultHandler defaultHandler = new DefaultHandler();

		// Default behaviour is to show all available context on my server
		defaultHandler.setShowContexts(true);

		ContextHandler defaultContext = new ContextHandler();
		defaultContext.setContextPath("/");
		defaultContext.setHandler(defaultHandler);

		return defaultContext;
	}

	public static void main(String[] args) throws Exception {

		Handler greetingContext = createGreetingHandler();
		Handler byeContext = createByeHandler();
		Handler defaultContext = createDefaultHandler();

		// Create handler list
//		List<Handler> handlers = List.of(greetingContext, defaultContext);
		List<Handler> handlers = List.of(greetingContext, byeContext, defaultContext);
		Handler.Sequence sequence = new Handler.Sequence(handlers);

		Server server = new Server(PORT);

		// Tells server which handlers to use
		server.setHandler(sequence);

		server.start();
		server.join();
	}

}
