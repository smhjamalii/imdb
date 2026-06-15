package ir.encoding.imdb.data.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
public class TitleCrewModel {

	private String titleId;
	private String[] directors;
	private String[] writers;
	
	public static TitleCrewModel of(String titleCrewTsv) {
		String[] tsv = titleCrewTsv.split("\t");
		TitleCrewModel tcm = new TitleCrewModel();
		tcm.titleId = tsv[0];
		tcm.directors = tsv[1].split(",");
		tcm.writers = tsv[2].split(",");
		return tcm;
	}
	
}
