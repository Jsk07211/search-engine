package edu.usfca.cs272;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import edu.usfca.edu.utils.WorkQueue;

/*
 * TODO Only multithread the indexing not the traversing
 */

/**
 * Multi-threading version of adding indexing information for files
 */
public class ThreadedFileIndexer {
	/** The log4j2 logger. */
	private static final Logger log = LogManager.getLogger();

	/**
	 * Updates entry in reverse index for each path found contained in a given
	 * starting path Information added includes total word count of file and
	 * occurrences of word stems for each file
	 * 
	 * @param input   name of root
	 * @param tasks   the work queue that will handle all of the tasks
	 * @param tracker object that tracks data for a directory of files or a single
	 *                file
	 * @throws IOException if an IO error occurs
	 */
	public static void indexPaths(Path input, WorkQueue tasks, ThreadSafeInvertedIndex tracker) throws IOException {
		var paths = DirectoryTraverser.listPaths(input);

		for (Path path : paths) {
			tasks.execute(new Task(path, tracker));
		}

		tasks.finish();
	}

	/**
	 * Adds metadata for a given file into an inverted index
	 */
	private static class Task implements Runnable {
		/** Name of file */
		private final Path path;

		/** Object that tracks data for a directory of files or a single file */
		private final InvertedIndex tracker;

		/**
		 * Adds metadata for a given file into an inverted index
		 * 
		 * @param path    path to file
		 * @param tracker object that tracks data for a directory of files or a single
		 *                file
		 * 
		 */
		private Task(Path path, ThreadSafeInvertedIndex tracker) {
			this.path = path;
			this.tracker = tracker;
		}

		@Override
		public void run() {
			log.debug("Running {}", path);
			try {
				ThreadSafeInvertedIndex local = new ThreadSafeInvertedIndex();

				var stems = FileStemmer.listStems(path);
				String file = path.toString();
				local.addWords(stems, file);

				log.debug("Local for {}: {}", Thread.currentThread(), local);
				log.debug("Before tracker for {}: {}", Thread.currentThread(), tracker);
				tracker.addAll(local);
				log.debug("After tracker for {}: {}", Thread.currentThread(), tracker);

			} catch (IOException e) {
				log.debug("Invalid path {}", path);
				throw new UncheckedIOException(e);
			}
		}
	}
}
