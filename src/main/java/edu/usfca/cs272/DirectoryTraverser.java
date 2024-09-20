package edu.usfca.cs272;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Traverses through directories and files, creating a list of text files
 */
public class DirectoryTraverser {
	/**
	 * @param dir directory of paths to add to list
	 * @param allPaths list of paths to add to
	 */
	public static void traverseDirectory(Path dir, List<Path> allPaths) {		
		try (DirectoryStream<Path> listing = Files.newDirectoryStream(dir)) {
			for (Path path : listing) { 
				if (Files.isDirectory(path)) { 
					DirectoryTraverser.traverseDirectory(path, allPaths); 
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
				DirectoryTraverser.traverseDirectory(start, allPaths); 
			} else if (start != null) { 
				allPaths.add(start); 
			} 	
		}
	}
}
