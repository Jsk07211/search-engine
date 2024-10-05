package edu.usfca.cs272;

import java.util.TreeMap;
import java.util.TreeSet;

public class QueryResults {
	/** Map of query strings to sorted collection of query score objects **/
	public final TreeMap<String, TreeSet<QueryScore>> results;
	
	public QueryResults() {
		this.results = new TreeMap<>();
	}
	
	public void calculateScore(String query, String input, 
			QueryHandler queryTracker, InvertedIndex indexTracker) {
		var metadata = queryTracker.getInputsMetadata(query);
		var counts = indexTracker.viewCounts();
		var scores = results.get(query);
		
		if (scores == null) {
			scores = new TreeSet<>();
			results.put(query, scores);
		}
		
		if (metadata != null) {
			// Only compute if files containing words from query exists
			scores.add(new QueryScore(metadata.get(input), counts.get(input), input));
		} 
	}
	
	public void calculateScores(QueryHandler queryTracker, InvertedIndex indexTracker) {
		for (String query : queryTracker.getQueries()) {
			for (String input : queryTracker.getInputs(query)) {
				calculateScore(query, input, queryTracker, indexTracker);
			}
		}
	}
	
	@Override
	public String toString() {
		return results.toString();
	}
}
