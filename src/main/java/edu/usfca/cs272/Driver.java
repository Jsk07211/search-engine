package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;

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
		InvertedIndex indexTracker = new InvertedIndex();
		ArgumentParser cmdArgs = new ArgumentParser(args);

		// Get input file paths
		if (cmdArgs.hasFlag("-text")) {
			Path inputFile = cmdArgs.getPath("-text");
			try {
				FileIndexer.indexPaths(inputFile, indexTracker);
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
			}
			catch (IOException e) {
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

		QueryHandler queryTracker = new QueryHandler();
		QueryResults resultsTracker = new QueryResults();

		// Handling exact query matching
		if (cmdArgs.hasFlag("-query")) {
			Path queryFile = cmdArgs.getPath("-query");
			try {
				if (cmdArgs.hasFlag("-partial")) {
					queryTracker.findPartialMatches(queryFile, indexTracker);
					resultsTracker.calculateScores(queryTracker, indexTracker);
				} else {
					queryTracker.findExactMatches(queryFile, indexTracker);
					resultsTracker.calculateScores(queryTracker, indexTracker);
				}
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
				JsonWriter.writeQueryResults(resultsTracker, resultsFile);
			} catch (IOException e) {
				System.out.printf("Failed to read file at %s\n", resultsFile);
			}
		}
	}
}