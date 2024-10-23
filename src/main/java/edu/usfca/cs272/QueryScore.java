package edu.usfca.cs272;

import java.text.DecimalFormat;

// TODO Make QueryScore a non-static inner class

/**
 * Relevancy score of a file for a given search query
 */
public class QueryScore implements Comparable<QueryScore>{
	/** Match count found within the text file location **/
	private int count;

	/** Relevancy score of file for a query string **/
	private double score;

	/** Name of file **/
	private String input;

	/** Reusable decimal formatter */
	private static final DecimalFormat FORMATTER = new DecimalFormat("0.00000000");

	/**
	 * @param count word occurrences of query words within a given file
	 * @param fileSize total size of file
	 * @param input name of file
	 */
	public QueryScore(int count, int fileSize, String input) {
		this.count = count;
		this.score = fileSize > 0 ? (double)count/fileSize : 0;
		this.input = input;
	}

	@Override
	public String toString() {
		return String.format("\"count\": %d,\n\"score\": %s,\n,\"where\": %s\n",
				count, FORMATTER.format(score), input);
	}

	@Override
	public int compareTo(QueryScore other) {
		int diff = Double.compare(other.getScore(), this.score);

		if (diff == 0) {
			diff = Integer.compare(other.getCount(), this.count);

			if (diff == 0) {
				diff = this.input.compareToIgnoreCase(other.getInput());
			}
		}
		return diff;
	}

	/**
	 * JSON-formatted string for count
	 * 
	 * @return formatted count string
	 */
	public String formatCount() {
		return String.format("\"count\": %d", count);
	}

	/**
	 * JSON-formatted string for score
	 * 
	 * @return formatted score string
	 */
	public String formatScore() {
		return String.format("\"score\": %s", FORMATTER.format(score));
	}

	/**
	 * JSON-formatted string for input
	 * 
	 * @return formatted input string
	 */
	public String formatLocation() {
		return String.format("\"where\": \"%s\"", input);
	}

	/**
	 * Getter for count
	 * 
	 * @return count
	 */
	public int getCount() {
		return count;
	}

	/**
	 * Getter for score
	 * 
	 * @return score
	 */
	public double getScore() {
		return score;
	}

	/**
	 * Getter for input
	 * 
	 * @return input
	 */
	public String getInput() {
		return input;
	}
}
