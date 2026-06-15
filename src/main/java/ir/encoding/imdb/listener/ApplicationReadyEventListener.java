package ir.encoding.imdb.listener;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import ir.encoding.imdb.service.ImdbDatasetImporterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Profile("dev")
@Component
@Slf4j
@RequiredArgsConstructor
public class ApplicationReadyEventListener {

	private final ImdbDatasetImporterService imdbDatasetImporterService;
	
	@EventListener(ApplicationReadyEvent.class)
	public void onReady(ApplicationReadyEvent event) {
		
		imdbDatasetImporterService.importDatasets();
		log.info("Application is ready for serving requests");
	}
	
}
