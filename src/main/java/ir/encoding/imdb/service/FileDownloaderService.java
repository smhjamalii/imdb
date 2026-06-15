package ir.encoding.imdb.service;

import java.io.IOException;
import java.net.MalformedURLException;

public interface FileDownloaderService {
	
	/**
	 * Downloads a file which specified by url and save it in the download path.
	 * @param url URL of a file to download
	 * @param downloadPath Location in which the downloaded file will be saved.
	 * @param overwrite If true the file downloader will remove the old file and create a new one otherwise do nothing.
	 * @param downloadAnyway if true and when overwrite isn't true, it will create a new file with the same name and append current date and time to its name.
	 * @throws MalformedURLException
	 * @throws IOException
	 */
	void download(String url, String downloadPath, boolean overwrite, boolean downloadAnyway) throws MalformedURLException, IOException;

}
