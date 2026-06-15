package ir.encoding.imdb.service.impl;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.file.Path;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import ir.encoding.imdb.service.ImdbDatasetImporterService;
import lombok.extern.slf4j.Slf4j;

@ExtendWith(SpringExtension.class)
@TestPropertySource(locations = {"classpath:application-dev.properties"})
@ContextConfiguration(classes = {
		ImdbDatasetImporterServiceImpl.class,
		FileDownloaderServiceImpl.class
})
@Slf4j
public class ImdbDatasetImporterServiceTest {

	@Value("${imdb.local.datasets.storage.path}")
	private String downloadPath;
	
	@Autowired
	private ImdbDatasetImporterService imdbDatasetImporterService;
	
	@Test
	void shouldExtractDatasetsCorrectly() {
		
		imdbDatasetImporterService.importDatasets();
		Assertions.assertTrue(new File(downloadPath.concat("/title.crew.tsv.gz")).exists());
	}
	
	@Test
	void shouldPrintTwoLinesOfDatasets() {
		
		String[] datasets = {
				"name.basics.tsv",
				"title.crew.tsv",
				"title.akas.tsv",
				"title.basics.tsv",
				"title.principals.tsv",
				"title.ratings.tsv"
		};
		
		for(String name : datasets) {
			try(RandomAccessFile reader = new RandomAccessFile(Path.of(downloadPath, name).toFile(), "r")){
				log.info("Priting dataset first n line {}:", name);
				for(int i = 0; i < 20; i++) {
					log.info(reader.readLine());
				}
			} catch(Exception e) {
				log.error(e.getMessage());
			}
		}
	}
	
	@Test
	void shouldPrintTwoLinesOfNameBasics() {
		
		String[] actorPersonIds = {
				"nm0443482", // Charles Kayser
				"nm0653042" //  John Ott
		};
		
		try(RandomAccessFile reader = new RandomAccessFile(Path.of(downloadPath, "name.basics.tsv").toFile(), "r")){
			String line = null;
			int foundRecordCount = 0;
			while((line = reader.readLine()) != null) {
				for(String personId : actorPersonIds) {
					if (line.split("\t")[0].equals(personId)) {
						log.info(line);
						foundRecordCount++;
						break;
					}
				}	
				if(foundRecordCount == actorPersonIds.length) break;
			}
		} catch(Exception e) {
			log.error(e.getMessage());
		}
	}
	
	@Test
	void shouldPrintTitleBasics() {
		Set<String> genres = Set.of("Short","Animation");
		String dataset = "title.basics.tsv";
		String[] titleIds = new String[] { "tt0082847", "tt0086344", "tt0152867"};
		try(RandomAccessFile reader = new RandomAccessFile(Path.of(downloadPath, dataset).toFile(), "r")){
			for(String titleid : titleIds) {
				String line = reader.readLine();
				while((line = reader.readLine()) != null) {
					String[] tsv = line.split("\t");
					if(tsv[0].equals(titleid)) {
						log.info(line);
						log.info("is genres equal? {} {}",tsv[8], genres.equals(Set.of(tsv[8].split(","))));
						break;
					}
				}
			}
		} catch(Exception e) {
			log.error(e.getMessage());
		}
	}
	
	
	
}
