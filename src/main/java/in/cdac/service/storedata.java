package in.cdac.service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class storedata {

	
	@Value("${data.store.path}")
    private String filePath;

	public void storagedata(String storagedata) {
	    System.out.println(storagedata);

	    // Define timestamp format
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	    String timestamp = LocalDateTime.now().format(formatter);

	    // Prepend timestamp to the data
	    String dataWithTimestamp = "[" + timestamp + "] " + storagedata;

	    try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
	        writer.write(dataWithTimestamp);
	        writer.newLine(); // adds a line break after each entry
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	}
}
