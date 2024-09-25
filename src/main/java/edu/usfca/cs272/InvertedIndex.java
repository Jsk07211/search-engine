package edu.usfca.cs272;

import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Tracks data for a directory of files or a single file
 */
public class InvertedIndex {
	// CITE: https://www.baeldung.com/java-treemap-vs-hashmap
	/** Map of file to their total word count **/
	public final TreeMap<String, Integer> counts;
	/** Map of word stems to their files and a list of word positions for mapped file **/
	public final TreeMap<String, TreeMap<String, TreeSet<Integer>>> invertedIndex; 
	
	/** 
	 *  Initializes the counts and tracker maps
	 */
	public InvertedIndex() {
		this.counts = new TreeMap<>();
		this.invertedIndex = new TreeMap<>();
	}
	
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
	 * @param stems
	 * @param location
	 */
	public void addWords(List<String> stems, String location) {
		for (int i = 0; i < stems.size(); i++) {
			String stem = stems.get(i);
			addWord(location, stem, i+1);
		}
	}
	
	/**
	 * For a given stem, adds to the list of files containing word stem and
	 * for the given file, the word position of the stem in the file text
	 * 
	 * @param input name of file
	 * @param stem word stem 
	 * @param position word position of given word stem
	 */
	public void addWord(String input, String stem, Integer position) {
		// Get HashMap of filename and respective line numbers for a given stem
		var fileWords = invertedIndex.get(stem); 

		if (fileWords == null) {
			// first time this any file encounters word stem, add to indexMap
			fileWords = new TreeMap<>();
			invertedIndex.put(stem, fileWords);
		}
		var wordPositions = fileWords.get(input);

		if (wordPositions == null) {
			// first time input file has this word stem, add to fileWords
			wordPositions = new TreeSet<Integer>();
			fileWords.put(input, wordPositions);
		}	
		wordPositions.add(position);
	}
	
	/*
	 * TODO Think about other generally useful data structure methods for this class
	 * 
	 * toString
	 * for each data member... 
	 * - has/contains methods
	 * - num/size methods
	 * - get/view methods
	 */
}
