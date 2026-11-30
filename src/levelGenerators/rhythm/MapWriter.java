package levelGenerators.rhythm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MapWriter {

	private MapWriter() {
	}

	public static Path write(String levelStr, String folder, String fileName) throws IOException {
		Path dir = Path.of(folder);
		Files.createDirectories(dir); // no error if it already exists
		Path file = dir.resolve(fileName);
		Files.writeString(file, levelStr); // overwrites an existing file
		return file.toAbsolutePath();
	}

}