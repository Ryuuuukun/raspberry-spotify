package com.rasberryspotify.backend.controller;

import com.rasberryspotify.backend.storage.CoverStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URISyntaxException;
import java.time.Duration;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stream/covers")
public class CoverStreamingController {
    private final CoverStorageService storageService;

    @GetMapping("/upload-link")
    public ResponseEntity<Map<String, String>> getUploadLink(@RequestParam String filename) throws URISyntaxException {
        String key = this.storageService.generateKey(filename.replaceAll("^.*\\.", ""));
        String url = this.storageService.put(key, Duration.ofMinutes(5)).toString();

        return ResponseEntity.ok(Map.of(
                "url", url,
                "key", key
        ));
    }

    @GetMapping("/link")
    public ResponseEntity<String> getStreamLink(@RequestParam String key) {
        return ResponseEntity.ok(this.storageService
                .getPublicURL(key).toString());
    }
}
