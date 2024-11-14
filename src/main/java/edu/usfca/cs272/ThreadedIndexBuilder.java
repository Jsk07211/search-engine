package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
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
public class ThreadedIndexBuilder {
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
		// TODO Move into the task itself
		var stems = FileStemmer.listStems(Files.readString(input));
		String file = input.toString();
		tracker.addWords(stems, file);
	}

	/**
	 * Traverses recursively through a directory and adds file paths to a provided
	 * collection
	 * 
	 * @param directory directory of paths to add to list
	 * @param tasks     the work queue that will handle all of the tasks
	 * @param tracker   object that tracks data for a directory of files or a single
	 *                  file
	 * @throws IOException IOException if an IO error occurs
	 */
	public static void traverseDirectory(Path directory, WorkQueue tasks, InvertedIndex tracker) throws IOException {
		try (DirectoryStream<Path> listing = Files.newDirectoryStream(directory)) {
			for (Path path : listing) {
				if (Files.isDirectory(path)) {
					traverseDirectory(path, tasks, tracker);
				} else if (DirectoryTraverser.isText(path)) {
					tasks.execute(new Task(path, tracker));
				}
			}
		}
	}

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
	public static void indexPaths(Path input, WorkQueue tasks, InvertedIndex tracker) throws IOException { // TODO Must pass in a thread-safe index
		if (Files.isDirectory(input)) {
			traverseDirectory(input, tasks, tracker);

			tasks.finish();
		} else if (DirectoryTraverser.isText(input)) {
			// TODO This does need to be a task
			// Single file, no need to multithread
			FileIndexer.addIndex(input, tracker);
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
				
				var stems = FileStemmer.listStems(path);
				String file = path.toString();
				tracker.addWords(stems, file);
				
				/* TODO 
				InvertedIndex local = new InvertedIndex();
				FileIndexer.addIndex(path, local);
				tracker.addAll(local); <-- make this as simple as possible!
				*/

			} catch (IOException e) {
				log.debug("Invalid path {}", path);
				// TODO throw new UncheckedIOException(e);
			}
		}
	}
}
