package com.gradnexa.wear.controller;

import com.gradnexa.wear.dto.ApiResponse;
import com.gradnexa.wear.service.SmartSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SmartSearchService searchService;

    /** Autocomplete suggestions as user types */
    @GetMapping("/suggestions")
    public ResponseEntity<ApiResponse<List<String>>> suggestions(
            @RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.success(searchService.getSuggestions(q)));
    }

    /** Trending searches — top 10 searched terms this week */
    @GetMapping("/trending")
    public ResponseEntity<ApiResponse<List<String>>> trending() {
        return ResponseEntity.ok(ApiResponse.success(searchService.getTrending()));
    }

    /** Log a search query (called from frontend on submit) */
    @PostMapping("/log")
    public ResponseEntity<ApiResponse<Void>> log(@RequestBody Map<String, String> body) {
        searchService.logSearch(body.get("query"));
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}