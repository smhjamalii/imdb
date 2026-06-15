package ir.encoding.imdb.util;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
public class GzipUtilTest {
	
	@Test
	void shouldDecompressCorrectly() throws IOException {
		ClassPathResource sampleFile = new ClassPathResource("1mb.gz");
		GzipUtil.decompress(sampleFile.getFilePath().toAbsolutePath().toString());
		String filepath = sampleFile.getFilePath().toAbsolutePath().toString();
		File extractedFile = new File(filepath.substring(0, filepath.lastIndexOf(".")));
		Assertions.assertTrue(extractedFile.exists());
	}

}
