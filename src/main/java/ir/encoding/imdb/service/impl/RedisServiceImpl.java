package ir.encoding.imdb.service.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import ir.encoding.imdb.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Profile("prod")
@Service
@Slf4j
@RequiredArgsConstructor
public class RedisServiceImpl implements RedisService {

	private final RedisTemplate<String, String> redisTemplate;
	
	@Override
	public long incrementAndGet(String key) {
		
		return redisTemplate.opsForValue().increment(key);
	}

	@Override
	public void set(String key, String value) {
		redisTemplate.opsForValue().set(key, value);
	}

	@Override
	public String get(String key) {
		
		return redisTemplate.opsForValue().get(key);
	}

}
