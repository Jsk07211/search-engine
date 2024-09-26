package edu.usfca.cs272;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Tracks data for a directory of files or a single file
 */
public class InvertedIndex {
	// TODO Make private
	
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
	 * Maps a given file to its total word count
	 * 
	 * @param input name of file
	 * @param count total number of words in a given file
	 */
	public void addCount(String input, Integer count) {
		if (count > 0) {
			counts.put(input, count);
		}
	}

	/**
	 * The list of stems are all the word stems found in the given file.
	 * For each stem, update the relevant entry in maps.
	 * 
	 * @param input name of file
	 * @param stems list of word stems for a given file
	 */
	public void addWords(String input, List<String> stems) { // TODO Swap the order of parameters
		for (int i = 0; i < stems.size(); i++) { // TODO for each and separate counter variable
			String stem = stems.get(i);
			addWord(input, stem, i+1);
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
	public void addWord(String input, String stem, Integer position) { // TODO Swap the order so it matches how it is stored (change the name of stem to word)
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

	@Override
	public String toString() {
		// TODO return invertedIndex.toString()
		// Return name of all files in invertedIndex
		return counts.keySet().toString();
	}

	/**
	 * Check if file exists
	 * 
	 * @param input name of file
	 * @return true if file exists in maps, otherwise false
	 */
	public boolean hasFile(String input) { // TODO hasInput
		return counts.containsKey(input);
	}

	/**
	 * For a given stem, check if file exists
	 * 
	 * @param input name of file
	 * @param stem word stem
	 * @return true if word stem exists in file, otherwise false
	 */
	public boolean hasStem(String input, String stem) { // TODO Swap order, hasInput or hasInputForStem
		/*
		 * TODO Try to make all of these as efficient as possible...
		 * 
		 * var inputs = invertedIndex.get(stem);
		 * return inputs != null && inputs.containsKey(input);
		 */
		return invertedIndex.containsKey(stem) 
				&& invertedIndex.get(stem).containsKey(input);
	}
	
	// TODO hasWord(String word) and hasPosition(String word, String input, int position)

	/**
	 * Total number of files that have been traversed
	 * 
	 * @return number of files
	 */
	public int numFiles() {
		return counts.size();
	}

	/**
	 * Total number of unique stems for all traversed files
	 * 
	 * @return number of unique stems
	 */
	public int numStems() {
		return invertedIndex.size();
	}
	
	// TODO Same number of has/num/and view methods


	/**
	 * View list of traversed files
	 * 
	 * @return unmodifiable set of files found in maps
	 */
	public Collection<String> viewFiles() {
		return Collections.unmodifiableSet(counts.keySet());
	}

	/**
	 * View list of unique word stems in maps
	 * 
	 * @return unmodifiable set of word stems found in traversed files
	 */
	public Collection<String> viewUniqueStems() {
		return Collections.unmodifiableSet(invertedIndex.keySet());
	}
	
	// TODO viewStemInputs --> inner keyset

	/**
	 * For a given word stem, get a list of word positions of its occurrences 
	 * within a given file
	 * 
	 * @param input name of file
	 * @param stem word stem to search for
	 * @return unmodifiable collection of word positions of a given word stem in a given file,
	 *         or an empty list if word stem has not occurred in given file
	 */
	public Collection<Integer> viewStemPositions(String input, String stem) {
		if (invertedIndex.containsKey(stem)) {
			var fileWords = invertedIndex.get(stem);

			if (fileWords.containsKey(input)) {
				return Collections.unmodifiableCollection(fileWords.get(input));
			}
		}
		return Collections.emptyList();
	}

	/**
	 * Word count of a given file
	 * 
	 * @param input name of file
	 * @return word count of file
	 */
	public int getCount(String input) {
		return counts.getOrDefault(input, 0);
	}
}
