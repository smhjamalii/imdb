package ir.encoding.imdb.service;

public interface RedisService {

	void set(String key, String value);
	long incrementAndGet(String key);
	String get(String key);
	
}
