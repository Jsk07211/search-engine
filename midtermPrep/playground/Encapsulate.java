package playground;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

@SuppressWarnings("javadoc")
public class Encapsulate {
	/** Don't use mutable keys! **/
	private final TreeMap<String, TreeSet<Integer>> map;

	public Encapsulate() {
		this.map = new TreeMap<>();
	}

	public void add(String key, Set<Integer> arr) {
		var c = map.get(key);

		if (c == null) {
			c = new TreeSet<>();
			map.put(key, c);
		}

		c.addAll(arr);
	}

	public Map<String, TreeSet<Integer>> viewMap() {
		return Collections.unmodifiableMap(map);
	}
}
