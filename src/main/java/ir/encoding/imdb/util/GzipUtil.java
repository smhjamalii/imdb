package ir.encoding.imdb.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GzipUtil {

	public static void decompress(String filepath) {

		log.info("Decompressing {}", filepath);
		try {
			byte[] buffer = new byte[1024];
			GZIPInputStream gzipInputStream = new GZIPInputStream(new FileInputStream(new File(filepath)));

			File extractedFile = new File(filepath.substring(0, filepath.lastIndexOf(".")));
			FileOutputStream out = new FileOutputStream(extractedFile);

			int totalSize;
			while ((totalSize = gzipInputStream.read(buffer)) > 0) {
				out.write(buffer, 0, totalSize);
			}

			gzipInputStream.close();
			out.close();
			
			log.info("Successfully decompressed");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}
