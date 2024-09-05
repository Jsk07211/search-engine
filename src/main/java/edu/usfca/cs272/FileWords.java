package edu.usfca.cs272;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * For each file, keeps track of the word positions of each stem word
 */
public class FileWords {
	/** name of file **/
	private String filename;
	
	/** Tracks list of word positions for key **/
	private final HashMap<String, ArrayList<Integer>> tracker = new HashMap<>();
	
	/**
	 * @param filename name of file
	 */
	public FileWords(String filename) {
		this.filename = filename;
	}
	
	/**
	 * @return name of file
	 */
	public String getFilename() {
		return this.filename;
	}
	
	/**
	 * @param filename updated filename (in the event that file is renamed)
	 */
	public void setFilename(String filename) {
		this.filename = filename;
	}
	
	/**
	 * @return an unmodifiable map of tracker
	 */
	public Map<String, ArrayList<Integer>> getTracker() {
		return Collections.unmodifiableMap(tracker);
	}
	
	/**
	 * @param key word stem to look for
	 * @return list of word positions if present, else null
	 */
	public ArrayList<Integer> getWordPositions(String key) {
		return tracker.getOrDefault(key, null);
	}
	
	/**
	 * @return a set of all words in the file
	 */
	public Set<String> getKeys() {
		return tracker.keySet();
	}
	
	/**
	 * @param key word stem to look for
	 * @return true if word stem exists in file, else false
	 */
	public boolean hasKey(String key) {
		return tracker.containsKey(key);
	}
}
