package ir.encoding.imdb.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ir.encoding.imdb.service.TitleCrewService;

@Service
public class TitleCrewServiceImpl implements TitleCrewService {
	
	private final String DATASETS_PATH;
	
	public TitleCrewServiceImpl(@Value("${imdb.local.datasets.storage.path}") String datasetPath) {
		
		this.DATASETS_PATH = datasetPath;
	}	
	
}
