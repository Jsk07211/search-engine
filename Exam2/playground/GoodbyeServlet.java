package playground;

import static jakarta.servlet.http.HttpServletResponse.SC_OK;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.text.StringEscapeUtils;
import org.apache.commons.text.StringSubstitutor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@SuppressWarnings("javadoc")
public class GoodbyeServlet extends HttpServlet {
	/** Class version for serialization, in [YEAR][TERM] format (unused). */
	private static final long serialVersionUID = 202408;

	/** The title to use for this webpage. */
	private static final String TITLE = "Goodbye!";

	/**
	 * The logger to use (Jetty is configured via the pom.xml to use Log4j2 as well)
	 */
	public static Logger log = LogManager.getLogger();

	/** Location of the HTML template for this servlet. */
	private static final Path TEMPLATE_PATH = Path
			.of("/Users/jazku/git/project-Jsk07211/Exam2/playground/template.html");

	/** HTML template. */
	private final String template;

	/**
	 * Initializes the HTML template.
	 *
	 * @throws IOException if unable to load the template
	 */
	public GoodbyeServlet() throws IOException {
		template = Files.readString(TEMPLATE_PATH, UTF_8);
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		Map<String, String> values = new HashMap<>();
		values.put("message", TITLE);
		values.put("method", "GET");
		values.put("action", request.getServletPath());
		values.put("thread", Thread.currentThread().getName());

		String name = request.getParameter("name");
		log.info("{}", name);

		if (name == null || name.isBlank()) {
			name = "Anonymous";
		}

		// Escape html to prevent cross-site attack
		values.put("name", StringEscapeUtils.escapeHtml4(name));

		// generate html
		String html = StringSubstitutor.replace(template, values);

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
