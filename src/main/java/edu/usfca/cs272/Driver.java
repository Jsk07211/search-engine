package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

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
		/*
		 * TODO Create an InvertedIndex class
		 * 
		 * TreeMap<String, Integer> counts;
		 * TreeMap<String, TreeMap<String, TreeSet<Integer>>> index;
		 * 
		 * Start with the variables being public and no methods... but then...
		 * 
		 * Try to create add methods
		 * addCount
		 * addWord(String word, String location, int position)
		 */

		InvertedIndex tracker = new InvertedIndex();
		ArgumentParser cmdArgs = new ArgumentParser(args);

		// Get input file paths
		if (cmdArgs.hasFlag("-text")) {
			ArrayList<Path> allPaths = new ArrayList<>();
			ArgumentParser.getAllPaths(cmdArgs.getPath("-text"), allPaths);

			// Getting stem count for each file
			for (Path path : allPaths) {
				var map = (Map<String, Map<String, Set<Integer>>>)tracker.indexMap;
				ArrayList<String> stems = FileStemmer.addIndex(path.toString(), tracker.indexMap);

				if (stems != null && stems.size() > 0) {
					tracker.counts.put(path.toString(), stems.size());
				}
			}
		}  

		// Write count to file
		if (cmdArgs.hasFlag("-counts")) { 
			Path countFile = cmdArgs.getPath("-counts", Path.of("counts.json"));
			try {
				JsonWriter.writeObject(tracker.counts, countFile);
			}
			catch (IOException e) {
				System.out.printf("Write to %s failed.\n", countFile.toString());
			}
		}

		// Writing inverted index to file
		if (cmdArgs.hasFlag("-index")) { 
			Path indexFile = cmdArgs.getPath("-index", Path.of("index.json"));
			try {
				JsonWriter.writeMapObjects(tracker.indexMap, indexFile);
			} catch (IOException e) {
				System.out.printf("Write to %s failed.\n", indexFile.toString());
			}			
		}

	}
}