package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import edu.usfca.edu.utils.WorkQueue;

/**
 * Multi-threading version of adding indexing information for files
 */
public class ThreadedIndexBuilder {
	/** The work queue that will handle all of the tasks. */
	private final WorkQueue tasks;

	/** The log4j2 logger. */
	private static final Logger log = LogManager.getLogger();

	/**
	 * Creates a multi-threading file indexer
	 * 
	 * @param threads number of worker threads to use in a work queue
	 */
	public ThreadedIndexBuilder(int threads) {
		this.tasks = new WorkQueue(threads);
	}

	/**
	 * Reads a file and creates a reverse index. Word stems found in file are mapped
	 * to the file, and index of word stem occurring in file are stored as a list,
	 * mapped to the filename.
	 * 
	 * @param input   name of file
	 * @param tracker object that tracks data for a directory of files or a single
	 *                file
	 * @throws IOException if an IO error occurs
	 */
	public static void addIndex(Path input, InvertedIndex tracker) throws IOException {
		String text = Files.readString(input);
		tracker.addWords(FileStemmer.listStems(text), input.toString());
	}

	/**
	 * @param input   name of root
	 * @param tracker object that tracks data for a directory of files or a single
	 *                file
	 * @throws IOException if an IO error occurs
	 */
	public void indexPaths(Path input, InvertedIndex tracker) throws IOException {
		ArrayList<Path> paths = DirectoryTraverser.listPaths(input);
		// Getting stem count for each file
		for (Path path : paths) {
			tasks.execute(new Task(path, tracker));
		}

		tasks.join();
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
		private Task(Path path, InvertedIndex tracker) {
			this.path = path;
			this.tracker = tracker;
		}

		@Override
		public void run() {
			log.debug("Running {}", path);
			try {
				addIndex(path, tracker);
			} catch (IOException e) {
				log.debug("Invalid path {}", path);
			}
		}
	}
}
