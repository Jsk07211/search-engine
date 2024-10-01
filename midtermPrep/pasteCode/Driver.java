package pasteCode;

import java.io.FileFilter;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.Predicate;

@SuppressWarnings("javadoc")
public class Driver {
	/** Random number generator for this benchmark. */
	public static Random random = new Random(System.nanoTime());

	/** Number of warmup runs before benchmarking. */
	public static final int warmup = 15;

	/** Number of timed runs to benchmark. */
	public static final int timed = 15;

	/** Path to test file. */
	public static final List<String> moby = List.of("src", "main", "resources", "text", "2701-0.txt");

	public static <E> void forLoop(List<E> elements) {
		  for (int i = 0; i < elements.size(); i++) {
		    int hash = System.identityHashCode(elements.get(i));
		    System.out.printf("x%08x%n", hash);
		  }
		}

		public static <E> void enhancedLoop(Iterable<E> elements) {
		  for (E element : elements) {
		    int hash = System.identityHashCode(element);
		    System.out.printf("x%08x%n", hash);
		  }
		}

		public static <E> void forStream(Collection<E> elements) {
		  elements.stream()
		    .mapToInt(System::identityHashCode)
		    .forEach(hash -> System.out.printf("x%08x%n", hash));
		}
		
}
