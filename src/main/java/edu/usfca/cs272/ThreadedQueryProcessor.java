package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;
import static opennlp.tools.stemmer.snowball.SnowballStemmer.ALGORITHM.ENGLISH;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import edu.usfca.edu.utils.WorkQueue;
import opennlp.tools.stemmer.snowball.SnowballStemmer;

/**
 * Tracks results for all queries using threads
 */
public class ThreadedQueryProcessor extends QueryProcessor {
	// CITE: https://stackoverflow.com/questions/1360113/is-java-regex-thread-safe
	/** Regular expression that matches any number. **/
	public static final Pattern NUMBER_REGEX = Pattern.compile("^-?[0-9]+");

	/** Map of query strings to sorted collection of query score objects **/
	private final TreeMap<String, ArrayList<InvertedIndex.QueryScore>> results;

	/** Function to carry out either exact or partial search **/
	private final Function<Set<String>, ArrayList<InvertedIndex.QueryScore>> searchFunction;

	private final WorkQueue tasks;

	/** The log4j2 logger. */
	private static final Logger log = LogManager.getLogger();

	/**
	 * Initializes the results map
	 * 
	 * @param partial true if search should be partial match, false if search should be exact match
	 * @param threads number of worker threads to use in a work queue
	 * @param tracker map of word stems to their files and a list of word positions for mapped file
	 */
	public ThreadedQueryProcessor(boolean partial, String threads, InvertedIndex tracker) {
		super(partial, tracker);

		this.results = new TreeMap<>();

		if (NUMBER_REGEX.matcher(threads).matches()) {
			int numThreads = Integer.parseInt(threads);

			if (numThreads < 1) {
				tasks = new WorkQueue(5);
			} else {
				tasks = new WorkQueue(numThreads);
			}
		} else {
			tasks = new WorkQueue(5);
		}

		// Safe for sharing if implementations are threadsafe
		if (partial) {
			searchFunction = tracker::partialSearch;
		} else {
			searchFunction = tracker::exactSearch;
		}
	}

	/**
	 * Populates results with relevancy scores of each file for a given query 
	 * 
	 * @param query query words to look for
	 * @param results map of query strings to sorted collection of query score objects
	 * @param searchFunction function to carry out either exact or partial search
	 */
	// TODO: Convert this into a static method somehow
	public static void queryLine(String query, TreeMap<String, ArrayList<InvertedIndex.QueryScore>> results, 
			Function<Set<String>, ArrayList<InvertedIndex.QueryScore>> searchFunction) {
		var searchWords = FileStemmer.uniqueStems(query, new SnowballStemmer(ENGLISH));

		if (searchWords.size() != 0) {
			String key = String.join(" ", searchWords);

			var queryScores = results.get(key);

			if (queryScores == null) {
				// Never seen before query, can parse
				var scores = searchFunction.apply(searchWords);

				synchronized (results) {
					results.put(key, scores);
				}
			}
		}
	}

	/**
	 * Populates results with relevancy scores of each file for a given query 
	 * in list of single-line queries
	 * 
	 * @param queryFile file containing queries to look for
	 * @throws IOException if an IO error occurs 
	 */
	@Override
	public void findMatches(Path queryFile) throws IOException { 
		String line;

		try (BufferedReader reader = Files.newBufferedReader(queryFile, UTF_8)) {
			while ((line = reader.readLine()) != null) {
				log.debug("Creating task for {}", line);
				tasks.execute(new Task(line, results, searchFunction));
			}
		}

		tasks.join();
	}

	@Override
	public String toString() {
		return results.toString();
	}

	/**
	 * View parsed queries
	 *
	 * @return unmodifiable set of queries parsed
	 */
	public Set<String> viewQueries() {
		return Collections.unmodifiableSet(results.keySet());
	}

	/**
	 * For a given query, get relevancy scores of files containing words from query string
	 *
	 * @param query query words to look for
	 * @return set of QueryScore objects for files containing words from query string
	 */
	public List<InvertedIndex.QueryScore> viewQueryScores(String query) {
		var searchWords = FileStemmer.uniqueStems(query, new SnowballStemmer(ENGLISH));
		var scores = results.get(String.join(" ", searchWords));
		return scores != null ? Collections.unmodifiableList(scores) : Collections.emptyList();
	}

	private static class Task implements Runnable {
		/** Query words to look for */
		private final String query;

		/** Map of query strings to sorted collection of query score objects */
		private final TreeMap<String, ArrayList<InvertedIndex.QueryScore>> results;

		/** Function to carry out either exact or partial search */
		private final Function<Set<String>, ArrayList<InvertedIndex.QueryScore>> searchFunction;


		/**
		 * @param query query words to look for
		 * @param results map of query strings to sorted collection of query score objects
		 * @param searchFunction function to carry out either exact or partial search
		 */
		private Task(String query, TreeMap<String, ArrayList<InvertedIndex.QueryScore>>results,
				Function<Set<String>, ArrayList<InvertedIndex.QueryScore>> searchFunction) {
			this.query = query;
			this.results = results;
			this.searchFunction = searchFunction;
		}

		@Override
		public void run() {
			log.debug("Running {}", this);
			queryLine(query, results, searchFunction);
		}

		public String toString() {
			return this.query;
		}
	}
}
