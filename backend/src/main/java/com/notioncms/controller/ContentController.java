package com.notioncms.controller;

import com.notioncms.dto.ContentResponse;
import com.notioncms.model.User;
import com.notioncms.repository.UserRepository;
import com.notioncms.security.UserPrincipal;
import com.notioncms.service.NotionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/content")
public class ContentController {

    private final NotionService notionService;
    private final UserRepository userRepository;

    public ContentController(NotionService notionService, UserRepository userRepository) {
        this.notionService = notionService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<?> getAllContent(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        User user = getUser(userPrincipal);
        List<ContentResponse> content = notionService.fetchContentByRole(user.getRole());
        return ResponseEntity.ok(content);
    }

    @GetMapping("/{pageId}")
    public ResponseEntity<?> getContentById(@PathVariable String pageId,
                                            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        User user = getUser(userPrincipal);
        ContentResponse content = notionService.fetchPageById(pageId, user.getRole());

        if (content == null) {
            return ResponseEntity.status(403).body("Access denied or content not found");
        }
        return ResponseEntity.ok(content);
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllContentAdmin() {
        List<ContentResponse> content = notionService.fetchAllContent();
        return ResponseEntity.ok(content);
    }

    private User getUser(UserPrincipal principal) {
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
