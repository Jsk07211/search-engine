package edu.usfca.cs272;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

public class InvertedIndex {
	// CITE: https://www.baeldung.com/java-treemap-vs-hashmap
	public final TreeMap<String, Integer> counts = new TreeMap<>();
	/** Map of **/
	public final TreeMap<String, TreeMap<String, TreeSet<Integer>>> indexMap = new TreeMap<>();
}
