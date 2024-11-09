package edu.usfca.cs272;

import static opennlp.tools.stemmer.snowball.SnowballStemmer.ALGORITHM.ENGLISH;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import edu.usfca.edu.utils.WorkQueue;
import opennlp.tools.stemmer.snowball.SnowballStemmer;

/**
 * Multi-threading version of adding indexing information for files
 */
public class ThreadedFileIndexer {
	/** The log4j2 logger. */
	private static final Logger log = LogManager.getLogger();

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
		var stems = FileStemmer.listStems(Files.readString(input));
		String file = input.toString();
		tracker.addWords(stems, file);
	}

	/**
	 * @param input   name of root
	 * @param tasks   the work queue that will handle all of the tasks
	 * @param tracker object that tracks data for a directory of files or a single
	 *                file
	 * @throws IOException if an IO error occurs
	 */
	public static void indexPaths(Path input, WorkQueue tasks, InvertedIndex tracker) throws IOException {
		var paths = DirectoryTraverser.listPaths(input);

		if (paths.size() > 1) {
			// Getting stem count for each file
			for (Path path : paths) {
				tasks.execute(new Task(path, tracker));
			}

			tasks.finish();
		} else {
			// Single file, no need to multithread
			FileIndexer.addIndex(input, new SnowballStemmer(ENGLISH), tracker);
		}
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
