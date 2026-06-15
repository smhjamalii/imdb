package ir.encoding.imdb.listener;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import ir.encoding.imdb.constants.Keys;
import ir.encoding.imdb.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Profile("prod")
@Component
@Slf4j
@RequiredArgsConstructor
public class ProdProfileApplicationReadyEventListener {

	private final RedisService redisService;
	
	@EventListener(ApplicationReadyEvent.class)
	public void onReady(ApplicationReadyEvent event) {
		
		redisService.set(Keys.REQUEST_COUNTER, "0");
		log.info("Application is ready for serving requests");
	}
	
}
