package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import edu.usfca.edu.utils.MultiReaderLock;

/**
 * A thread-safe version of {@link InvertedIndex} using a read/write lock.
 */
public class ThreadSafeInvertedIndex extends InvertedIndex {
	/** The lock object to use */
	private MultiReaderLock lock;

	/**
	 * Initializes the counts and tracker maps
	 */
	public ThreadSafeInvertedIndex() {
		lock = new MultiReaderLock();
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
	public int addWords(List<String> words, String input, int position) {
		lock.writeLock().lock();

		try {
			return super.addWords(words, input, position);
		} finally {
			lock.writeLock().unlock();
		}
	}

	@Override
	public void addScore(Map<String, QueryScore> lookup, ArrayList<QueryScore> scores,
			Map<String, TreeSet<Integer>> inputsMetadata) { // TODO Remove, this should be a private method
		lock.writeLock().lock();

		try {
			super.addScore(lookup, scores, inputsMetadata);
		} finally {
			lock.writeLock().unlock();
		}
	}

	@Override
	public ArrayList<QueryScore> exactSearch(Set<String> searchWords) {
		lock.writeLock().lock(); // TODO read lock

		try {
			return super.exactSearch(searchWords);
		} finally {
			lock.writeLock().unlock();
		}
	}

	@Override
	public ArrayList<QueryScore> partialSearch(Set<String> searchWords) {
		lock.writeLock().lock(); // TODO read lock

		try {
			return super.partialSearch(searchWords);
		} finally {
			lock.writeLock().unlock();
		}
	}

	@Override
	public String toString() {
		lock.readLock().lock();

		try {
			return super.toString();
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public boolean hasInput(String input) {
		lock.readLock().lock();

		try {
			return super.hasInput(input);
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public boolean hasInput(String word, String input) {
		lock.readLock().lock();

		try {
			return super.hasInput(word, input);
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public boolean hasWord(String word) {
		lock.readLock().lock();

		try {
			return super.hasWord(word);
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public boolean hasPosition(String word, String input, int position) {
		lock.readLock().lock();

		try {
			return super.hasPosition(input, input, position);
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public int numInputs() {
		lock.readLock().lock();

		try {
			return super.numInputs();
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public int numInputs(String word) {
		lock.readLock().lock();

		try {
			return super.numInputs(word);
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public int numWords(String input) {
		lock.readLock().lock();

		try {
			return super.numWords(input);
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public int numWords() {
		lock.readLock().lock();

		try {
			return super.numWords();
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public int numPositions(String word, String input) {
		lock.readLock().lock();

		try {
			return super.numPositions(input, input);
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public Collection<String> viewFiles() {
		lock.readLock().lock();

		try {
			return super.viewFiles();
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public Collection<String> viewUniqueWords() {
		lock.readLock().lock();

		try {
			return super.viewUniqueWords();
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public Set<String> viewWordInputs(String word) {
		lock.readLock().lock();

		try {
			return super.viewWordInputs(word);
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public Collection<Integer> viewWordPositions(String word, String input) {
		lock.readLock().lock();

		try {
			return super.viewWordPositions(word, input);
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public Map<String, Integer> viewCounts() {
		lock.readLock().lock();

		try {
			return super.viewCounts();
		} finally {
			lock.readLock().unlock();
		}
	}

	@Override
	public void indexJson(Path indexFile) throws IOException {
		lock.readLock().lock();

		try {
			super.indexJson(indexFile);
		} finally {
			lock.readLock().unlock();
		}
	}
}
