package ir.encoding.imdb.service.impl;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ir.encoding.imdb.constants.FileName;
import ir.encoding.imdb.constants.Pagination;
import ir.encoding.imdb.data.model.TitleBasicsModel;
import ir.encoding.imdb.dto.TitleRating;
import ir.encoding.imdb.index.IndexHolder;
import ir.encoding.imdb.service.ImdbDatasetImporterService;
import ir.encoding.imdb.service.TitleBasicsService;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TitleBasicsServiceImpl implements TitleBasicsService {

	private final String DATASETS_PATH;
	private final ImdbDatasetImporterService imdbDatasetImporterService;
	
	public TitleBasicsServiceImpl(@Value("${imdb.local.datasets.storage.path}") String datasetPath,
			ImdbDatasetImporterService imdbDatasetImporterService) {
		
		this.DATASETS_PATH = datasetPath;
		this.imdbDatasetImporterService = imdbDatasetImporterService;
	}	
	
	@Override
	public List<TitleBasicsModel> findTitleWithSameDirectorAndWriterByPersonId(int page, int pageSize) {
		
		checkIfNameBasicsIdexUpdateIsRequired(page, pageSize);
		
		try(
				RandomAccessFile titleCrewDataset = new RandomAccessFile(DATASETS_PATH.concat("/title.crew.tsv"), "r");
				RandomAccessFile titleBasicsDataset = new RandomAccessFile(DATASETS_PATH.concat("/title.basics.tsv"), "r");
			){
			
			return IndexHolder.alivePeopleNameBasicsIndex.entrySet()
			.stream()
			.map(entry -> findTitles(entry.getKey(), titleCrewDataset, titleBasicsDataset))
			.filter(tbm -> tbm != null)
			.skip(page * pageSize)
			.limit(pageSize)
			.collect(Collectors.toList());
		} catch (Exception e) {
			
			throw new RuntimeException(e.getMessage());
		}
	}
	
	@Override
	public List<TitleBasicsModel> findTitleWithSameDirectorAndWriterByPersonId() {
		
		try(
				RandomAccessFile titleCrewDataset = new RandomAccessFile(DATASETS_PATH.concat("/title.crew.tsv"), "r");
				RandomAccessFile titleBasicsDataset = new RandomAccessFile(DATASETS_PATH.concat("/title.basics.tsv"), "r");
			){
			
			return IndexHolder.alivePeopleNameBasicsIndex.entrySet()
			.stream()
			.map(entry -> findTitles(entry.getKey(), titleCrewDataset, titleBasicsDataset))
			.filter(tbm -> tbm != null)
			.collect(Collectors.toList());
		} catch (Exception e) {
			
			throw new RuntimeException(e.getMessage());
		}
	}
	
	private TitleBasicsModel findTitles(String personId, RandomAccessFile titleCrewDataset, RandomAccessFile titleBasicsDataset) {
		try {
			
			while(! IndexHolder.sameDirectorWriterTitleCrewIndex.containsKey(personId) && ! IndexHolder.eofReachedMap.get(FileName.TITLE_CREW_FOR_SAME_DIRECTOR_WRITER)) {
				updateSameDirectorWriterTitleCrewIndex();
			}
			if (! IndexHolder.sameDirectorWriterTitleCrewIndex.containsKey(personId) && IndexHolder.eofReachedMap.get(FileName.TITLE_CREW_FOR_SAME_DIRECTOR_WRITER)) {
				log.info("No title crew record with person-id {} found", personId);
				return null;
			} else {
				Long filepointer = IndexHolder.sameDirectorWriterTitleCrewIndex.get(personId);
				
				titleCrewDataset.seek(filepointer);
				String line = titleCrewDataset.readLine();
				String titleId = line.split("\t")[0];
				
				try {
					
					return findTitleBasicsByTitleId(titleBasicsDataset, titleId);
				} catch (Exception e) {
					
					log.error(e.getMessage(), e);
					return null;
				}
			}
		} catch(Exception e) {
			
			log.error(e.getMessage(), e);
			
			return null;
		}
	}
	
	@Override
	public List<TitleBasicsModel> findCommonTitlesOfTwoActors(String firstActorName, String secondActorName) {
		
		Set<String> titleOfFirstActor = findTitlesByActorName(firstActorName);
		if (titleOfFirstActor == null || titleOfFirstActor.isEmpty()) return new ArrayList<>();
		
		Set<String> titleOfSecondActor = findTitlesByActorName(secondActorName);
		if (titleOfSecondActor == null || titleOfSecondActor.isEmpty()) return new ArrayList<>();
		
		titleOfFirstActor.retainAll(titleOfSecondActor);
		
		try (RandomAccessFile titleBasicsDataset = new RandomAccessFile(DATASETS_PATH.concat("/title.basics.tsv"), "r")) {
			
			return titleOfFirstActor.stream()
					.map(titleId -> {
						try {
							
							return findTitleBasicsByTitleId(titleBasicsDataset, titleId);
						} catch (Exception e) {
							
							log.error(e.getMessage(), e);
							return null;
						}
					})
					.collect(Collectors.toList());
			
		} catch(Exception e) {
			
			log.info(e.getMessage(), e);
			return null;
		}
	}
	
	private Set<String> findTitlesByActorName(String actorName){
		while(! IndexHolder.actorNamePersonIdNameBasicsIndex.containsKey(actorName) && ! IndexHolder.eofReachedMap.get(FileName.NAME_BASICS)) {
			updateNameBasicsIndex();
		}
		if(! IndexHolder.actorNamePersonIdNameBasicsIndex.containsKey(actorName) && IndexHolder.eofReachedMap.get(FileName.NAME_BASICS)) {
			log.info("No name basics record with person-name \"{}\" found", actorName);
			return null;				
		} else {
			String personId = IndexHolder.actorNamePersonIdNameBasicsIndex.get(actorName);
			
			while(! IndexHolder.eofReachedMap.get(FileName.TITLE_PRINCIPALS)) {
				updateTitlePrincipalsIndex();
			}
			if(! IndexHolder.titlePrincipalIndex.containsKey(personId) && IndexHolder.eofReachedMap.get(FileName.TITLE_PRINCIPALS)) {
				log.info("No title principals record with person-id {} found", personId);
				return null;							
			} else {
				Set<String> actedTitles = IndexHolder.titlePrincipalIndex.get(personId);
				return actedTitles;
			}
		}		
	}
	
	@Override
	public List<TitleBasicsModel> findBestTitleOfTheYearByGenre(String genre) {
		
		Set<String> genres = Set.of(genre.split(","));
		
		while(! IndexHolder.genreYearTitleBasicsIndex.containsKey(genres) && ! IndexHolder.eofReachedMap.get(FileName.TITLE_BASICS)) {
			updateTitleBasicsIndex();
		} 
		if(! IndexHolder.genreYearTitleBasicsIndex.containsKey(genres) && IndexHolder.eofReachedMap.get(FileName.TITLE_BASICS)) {
			
			log.info("No record with genre {} found.");
			return null;
		} else {
			
			List<TitleRating> titleRatings = IndexHolder.genreYearTitleBasicsIndex.get(genres).entrySet()
				.stream()
				.map(entry -> 
					
					entry.getValue().stream()
						.map(titleId -> findTitleRatingsByTitleId(titleId))
						.max(Comparator.comparing(TitleRating::rating))
						.get()
						
				)
				.collect(Collectors.toList());
			
			try (RandomAccessFile titleBasicsDataset = new RandomAccessFile(DATASETS_PATH.concat("/title.basics.tsv"), "r")) {
			
				return titleRatings.stream()
						.map(titleRating -> {
							try {
								
								return findTitleBasicsByTitleId(titleBasicsDataset, titleRating.titleId());
							} catch (Exception e) {
								
								log.error(e.getMessage(), e);
								return null;
							}
						})
						.collect(Collectors.toList());				
			} catch (Exception e) {
				
				log.error(e.getMessage(), e);
				return null;
			}
		}
	}
	
	private TitleRating findTitleRatingsByTitleId(String titleId) {
		
		while (! IndexHolder.titleRatingsIndex.containsKey(titleId) && ! IndexHolder.eofReachedMap.get(FileName.TITLE_RATINGS)) {
			updateTitleRatingsIndex();
		}
		if (! IndexHolder.titleRatingsIndex.containsKey(titleId) && IndexHolder.eofReachedMap.get(FileName.TITLE_RATINGS)) {
			
			log.info("No record of title ratings with titleId {} found", titleId);
			return new TitleRating(titleId, 0.0F);
		}
		Float rating = IndexHolder.titleRatingsIndex.get(titleId);
		TitleRating titleRating = new TitleRating(titleId, rating);
		return titleRating;
	}
	
	private TitleBasicsModel findTitleBasicsByTitleId(RandomAccessFile titleBasicsDataset, String titleId) throws IOException {
		
		while(! IndexHolder.titleBasicsIndex.containsKey(titleId) && ! IndexHolder.eofReachedMap.get(FileName.TITLE_BASICS)) {
			
			updateTitleBasicsIndex();
		}
		if (! IndexHolder.titleBasicsIndex.containsKey(titleId) && IndexHolder.eofReachedMap.get(FileName.TITLE_BASICS)) {
			
			log.info("No title basics record with id {} found", titleId);
			return null;
		} else {
		
			long titleBasicsFilePointer = IndexHolder.titleBasicsIndex.get(titleId);
			titleBasicsDataset.seek(titleBasicsFilePointer);
			return TitleBasicsModel.of(titleBasicsDataset.readLine());
		}
	}
	
	private void updateSameDirectorWriterTitleCrewIndex() {
		long lastLineFilePointer = imdbDatasetImporterService.getLastImportedLineFilepointer(FileName.TITLE_CREW_FOR_SAME_DIRECTOR_WRITER);
		imdbDatasetImporterService.updateSameDirectorWriterDataFromTitleCrew(lastLineFilePointer, Pagination.PAGE_SIZE);	
	}
	
	private void checkIfNameBasicsIdexUpdateIsRequired(int page, int pageSize) {
		if(page * pageSize > IndexHolder.alivePeopleNameBasicsIndex.size() && ! IndexHolder.eofReachedMap.get(FileName.NAME_BASICS)) {
			updateNameBasicsIndex();
		}
	}
	
	private void updateNameBasicsIndex() {
		long lastLineFilePointer = imdbDatasetImporterService.getLastImportedLineFilepointer(FileName.NAME_BASICS);
		imdbDatasetImporterService.updateDataFromNameBasics(lastLineFilePointer, Pagination.PAGE_SIZE);	
	}
	
	private void updateTitleBasicsIndex() {
		long lastLineFilePointer = imdbDatasetImporterService.getLastImportedLineFilepointer(FileName.TITLE_BASICS);
		imdbDatasetImporterService.updateTitleBasics(lastLineFilePointer, Pagination.PAGE_SIZE);	
	}

	private void updateTitlePrincipalsIndex() {
		long lastLineFilePointer = imdbDatasetImporterService.getLastImportedLineFilepointer(FileName.TITLE_PRINCIPALS);
		imdbDatasetImporterService.updateTitlePrincipals(lastLineFilePointer, Pagination.PAGE_SIZE);	
	}
	
	private void updateTitleRatingsIndex() {
		long lastLineFilePointer = imdbDatasetImporterService.getLastImportedLineFilepointer(FileName.TITLE_RATINGS);
		imdbDatasetImporterService.updateTitleRatings(lastLineFilePointer, Pagination.PAGE_SIZE);		
	}
}
