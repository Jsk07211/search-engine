package edu.usfca.cs272;

import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Tracks data for a directory of files or a single file
 */
public class InvertedIndex {
	// CITE: https://www.baeldung.com/java-treemap-vs-hashmap
	/** Map of file to their total word count **/
	public final TreeMap<String, Integer> counts = new TreeMap<>();
	/** Map of word stems to their files and a list of word positions for mapped file **/
	public final TreeMap<String, TreeMap<String, TreeSet<Integer>>> indexMap = new TreeMap<>();
	
	/**
	 * @param input name of file
	 * @param count total number of words in a given file
	 */
	public void addCount(String input, Integer count) {
		if (count > 0) {
			counts.put(input, count);
		}
	}
	
	/**
	 * @param input name of file
	 * @param stem word stem 
	 * @param position word position of given word stem
	 */
	public void addWord(String input, String stem, Integer position) {
		// Get HashMap of filename and respective line numbers for a given stem
		var fileWords = indexMap.getOrDefault(stem, null);

		if (fileWords == null) {
			// first time this any file encounters word stem, add to indexMap
			fileWords = new TreeMap<>();
			indexMap.put(stem, fileWords);
		}
		var wordPositions = fileWords.getOrDefault(input, null);

		if (wordPositions == null) {
			// first time input file has this word stem, add to fileWords
			wordPositions = new TreeSet<Integer>();
			fileWords.put(input, wordPositions);
		}	
		wordPositions.add(position);
	}
}
