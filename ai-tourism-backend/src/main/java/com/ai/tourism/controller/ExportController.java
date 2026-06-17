package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.TravelHistory;
import com.ai.tourism.service.ExportService;
import com.ai.tourism.service.ItineraryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/export")
@CrossOrigin
public class ExportController {

    @Autowired
    private ExportService exportService;

    @Autowired
    private ItineraryService itineraryService;

    @GetMapping("/itinerary/{id}/text")
    public ResponseEntity<?> exportAsText(@PathVariable Long id) {
        try {
            TravelHistory history = itineraryService.getHistoryById(id);
            if (history == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Result.error("行程不存在"));
            }

            String content = exportService.exportAsText(history);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.setContentDispositionFormData("attachment",
                "itinerary_" + history.getDestination() + ".txt");

            return new ResponseEntity<>(content, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(e.getMessage()));
        }
    }

    @GetMapping("/itinerary/{id}/html")
    public ResponseEntity<?> exportAsHtml(@PathVariable Long id) {
        try {
            TravelHistory history = itineraryService.getHistoryById(id);
            if (history == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Result.error("行程不存在"));
            }

            byte[] content = exportService.exportAsHtml(history);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_HTML);
            headers.setContentDispositionFormData("attachment",
                "itinerary_" + history.getDestination() + ".html");

            return new ResponseEntity<>(content, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(e.getMessage()));
        }
    }

    @GetMapping("/itinerary/{id}/json")
    public ResponseEntity<?> exportAsJson(@PathVariable Long id) {
        try {
            TravelHistory history = itineraryService.getHistoryById(id);
            if (history == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Result.error("行程不存在"));
            }

            Map<String, Object> content = exportService.exportAsJson(history);
            ObjectMapper mapper = new ObjectMapper();
            byte[] jsonBytes = mapper.writeValueAsBytes(content);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setContentDispositionFormData("attachment",
                "itinerary_" + history.getDestination() + ".json");

            return new ResponseEntity<>(jsonBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(e.getMessage()));
        }
    }
}