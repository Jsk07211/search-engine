package edu.usfca.cs272;

import java.util.TreeMap;
import java.util.TreeSet;

public class QueryResults {
	/** Map of query strings to sorted collection of query score objects **/
	public final TreeMap<String, TreeSet<QueryScore>> results;

	public QueryResults() {
		this.results = new TreeMap<>();
	}

	public void calculateScore(String query, TreeSet<QueryScore> scores, String input,
			int count, int fileSize) {
		scores.add(new QueryScore(count, fileSize, input));
	}

	public void calculateScores(QueryHandler queryTracker, InvertedIndex indexTracker) {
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
					calculateScore(query, scores, input, metadata.get(input), counts.get(input));
				}
			}
		}
	}

	@Override
	public String toString() {
		return results.toString();
	}
}
