package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import edu.usfca.cs272.InvertedIndex.QueryScore;
import edu.usfca.edu.utils.MultiReaderLock;
import edu.usfca.edu.utils.WorkQueue;

/**
 * Tracks results for all queries using threads
 */
public class ThreadedQueryProcessor implements QueryProcessorInterface {
	/** The lock object to use */
	private final MultiReaderLock lock;

	/** Map of query strings to sorted collection of query score objects */
	private final TreeMap<String, ArrayList<InvertedIndex.QueryScore>> results;

	/** Function to carry out either exact or partial search **/
	private final Function<Set<String>, ArrayList<InvertedIndex.QueryScore>> searchFunction;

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
	public ThreadedQueryProcessor(boolean partial, WorkQueue tasks, ThreadSafeInvertedIndex tracker) {
		this.lock = new MultiReaderLock();
		this.results = new TreeMap<>();
		this.searchFunction = partial ? tracker::partialSearch : tracker::exactSearch;
		this.tasks = tasks;
	}

	/**
	 * Adds given query to work queue if it is a valid query
	 */
	@Override
	public void queryLine(String query) {
		tasks.execute(new Task(query));
	}

	/**
	 * Populates results with relevancy scores of each file for a given query
	 * 
	 * @param query query words to look for
	 */
	public void findMatch(String query) {
		try {
			queryLine(query);
		} finally {
			tasks.finish();
		}
	}

	@Override
	public void findMatches(Path queryFile) throws IOException {
		try {
			QueryProcessorInterface.super.findMatches(queryFile);
		} finally {
			tasks.finish();
		}
	}

	@Override
	public String toString() {
		lock.readLock().lock();

		try {
			return results.toString();
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public Set<String> viewQueries() {
		lock.readLock().lock();

		try {
			return Collections.unmodifiableSet(results.keySet());
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public List<InvertedIndex.QueryScore> viewQueryScores(String query) {
		String key = String.join(" ", FileStemmer.uniqueStems(query));

		lock.readLock().lock();

		try {
			var scores = results.get(key);
			return scores != null ? Collections.unmodifiableList(scores) : Collections.emptyList();
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Gets scores for a given query
	 */
	private class Task implements Runnable {
		/** Query words to look for */
		private final String query;

		/**
		 * Calculates query scores for every relevant file given a query and adds it to
		 * a shared collection of query to list of query scores
		 * 
		 * @param query query string
		 */
		private Task(String query) {
			this.query = query;

		}

		@Override
		public void run() {
			log.debug("Running {}", query);
			var searchWords = FileStemmer.uniqueStems(query);

			if (searchWords.size() == 0) {
				return;
			}

			String key = String.join(" ", searchWords);

			lock.readLock().lock();

			try {
				ArrayList<QueryScore> queryScores = results.get(key);
				if (queryScores != null) {
					return;
				}
			} finally {
				lock.readLock().unlock();
			}

			var scores = searchFunction.apply(searchWords);

			lock.writeLock().lock();

			try {
				results.put(key, scores);
			} finally {
				lock.writeLock().unlock();
			}
		}
	}
}
