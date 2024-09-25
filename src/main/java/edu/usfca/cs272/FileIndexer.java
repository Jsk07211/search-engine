package edu.usfca.cs272;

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
	 */
	public static ArrayList<String> addIndex(String input,
			InvertedIndex tracker) { // TODO indexFile(Path input, InvertedIndex tracker) throws IOException
		ArrayList<String> stems = FileStemmer.listStems(Path.of(input));

		if (stems == null) { // TODO Remove
			// Early return due to IOException
			return null;
		}

		for (int i = 0; i < stems.size(); i++) {
			String stem = stems.get(i);
			tracker.addWord(input, stem, i+1);
		}

		tracker.addCount(input, stems.size());
		return stems;
	}
	
	/* TODO Move here instead of Driver
	public static void indexPath(Path input, InvertedIndex tracker) throws IOException {
		ArrayList<Path> allPaths = DirectoryTraverser.listPaths(input);

		// Getting stem count for each file
		for (Path path : allPaths) {
			ArrayList<String> stems = addIndex(path, tracker);
		}
	}
	*/
}
