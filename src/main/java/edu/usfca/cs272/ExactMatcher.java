package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;
import static opennlp.tools.stemmer.snowball.SnowballStemmer.ALGORITHM.ENGLISH;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import opennlp.tools.stemmer.Stemmer;
import opennlp.tools.stemmer.snowball.SnowballStemmer;

/**
 * Parses queries and looks for metadata relating to string query
 */
public class ExactMatcher implements QueryMatcher {
	/** Map of cleaned query string to their metadata **/
	private TreeMap<String, TreeMap<String, Integer>> queryIndex;

	/** 
	 *  Initializes searchWords map
	 */
	public ExactMatcher() {
		queryIndex = new TreeMap<>();
	}

	/**
	 * Split and clean query tokens and populates a set with unique word stems
	 * 
	 * @param query multi-word query string
	 * @param stemmer stemmer to use
	 * @return a set of parsed unique search words
	 */
	public TreeSet<String> parseQuery(String query, Stemmer stemmer) {
		TreeSet<String> searchWords = new TreeSet<>();
		FileStemmer.addStems(query, stemmer, searchWords);

		return searchWords;
	}

	@Override
	public void findMatch(String query, InvertedIndex tracker, Stemmer stemmer) {
		TreeSet<String> searchWords = parseQuery(query, stemmer);
		// CITE: https://stackoverflow.com/questions/599161/best-way-to-convert-an-arraylist-to-a-string
		String key = String.join(" ", searchWords);

		if (key.isBlank() || queryIndex.containsKey(key)) {
			return;
		}

		var metadata = queryIndex.get(key);

		if (metadata == null) {
			// Never seen query; must parse
			metadata = new TreeMap<>();
			queryIndex.put(key, metadata);
		}

		// Search for exact matches
		for (String word : searchWords) {
			Set<String> files = tracker.viewWordInputs(word);

			for (String file : files) {
				// Increments size
				Integer size =  metadata.getOrDefault(file, 0) + tracker.numPositions(word, file);
				metadata.put(file, size);
			}
		}
	}

	// Partial searches
	/**
	 * Populates queryIndex with exact matches for a single-line query
	 * 
	 * @param query query string to get exact match for
	 * @param tracker object that tracks data for a directory of files or a single file
	 */
	public void findPartialMatch(String query, InvertedIndex tracker) {
		SnowballStemmer stemmer = new SnowballStemmer(ENGLISH);
		TreeSet<String> searchWords = parseQuery(query, stemmer);
		// CITE: https://stackoverflow.com/questions/599161/best-way-to-convert-an-arraylist-to-a-string
		String key = String.join(" ", searchWords);

		var metadata = queryIndex.get(key);

		if (metadata == null) {
			// Never seen query; must parse
			metadata = new TreeMap<>();
			queryIndex.put(key, metadata);

			// Search for exact matches
			for (String word : searchWords) {
				Set<String> files = tracker.viewWordInputs(word);

				for (String file : files) {
					// Increments size
					Integer size =  metadata.getOrDefault(key, 0) + tracker.numPositions(word, file);
					metadata.put(file, size);
				}
			}
		}
	}

	/**
	 * Populates queryIndex with exact matches for a single-line query
	 * 
	 * @param query query string to get exact match for
	 * @param tracker object that tracks data for a directory of files or a single file
	 * @param stemmer stemmer to use
	 */
	public void findPartialMatch(String query, InvertedIndex tracker, Stemmer stemmer) {
		TreeSet<String> searchWords = parseQuery(query, stemmer);
		// CITE: https://stackoverflow.com/questions/599161/best-way-to-convert-an-arraylist-to-a-string
		String key = String.join(" ", searchWords);

		if (key.isBlank() || queryIndex.containsKey(key)) {
			return;
		}

		var metadata = queryIndex.get(key);

		if (metadata == null) {
			// Never seen query; must parse
			metadata = new TreeMap<>();
			queryIndex.put(key, metadata);
		}

		// Search for exact matches
		for (String word : searchWords) {
			for (String partial : tracker.viewUniqueWords()) {
				if (partial.startsWith(word)) {
					Set<String> files = tracker.viewWordInputs(partial);
					for (String file : files) {
						// Increments size
						Integer size =  metadata.getOrDefault(file, 0) + tracker.numPositions(partial, file);
						metadata.put(file, size);
					}
				}
			}
		}
	}

	/**
	 * Populates queryIndex with exact matches for a list of single-line queries
	 * 
	 * @param queries list of queries to look for
	 * @param tracker object that tracks data for a directory of files or a single file
	 */
	public void findPartialMatches(List<String> queries, InvertedIndex tracker) {
		SnowballStemmer stemmer = new SnowballStemmer(ENGLISH);
		for (String query : queries) {
			findPartialMatch(query, tracker, stemmer);
		}
	}

	/**
	 * Populates queryIndex with exact matches for a list of single-line queries
	 * 
	 * @param queryFile file containing queries to look for
	 * @param tracker object that tracks data for a directory of files or a single file
	 * @throws IOException if unable to read or parse file
	 */
	public void findPartialMatches(Path queryFile, InvertedIndex tracker) throws IOException {
		String line;
		SnowballStemmer stemmer = new SnowballStemmer(ENGLISH);
		try (BufferedReader reader = Files.newBufferedReader(queryFile, UTF_8)) {
			while ((line = reader.readLine()) != null) {
				findPartialMatch(line, tracker, stemmer);
			}
		}
	}

	@Override
	public String toString() {
		return queryIndex.toString();
	}

	@Override
	public boolean hasQuery(String query) {
		return queryIndex.containsKey(query);
	}

	@Override
	public boolean hasInput(String query, String input) {
		var metadata = queryIndex.get(query);
		return metadata != null && metadata.containsKey(input);
	}

	@Override
	public Integer getCount(String query, String input) {
		var inputs = queryIndex.get(query);
		var inputMetadata = inputs != null ? inputs.get(input) : 0;
		return inputMetadata;
	}


	@Override
	public Set<String> getQueries() {
		return Collections.unmodifiableSet(queryIndex.keySet());
	}

	@Override
	public Set<String> getInputs(String query) {
		var inputs = queryIndex.get(query);
		return inputs != null? Collections.unmodifiableSet(inputs.keySet()) : Collections.emptySet();
	}

	@Override
	public Map<String, Integer> getInputsMetadata(String query) {
		var inputs = queryIndex.get(query);
		return inputs != null? Collections.unmodifiableMap(inputs) : Collections.emptyMap();
	}
}
