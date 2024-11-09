package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;

import edu.usfca.edu.utils.WorkQueue;

/**
 * Class responsible for running this project based on the provided command-line
 * arguments. See the README for details.
 *
 * @author Jaz Samantha Ku
 * @author CS 272 Software Development (University of San Francisco)
 * @version Fall 2024
 */
public class Driver {
	/**
	 * Initializes the classes necessary based on the provided command-line
	 * arguments. This includes (but is not limited to) how to build or search an
	 * inverted index.
	 *
	 * @param args flag/value pairs used to start this program
	 */
	public static void main(String[] args) {
		ArgumentParser cmdArgs = new ArgumentParser(args);
		InvertedIndex indexTracker = cmdArgs.hasFlag("-threads") ? new ThreadSafeInvertedIndex() : new InvertedIndex();
		WorkQueue tasks = cmdArgs.hasFlag("-threads") ? new WorkQueue(cmdArgs.getInteger("-threads", 0)) : null;

		// Get input file paths
		if (cmdArgs.hasFlag("-text")) {
			Path inputFile = cmdArgs.getPath("-text");

			try {
				if (cmdArgs.hasFlag("-threads")) {
					ThreadedIndexBuilder indexer = new ThreadedIndexBuilder(tasks);
					indexer.indexPaths(inputFile, indexTracker);
				} else {
					FileIndexer.indexPaths(inputFile, indexTracker);
				}
			} catch (NullPointerException e) {
				System.out.println("The -text flag is missing a required value.\n");
			} catch (IOException e) {
				System.out.printf("Failed to index files at %s\n", inputFile);
			}
		}

		// Write count to file
		if (cmdArgs.hasFlag("-counts")) {
			Path countFile = cmdArgs.getPath("-counts", Path.of("counts.json"));
			try {
				JsonWriter.writeObject(indexTracker.viewCounts(), countFile);
			} catch (IOException e) {
				System.out.printf("Write to %s failed.\n", countFile.toString());
			}
		}

		// Writing inverted index to file
		if (cmdArgs.hasFlag("-index")) {
			Path indexFile = cmdArgs.getPath("-index", Path.of("index.json"));
			try {
				indexTracker.indexJson(indexFile);
			} catch (IOException e) {
				System.out.printf("Write to %s failed.\n", indexFile.toString());
			}
		}

		QueryProcessor results;

		if (cmdArgs.hasFlag("-threads")) {
			results = new ThreadedQueryProcessor(cmdArgs.hasFlag("-partial"), tasks, indexTracker);
		} else {
			results = new QueryProcessor(cmdArgs.hasFlag("-partial"), indexTracker);
		}

		// Handling query matching
		if (cmdArgs.hasFlag("-query")) {
			// Deciding how to handle query word matching
			Path queryFile = cmdArgs.getPath("-query");
			try {
				results.findMatches(queryFile);
			} catch (NullPointerException e) {
				System.out.println("The -query flag is missing a required value.\n");
			} catch (IOException e) {
				System.out.printf("Failed to read file at %s\n", queryFile);
			}
		}

		// Writing query results to file
		if (cmdArgs.hasFlag("-results")) {
			Path resultsFile = cmdArgs.getPath("-results", Path.of("results.json"));
			try {
				JsonWriter.writeQueryResults(results, resultsFile);
			} catch (IOException e) {
				System.out.printf("Failed to read file at %s\n", resultsFile);
			}
		}
	}
}