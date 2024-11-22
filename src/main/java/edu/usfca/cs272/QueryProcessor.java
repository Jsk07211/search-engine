package edu.usfca.cs272;

import static opennlp.tools.stemmer.snowball.SnowballStemmer.ALGORITHM.ENGLISH;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

import opennlp.tools.stemmer.snowball.SnowballStemmer;

/**
 * Tracks results for all queries
 */
public class QueryProcessor implements QueryProcessorInterface {
	/** The stemmer to use **/
	private final SnowballStemmer stemmer;

	/** Map of query strings to sorted collection of query score objects **/
	private final TreeMap<String, ArrayList<InvertedIndex.QueryScore>> results;

	/** Function to carry out either exact or partial search **/
	private final Function<Set<String>, ArrayList<InvertedIndex.QueryScore>> searchFunction;

	/**
	 * Initializes the results map
	 * 
	 * @param partial true if search should be partial match, false if search should
	 *                be exact match
	 * @param tracker map of word stems to their files and a list of word positions
	 *                for mapped file
	 */
	public QueryProcessor(boolean partial, InvertedIndex tracker) {
		this.stemmer = new SnowballStemmer(ENGLISH);
		this.results = new TreeMap<>();
		this.searchFunction = partial ? tracker::partialSearch : tracker::exactSearch;
	}

	@Override
	public void queryLine(String query) {
		var searchWords = FileStemmer.uniqueStems(query, stemmer);

		if (searchWords.size() != 0) {
			String key = String.join(" ", searchWords);

			var queryScores = results.get(key);

			if (queryScores == null) {
				// Never seen before query, can parse
				var scores = searchFunction.apply(searchWords);
				results.put(key, scores);
			}
		}
	}

	@Override
	public String toString() {
		return results.toString();
	}

	@Override
	public Set<String> viewQueries() {
		return Collections.unmodifiableSet(results.keySet());
	}

	@Override
	public List<InvertedIndex.QueryScore> viewQueryScores(String query) {
		var searchWords = FileStemmer.uniqueStems(query, stemmer);
		var scores = results.get(String.join(" ", searchWords));
		return scores != null ? Collections.unmodifiableList(scores) : Collections.emptyList();
	}
}
