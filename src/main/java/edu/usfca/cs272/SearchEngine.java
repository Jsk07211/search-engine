package edu.usfca.cs272;

import static jakarta.servlet.http.HttpServletResponse.SC_OK;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.text.StringEscapeUtils;
import org.apache.commons.text.StringSubstitutor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.ContextHandler;
import org.eclipse.jetty.server.handler.ResourceHandler;
import org.eclipse.jetty.util.resource.Resource;
import org.eclipse.jetty.util.resource.ResourceFactory;

import edu.usfca.cs272.InvertedIndex.QueryScore;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Launches servlet for searching
 */
public class SearchEngine {
	/** Default port to run server **/
	private static final int DEFAULT_PORT = 8080;

	/** Port to launch web server **/
	private final int port;

	/** The log4j2 logger. */
	private static final Logger log = LogManager.getLogger();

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

	/**
	 * Servlet for a search engine
	 */
	public class SearchEngineServlet extends HttpServlet {
		/** Class version for serialization, in [YEAR][TERM] format (unused). */
		private static final long serialVersionUID = 202408;

		/** The title to use for this webpage. */
		private static final String TITLE = "IT'S SEARCHING TIME";

		/** Base path with HTML templates. */
		public static final Path base = Path.of("src", "main", "resources", "html");

		/** Query processor to use **/
		private final ThreadedQueryProcessor results;

		/** Query form HTML template */
		private final String queryTemplate;

		/** Results HTML template */
		private final String resultsTemplate;

		/**
		 * Creates servlet for search engine
		 * 
		 * @param results query processor to use
		 * 
		 * @throws IOException if template does not exist
		 */
		public SearchEngineServlet(ThreadedQueryProcessor results) throws IOException {
			this.results = results;
			this.queryTemplate = Files.readString(base.resolve("query.html"), UTF_8);
			this.resultsTemplate = Files.readString(base.resolve("results.html"), UTF_8);
		}

		@Override
		protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
			log.info(request);

			Map<String, String> values = new HashMap<>();
			values.put("title", TITLE);
			values.put("message", TITLE);
			values.put("method", "POST");
			values.put("action", request.getServletPath());
			values.put("thread", Thread.currentThread().getName());

			// generate html
			String html = StringSubstitutor.replace(queryTemplate, values);

			// setup response
			response.setContentType("text/html");
			response.setStatus(SC_OK);

			// output html
			PrintWriter out = response.getWriter();
			out.write(html);

			// finish up response
			response.flushBuffer();
		}

		@Override
		protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
			log.info(request);

			Map<String, String> values = new HashMap<>();
			values.put("title", TITLE);
			values.put("message", TITLE);
			values.put("return", request.getServletPath());

			String query = request.getParameter("query");
			log.info("Query: {}", query);

			if (query != null && !query.isBlank()) {
				values.put("result", formatQueryResults(query));

				// generate html
				String html = StringSubstitutor.replace(resultsTemplate, values);

				// setup response
				response.setContentType("text/html");
				response.setStatus(SC_OK);

				// output html
				PrintWriter out = response.getWriter();
				out.write(html);

				// finish up response
				response.flushBuffer();
			}
		}

		/**
		 * Processes query and returns results as an HTML list of clickable links
		 * 
		 * @param query query words to search for
		 * @return formatted HTML string of results
		 */
		private String formatQueryResults(String query) {
			// Escape html to prevent cross-site attack
			query = StringEscapeUtils.escapeHtml4(query);

			// Get results
			results.findMatch(query);

			// Format query scores
			ArrayList<String> scoreList = new ArrayList<>();
			String formatString = "<li><a href=\"%s\">%s</a>: %2f</li>";
			for (QueryScore score : results.viewQueryScores(query)) {
				// CITE:
				// https://stackoverflow.com/questions/28882667/html-coding-can-you-use-a-href-within-a-li-list
				scoreList.add(String.format(formatString, score.getInput(), score.getInput(), score.getScore()));
			}

			return String.join(System.lineSeparator(), scoreList);
		}
	}
}
