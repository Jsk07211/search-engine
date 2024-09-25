package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;

/**
 * Traverses through directories and files, creating a list of text files
 */
public class DirectoryTraverser {
	/**
	 * Traverses recursively through a directory and adds file paths to a provided collection
	 * 
	 * @param directory directory of paths to add to list
	 * @param paths list of paths to add to
	 * @throws IOException IOException if an IO error occurs
	 */
	public static void traverseDirectory(Path directory, Collection<Path> paths) 
			throws IOException { 
		try (DirectoryStream<Path> listing = Files.newDirectoryStream(directory)) {
			for (Path path : listing) { 
				if (Files.isDirectory(path)) { 
					DirectoryTraverser.traverseDirectory(path, paths); 
				} else if (isText(path)) {
					paths.add(path); 
				}
			} 
		} 			
	}

	/**
	 * Determines if a given file is a text file
	 * 
	 * @param path path of given file
	 * @return true if text file, otherwise false
	 */
	public static boolean isText(Path path) {
		String pathName = path.toString().toLowerCase();
		return (pathName.endsWith(".txt") || pathName.endsWith(".text"));
	}

	/**
	 * Returns a list of text files given a starting path
	 * 
	 * @param start starting path that we are adding to list
	 * @return list of paths to visit
	 * @throws IOException IOException if an IO error occurs
	 */
	public static ArrayList<Path> listPaths(Path start) throws IOException {	
		ArrayList<Path> paths = new ArrayList<>();
		if (Files.isDirectory(start)) {
			DirectoryTraverser.traverseDirectory(start, paths); 
		} else if (start != null) { 
			paths.add(start); 
		} 
		return paths;
	}
}
