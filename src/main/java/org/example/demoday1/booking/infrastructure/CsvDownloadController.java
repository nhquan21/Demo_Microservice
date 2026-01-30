package org.example.demoday1.booking.infrastructure;

import org.example.demoday1.booking.application.AccountSearchFullCSVWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class  CsvDownloadController {

    private static final String CSV_PATH = "C:/Exercise/Demo_Microservice/auth-service/output/";
    @Autowired
    private AccountSearchFullCSVWriter accountSearchFullCSVWriter;

    // API liệt kê tất cả file CSV
    @GetMapping("/list-csv")
    public List<String> listCsvFiles() {
        File folder = new File(CSV_PATH);
        if (!folder.exists() || !folder.isDirectory()) {
            return List.of();
        }
        return Arrays.stream(folder.listFiles((dir, name) -> name.endsWith(".csv")))
                .map(File::getName)
                .collect(Collectors.toList());
    }

    // API download CSV
    @GetMapping("/download-csv")
    public ResponseEntity<Resource> downloadCsv(@RequestParam String fileName) {
        try {
            File file = new File(CSV_PATH + fileName);
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/import")
    public ResponseEntity<String> importCSV(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File CSV trống!");
        }

        try {
            accountSearchFullCSVWriter.importCSV(file);
            return ResponseEntity.ok("Import thành công!");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi import CSV: " + e.getMessage());
        }
    }
}
