package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Tracks data for a directory of files or a single file
 */
public class InvertedIndex {
	// CITE: https://www.baeldung.com/java-treemap-vs-hashmap
	/** Map of file to their total word count **/
	private final TreeMap<String, Integer> counts;
	/**
	 * Map of word stems to their files and a list of word positions for mapped file
	 **/
	private final TreeMap<String, TreeMap<String, TreeSet<Integer>>> invertedIndex;

	/**
	 * Initializes the counts and tracker maps
	 */
	public InvertedIndex() {
		this.counts = new TreeMap<>();
		this.invertedIndex = new TreeMap<>();
	}

	/**
	 * The list of stems are all the word stems found in the given file. For each
	 * stem, update the relevant entry in maps.
	 * 
	 * @param input    name of file
	 * @param words    list of word stems for a given file
	 * @param position current word position
	 * @return the last position calculated
	 */
	public int addWords(List<String> words, String input, int position) {
		for (String word : words) {
			addWord(word, input, ++position);
		}
		return position;
	}

	/**
	 * The list of stems are all the word stems found in the given file. For each
	 * stem, update the relevant entry in maps.
	 * 
	 * @param input name of file
	 * @param words list of word stems for a given file
	 * @return number of words added
	 */
	public int addWords(List<String> words, String input) {
		return addWords(words, input, 0);
	}

	/**
	 * The String array of stems are all the word stems found in the given file. For
	 * each stem, update the relevant entry in maps.
	 * 
	 * @param input    name of file
	 * @param words    list of word stems for a given file
	 * @param position current word position
	 * @return number of words added
	 */
	public int addWords(String[] words, String input, int position) {
		return addWords(Arrays.asList(words), input, position);
	}

	/**
	 * The String array of stems are all the word stems found in the given file. For
	 * each stem, update the relevant entry in maps.
	 * 
	 * @param input name of file
	 * @param words list of word stems for a given file
	 * @return number of words added
	 */
	public int addWords(String[] words, String input) {
		return addWords(Arrays.asList(words), input, 0);
	}

	/**
	 * For a given word, adds to the list of files containing word stem and for the
	 * given file, the position of the word in the file text
	 * 
	 * @param word     word stem
	 * @param input    name of file
	 * @param position word position of given word stem
	 */
	public void addWord(String word, String input, Integer position) {
		// Get HashMap of filename and respective line numbers for a given stem
		var inputWords = invertedIndex.get(word);

		if (inputWords == null) {
			// first time this any file encounters word stem, add to indexMap
			inputWords = new TreeMap<>();
			invertedIndex.put(word, inputWords);
		}
		var wordPositions = inputWords.get(input);

		if (wordPositions == null) {
			// first time input file has this word stem, add to fileWords
			wordPositions = new TreeSet<Integer>();
			inputWords.put(input, wordPositions);
		}

		if (position > counts.getOrDefault(input, 0)) {
			// Update max position if needed
			counts.put(input, position);
		}

		wordPositions.add(position);
	}

	/**
	 * Adds all of the specified elements to the specified collection.
	 * 
	 * @param other elements to be stored in this inverted index
	 */
	// TODO public void addAll(InvertedIndex other)
	// TODO Need to exceed x2.1 speedup with a more complex approach
	public void addAll(InvertedIndex other) {
//		 for (var otherEntry : other.invertedIndex.entrySet()) { String otherWord =
//		 otherEntry.getKey(); var thisInputs = this.invertedIndex.get(otherWord);
//		  
//		  if (thisInputs == null) { this.invertedIndex.put(otherWord,
//		  otherEntry.getValue()); } else { loop here repeat this logic at the inner
//		  level of nesting } }
//		  
//		  for each count in the other counts map... figure out how to update the counts
//		  in this inverted index if there is overlap, keep the max value

		for (var otherWordInputs : other.invertedIndex.entrySet()) {
			String otherWord = otherWordInputs.getKey();

			var thisWordInputs = this.invertedIndex.get(otherWord);

			if (thisWordInputs == null) {
				this.invertedIndex.put(otherWord, otherWordInputs.getValue());
			} else {
				// For the given word, there already exists a file entry
				for (var otherMetadata : otherWordInputs.getValue().entrySet()) {
					String otherInput = otherMetadata.getKey();
					var thisMetadata = thisWordInputs.get(otherInput);

					if (thisMetadata == null) {
						thisWordInputs.put(otherInput, otherMetadata.getValue());
					} else {
						// For a given file for a given word, the word positions have already been
						// calculated
						thisMetadata.addAll(otherMetadata.getValue());
					}
				}
			}
		}

		for (var otherCounts : other.counts.entrySet()) {
			var thisInput = this.counts.get(otherCounts.getKey());

			if (thisInput == null) {
				counts.put(otherCounts.getKey(), otherCounts.getValue());
			} else {
				counts.put(otherCounts.getKey(), Integer.max(thisInput, otherCounts.getValue()));
			}
		}
	}

	/**
	 * Adds the relevancy score of a file for a given query string. If no prior
	 * score exists, a new score object is created. Otherwise, the score is updated.
	 * 
	 * @param lookup         map of files to their query score for a given query
	 * @param scores         list of scores for a given query
	 * @param inputsMetadata map of files to a list of word positions for a given
	 *                       word
	 */
	private void addScore(Map<String, QueryScore> lookup, ArrayList<QueryScore> scores,
			Map<String, TreeSet<Integer>> inputsMetadata) {
		// Does not deal with shared data
		if (inputsMetadata == null) {
			return;
		}

		for (var entry : inputsMetadata.entrySet()) {
			String input = entry.getKey();
			QueryScore score = lookup.get(input);

			if (score == null) {
				score = new QueryScore(input);
				lookup.put(input, score);
				scores.add(score);
			}

			score.updateQueryScore(entry.getValue().size());
		}
	}

