package ir.encoding.imdb.service.impl;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.function.Consumer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ir.encoding.imdb.constants.FileName;
import ir.encoding.imdb.constants.Pagination;
import ir.encoding.imdb.data.model.NameBasicsModel;
import ir.encoding.imdb.data.model.TitleCrewModel;
import ir.encoding.imdb.dto.LinePointer;
import ir.encoding.imdb.index.IndexHolder;
import ir.encoding.imdb.service.FileDownloaderService;
import ir.encoding.imdb.service.ImdbDatasetImporterService;
import ir.encoding.imdb.util.FileProcessorThread;
import ir.encoding.imdb.util.GzipUtil;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ImdbDatasetImporterServiceImpl implements ImdbDatasetImporterService {

	private final String DATASETS_HOME_DIR;
	
	private final String NAME_BASICS_URL = "https://datasets.imdbws.com/name.basics.tsv.gz";
	private final String TITLE_CREW_URL = "https://datasets.imdbws.com/title.crew.tsv.gz";
	private final String TITLE_AKAS_URL = "https://datasets.imdbws.com/title.akas.tsv.gz";
	private final String TITLE_BASICS_URL = "https://datasets.imdbws.com/title.basics.tsv.gz";
	
	private final String TITLE_PRINCIPALS_URL = "https://datasets.imdbws.com/title.principals.tsv.gz";
	
	private final String TITLE_RATINGS_URL = "https://datasets.imdbws.com/title.ratings.tsv.gz";
	
	private final FileDownloaderService fileDownloaderService;
	
	public ImdbDatasetImporterServiceImpl(@Value("${imdb.local.datasets.storage.path}") String datasetHomeDir,
			FileDownloaderService fileDownloaderService) {
		
		this.DATASETS_HOME_DIR = datasetHomeDir;
		this.fileDownloaderService = fileDownloaderService;
	}

	@Override
	public void importDatasets() {
		importDataFromNameBasics(0L, Pagination.PAGE_SIZE);
		importSameDirectorWriterDataFromTitleCrew(0L, Pagination.PAGE_SIZE);
		importTitleBasics(0L, Pagination.PAGE_SIZE);
		importTitlePrincipals(0L, Pagination.PAGE_SIZE);
		importTitleRatings(0L, Pagination.PAGE_SIZE);
	}
	
	@Override
	public void importTitlePrincipals(long filePointer, int pageSize) {
		try {
			boolean eof = readDatasetInPages(TITLE_PRINCIPALS_URL, filePointer, pageSize, linePointer -> {
				
				updateTitlePrincipalIndex(filePointer, pageSize, linePointer);
			});
			IndexHolder.eofReachedMap.put(FileName.TITLE_PRINCIPALS, eof);
		} catch (Exception e) {
			
			e.printStackTrace();
		} 		
	}	

	@Override
	public void updateTitlePrincipals(long filePointer, int pageSize) {
		try {
			boolean eof = updateDatasetInPages(TITLE_PRINCIPALS_URL, filePointer, pageSize, linePointer -> {
				
				updateTitlePrincipalIndex(filePointer, pageSize, linePointer);
			});
			IndexHolder.eofReachedMap.put(FileName.TITLE_PRINCIPALS, eof);
		} catch (Exception e) {
			
			e.printStackTrace();
		} 		
	}	
	
	private void updateTitlePrincipalIndex(long filePointer, int pageSize, LinePointer linePointer) {
		String[] tsv = linePointer.line().split("\t");
		if(tsv[3].equals("actor") || tsv[3].equals("actress")) {
			String titleId = tsv[0];
			String personId = tsv[2];
			if(! IndexHolder.titlePrincipalIndex.containsKey(personId)) {
				IndexHolder.titlePrincipalIndex.put(personId, new ConcurrentSkipListSet<>());
			}
			IndexHolder.titlePrincipalIndex.get(personId).add(titleId);
		}
		IndexHolder.lastIndexedLineMap.put(FileName.TITLE_PRINCIPALS, linePointer.filePointer());
	}
	
	private void importDataFromNameBasics(long filePointer, int pageSize) {
		try {
			boolean eof = readDatasetInPages(NAME_BASICS_URL, filePointer, pageSize, fp -> {
				
				updateNameBasicsDatasetIndices(fp);
			});
			IndexHolder.eofReachedMap.put(FileName.NAME_BASICS, eof);
		} catch (Exception e) {
			
			e.printStackTrace();
		} 		
	}	
	
	@Override
	public void updateDataFromNameBasics(long filePointer, int pageSize) {
		try {
			boolean eof = updateDatasetInPages(NAME_BASICS_URL, filePointer, pageSize, fp -> {
				
				updateNameBasicsDatasetIndices(fp);
			});
			IndexHolder.eofReachedMap.put(FileName.NAME_BASICS, eof);
		} catch (Exception e) {
			
			e.printStackTrace();
		} 		
	}	
	
	private void updateNameBasicsDatasetIndices(LinePointer linePointer) {
		
		NameBasicsModel nbm = NameBasicsModel.of(linePointer.line());
		
		// Updating index of personId of alive people
		if(nbm.getDeathYear().equals("\\N")) {
			IndexHolder.alivePeopleNameBasicsIndex.put(nbm.getPersonId(), linePointer.filePointer());
		}
		
		// Updating index person name and person id of actor/actress
		for(String profession : nbm.getPrimaryProfession()){
			if(profession.equals("actor") || profession.equals("actress")) {
				IndexHolder.actorNamePersonIdNameBasicsIndex.put(nbm.getPrimaryName(), nbm.getPersonId());	
				break;
			}
		}
		
		IndexHolder.lastIndexedLineMap.put(FileName.NAME_BASICS, linePointer.filePointer());
	}
		
	@Override
	public void importTitleBasics(long filePointer, int pageSize) {
		try {
			boolean eof = readDatasetInPages(TITLE_BASICS_URL, filePointer, pageSize, lp -> {
				
				String[] tsv = lp.line().split("\t");
				String titleId = tsv[0];
				IndexHolder.titleBasicsIndex.put(titleId, lp.filePointer());
				updateGenreYearTitleBasicsIndex(tsv);
				IndexHolder.lastIndexedLineMap.put(FileName.TITLE_BASICS, lp.filePointer());
			});
			
			IndexHolder.eofReachedMap.put(FileName.TITLE_BASICS, eof);
		} catch (Exception e) {
			
			e.printStackTrace();
		}		
	}
	
	@Override
	public void updateTitleBasics(long filePointer, int pageSize) {
		try {
			boolean eof = updateDatasetInPages(TITLE_BASICS_URL, filePointer, pageSize, lp -> {
				
				String[] tsv = lp.line().split("\t");
				String titleId = tsv[0];
				IndexHolder.titleBasicsIndex.put(titleId, lp.filePointer());
				updateGenreYearTitleBasicsIndex(tsv);
				IndexHolder.lastIndexedLineMap.put(FileName.TITLE_BASICS, lp.filePointer());
			});
			
			IndexHolder.eofReachedMap.put(FileName.TITLE_BASICS, eof);
		} catch (Exception e) {
			
			e.printStackTrace();
		}		
	}
	
	private void updateGenreYearTitleBasicsIndex(String[] tsv) {
		Set<String> genres = Set.of(tsv[8].split(","));
		String year = tsv[5];
		String titleId = tsv[0];
		
		if(! IndexHolder.genreYearTitleBasicsIndex.containsKey(genres)) {
			IndexHolder.genreYearTitleBasicsIndex.put(genres, new ConcurrentHashMap<>());
		}
		if(! IndexHolder.genreYearTitleBasicsIndex.get(genres).containsKey(year)) {
			IndexHolder.genreYearTitleBasicsIndex.get(genres).put(year, new ConcurrentSkipListSet<>());
		}
		IndexHolder.genreYearTitleBasicsIndex.get(genres).get(year).add(titleId);
	}
	
	@Override
	public void importTitleCrew(long filePointer, int pageSize) {
		try {
			boolean eof = readDatasetInPages(TITLE_CREW_URL, filePointer, pageSize, lp -> {
				
				String titleId = lp.line().split("\t")[0];
				IndexHolder.titleCrewIndex.put(titleId, lp.filePointer());
				IndexHolder.lastIndexedLineMap.put(FileName.TITLE_CREW, lp.filePointer());
			});
			
			IndexHolder.eofReachedMap.put(FileName.TITLE_CREW, eof);
		} catch (Exception e) {
			
			e.printStackTrace();
		}	
	}
	
	/**
	 * Scans entire dataset file and creates an index for titles which their director and writer are the same person.
	 */
	@Override
	public void importSameDirectorWriterDataFromTitleCrew(long filePointer, int pageSize) {
		try {
			boolean eof = readDatasetInPages(TITLE_CREW_URL, filePointer, pageSize, lp -> {
				
				TitleCrewModel tcm = TitleCrewModel.of(lp.line());
				if(tcm.getDirectors().length == 1 && 
						tcm.getDirectors().length == tcm.getWriters().length &&
						tcm.getDirectors()[0].equals(tcm.getWriters()[0]) && 
						! "\\N".equals(tcm.getDirectors()[0])) {
					
					IndexHolder.sameDirectorWriterTitleCrewIndex.put(tcm.getDirectors()[0], lp.filePointer());
					IndexHolder.lastIndexedLineMap.put(FileName.TITLE_CREW_FOR_SAME_DIRECTOR_WRITER, lp.filePointer());
				}
			});
			
			IndexHolder.eofReachedMap.put(FileName.TITLE_CREW_FOR_SAME_DIRECTOR_WRITER, eof);
		} catch (Exception e) {
			
			e.printStackTrace();
		}	
	}
	
	@Override
	public void updateSameDirectorWriterDataFromTitleCrew(long filePointer, int pageSize) {
		try {
			boolean eof = updateDatasetInPages(TITLE_CREW_URL, filePointer, pageSize, lp -> {
				
				TitleCrewModel tcm = TitleCrewModel.of(lp.line());
				if(tcm.getDirectors().length == 1 && 
						tcm.getDirectors().length == tcm.getWriters().length &&
						tcm.getDirectors()[0].equals(tcm.getWriters()[0]) &&
						! "\\N".equals(tcm.getDirectors()[0])) {
					
					IndexHolder.sameDirectorWriterTitleCrewIndex.put(tcm.getDirectors()[0], lp.filePointer());
					IndexHolder.lastIndexedLineMap.put(FileName.TITLE_CREW_FOR_SAME_DIRECTOR_WRITER, lp.filePointer());
				}
			});
			
			IndexHolder.eofReachedMap.put(FileName.TITLE_CREW_FOR_SAME_DIRECTOR_WRITER, eof);
		} catch (Exception e) {
			
			e.printStackTrace();
		}			
	}
	
	@Override
	public void importTitleRatings(long filePointer, int pageSize) {
		try {
			boolean eof = readDatasetInPages(TITLE_RATINGS_URL, filePointer, pageSize, linePointer -> {
				
				updateTitleRatingsIndex(filePointer, pageSize, linePointer);
			});
			IndexHolder.eofReachedMap.put(FileName.TITLE_RATINGS, eof);
		} catch (Exception e) {
			
			e.printStackTrace();
		} 		
	}	
	
	@Override
	public void updateTitleRatings(long filePointer, int pageSize) {
		try {
			boolean eof = updateDatasetInPages(TITLE_RATINGS_URL, filePointer, pageSize, linePointer -> {
				
				updateTitleRatingsIndex(filePointer, pageSize, linePointer);
			});
			IndexHolder.eofReachedMap.put(FileName.TITLE_RATINGS, eof);
		} catch (Exception e) {
			
			e.printStackTrace();
		} 		
	}
	
	private void updateTitleRatingsIndex(long filePointer, int pageSize, LinePointer linePointer) {
		String[] tsv = linePointer.line().split("\t");
		IndexHolder.titleRatingsIndex.put(tsv[0], Float.parseFloat(tsv[1]));
		IndexHolder.lastIndexedLineMap.put(FileName.TITLE_RATINGS, linePointer.filePointer());
	}
	
	private boolean readDatasetInPages(String datasetUrl, long filePointer, int pageSize, Consumer<LinePointer> consumer) {
		try {
			fileDownloaderService.download(datasetUrl, DATASETS_HOME_DIR, false, false);
			
			String datasetFileName = getDatasetFileName(datasetUrl);
			String datasetTsvFileName = datasetFileName.substring(1, datasetFileName.lastIndexOf("."));
			if(! Path.of(DATASETS_HOME_DIR, datasetTsvFileName).toFile().exists())
				GzipUtil.decompress(DATASETS_HOME_DIR.concat(datasetFileName));
			else 
				log.info("File {} already exist", datasetFileName);
			
			FileProcessorThread fpt = new FileProcessorThread(Path.of(DATASETS_HOME_DIR, datasetTsvFileName));
			fpt.load(filePointer, pageSize);
			fpt.process(consumer);
			fpt.waitUntilFinished();
			return fpt.isEndOfFileReached();
		} catch (Exception e) {
			
			e.printStackTrace();
			return false;
		} 		
	}
	
	private boolean updateDatasetInPages(String datasetUrl, long filePointer, int pageSize, Consumer<LinePointer> consumer) {
		try {
			String datasetFileName = getDatasetFileName(datasetUrl);
			String datasetTsvFileName = datasetFileName.substring(1, datasetFileName.lastIndexOf("."));
			
			FileProcessorThread fpt = new FileProcessorThread(Path.of(DATASETS_HOME_DIR, datasetTsvFileName));
			fpt.load(filePointer, pageSize);
			fpt.process(consumer);
			fpt.waitUntilFinished();
			return fpt.isEndOfFileReached();
		} catch (Exception e) {
			
			e.printStackTrace();
			return false;
		} 		
	}
	
	public long getLastImportedLineFilepointer(String indexName) {
		return IndexHolder.lastIndexedLineMap.get(indexName);
	}
	
	private String getDatasetFileName(String url) {
		return url.substring(url.lastIndexOf("/"));
	}
}
