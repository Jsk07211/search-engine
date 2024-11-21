package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import edu.usfca.edu.utils.WorkQueue;

/**
 * Tracks results for all queries using threads
 */
public class ThreadedQueryProcessor extends QueryProcessor {
	/** Map of query strings to sorted collection of query score objects */
	private final TreeMap<String, ArrayList<InvertedIndex.QueryScore>> results;

	/** The work queue that will handle all of the tasks. */
	private final WorkQueue tasks;

	/** The log4j2 logger. */
	private static final Logger log = LogManager.getLogger();

	/**
	 * Initializes the results map
	 * 
	 * @param partial true if search should be partial match, false if search should
	 *                be exact match
	 * @param tasks   work queue to use
	 * @param tracker map of word stems to their files and a list of word positions
	 *                for mapped file
	 */
	public ThreadedQueryProcessor(boolean partial, WorkQueue tasks, InvertedIndex tracker) { // TODO Make this a thread-safe inverted index
		super(partial, tracker);
		this.results = new TreeMap<>();
		this.tasks = tasks;
	}

	/**
	 * Populates results with relevancy scores of each file for a given query
	 * 
	 * @param searchWords    list of unique words in search query
	 * @param results        map of query strings to sorted collection of query
	 *                       score objects
	 * @param searchFunction function to carry out either exact or partial search
	 */
	public static void queryLine(TreeSet<String> searchWords,
			TreeMap<String, ArrayList<InvertedIndex.QueryScore>> results,
			Function<Set<String>, ArrayList<InvertedIndex.QueryScore>> searchFunction) {
		// TODO Move more work back into here, make non-static
		
		String key = String.join(" ", searchWords);
		var scores = searchFunction.apply(searchWords);

		synchronized (results) {
			results.put(key, scores);
		}
	}

	@Override
	public void findMatches(Path queryFile) throws IOException {
		String line;

		try (BufferedReader reader = Files.newBufferedReader(queryFile, UTF_8)) {
			while ((line = reader.readLine()) != null) {
				// TODO Move more work into the tasks
				var searchWords = FileStemmer.uniqueStems(line);

				// Check if query is valid and new before creating task
				if (searchWords.size() != 0 && results.get(String.join(" ", searchWords)) == null) {
					tasks.execute(new Task(searchWords, results, super.getSearchFunction()));
				}
			}
		}

		tasks.finish(); // TODO finally
	}
	
	// TODO Not yet thread safe below

	@Override
	public String toString() {
		return results.toString();
	}

	@Override
	public Set<String> viewQueries() {
		return Collections.unmodifiableSet(results.keySet());
	}

	@Override
	public List<InvertedIndex.QueryScore> viewQueryScores(String query) {
		var searchWords = FileStemmer.uniqueStems(query);
		var scores = results.get(String.join(" ", searchWords));
		return scores != null ? Collections.unmodifiableList(scores) : Collections.emptyList();
	}

	// TODO Make this non-static instead
	/**
	 * Gets scores for a given query
	 */
	private static class Task implements Runnable {
		/** Query words to look for */
		private final TreeSet<String> searchWords;

		/** Map of query strings to sorted collection of query score objects */
		private final TreeMap<String, ArrayList<InvertedIndex.QueryScore>> results;

		/** Function to carry out either exact or partial search */
		private final Function<Set<String>, ArrayList<InvertedIndex.QueryScore>> searchFunction;

		/**
		 * Calculates query scores for every relevant file given a query and adds it to
		 * a shared collection of query to list of query scores
		 * 
		 * @param searchWords    list of unique words in search query
		 * @param results        map of query strings to sorted collection of query
		 *                       score objects
		 * @param searchFunction function to carry out either exact or partial search
		 */
		private Task(TreeSet<String> searchWords, TreeMap<String, ArrayList<InvertedIndex.QueryScore>> results,
				Function<Set<String>, ArrayList<InvertedIndex.QueryScore>> searchFunction) {
			this.searchWords = searchWords;
			this.results = results;
			this.searchFunction = searchFunction;
		}

		@Override
		public void run() {
			log.debug("Running {}", searchWords.toString());
			queryLine(searchWords, results, searchFunction);
		}
	}
}
