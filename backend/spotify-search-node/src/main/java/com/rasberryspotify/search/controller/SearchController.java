package com.rasberryspotify.search.controller;

import com.rasberryspotify.core.dto.search.SearchResponse;
import com.rasberryspotify.core.dto.search.SearchScope;
import com.rasberryspotify.core.dto.search.SearchType;
import com.rasberryspotify.core.provider.CurrentUserProvider;
import com.rasberryspotify.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {
    private final SearchService searchService;
    private final CurrentUserProvider userProvider;

    @GetMapping
    public ResponseEntity<SearchResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "ALL") SearchType type,
            @RequestParam(defaultValue = "ALL") SearchScope scope,
            Pageable pageable
    ) {
        return ResponseEntity.ok(searchService.search(
                userProvider.getCurrentUserId(),
                userProvider.isAdmin(),
                q,
                type,
                scope,
                pageable
        ));
    }
}