package in.cdac.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class SimpleFileLogger {

    @Value("${logging.request.dir}")
    private String requestDir;

    @Value("${logging.response.dir}")
    private String responseDir;

    // Improved timestamp format with milliseconds
    private static final DateTimeFormatter formatter = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public void logRequest(String data) {
        logToFile(requestDir, "request", data);
    }

    public void logResponse(String data) {
        logToFile(responseDir, "response", data);
    }

    private void logToFile(String dirPath, String prefix, String data) {
        try {
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs(); // create directories if not exists
            }
            String timestamp = LocalDateTime.now().format(formatter);
            File file = new File(dir, prefix + ".log");

            // FileWriter in append mode = true
            try (FileWriter writer = new FileWriter(file, true)) {
                writer.write("[" + timestamp + "] ");
                writer.write(data + "\n\n"); // separate entries
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
