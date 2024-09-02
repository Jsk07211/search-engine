package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.TreeMap;

/**
 * Class responsible for running this project based on the provided command-line
 * arguments. See the README for details.
 *
 * @author TODO Add Name Here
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
		Path outputPath = null;
		// CITE: https://www.baeldung.com/java-treemap-vs-hashmap
		TreeMap<String, Integer> counts = new TreeMap<>();
		ArrayList<Path> allPaths = new ArrayList<>();
		ArgumentParser cmdArgs = new ArgumentParser(args);
		
		// Get input file paths
		ArgumentParser.getAllPaths(cmdArgs.getPath("-text"), allPaths);
			
		if (allPaths.size() < 1) {
			// No files to read
			return;
		}	
		
		// Get output file path
		if (cmdArgs.hasFlag("-counts")) {
			outputPath = cmdArgs.getPath("-counts", Path.of("counts.json"));
		}
		
		// Getting stem count for each file
		for (Path path : allPaths) {
			ArrayList<String> stems = FileStemmer.listStems(path);
			
			if (stems != null) {
				counts.put(path.toString(), stems.size());
			}
		}
		
		// Writing to output file
		if (outputPath != null) {
			JsonWriter.writeObject(counts, outputPath);
		}
	}
}
