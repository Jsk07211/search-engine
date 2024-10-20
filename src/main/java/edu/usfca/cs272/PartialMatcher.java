package edu.usfca.cs272;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import opennlp.tools.stemmer.Stemmer;

/**
 * For each unique multi-word query line, finds partial matches that start with a
 * query word from the inverted index and generate a search result for each match.
 */
public class PartialMatcher extends QueryMatcher {
	/** Map of cleaned query string to their metadata **/
	private final TreeMap<String, TreeMap<String, Integer>> queryIndex;

	/** 
	 *  Initializes searchWords map
	 */
	public PartialMatcher() {
		queryIndex = new TreeMap<>();
	}

	@Override
	public void findMatch(String query, InvertedIndex tracker, Stemmer stemmer) {
		TreeSet<String> searchWords = FileStemmer.uniqueStems(query);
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

		// Search for partial matches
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
