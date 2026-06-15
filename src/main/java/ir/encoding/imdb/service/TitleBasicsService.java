package ir.encoding.imdb.service;

import java.util.List;

import ir.encoding.imdb.data.model.TitleBasicsModel;

public interface TitleBasicsService {

	List<TitleBasicsModel> findTitleWithSameDirectorAndWriterByPersonId(int page, int pageSize);
	
	List<TitleBasicsModel> findTitleWithSameDirectorAndWriterByPersonId();
	
	List<TitleBasicsModel> findCommonTitlesOfTwoActors(String firstActorName, String secondActorName);
	
	List<TitleBasicsModel> findBestTitleOfTheYearByGenre(String genre);
}
