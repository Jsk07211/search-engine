package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class QueryResults {
	/** Map of query strings to sorted collection of query score objects **/
	public final TreeMap<String, TreeSet<QueryScore>> results;

	public QueryResults() {
		this.results = new TreeMap<>();
	}

	public void testJson(Path path) throws IOException {
		try (BufferedWriter writer = Files.newBufferedWriter(path, UTF_8)) {
			for (String key : results.keySet()) {
				System.out.println(key);
				for (QueryScore score : results.get(key)) {
					JsonWriter.writeScore(score, writer, 0);
				}
			}
		}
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
