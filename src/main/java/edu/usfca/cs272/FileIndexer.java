package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;
import static opennlp.tools.stemmer.snowball.SnowballStemmer.ALGORITHM.ENGLISH;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import opennlp.tools.stemmer.Stemmer;
import opennlp.tools.stemmer.snowball.SnowballStemmer;

/**
 * Used to add indexing information for files
 */
public class FileIndexer {
	/**
	 * Reads a file and creates a reverse index. Word stems found in file are mapped to the file,
	 * and index of word stem occurring in file are stored as a list, mapped to the filename.
	 * 
	 * @param input name of file
	 * @param stemmer the stemmer to use
	 * @param tracker object that tracks data for a directory of files or a single file
	 * @return a list of stems from file in parsed order, or null if IOException occurs
	 * @throws IOException if an IO error occurs
	 */
	public static ArrayList<String> addIndex(Path input,
			Stemmer stemmer, InvertedIndex tracker) throws IOException { 
		ArrayList<String> stems = FileStemmer.listStems(input); // TODO Remove

		try (BufferedReader reader = Files.newBufferedReader(input, UTF_8)) {
			String line;
			int position = 1;
			String file = input.toString();

			// CITE: https://stackoverflow.com/questions/16104616/using-bufferedreader-to-read-text-file
			while ((line = reader.readLine()) != null) {
				String[] words = FileStemmer.parse(line);

				for (String word : words) {
					String stem = stemmer.stem(word).toString();
					tracker.addWord(stem, file, position++);
				}
			} 
		}
		tracker.addCount(input.toString(), stems.size()); // TODO position - 1 instead of stems.size()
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
		SnowballStemmer stemmer = new SnowballStemmer(ENGLISH);

		// Getting stem count for each file
		for (Path path : paths) {
			addIndex(path, stemmer, tracker);
		}
	}
}
