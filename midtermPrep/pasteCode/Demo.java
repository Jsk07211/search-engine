package pasteCode;

import java.io.FileFilter;
import java.math.BigInteger;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Predicate;

@SuppressWarnings("javadoc")
public class Demo {
	public static boolean isPalindrome(String text) {
		StringBuilder builder = new StringBuilder(text);
		String reversed = builder.reverse().toString();
		return reversed.equals(text);
	}

	public static List<?> randomPalindromes(int count) {
		return new Random().ints()
				.limit(count)
				.mapToObj(x -> Integer.toHexString(x))
				.filter(x -> isPalindrome(x))
				.map(x -> x.toLowerCase())
				.sorted()
				.toList();
	}

	public static void main(String[] args) {
		List<?> l = randomPalindromes(5);
		
		for (var item : l) {
			System.out.println(item);
		}
	}
}
