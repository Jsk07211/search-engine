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

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import edu.usfca.cs272.InvertedIndex.QueryScore;
import edu.usfca.edu.utils.MultiReaderLock;
import edu.usfca.edu.utils.WorkQueue;
import opennlp.tools.stemmer.snowball.SnowballStemmer;

/**
 * Tracks results for all queries using threads
 */
public class ThreadedQueryProcessor implements QueryProcessorInterface {
	/** The lock object to use */
	private MultiReaderLock lock; // TODO final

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

	@Override
	public void queryLine(String query) {
		/*
		 * TODO 
		 * Make this method call tasks.execute(new Task(line));
		 * 
		 * Move the code below into the run()
		 */
		
		// TODO var searchWords = FileStemmer.uniqueStems(query);
		var searchWords = FileStemmer.uniqueStems(query, new SnowballStemmer(ENGLISH));

		if (searchWords.size() != 0) {
			String key = String.join(" ", searchWords);

			/* TODO 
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
			*/
			
			ArrayList<QueryScore> queryScores = null;

			lock.readLock().lock();

			try {
				queryScores = results.get(key);
			} finally {
				lock.readLock().unlock();
			}

			if (queryScores == null) {
				// Never seen before query, can parse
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

	@Override
	public void findMatches(Path queryFile) throws IOException {
		/* TODO QueryProcessorInterface.super.findMatches(queryFile);
		tasks.finish(); */
		
		String line;

		try (BufferedReader reader = Files.newBufferedReader(queryFile, UTF_8)) {
			while ((line = reader.readLine()) != null) {
				tasks.execute(new Task(line));
			}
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
		var searchWords = FileStemmer.uniqueStems(query);

		// TODO String.join(" ", searchWords)
		
		lock.readLock().lock();

		try {
			var scores = results.get(String.join(" ", searchWords));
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
		 * @param line list of unique words in search query
		 */
		private Task(String line) {
			this.query = line;

		}

		@Override
		public void run() {
			log.debug("Running {}", query.toString());
			queryLine(query);
		}
	}
}
