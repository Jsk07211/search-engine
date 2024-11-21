package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;
import static opennlp.tools.stemmer.snowball.SnowballStemmer.ALGORITHM.ENGLISH;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

import edu.usfca.cs272.InvertedIndex.QueryScore;
import opennlp.tools.stemmer.snowball.SnowballStemmer;

// TODO This does need to be close to the original design

// TODO Create a common interface, see what can be moved into the interface

/**
 * Tracks results for all queries
 */
public class QueryProcessor {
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

	/**
	 * Populates results with relevancy scores of each file for a given query
	 * 
	 * @param query query words to look for
	 */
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

	/**
	 * Populates results with relevancy scores of each file for a given query in
	 * list of single-line queries
	 * 
	 * @param queryFile file containing queries to look for
	 * @throws IOException if an IO error occurs
	 */
	public void findMatches(Path queryFile) throws IOException {
		String line;
		try (BufferedReader reader = Files.newBufferedReader(queryFile, UTF_8)) {
			while ((line = reader.readLine()) != null) {
				queryLine(line);
			}
		}
	}

	@Override
	public String toString() {
		return results.toString();
	}

	/**
	 * View parsed queries
	 *
	 * @return unmodifiable set of queries parsed
	 */
	public Set<String> viewQueries() {
		return Collections.unmodifiableSet(results.keySet());
	}

	/**
	 * For a given query, get relevancy scores of files containing words from query
	 * string
	 *
	 * @param query query words to look for
	 * @return set of QueryScore objects for files containing words from query
	 *         string
	 */
	public List<InvertedIndex.QueryScore> viewQueryScores(String query) {
		var searchWords = FileStemmer.uniqueStems(query, stemmer);
		var scores = results.get(String.join(" ", searchWords));
		return scores != null ? Collections.unmodifiableList(scores) : Collections.emptyList();
	}

	// TODO Remove
	/**
	 * Search function to use
	 * 
	 * @return if "-partial" flag exists, returns partial search function, otherwise
	 *         returns exact search function
	 */
	public Function<Set<String>, ArrayList<QueryScore>> getSearchFunction() {
		return this.searchFunction;
	}
}
