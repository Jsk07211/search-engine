package edu.usfca.cs272;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
		Path countPath = null;
		Path indexPath = null;
		ArrayList<Path> allPaths = new ArrayList<>();
		// CITE: https://www.baeldung.com/java-treemap-vs-hashmap
		TreeMap<String, Integer> counts = new TreeMap<>();
		Map<String, Map<String, List<Integer>>> indexMap = new TreeMap<>();
		ArgumentParser cmdArgs = new ArgumentParser(args);

		// Get input file paths
		if (cmdArgs.hasFlag("-text")) {
			ArgumentParser.getAllPaths(cmdArgs.getPath("-text"), allPaths);
		}  

		// Get output file path
		if (cmdArgs.hasFlag("-counts")) {
			countPath = cmdArgs.getPath("-counts", Path.of("counts.json"));
		}

		if (cmdArgs.hasFlag("-index")) {
			indexPath = cmdArgs.getPath("-index", Path.of("index.json"));
		}

		// Getting stem count for each file
		for (Path path : allPaths) {
			ArrayList<String> stems = FileStemmer.addIndex(path.toString(), indexMap);

			if (stems != null && stems.size() > 0) {
				counts.put(path.toString(), stems.size());
			}
		}

		// Writing count to file
		if (countPath != null) {
			if (!JsonWriter.writeObject(counts, countPath)) {
				System.out.printf("Write to %s failed.\n", countPath.toString());
			}
			
		}

		// Writing reverse index to file
		if (indexPath != null) {
			if (!JsonWriter.writeMapObjects(indexMap, indexPath)) {
				System.out.printf("Write to %s failed.\n", indexPath.toString());
			}
		}
	}
}