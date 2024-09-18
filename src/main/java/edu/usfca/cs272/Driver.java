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
		ArrayList<Path> allPaths = new ArrayList<>();
		// CITE: https://www.baeldung.com/java-treemap-vs-hashmap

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

		TreeMap<String, Integer> counts = new TreeMap<>();
		Map<String, Map<String, List<Integer>>> indexMap = new TreeMap<>();

		// TODO InvertedIndex index = new InvertedIndex();

		ArgumentParser cmdArgs = new ArgumentParser(args);

		// Get input file paths
		if (cmdArgs.hasFlag("-text")) {
			// TODO ArrayList<Path> allPaths = new ArrayList<>();
			ArgumentParser.getAllPaths(cmdArgs.getPath("-text"), allPaths);

			/* TODO 
			for (Path path : allPaths) {
				ArrayList<String> stems = FileStemmer.addIndex(path.toString(), indexMap);

				if (stems != null && stems.size() > 0) {
					counts.put(path.toString(), stems.size());
				}
			}
			 */
		}  

		// Getting stem count for each file
		for (Path path : allPaths) {
			ArrayList<String> stems = FileStemmer.addIndex(path.toString(), indexMap);

			if (stems != null && stems.size() > 0) { // TODO Move this logic into the addIndex method
				counts.put(path.toString(), stems.size());
			}
		}

		// Write count to file
		if (cmdArgs.hasFlag("-counts")) { // TODO Combine with if statements below
			Path countFile = cmdArgs.getPath("-counts", Path.of("counts.json"));
			if (!JsonWriter.writeObject(counts, countFile)) {
				System.out.printf("Write to %s failed.\n", countFile.toString());
			}
		}

		// Writing reverse index to file
		if (cmdArgs.hasFlag("-index")) { // TODO Combine with if statements below
			Path indexFile = cmdArgs.getPath("-index", Path.of("index.json"));
			if (!JsonWriter.writeMapObjects(indexMap, indexFile)) {
				System.out.printf("Write to %s failed.\n", indexFile.toString());
			}			
		}
		/* TODO 
			try {
				JsonWriter.writeObject(counts, countPath)
			}
			catch (IOException e) {
				System.out.printf("Write to %s failed.\n", countPath.toString());
			}
		 */

	}
}