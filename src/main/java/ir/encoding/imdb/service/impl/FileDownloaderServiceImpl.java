package ir.encoding.imdb.service.impl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.ReadableByteChannel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import ir.encoding.imdb.service.FileDownloaderService;
import lombok.extern.slf4j.Slf4j;

@Service @Slf4j
public class FileDownloaderServiceImpl implements FileDownloaderService {

	@Override
	public void download(String fileUrl, String downloadPath, boolean overwrite, boolean downloadAnyway) throws MalformedURLException, IOException {
		URL url = URI.create(fileUrl).toURL();
		if (! fileExists(fileUrl, downloadPath)) {
			log.info("Downloading {}", fileUrl);
			File destinationFile = new File(getFilepath(fileUrl, downloadPath, overwrite, downloadAnyway));
			try(
					ReadableByteChannel readableByteChannel = Channels.newChannel(url.openStream());
					FileOutputStream fileOutputStream = new FileOutputStream(destinationFile);
					FileChannel fileChannel = fileOutputStream.getChannel();
					){
				
				fileChannel.transferFrom(readableByteChannel, 0, Long.MAX_VALUE);
			}			
		} else {
			log.info("Skiped {}, Already exist.", fileUrl);
		}
	}

	private boolean fileExists(String fileUrl, String downloadPath) {
		try {
			String filename = fileUrl.substring(fileUrl.lastIndexOf("/"));
			return new File(downloadPath.concat(filename)).exists();
		} catch(Throwable e) {
			
			return false;
		}
	}
	
	private String getFilepath(String fileUrl, String downloadPath, boolean overwrite, boolean downloadAnyway) throws IOException {
		File downloadedFile = new File(downloadPath.concat(getFilename(fileUrl)));
		
		if(! downloadedFile.exists()) {
			downloadedFile.createNewFile();
		} else if(overwrite) {
			downloadedFile.delete();
			downloadedFile.createNewFile();
		} else {
			if (downloadAnyway) {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("YYYY-MM-dd-HH:mm:ss");
				String datetime = LocalDateTime.now().format(formatter);
				String filename = getFilename(fileUrl);
				downloadedFile = new File(downloadPath.concat(filename.split("\\.")[0].concat("-").concat(datetime).concat(filename.substring(filename.lastIndexOf(".")))));
				downloadedFile.createNewFile();
			}
		}	
		
		return downloadedFile.getAbsolutePath();
	}
	
	private String getFilename(String url) {
		return url.substring(url.lastIndexOf("/"));
	}
}
