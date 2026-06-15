package ir.encoding.imdb.data.model;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class TitleBasicsModel {
	
	private String titleId;
	private String titleType;
	private String primaryTitle;
	private String originalTitle;
	private Boolean isAdult;
	private String startYear;
	private String endYear;
	private String runtimeMinutes;
	private String[] genres;

	public static TitleBasicsModel of(String titleBasicsModelTsv) {
		
		String[] tsv = titleBasicsModelTsv.split("\t");
		TitleBasicsModel tbm = new TitleBasicsModel();
		tbm.setTitleId(tsv[0]);
		tbm.setTitleType(tsv[1]);
		tbm.setPrimaryTitle(tsv[2]);
		tbm.setOriginalTitle(tsv[3]);
		tbm.setIsAdult(tsv[4].equals("0") ? Boolean.FALSE : Boolean.TRUE);
		tbm.setStartYear(tsv[5]);
		tbm.setEndYear(tsv[6]);
		tbm.setRuntimeMinutes(tsv[7]);
		tbm.setGenres(tsv[8].split(","));
		
		return tbm;
	}
}
