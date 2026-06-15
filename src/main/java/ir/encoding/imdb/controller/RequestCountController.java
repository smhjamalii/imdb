package ir.encoding.imdb.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ir.encoding.imdb.dto.RequestCountResult;
import ir.encoding.imdb.service.RequestCounterService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/requests/count")
@RequiredArgsConstructor
public class RequestCountController {

	private final RequestCounterService requestCounterService;
	
	@GetMapping
	public RequestCountResult getRequestCount() {
		
		return new RequestCountResult(requestCounterService.getRequestCount());
	}
	
}
