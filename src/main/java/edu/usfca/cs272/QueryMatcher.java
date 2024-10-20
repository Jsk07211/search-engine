package edu.usfca.cs272;

import static java.nio.charset.StandardCharsets.UTF_8;
import static opennlp.tools.stemmer.snowball.SnowballStemmer.ALGORITHM.ENGLISH;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import opennlp.tools.stemmer.Stemmer;
import opennlp.tools.stemmer.snowball.SnowballStemmer;

/**
 * Parses queries and looks for metadata relating to string query
 */
public interface QueryMatcher {
	// TODO Use FileStemmer.uniqueStems(...)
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

	/**
	 * Populates queryIndex with matches for a single-line query
	 * 
	 * @param query query string to get exact match for
	 * @param tracker object that tracks data for a directory of files or a single file
	 * @param stemmer stemmer to use
	 */
	public abstract void findMatch(String query, InvertedIndex tracker, Stemmer stemmer);

	/**
	 * Populates queryIndex with matches for a single-line query
	 * 
	 * @param query query string to get exact match for
	 * @param tracker object that tracks data for a directory of files or a single file
	 */
	public void findMatch(String query, InvertedIndex tracker) {
		SnowballStemmer stemmer = new SnowballStemmer(ENGLISH);
		findMatch(query, tracker, stemmer);
	}

	/**
	 * Populates queryIndex with matches for a list of single-line queries
	 * 
	 * @param queries list of queries to look for
	 * @param tracker object that tracks data for a directory of files or a single file
	 */
	public void findMatches(List<String> queries, InvertedIndex tracker) {
		SnowballStemmer stemmer = new SnowballStemmer(ENGLISH);
		for (String query : queries) {
			findMatch(query, tracker, stemmer);
		}
	}

	/**
	 * Populates queryIndex with matches for a list of single-line queries
	 * 
	 * @param queryFile file containing queries to look for
	 * @param tracker object that tracks data for a directory of files or a single file
	 * @throws IOException if unable to read or parse file
	 */
	public void findMatches(Path queryFile, InvertedIndex tracker) throws IOException {
		String line;
		SnowballStemmer stemmer = new SnowballStemmer(ENGLISH);
		try (BufferedReader reader = Files.newBufferedReader(queryFile, UTF_8)) {
			while ((line = reader.readLine()) != null) {
				findMatch(line, tracker, stemmer);
			}
		}
	}

	/**
	 * Check if query has been parsed
	 * 
	 * @param query query words to look for
	 * @return true if query has been parsed, otherwise false
	 */
	public abstract boolean hasQuery(String query);

	/**
	 * Check if file contains any of the given query words
	 * 
	 * @param query query words to look for
	 * @param input name of file
	 * @return true if file contains any query word, otherwise false
	 */
	public abstract boolean hasInput(String query, String input);

	/**
	 * For a given file containing words in a given query, get the number of occurrences
	 * of those query words within the file
	 * 
	 * @param query query words to look for
	 * @param input name of file
	 * @return the number of occurrences of the given query words within the given file
	 */
	public abstract Integer getCount(String query, String input);

	/**
	 * Return all unique parsed and cleaned queries
	 * 
	 * @return an unmodifiable set of parsed queries
	 */
	public abstract Set<String> getQueries();

	/**
	 * For a given query, returns all files that contain words in query string
	 * 
	 * @param query query words to look for
	 * @return a set of files that contains any word in query string
	 */
	public abstract Set<String> getInputs(String query);

	/**
	 * For a given query, returns all files and the total occurrence counts 
	 * of words in the given query string
	 * 
	 * @param query query words to look for
	 * @return a map of files to their respective total occurrence counts
	 */
	public abstract Map<String, Integer> getInputsMetadata(String query);
}
