package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * Tracks results for all queries
 */
public interface QueryProcessorInterface {
	/**
	 * Populates results with relevancy scores of each file for a given query
	 * 
	 * @param query query words to look for
	 */
	public void queryLine(String query);

	/**
	 * Populates results with relevancy scores of each file for a given query in
	 * list of single-line queries
	 * 
	 * @param queryFile file containing queries to look for
	 * @throws IOException if an IO error occurs
	 */
	public default void findMatches(Path queryFile) throws IOException {
		String line;
		try (BufferedReader reader = Files.newBufferedReader(queryFile, UTF_8)) {
			while ((line = reader.readLine()) != null) {
				queryLine(line);
			}
		}
	}

	/**
	 * Writes results to given path
	 * 
	 * @param path file to write to
	 * @throws IOException if an IO error occurs
	 */
	public default void writeQueryResults(Path path) throws IOException {
		JsonWriter.writeQueryResults(this, path);
	}

	/**
	 * View parsed queries
	 *
	 * @return unmodifiable set of queries parsed
	 */
	public Set<String> viewQueries();

	/**
	 * For a given query, get relevancy scores of files containing words from query
	 * string
	 *
	 * @param query query words to look for
	 * @return set of QueryScore objects for files containing words from query
	 *         string
	 */
	public List<InvertedIndex.QueryScore> viewQueryScores(String query);
}
