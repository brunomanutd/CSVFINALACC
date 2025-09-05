package com.Ayush.CsvProcessorApplication.Controller;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/csv")
public class CsvProcessorController {

    @Autowired
    private RestTemplate restTemplate;

    private String callSquareApi(int value) {
        try {
            String url = "http://localhost:8081/api/math/square?value=" + value; // Port of SquareApiService
            return String.valueOf(restTemplate.getForObject(url, Integer.class));
        } catch (Exception e) {
            System.err.println("Error calling API: " + e.getMessage());
            return "ERROR";
        }
    }

    @PostMapping("/square")
    public ResponseEntity<byte[]> processCSV(@RequestParam("file") MultipartFile file) {
        try (
                Reader reader = new InputStreamReader(file.getInputStream());
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                Writer writer = new OutputStreamWriter(outputStream)
        ) {
            CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader());
            List<CSVRecord> records = parser.getRecords();
            Map<String, Integer> headerMap = parser.getHeaderMap();

            List<String> headers = new ArrayList<>(headerMap.keySet());
            headers.add("computedResult");

            CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader(headers.toArray(new String[0])));

            for (CSVRecord record : records) {
                String input = record.get("inputValue");
                String result;

                try {
                    int value = Integer.parseInt(input);
                    result = callSquareApi(value); // 🔥 Call the external square API
                } catch (NumberFormatException e) {
                    result = "INVALID";
                }

                List<String> row = new ArrayList<>();
                for (String header : headerMap.keySet()) {
                    row.add(record.get(header));
                }
                row.add(result);

                printer.printRecord(row);
            }

            printer.flush();

            HttpHeaders headersOut = new HttpHeaders();
            headersOut.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headersOut.setContentDisposition(ContentDisposition.builder("attachment")
                    .filename("squared.csv")
                    .build());

            return new ResponseEntity<>(outputStream.toByteArray(), headersOut, HttpStatus.OK);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
