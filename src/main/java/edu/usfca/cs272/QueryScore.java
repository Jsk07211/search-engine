package edu.usfca.cs272;

import java.text.DecimalFormat;

public class QueryScore implements Comparable<QueryScore>{
	/** Match count found within the text file location **/
	private int count;

	/** Relevancy score of file for a query string **/
	private double score;

	/** Name of file **/
	private String location;

	/** Reusable decimal formatter */
	private static final DecimalFormat FORMATTER = new DecimalFormat("0.00000000");

	public QueryScore(int count, int fileSize, String location) {
		this.count = count;
		this.score = fileSize > 0 ? (double)count/fileSize : 0;
		this.location = location;
	}

	@Override
	public String toString() {
		return String.format("\"count\": %d,\n\"score\": %s,\n,\"where\": %s\n",
				count, FORMATTER.format(score), location);
	}

	@Override
	public int compareTo(QueryScore other) {
		int diff = Double.compare(this.score, other.getScore());

		if (diff == 0) {
			diff = Integer.compare(other.getCount(), this.count);

			if (diff == 0) {
				diff = this.location.compareToIgnoreCase(other.getLocation());
			}
		}
		return diff;
	}

	public String formatCount() {
		return String.format("\"count\": %d\n", count);
	}

	public String formatScore() {
		return String.format("\"score\": %s\n", FORMATTER.format(score));
	}

	public String formatLocation() {
		return String.format("\"where\": %s\n", location);
	}

	public int getCount() {
		return count;
	}

	public double getScore() {
		return score;
	}

	public String getLocation() {
		return location;
	}
}
