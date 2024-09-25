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
	 * TODO Describe method here
	 * 
	 * @param dir directory of paths to add to list
	 * @param allPaths list of paths to add to
	 */
	public static void traverseDirectory(Path dir, List<Path> allPaths) { // TODO dir --> directory or folder, List<Path> allPaths --> Collection<Path> paths, and throws IOException
		try (DirectoryStream<Path> listing = Files.newDirectoryStream(dir)) {
			for (Path path : listing) { 
				if (Files.isDirectory(path)) { 
					DirectoryTraverser.traverseDirectory(path, allPaths); 
				} else if (path != null) { // TODO else if (isText(path))
					String pathName = path.toString().toLowerCase();
					if (pathName.endsWith(".txt") || pathName.endsWith(".text")) {
						allPaths.add(path); 
					}
				} 
			} 			
		} catch (IOException e) { // TODO Delete catch block
			System.out.println("An error occurred while adding files.");
			return;
		}
	}
	
	/* TODO 
	public static boolean isText(Path path) {
		String pathName = path.toString().toLowerCase();
		return (pathName.endsWith(".txt") || pathName.endsWith(".text"));
	}
	*/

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
	
	/* TODO public static ArrayList<Path> listPaths(Path start) {
	ArrayList<Path> paths = ...
	if (Files.isDirectory(start)) {
		DirectoryTraverser.traverseDirectory(start, paths); 
	} else { 
		paths.add(start); 
	} 	
}
*/
}
