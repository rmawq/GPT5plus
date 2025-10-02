package com.example.cloud.controller;

import com.example.cloud.domain.FileNode;
import com.example.cloud.domain.UserProfile;
import com.example.cloud.dto.FileNodeResponse;
import com.example.cloud.dto.SearchResponse;
import com.example.cloud.service.AuthFacade;
import com.example.cloud.service.SearchService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/search")
public class SearchController {
    private final SearchService searchService;
    private final AuthFacade authFacade;

    public SearchController(SearchService searchService, AuthFacade authFacade) {
        this.searchService = searchService;
        this.authFacade = authFacade;
    }

    @GetMapping
    public ResponseEntity<SearchResponse> search(@RequestHeader("X-Auth-Token") String token,
                                                 @RequestParam @NotBlank String keyword) {
        UserProfile profile = authFacade.requireUser(token);
        List<FileNode> results = searchService.search(profile.getId(), keyword);
        List<FileNodeResponse> responses = results.stream()
                .map(FileNodeResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new SearchResponse(responses));
    }
}
