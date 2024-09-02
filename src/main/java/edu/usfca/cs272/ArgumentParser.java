package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * Parses and stores command-line arguments into simple flag/value pairs.
 *
 * @author CS 272 Software Development (University of San Francisco)
 * @version Fall 2024
 */
public class ArgumentParser {
	/**
	 * Stores command-line arguments in flag/value pairs.
	 */
	private final HashMap<String, String> map;

	/**
	 * Initializes this argument map.
	 */
	public ArgumentParser() {
		this.map = new HashMap<>();
	}

	/**
	 * Initializes this argument map and then parsers the arguments into flag/value
	 * pairs where possible. Some flags may not have associated values. If a flag is
	 * repeated, its value is overwritten.
	 *
	 * @param args the command line arguments to parse
	 */
	public ArgumentParser(String[] args) {
		this();
		parse(args);
	}

	/**
	 * Determines whether the argument is a flag. The argument is considered a flag
	 * if it is a dash "-" character followed by any character that is not a digit
	 * or whitespace. For example, "-hello" and "-@world" are considered flags, but
	 * "-10" and "- hello" are not.
	 *
	 * @param arg the argument to test if its a flag
	 * @return {@code true} if the argument is a flag
	 *
	 * @see String#startsWith(String)
	 * @see String#length()
	 * @see String#isEmpty()
	 * @see String#codePointAt(int)
	 * @see Character#isDigit(int)
	 * @see Character#isWhitespace(int)
	 */
	public static boolean isFlag(String arg) {
		boolean valid = false;
		
		// Null is uninitialised, empty string is initialised, must check for both!
		if (arg != null
			&& arg.length() > 1
			&& arg.charAt(0) == '-' 
			&& !Character.isDigit(arg.charAt(1))
			&& !Character.isWhitespace(arg.charAt(1))) {
			valid = true;
		}
		
		return valid;
	}

	/**
	 * Determines whether the argument is a value. Anything that is not a flag is
	 * considered a value.
	 *
	 * @param arg the argument to test if its a value
	 * @return {@code true} if the argument is a value
	 */
	public static boolean isValue(String arg) {
		return !isFlag(arg);
	}

	/**
	 * Parses the arguments into flag/value pairs where possible. Some flags may not
	 * have associated values. If a flag is repeated, its value will be overwritten.
	 *
	 * @param args the command line arguments to parse
	 *
	 * @see #isFlag(String)
	 * @see #isValue(String)
	 */
	public final void parse(String[] args) {		
		int index = 0;
		
		while (index < args.length) {
			if (isFlag(args[index])) {
				// Check if current string is flag
				if (index == args.length - 1 || !isValue(args[index + 1])) {
					// If next string not value or no values left to map, map to null
					map.put(args[index], null);
				} else {
					// Next string is a value
					if (!map.containsKey(args[index])) {
						// Add flag/value pair to hashmap
						map.put(args[index], args[index + 1]);
					} else {
						// Update hashmap
						map.replace(args[index], args[index + 1]);
					}
					
					// Skip over flag/value pair
					index++;
				}
			}
			
			// Continue to next token
			index++;
		}
	}

	/**
	 * Returns the number of unique flags.
	 *
	 * @return number of unique flags
	 */
	public int numFlags() {
		// Hashmap only stores unique keys (flags)
		return map.size();
	}

	/**
	 * Determines whether the specified flag exists.
	 *
	 * @param flag the flag check
	 * @return {@code true} if the flag exists
	 */
	public boolean hasFlag(String flag) {
		return map.containsKey(flag);
	}

	/**
	 * Determines whether the specified flag is mapped to a non-null value.
	 *
	 * @param flag the flag to find
	 * @return {@code true} if the flag is mapped to a non-null value
	 */
	public boolean hasValue(String flag) {
		return map.get(flag) != null;
	}

	/**
	 * Returns the value to which the specified flag is mapped as a {@link String}
	 * or the backup value if there is no mapping.
	 *
	 * @param flag the flag whose associated value is to be returned
	 * @param backup the backup value to return if there is no mapping
	 * @return the value to which the specified flag is mapped,
	 *   or the backup value if there is no mapping
	 *
	 * @see Objects#requireNonNullElse(Object, Object)
	 */
	public String getString(String flag, String backup) {
		String s = map.getOrDefault(flag, null);
		return s != null ? s : backup;
	}

