package ir.encoding.imdb.filter;

import java.io.IOException;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import ir.encoding.imdb.constants.Keys;
import ir.encoding.imdb.service.RedisService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Profile("prod")
@Component
@Slf4j
@RequiredArgsConstructor
public class RequestCounterFilter extends OncePerRequestFilter {
	
	private final RedisService redisService;
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		long counter = redisService.incrementAndGet(Keys.REQUEST_COUNTER);
		filterChain.doFilter(request, response);
		log.info("Request count so far: {}", counter);
	}

}
