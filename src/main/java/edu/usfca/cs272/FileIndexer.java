package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 * Used to add indexing information for files
 */
public class FileIndexer {
	/**
	 * Reads a file and creates a reverse index. Word stems found in file are mapped to the file,
	 * and index of word stem occurring in file are stored as a list, mapped to the filename.
	 * 
	 * @param input name of file
	 * @param tracker object that tracks data for a directory of files or a single file
	 * @return a list of stems from file in parsed order, or null if IOException occurs
	 * @throws IOException if an IO error occurs
	 */
	public static ArrayList<String> addIndex(Path input,
			InvertedIndex tracker) throws IOException { 
		ArrayList<String> stems = FileStemmer.listStems(input);

		for (int i = 0; i < stems.size(); i++) { // TODO Call addWords here instead
			String stem = stems.get(i);
			tracker.addWord(input.toString(), stem, i+1);
		}
		
		/*
		 * TODO Time to make this more efficient
		 * 
		 * Copy/paste some code from FileStemmer into here and then 
		 * customize to work with the index
		 * 
		 * try (BufferedReader ...) {
		 *    addStems logic
		 *    except add to the index never to a collection
		 * }
		 */

		tracker.addCount(input.toString(), stems.size());
		return stems;
	}

	/**
	 * Updates entry in reverse index for each path found contained in a given starting path
	 * Information added includes total word count of file and occurrences of word stems 
	 * for each file
	 * 
	 * @param input name of file
	 * @param tracker object that tracks data for a directory of files or a single file
	 * @throws IOException if an IO error occurs
	 */
	public static void indexPaths(Path input, InvertedIndex tracker) throws IOException {
		ArrayList<Path> paths = DirectoryTraverser.listPaths(input);

		// Getting stem count for each file
		for (Path path : paths) {
			addIndex(path, tracker);
		}
	}
}
