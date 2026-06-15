package ir.encoding.imdb.data.model;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class TitleAkasModel {
	
	private String titleId;
	private Integer ordering;
	private String title;
	private String region;
	private String language;
	private String[] types;
	private String[] attributes;
	private Boolean isOriginalTitle;

	public static TitleAkasModel of(String titleAkasModelTsv) {
		String[] tsv = titleAkasModelTsv.split("\t");
		TitleAkasModel tam = new TitleAkasModel();
		tam.setTitle(tsv[0]);
		tam.setOrdering(Integer.parseInt(tsv[1]));
		tam.setTitle(tsv[2]);
		tam.setRegion(tsv[3]);
		tam.setLanguage(tsv[4]);
		//tam.setTypes(tsv[5);
		//tam.setAttributes(tsv[6);
		tam.setIsOriginalTitle(tsv[7].equals("0") ? Boolean.FALSE : Boolean.TRUE);
		return tam;
	}
	
}
