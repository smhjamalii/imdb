package ir.encoding.imdb.util;

import java.io.RandomAccessFile;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Consumer;

import ir.encoding.imdb.dto.LinePointer;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FileProcessorThread {
	
	@Getter
	private Thread loaderThread;
	private ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors()-1);
	private BlockingQueue<LinePointer> queue = new LinkedBlockingQueue<>();
	private Path filepath;

	@Getter
	private boolean endOfFileReached;
	
	public FileProcessorThread(Path filepath) {
		this.filepath = filepath;
	}
	
	/**
	 * Begins from a specified position in the file and puts file pointer of each line in the queue
	 */
	public void load(long filepointer, int pageSize) {
		log.info("Reading {} records of {} from pointer {} ", pageSize, filepath.toString(), filepointer);
		this.loaderThread = new Thread( () -> {
			try(RandomAccessFile reader = new RandomAccessFile(this.filepath.toFile(), "r")){
				reader.seek(filepointer);
				long filePointer = reader.getFilePointer();
				String line = reader.readLine();
				for (int i = 0; i < pageSize && line != null; i++) {
					
					queue.put(new LinePointer(filePointer, line));
					
					filePointer = reader.getFilePointer();
					line = reader.readLine();
				}
				if(line == null) {
					this.endOfFileReached = true;
				}
			} catch(Exception e) {
				log.error(e.getMessage());
			}
		});
		loaderThread.start();
	}

	public void scan() {
		this.loaderThread = new Thread( () -> {
			try(RandomAccessFile reader = new RandomAccessFile(this.filepath.toFile(), "r")){
				String line ;
				while ((line = reader.readLine()) != null) {
					queue.put(new LinePointer(reader.getFilePointer(), line));
				}
				if(line == null) {
					this.endOfFileReached = true;
				}
			} catch(Exception e) {
				log.error(e.getMessage());
			}
		});
		loaderThread.start();
	}
	
	public void process(Consumer<LinePointer> consumer) {
		try {
			for(int i = 0; i < Runtime.getRuntime().availableProcessors()-1; i++) {
				executor.submit(() -> {
					while(true) {
						consumer.accept(queue.take());
					}
				});
			}
		} catch (Exception e) {
			log.error(e.getMessage());
		}
	}
	
	public void waitUntilFinished() throws InterruptedException {
		this.loaderThread.join();
		this.executor.shutdown();
	}
}
