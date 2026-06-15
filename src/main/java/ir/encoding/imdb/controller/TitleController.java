package ir.encoding.imdb.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ir.encoding.imdb.data.model.TitleBasicsModel;
import ir.encoding.imdb.service.TitleBasicsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/titles")
@RequiredArgsConstructor
@Slf4j
public class TitleController {

	private final TitleBasicsService titleBasicsService;
	
	@GetMapping(params = {"page", "size"})
	public List<TitleBasicsModel> getTitleWithSameDirectorAndWriterByPersonId(int page, int size){
		
		return titleBasicsService.findTitleWithSameDirectorAndWriterByPersonId(page, size);
	}
	
	@GetMapping
	public List<TitleBasicsModel> getTitleWithSameDirectorAndWriterByPersonId(){
		
		return titleBasicsService.findTitleWithSameDirectorAndWriterByPersonId();
	}
	
	@GetMapping(path = "/common", params = {"firstActorName", "secondActorName"})
	public List<TitleBasicsModel> findCommonTitlesOfTwoActors(String firstActorName, String secondActorName){
		
		return titleBasicsService.findCommonTitlesOfTwoActors(firstActorName, secondActorName);
	}
	
	@GetMapping(path = "/best/{genre}")
	public List<TitleBasicsModel> findBestTitleOfTheYearByGenre(@PathVariable("genre") String genre){
		
		return titleBasicsService.findBestTitleOfTheYearByGenre(genre);
	}
}
