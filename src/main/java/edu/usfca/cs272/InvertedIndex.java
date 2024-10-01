package edu.usfca.cs272;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Tracks data for a directory of files or a single file
 */
public class InvertedIndex {
	// CITE: https://www.baeldung.com/java-treemap-vs-hashmap
	/** Map of file to their total word count **/
	private final TreeMap<String, Integer> counts;
	/** Map of word stems to their files and a list of word positions for mapped file **/
	private final TreeMap<String, TreeMap<String, TreeSet<Integer>>> invertedIndex; 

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
	 * @param words list of word stems for a given file
	 */
	public void addWords(List<String> words, String input) { // TODO More reusable if you take in a start position and return the last position calculated, String[] words (optional)
		int position = 1;
		for (String word : words) {
			addWord(word, input, position++);
		}
	}
	
	/* TODO Optional 
	public void addWords(String[] words, String input) {
		addWords(Arrays.asList(words), input); <-- reuse the other
		int position = 1; <-- or jsut repeat the code
		for (String word : words) {
			addWord(word, input, position++);
		}
	}
	*/
	
	/**
	 * For a given word, adds to the list of files containing word stem and
	 * for the given file, the position of the word in the file text
	 * @param word word stem 
	 * @param input name of file
	 * @param position word position of given word stem
	 */
	public void addWord(String word, String input, Integer position) {
		// Get HashMap of filename and respective line numbers for a given stem
		var fileWords = invertedIndex.get(word); 

		if (fileWords == null) {
			// first time this any file encounters word stem, add to indexMap
			fileWords = new TreeMap<>();
			invertedIndex.put(word, fileWords);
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
		return invertedIndex.toString();
	}

	/**
	 * Check if file exists
	 * 
	 * @param input name of file
	 * @return true if file exists in maps, otherwise false
	 */
	public boolean hasInput(String input) { 
		return counts.containsKey(input);
	}

	/**
	 * For a given word, check if file exists
	 * @param word word stem
	 * @param input name of file
	 * 
	 * @return true if word stem exists in file, otherwise false
	 */
	public boolean hasInput(String word, String input) { 
		var inputs = invertedIndex.get(word);
		return inputs != null && inputs.containsKey(input);
	}

	/**
	 * Check if word exists in any file
	 * @param word word stem
	 * @return true if word stem exists in any file, otherwise false
	 */
	public boolean hasWord(String word) {
		return invertedIndex.containsKey(word);
	}

	/**
	 * @param word word stem
	 * @param input name of file
	 * @param position word position to look for
	 * @return true if word exists at given position within a file, otherwise false
	 */
	public boolean hasPosition(String word, String input, int position) {
		var inputs = invertedIndex.get(word);
		var positions = inputs != null ? inputs.get(input) : null;
		return positions != null && positions.contains(position);
	}

	/**
	 * Total number of files that have been traversed
	 * 
	 * @return number of files
	 */
	public int numFiles() {
		return counts.size();
	}
	
	/* TODO 
	public int numFiles(String word) {
		var inputs = invertedIndex.get(word);
		return inputs != null ? inputs.size() : 0;
	}
	*/

	/**
	 * Word count of a given file
	 * 
	 * @param input name of file
	 * @return word count of file
	 */
	public int numWords(String input) {
		return counts.getOrDefault(input, 0);
	}

	/**
	 * Total number of unique words for all traversed files
	 * 
	 * @return number of unique words
	 */
	public int numWords() {
		return invertedIndex.size();
	}

	/**
	 * Total occurences of a word within a file 
	 * @param word word stem
	 * @param input name of file
	 * @return number of times given word occurs in given file
	 */
	public int numPositions(String word, String input) {
		var inputs = invertedIndex.get(word);
		var positions = inputs != null ? inputs.get(input) : null;
		return positions != null ? positions.size() : 0;
	}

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
	public Collection<String> viewUniqueWords() {
		return Collections.unmodifiableSet(invertedIndex.keySet());
	}

	/**
	 * @param word word stem
	 * @return unmodifiable collection of files that contain given word,
	 *         or an empty list if word stem has not occurred in given file
	 */
	public Map<String, TreeSet<Integer>> viewWordInputs(String word) { // TODO Breaking encapsulation!
		var inputs = invertedIndex.get(word);
		// TODO return inputs != null? Collections.unmodifiableMap(inputs.keySet()) : Collections.emptyMap();
		return inputs != null? Collections.unmodifiableMap(inputs) : Collections.emptyMap();

	}

	/**
	 * For a given word stem, get a list of word positions of its occurrences 
	 * within a given file
	 * 
	 * @param input name of file
	 * @param stem word stem to search for
	 * @return unmodifiable collection of word positions of a given word stem in a given file,
	 *         or an empty list if word stem has not occurred in given file
	 */
	public Collection<Integer> viewWordPositions(String input, String stem) { // TODO stem first
		var inputs = invertedIndex.get(stem);
		var positions = inputs != null ? inputs.get(input) : null;
		return positions != null ? Collections.unmodifiableCollection(positions) : Collections.emptyList();
	}

	/**
	 * View all searched files and their word counts
	 * 
	 * @return unmodifiable map of each searched file to their word counts
	 */
	public Map<String, Integer> viewCounts() {
		return Collections.unmodifiableMap(counts);
	}

	/**
	 * View invertedIndex
	 * 
	 * @return unmodifiable map of each word to files that contain them and their respective
	 * 		word positions
	 */
	public Map<String, TreeMap<String, TreeSet<Integer>>> viewInvertedIndex() { // TODO Remove
		return Collections.unmodifiableMap(invertedIndex);
	}
	
	/* TODO 
	public void indexJson(Path indexFile) throws IOException { // TODO Add this instead
		JsonWriter.writeMapObjects(tracker, indexFile);
	}
	*/
}