	/**
	 * Returns the value to which the specified flag is mapped as a {@link String}
	 * or null if there is no mapping.
	 *
	 * @param flag the flag whose associated value is to be returned
	 * @return the value to which the specified flag is mapped or {@code null} if
	 *   there is no mapping
	 */
	public String getString(String flag) {
		return this.getString(flag, null);
	}

	/**
	 * Returns the value the specified flag is mapped as a {@link Path}, or the
	 * backup value if unable to retrieve this mapping (including being unable to
	 * convert the value to a {@link Path} or if no value exists).
	 *
	 * This method should not throw any exceptions!
	 *
	 * @param flag the flag whose associated value will be returned
	 * @param backup the backup value to return if there is no valid mapping
	 * @return the value the specified flag is mapped as a {@link Path}, or the
	 *   backup value if there is no valid mapping
	 *
	 * @see Path#of(String, String...)
	 */
	public Path getPath(String flag, Path backup) {
		String s = this.getString(flag);
		return s != null ? Path.of(s) : backup;
	}
	
	/**
	 * @param dir directory of paths to add to list
	 * @param allPaths list of paths to add to
	 */
	public static void traverseDirectory(Path dir, List<Path> allPaths) {		
		try (DirectoryStream<Path> listing = Files.newDirectoryStream(dir)) {
            for (Path path : listing) { 
                if (Files.isDirectory(path)) { 
                    ArgumentParser.traverseDirectory(path, allPaths); 
                } else if (path != null) { 
                	String pathName = path.toString().toLowerCase();
                	if (pathName.endsWith(".txt") || pathName.endsWith(".text")) {
                		allPaths.add(path); 
                	}
                } 
            } 			
		} catch (IOException e) {
			System.out.println("An error occurred while adding files.");
			return;
		}
	}
	
	/**
	 * @param start starting path that we are adding to list
	 * @param allPaths list of paths to add to
	 */
	public static void getAllPaths(Path start, List<Path> allPaths) {		
		if (start != null) { 
			if (Files.isDirectory(start)) {
				ArgumentParser.traverseDirectory(start, allPaths); 
			} else if (start != null) { 
				allPaths.add(start); 
			} 	
		}
	}

	/**
	 * Returns the value to which the specified flag is mapped as a {@link Path}, or
	 * {@code null} if unable to retrieve this mapping (including being unable to
	 * convert the value to a {@link Path} or no value exists).
	 *
	 * This method should not throw any exceptions!
	 *
	 * @param flag the flag whose associated value is to be returned
	 * @return the value to which the specified flag is mapped, or {@code null} if
	 *   unable to retrieve this mapping
	 *
	 * @see #getPath(String, Path)
	 */
	public Path getPath(String flag) {
		return this.getPath(flag, null);
	}

	/**
	 * Returns the value the specified flag is mapped as an int value, or the backup
	 * value if unable to retrieve this mapping (including being unable to convert
	 * the value to an int or if no value exists).
	 *
	 * @param flag the flag whose associated value will be returned
	 * @param backup the backup value to return if there is no valid mapping
	 * @return the value the specified flag is mapped as an int, or the backup value
	 *   if there is no valid mapping
	 *
	 * @see Integer#parseInt(String)
	 */
	public int getInteger(String flag, int backup) {
		try {
			Integer i = Integer.valueOf(this.getString(flag));
			return i;
		} catch (NullPointerException | NumberFormatException  e) {
			// Catch no mapping/no value exists
			return backup;
		}
	}

	/**
	 * Returns the value the specified flag is mapped as an int value, or 0 if
	 * unable to retrieve this mapping (including being unable to convert the value
	 * to an int or if no value exists).
	 *
	 * @param flag the flag whose associated value will be returned
	 * @return the value the specified flag is mapped as an int, or 0 if there is no
	 *   valid mapping
	 *
	 * @see #getInteger(String, int)
	 */
	public int getInteger(String flag) {
		return this.getInteger(flag, 0);
	}

	@Override
	public String toString() {
		return this.map.toString();
	}

	/**
	 * Demonstrates this class.
	 *
	 * @param args the arguments to test
	 */
	public static void main(String[] args) {
		// Feel free to modify or delete this method for debugging
		if (args.length < 1) {
			args = new String[] { "-max", "false", "-min", "0", "-min", "-10", "hello", "-@debug",
					"-f", "output.txt", "-verbose" };
		}

		// expected output:
		// {-max=false, -min=-10, -verbose=null, -f=output.txt, -@debug=null}
		ArgumentParser map = new ArgumentParser(args);
		System.out.println(map);
	}
}