	/**
	 * Populates queryIndex with exact matches for a single-line query
	 * 
	 * @param searchWords query words to look for
	 * @return scores for each file containing words from the given single-line
	 *         query
	 */
	public ArrayList<QueryScore> exactSearch(Set<String> searchWords) {
		HashMap<String, QueryScore> lookup = new HashMap<>();
		ArrayList<QueryScore> scores = new ArrayList<>();

		for (String word : searchWords) {
			addScore(lookup, scores, invertedIndex.get(word));
		}

		Collections.sort(scores);
		return scores;
	}

	/**
	 * Populates queryIndex with partial matches for a single-line query
	 * 
	 * @param searchWords query words to look for
	 * @return scores for each file containing words from the given single-line
	 *         query
	 */
	public ArrayList<QueryScore> partialSearch(Set<String> searchWords) {
		HashMap<String, QueryScore> lookup = new HashMap<>();
		ArrayList<QueryScore> scores = new ArrayList<>();

		for (String word : searchWords) {
			for (var partial : invertedIndex.tailMap(word).entrySet()) {
				if (!partial.getKey().startsWith(word)) {
					// Does not match prefix; stop iterating
					break;
				}

				addScore(lookup, scores, partial.getValue());
			}
		}

		Collections.sort(scores);
		return scores;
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
	 * 
	 * @param word  word stem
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
	 * 
	 * @param word word stem
	 * @return true if word stem exists in any file, otherwise false
	 */
	public boolean hasWord(String word) {
		return invertedIndex.containsKey(word);
	}

	/**
	 * @param word     word stem
	 * @param input    name of file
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
	public int numInputs() {
		return counts.size();
	}

	/**
	 * Total number of files that contain a given word
	 * 
	 * @param word word to look for
	 * @return number of files that contain a given word
	 */
	public int numInputs(String word) {
		var inputs = invertedIndex.get(word);
		return inputs != null ? inputs.size() : 0;
	}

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
	 * 
	 * @param word  word stem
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
	 * @return unmodifiable collection of files that contain given word, or an empty
	 *         list if word stem has not occurred in given file
	 */
	public Set<String> viewWordInputs(String word) {
		var inputs = invertedIndex.get(word);
		return inputs != null ? Collections.unmodifiableSet(inputs.keySet()) : Collections.emptySet();
	}

	/**
	 * For a given word stem, get a list of word positions of its occurrences within
	 * a given file
	 * 
	 * @param word  word stem to search for
	 * @param input name of file
	 * 
	 * @return unmodifiable collection of word positions of a given word stem in a
	 *         given file, or an empty list if word stem has not occurred in given
	 *         file
	 */
	public Collection<Integer> viewWordPositions(String word, String input) {
		var inputs = invertedIndex.get(word);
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
	 * Writes and formats invertedIndex into a JSON file
	 * 
	 * @param indexFile the file path to use
	 * @throws IOException IOException if an IO error occurs
	 */
	public void indexJson(Path indexFile) throws IOException {
		JsonWriter.writeMapObjects(invertedIndex, indexFile);
	}

	/**
	 * Relevancy score of a file for a given search query
	 */
	public class QueryScore implements Comparable<QueryScore> {
		/** Match count found within the text file location **/
		private int count;

		/** Relevancy score of file for a query string **/
		private double score;

		/** Name of file **/
		private final String input;

		/** Reusable decimal formatter */
		private static final DecimalFormat FORMATTER = new DecimalFormat("0.00000000");

		/**
		 * Initialize QueryScore object and calculates relevancy of given file
		 * 
		 * @param input name of file
		 */
		public QueryScore(String input) {
			this.count = 0;
			this.score = 0;
			this.input = input;
		}

		/**
		 * Adds to current count and updates both count and score
		 * 
		 * @param count word frequency of word in query
		 */
		private void updateQueryScore(int count) {
			this.count += count;
			this.score = (double) this.count / counts.get(input);
		}

		@Override
		public String toString() {
			return String.format("\"count\": %d,\n\"score\": %s,\n,\"where\": %s\n", count, FORMATTER.format(score),
					input);
		}

		@Override
		public int compareTo(QueryScore other) {
			int diff = Double.compare(other.getScore(), this.score);

			if (diff == 0) {
				diff = Integer.compare(other.getCount(), this.count);

				if (diff == 0) {
					diff = this.input.compareToIgnoreCase(other.getInput());
				}
			}
			return diff;
		}

		/**
		 * JSON-formatted string for count
		 * 
		 * @return formatted count string
		 */
		public String formatCount() {
			return String.format("\"count\": %d", count);
		}

		/**
		 * JSON-formatted string for score
		 * 
		 * @return formatted score string
		 */
		public String formatScore() {
			return String.format("\"score\": %s", FORMATTER.format(score));
		}

		/**
		 * JSON-formatted string for input
		 * 
		 * @return formatted input string
		 */
		public String formatLocation() {
			return String.format("\"where\": \"%s\"", input);
		}

		/**
		 * Getter for count
		 * 
		 * @return count
		 */
		public int getCount() {
			return count;
		}

		/**
		 * Getter for score
		 * 
		 * @return score
		 */
		public double getScore() {
			return score;
		}

		/**
		 * Getter for input
		 * 
		 * @return input
		 */
		public String getInput() {
			return input;
		}
	}
}
