package ir.encoding.imdb.service.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import ir.encoding.imdb.constants.Keys;
import ir.encoding.imdb.service.RedisService;
import ir.encoding.imdb.service.RequestCounterService;
import lombok.RequiredArgsConstructor;

@Profile("prod")
@Service
@RequiredArgsConstructor
public class RequestCounterServiceImpl implements RequestCounterService {

	private final RedisService redisService;
	
	@Override
	public Long getRequestCount() {
		
		Long counter = Long.parseLong(redisService.get(Keys.REQUEST_COUNTER));
		return counter;
	}

}
