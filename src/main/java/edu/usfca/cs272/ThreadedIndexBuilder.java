package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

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
		try (BufferedReader reader = Files.newBufferedReader(input, UTF_8)) {
			String line;
			String file = input.toString();
			int position = 0;

			// CITE:
			// https://stackoverflow.com/questions/16104616/using-bufferedreader-to-read-text-file
			while ((line = reader.readLine()) != null) {
				position = tracker.addWords(FileStemmer.listStems(line), file, position);
			}
		}
	}

	/**
	 * Traverses recursively through a directory and adds file paths to a provided
	 * collection
	 * 
	 * @param directory directory of paths to add to list
	 * @param tracker   object that tracks data for a directory of files or a single
	 *                  file
	 * @throws IOException IOException if an IO error occurs
	 */
	public void traverseDirectory(Path directory, InvertedIndex tracker) throws IOException {
		try (DirectoryStream<Path> listing = Files.newDirectoryStream(directory)) {
			for (Path path : listing) {
				if (Files.isDirectory(path)) {
					traverseDirectory(path, tracker);
				} else if (isText(path)) {
					tasks.execute(new Task(path, tracker));
				}
			}
		}
	}

	/**
	 * Determines if a given file is a text file
	 * 
	 * @param path path of given file
	 * @return true if text file, otherwise false
	 */
	public static boolean isText(Path path) {
		String pathName = path.toString().toLowerCase();
		return (pathName.endsWith(".txt") || pathName.endsWith(".text"));
	}

	/**
	 * @param input   name of root
	 * @param tracker object that tracks data for a directory of files or a single
	 *                file
	 * @throws IOException if an IO error occurs
	 */
	public void indexPaths(Path input, InvertedIndex tracker) throws IOException {
		// Getting stem count for each file
		if (Files.isDirectory(input)) {
			traverseDirectory(input, tracker);
		} else if (input != null) {
			tasks.execute(new Task(input, tracker));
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
