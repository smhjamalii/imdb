package ir.encoding.imdb.data.model;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class NameBasicsModel {

	private String personId;
	private String primaryName;
	private String birthYear;
	private String deathYear;
	private String[] primaryProfession;
	private String[] knownForTitles;
	
	public static NameBasicsModel of(String nameBasicsModelTsv) {
		String[] tsv = nameBasicsModelTsv.split("\t");
		NameBasicsModel nbm = new NameBasicsModel();
		nbm.personId = tsv[0];
		nbm.primaryName = tsv[1];
		nbm.birthYear = tsv[2];
		nbm.deathYear = tsv[3];
		nbm.primaryProfession = tsv[4].split(",");
		nbm.knownForTitles = tsv[5].split(",");
		return nbm;
	}
}
