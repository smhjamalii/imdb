package ir.encoding.imdb.service.impl;

import java.io.RandomAccessFile;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ir.encoding.imdb.data.model.TitleAkasModel;
import ir.encoding.imdb.index.IndexHolder;
import ir.encoding.imdb.service.TitleAkasService;

@Service
public class TitleAkasServiceImpl implements TitleAkasService {
	
	private final String DATASETS_PATH;
	
	public TitleAkasServiceImpl(@Value("${imdb.local.datasets.storage.path}") String datasetPath) {
		
		this.DATASETS_PATH = datasetPath;
	}	

}
