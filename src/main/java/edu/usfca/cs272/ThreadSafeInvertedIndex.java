package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import edu.usfca.edu.utils.MultiReaderLock;

/**
 * A thread-safe version of {@link InvertedIndex} using a read/write lock.
 */
public class ThreadSafeInvertedIndex extends InvertedIndex {
	// CITE: https://www.baeldung.com/java-treemap-vs-hashmap
	/** Map of file to their total word count **/
	private final TreeMap<String, Integer> counts;
	/** Map of word stems to their files and a list of word positions for mapped file **/
	private final TreeMap<String, TreeMap<String, TreeSet<Integer>>> invertedIndex; 
	
	/** The lock object to use */
	private MultiReaderLock lock;
	
	/** 
	 *  Initializes the counts and tracker maps
	 */
	public ThreadSafeInvertedIndex() {
		this.counts = new TreeMap<>();
		this.invertedIndex = new TreeMap<>();
	}
	
	@Override
	public void addWord(String word, String input, Integer position) {
		lock.writeLock().lock();
		
		try {
			super.addWord(word, input, position);
		} finally {
			lock.writeLock().unlock();
		}
	}

	@Override
	public void addScore(Map<String, QueryScore> lookup, ArrayList<QueryScore> scores, 
			Map<String, TreeSet<Integer>> inputsMetadata) {
	}

	@Override
	public ArrayList<QueryScore> exactSearch(Set<String> searchWords) {
	}

	@Override
	public ArrayList<QueryScore> partialSearch(Set<String> searchWords) {
	}

	@Override
	public String toString() {
	}

	@Override
	public boolean hasInput(String input) { 
	}

	@Override
	public boolean hasInput(String word, String input) { 
	}

	@Override
	public boolean hasWord(String word) {
	}

	@Override
	public boolean hasPosition(String word, String input, int position) {
	}

	@Override
	public int numInputs() {
	}

	@Override
	public int numInputs(String word) {
	}
	
	@Override
	public int numWords(String input) {
	}

	@Override
	public int numWords() {
	}

	@Override
	public int numPositions(String word, String input) {
	}

	@Override
	public Collection<String> viewFiles() {
	}

	@Override
	public Collection<String> viewUniqueWords() {
	}

	@Override
	public Set<String> viewWordInputs(String word) {
	}

	@Override
	public Collection<Integer> viewWordPositions(String word, String input) {
	}

	@Override
	public Map<String, Integer> viewCounts() {
	}

	public void indexJson(Path indexFile) throws IOException { 
	}
}
