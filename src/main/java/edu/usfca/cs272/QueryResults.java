package edu.usfca.cs272;

import java.util.Collections;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/*
 * TODO Combine together the QueryMatcher and QueryResults classes into QueryProcessor
 */

/**
 * Tracks results for all queries 
 */
public class QueryResults {
	/** Map of query strings to sorted collection of query score objects **/
	public final TreeMap<String, TreeSet<QueryScore>> results;

	// TODO public Function<Set<String>, ...> searchFunction;
	
	
	/** 
	 *  Initializes the results map
	 */
	public QueryResults() {
		this.results = new TreeMap<>();
	}
	
	/* TODO 
	public QueryResults(boolean partial) {
		this.results = new TreeMap<>();
		
		if (partial) {
			searchFunction = index::partialSearch;
		}
		else {
			...
		}
	}
	
	public void findMatches(Path queryFile, InvertedIndex tracker) throws IOException {
		String line;
		SnowballStemmer stemmer = new SnowballStemmer(ENGLISH);
		try (BufferedReader reader = Files.newBufferedReader(queryFile, UTF_8)) {
			while ((line = reader.readLine()) != null) {
				var queries = FileStemmer.uniqueStems(line, stemmer);
				var results = call searchFunction
			}
		}
	}
	*/

	/**
	 * Calculates and adds the score for a query to a given list
	 * 
	 * @param scores a set of scores associated to a query
	 * @param count word occurrences of query words within a given file
	 * @param fileSize total size of file
	 * @param input name of file
	 */
	public void calculateScore(TreeSet<QueryScore> scores, int count,
			int fileSize, String input) {
		scores.add(new QueryScore(count, fileSize, input));
	}
	
	

	// TODO This gets embedded into the exact/partial search methods instead 
	/**
	 * Calculates and adds the scores for multiple queries
	 * 
	 * @param queryTracker map of cleaned query string to their metadata
	 * @param indexTracker map of word stems to their files and a list of word positions for mapped file
	 */
	public void calculateScores(QueryMatcher queryTracker, InvertedIndex indexTracker) {
		for (String query : queryTracker.getQueries()) {
			var scores = results.get(query);

			if (scores == null) {
				scores = new TreeSet<>();
				results.put(query, scores);
			}
			for (String input : queryTracker.getInputs(query)) {		
				var metadata = queryTracker.getInputsMetadata(query);
				var counts = indexTracker.viewCounts();

				if (metadata != null) {
					calculateScore(scores, metadata.get(input), counts.get(input), input);
				}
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
	 * For a given query, get relevancy scores of files containing words from query string
	 * 
	 * @param query query words to look for
	 * @return set of QueryScore objects for files containing words from query string
	 */
	public Set<QueryScore> viewQueryScores(String query) {
		var scores = results.get(query);
		return scores != null ? Collections.unmodifiableSet(scores) : Collections.emptySet();
	}
}
