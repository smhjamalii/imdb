package ir.encoding.imdb.service;

public interface ImdbDatasetImporterService {
	
	void importDatasets();
	
	void importTitlePrincipals(long filePointer, int pageSize);
	
	void updateTitlePrincipals(long filePointer, int pageSize);
	
	void importTitleCrew(long filePointer, int pageSize);
	
	void importTitleBasics(long filePointer, int pageSize);
	
	void importSameDirectorWriterDataFromTitleCrew(long filePointer, int pageSize);
	
	void updateSameDirectorWriterDataFromTitleCrew(long filePointer, int pageSize);
	
	long getLastImportedLineFilepointer(String indexName);
	
	void updateDataFromNameBasics(long filePointer, int pageSize);

	void updateTitleBasics(long filePointer, int pageSize);
	
	void importTitleRatings(long filePointer, int pageSize);
	
	void updateTitleRatings(long filePointer, int pageSize);
}
