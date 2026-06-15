package ir.encoding.imdb.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import ir.encoding.imdb.data.model.NameBasicsModel;
import ir.encoding.imdb.service.NameBasicsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class NameBasicsServiceImpl implements NameBasicsService {
	
	@Override
	public void create(String tsv) {
		
	}

	@Override
	public List<NameBasicsModel> findAlivePeople() {
		return null;
	}
	

}
