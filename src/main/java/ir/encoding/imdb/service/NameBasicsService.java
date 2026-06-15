package ir.encoding.imdb.service;

import java.util.List;

import ir.encoding.imdb.data.model.NameBasicsModel;

public interface NameBasicsService {

	void create(String tsv);
	List<NameBasicsModel> findAlivePeople();
	
}
