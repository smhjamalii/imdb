package ir.encoding.imdb.service.impl;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import ir.encoding.imdb.service.FileDownloaderService;

@ExtendWith(SpringExtension.class)
@TestPropertySource(locations = {"classpath:application.properties"})
public class FileDownloaderServiceImplTest {

	@Value("${imdb.local.datasets.storage.path}")
	private String downloadPath;
	
	@Test
	void shouldDownloadAFileCorrectly() {
		FileDownloaderService fds = new FileDownloaderServiceImpl();
		
		try {
			fds.download("https://sample-files.com/downloads/documents/txt/simple.txt", downloadPath, true, false);
			File simpleFile = new File(downloadPath.concat("/simple.txt"));
			Assertions.assertTrue(simpleFile.exists());
			Assertions.assertTrue(simpleFile.length() >= 225);
			simpleFile.delete();
		} catch (IOException e) {
			e.printStackTrace();
			Assertions.fail(e.getMessage());
		}
	}
	
	@Test
	void shouldDownloadAFileWithTheSameNameCorrectly() throws IOException {
		
		File alreadyExistsFile = new File(downloadPath.concat("/simple.txt"));
		alreadyExistsFile.createNewFile();
		
		FileDownloaderService fds = new FileDownloaderServiceImpl();
		
		try {
			fds.download("https://sample-files.com/downloads/documents/txt/simple.txt", downloadPath, false, true);
			File datasetdir = new File(downloadPath);
			FilenameFilter filenameFilter = (dir, name) -> name.startsWith("simple");
			Assertions.assertEquals(2, datasetdir.list(filenameFilter).length);
			String[] files = datasetdir.list(filenameFilter);
			for(String file : files) {
				new File(downloadPath.concat(file)).delete();
			}
		} catch (IOException e) {
			e.printStackTrace();
			Assertions.fail(e.getMessage());
		}
	}
	
}
