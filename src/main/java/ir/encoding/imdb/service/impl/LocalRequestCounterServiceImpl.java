package ir.encoding.imdb.service.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import ir.encoding.imdb.dto.RequestCounterHolder;
import ir.encoding.imdb.service.RequestCounterService;

@Profile("dev")
@Service
public class LocalRequestCounterServiceImpl implements RequestCounterService {

	@Override
	public Long getRequestCount() {
		return RequestCounterHolder.COUNTER.get();
	}

}
