package playground;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Worker {
	public static <I> boolean testItem(I item) {
		boolean result = false;
		Logger log = LogManager.getRootLogger();
		log.trace("{} has started", item);

		try {
			String text = item.toString();
			Path path = Path.of(text);
			result = Files.size(path) > 0;
			log.info("{} is accessible", item);
		} catch (RuntimeException e) {
			log.warn("{} is invalid", item);
		} catch (IOException e) {
			log.error("{} is inaccessible", item);
		} catch (Exception e) {
			log.fatal("{} is unexpected", item);
		}

		log.debug("{} has finished", item);
		return result;
	}

	public static void main(String[] args) throws InterruptedException {
		testItem("missing.txt");
	}
}
