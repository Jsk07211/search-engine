package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;
import static opennlp.tools.stemmer.snowball.SnowballStemmer.ALGORITHM.ENGLISH;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;

import opennlp.tools.stemmer.snowball.SnowballStemmer;
/**
 * Tracks results for all queries 
 */
public class QueryProcessor {
	// TODO Try to make these private, make searchFunction final too
	
	/** Map of query strings to sorted collection of query score objects **/
	public final TreeMap<String, TreeSet<QueryScore>> results;

	/** Function to carry out either exact or partial search **/
	public Function<Set<String>, TreeSet<QueryScore>> searchFunction;


	/** 
	 *  Initializes the results map
	 */
	public QueryProcessor() { // TODO Remove this one!
		this.results = new TreeMap<>();
	}


	/**
	 * Initializes the results map
	 * 
	 * @param partial true if search should be partial match, false if search should be exact match
	 * @param tracker map of word stems to their files and a list of word positions for mapped file
	 */
	public QueryProcessor(boolean partial, InvertedIndex tracker) {
		this.results = new TreeMap<>();

		if (partial) {
			searchFunction = tracker::partialSearch;
		} else {
			searchFunction = tracker::exactSearch;
		}
	}

	/**
	 * Populates results with relevancy scores of each file for a given query 
	 * in list of single-line queries
	 * 
	 * @param queryFile file containing queries to look for
	 * @param tracker object that tracks data for a directory of files or a single file
	 * @throws IOException if an IO error occurs 
	 */
	public void findMatches(Path queryFile, InvertedIndex tracker) throws IOException { // TODO Remove tracker
		String line;
		SnowballStemmer stemmer = new SnowballStemmer(ENGLISH); // TODO Make this a member of the class
		try (BufferedReader reader = Files.newBufferedReader(queryFile, UTF_8)) {
			while ((line = reader.readLine()) != null) {
				// TODO Move the logic in here into findMatchs(String queryLine)
				var searchWords = FileStemmer.uniqueStems(line, stemmer);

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
