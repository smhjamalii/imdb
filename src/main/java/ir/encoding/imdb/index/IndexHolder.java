package ir.encoding.imdb.index;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public interface IndexHolder {

	Map<String, Long> titleBasicsIndex = new ConcurrentHashMap<>();
	
	Map<Set<String>, Map<String, Set<String>>> genreYearTitleBasicsIndex = new ConcurrentHashMap<>();
	
	Map<String, Long> titleAkasIndex = new ConcurrentHashMap<>();
	Map<String, Long> titleCrewIndex = new ConcurrentHashMap<>();
	
	// Holds mapping of personId to set of titleIds they played at
	Map<String, Set<String>> titlePrincipalIndex = new ConcurrentHashMap<>();
	Map<String, Long> sameDirectorWriterTitleCrewIndex = new ConcurrentHashMap<>();
	
	Map<String, Long> nameBasicsIndex = new ConcurrentHashMap<>();
	Map<String, Long> alivePeopleNameBasicsIndex = new ConcurrentHashMap<>();
	
	// Holds mapping of person name to personId 
	Map<String, String> actorNamePersonIdNameBasicsIndex = new ConcurrentHashMap<>();
	
	Map<String, Float> titleRatingsIndex = new ConcurrentHashMap<>();
	
	Map<String, Long> lastIndexedLineMap = new ConcurrentHashMap<>(); 
	
	Map<String, Boolean> eofReachedMap = new ConcurrentHashMap<>();
}
