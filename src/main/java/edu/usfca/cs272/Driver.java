package edu.usfca.cs272;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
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
		InvertedIndex indexTracker;
		ThreadSafeInvertedIndex safeIndex = null;
		WorkQueue tasks = null;
		ThreadedQueryProcessor safeResults = null;
		QueryProcessorInterface results;

		ArgumentParser cmdArgs = new ArgumentParser(args);

		if (cmdArgs.hasFlag("-threads") || cmdArgs.hasFlag("-html") || cmdArgs.hasFlag("-server")) {
			boolean isPartial = cmdArgs.hasFlag("-server") ? true : cmdArgs.hasFlag("-partial");

			safeIndex = new ThreadSafeInvertedIndex();
			indexTracker = safeIndex;
			tasks = new WorkQueue(cmdArgs.getInteger("-threads", 0));
			safeResults = new ThreadedQueryProcessor(isPartial, tasks, safeIndex);
			results = safeResults;
		} else {
			indexTracker = new InvertedIndex();
			results = new QueryProcessor(cmdArgs.hasFlag("-partial"), indexTracker);
		}

		// Get webpage contents
		if (cmdArgs.hasFlag("-html")) {
			String seed = cmdArgs.getString("-html");

			try {
				URI seedLink = LinkFinder.toUri(seed);

				WebCrawler crawler = new WebCrawler(tasks, safeIndex);
				crawler.crawl(seedLink, cmdArgs.getInteger("-crawl", 0));
			} catch (NullPointerException e) {
				System.out.println("The -html flag is missing a required value.\n");
			} catch (URISyntaxException e) {
				System.out.printf("Invalid link at %s\n", seed);
			}
		}

		// Get input file paths
		if (cmdArgs.hasFlag("-text")) {
			Path inputFile = cmdArgs.getPath("-text");

			try {
				if (safeIndex != null && tasks != null) {
					ThreadedFileIndexer.indexPaths(inputFile, tasks, safeIndex);
				} else {
					FileIndexer.indexPaths(inputFile, indexTracker);
				}
			} catch (NullPointerException e) {
				System.out.println("The -text flag is missing a required value.\n");
			} catch (IOException e) {
				System.out.printf("Failed to index files at %s\n", inputFile);
			}
		}

		// Creates web server
		if (cmdArgs.hasFlag("-server")) {
			if (safeResults != null) {
				SearchEngine engine = new SearchEngine(cmdArgs.getInteger("-server", -1));
				try {
					engine.run(safeResults);
				} catch (IOException e) {
					System.out.println("Template does not exist");
				} catch (Exception e) {
					System.out.println("Server failed to start");
				}
			}
		}

		// Handling query matching
		if (cmdArgs.hasFlag("-query")) {
			Path queryFile = cmdArgs.getPath("-query");

			try {
				results.findMatches(queryFile);
			} catch (NullPointerException e) {
				System.out.println("The -query flag is missing a required value.\n");
			} catch (IOException e) {
				System.out.printf("Failed to read file at %s\n", queryFile);
			}
		}

		if (tasks != null) {
			tasks.shutdown();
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

		// Writing query results to file
		if (cmdArgs.hasFlag("-results")) {
			Path resultsFile = cmdArgs.getPath("-results", Path.of("results.json"));

			try {
				JsonWriter.writeQueryResults(results, resultsFile);
			} catch (IOException e) {
				System.out.printf("Failed to read file at %s\n", resultsFile);
			}
		}

		if (tasks != null) {
			tasks.join();
		}
	}
}