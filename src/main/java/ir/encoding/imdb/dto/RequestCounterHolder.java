package ir.encoding.imdb.dto;

import java.util.concurrent.atomic.AtomicLong;

public class RequestCounterHolder {

	public static final AtomicLong COUNTER = new AtomicLong(0);
	
}
