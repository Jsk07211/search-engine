package edu.usfca.cs272;

import static opennlp.tools.stemmer.snowball.SnowballStemmer.ALGORITHM.ENGLISH;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import edu.usfca.edu.utils.WorkQueue;
import opennlp.tools.stemmer.snowball.SnowballStemmer;

/**
 * Multi-threading version of adding indexing information for files
 */
public class ThreadedFileIndexer extends FileIndexer {
	/** The work queue that will handle all of the tasks. */
	private final WorkQueue tasks;

	/** The log4j2 logger. */
	private static final Logger log = LogManager.getLogger();

	/**
	 * Creates a multi-threading file indexer
	 * 
	 * @param threads number of worker threads to use in a work queue
	 */
	public ThreadedFileIndexer(int threads) {
		this.tasks = new WorkQueue(threads);
	}

	@Override
	public void indexPaths(Path input, InvertedIndex tracker) throws IOException {
		ArrayList<Path> paths = DirectoryTraverser.listPaths(input);
		// Getting stem count for each file
		for (Path path : paths) {
			tasks.execute(new Task(path, tracker));
		}
		
		tasks.join();
	}

	/**
	 * 
	 */
	private static class Task implements Runnable {
		/** Query words to look for */
		private final Path path;

		/** Function to carry out either exact or partial search */
		private final InvertedIndex tracker;


		/**
		 * Calculates query scores for every relevant file given a query and adds it to a 
		 * shared collection of query to list of query scores
		 * 
		 * @param path path to file
		 * @param tracker object that tracks data for a directory of files or a single file
		 * 
		 */
		private Task(Path path, InvertedIndex tracker) {
			this.path = path;
			this.tracker = tracker;
		}

		@Override
		public void run() {
			log.debug("Running {}", this);
			try {
				addIndex(path, new SnowballStemmer(ENGLISH), tracker);
			} catch (IOException e) {
				log.debug("Invalid path {}", path.toString());
			}
		}

		@Override
		public String toString() {
			return this.path.toString();
		}
	}
}
