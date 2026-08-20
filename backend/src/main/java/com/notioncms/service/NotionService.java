package com.notioncms.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notioncms.config.NotionProperties;
import com.notioncms.dto.ContentResponse;
import com.notioncms.model.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class NotionService {

    private static final Logger log = LoggerFactory.getLogger(NotionService.class);

    private final NotionProperties notionProperties;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String NOTION_API_BASE = "https://api.notion.com/v1";

    public NotionService(NotionProperties notionProperties) {
        this.notionProperties = notionProperties;
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + notionProperties.getToken());
        headers.set("Notion-Version", notionProperties.getVersion());
        headers.set("Content-Type", "application/json");
        return headers;
    }

    public List<ContentResponse> fetchAllContent() {
        if (!StringUtils.hasText(notionProperties.getToken()) || !StringUtils.hasText(notionProperties.getDatabaseId())) {
            log.info("Notion credentials not set or empty. Using curated fallback CMS dataset.");
            return getFallbackDemoContent();
        }

        String url = NOTION_API_BASE + "/databases/" + notionProperties.getDatabaseId() + "/query";
        HttpEntity<String> entity = new HttpEntity<>("{}", createHeaders());

        try {
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, JsonNode.class);
            List<ContentResponse> results = parseResults(response.getBody());
            if (results.isEmpty()) {
                log.info("Notion database returned 0 results. Providing fallback dataset.");
                return getFallbackDemoContent();
            }
            return results;
        } catch (Exception e) {
            log.error("Error fetching Notion content: {}. Using fallback CMS dataset.", e.getMessage());
            return getFallbackDemoContent();
        }
    }

    public List<ContentResponse> fetchContentByRole(Role userRole) {
        List<ContentResponse> allContent = fetchAllContent();
        return allContent.stream()
                .filter(content -> isVisibleToRole(content, userRole))
                .toList();
    }

    public ContentResponse fetchPageById(String pageId, Role userRole) {
        if (!StringUtils.hasText(notionProperties.getToken())) {
            return getFallbackDemoContent().stream()
                    .filter(c -> c.getId().equals(pageId) && isVisibleToRole(c, userRole))
                    .findFirst()
                    .orElse(null);
        }

        String url = NOTION_API_BASE + "/pages/" + pageId;
        HttpEntity<String> entity = new HttpEntity<>(createHeaders());

        try {
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, JsonNode.class);
            ContentResponse content = parsePage(response.getBody());
            if (content != null && isVisibleToRole(content, userRole)) {
                content.setContent(fetchPageContent(pageId));
                return content;
            }
            return null;
        } catch (Exception e) {
            log.error("Error fetching Notion page {}: {}", pageId, e.getMessage());
            return getFallbackDemoContent().stream()
                    .filter(c -> c.getId().equals(pageId) && isVisibleToRole(c, userRole))
                    .findFirst()
                    .orElse(null);
        }
    }

    private String fetchPageContent(String pageId) {
        String url = NOTION_API_BASE + "/blocks/" + pageId + "/children";
        HttpEntity<String> entity = new HttpEntity<>(createHeaders());

        try {
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, JsonNode.class);
            return extractTextFromBlocks(response.getBody());
        } catch (Exception e) {
            log.error("Error fetching page content blocks", e);
            return "";
        }
    }

    private String extractTextFromBlocks(JsonNode blocksNode) {
        if (blocksNode == null || !blocksNode.has("results")) return "";
        StringBuilder sb = new StringBuilder();
        for (JsonNode block : blocksNode.get("results")) {
            String type = block.path("type").asText();
            JsonNode textNode = block.path(type).path("rich_text");
            if (textNode.isArray()) {
                for (JsonNode text : textNode) {
                    sb.append(text.path("plain_text").asText()).append(" ");
                }
                sb.append("\n");
            }
        }
        return sb.toString().trim();
    }

    private List<ContentResponse> parseResults(JsonNode root) {
        List<ContentResponse> results = new ArrayList<>();
        if (root == null || !root.has("results")) return results;

        for (JsonNode page : root.get("results")) {
            ContentResponse content = parsePage(page);
            if (content != null) results.add(content);
        }
        return results;
    }

    private ContentResponse parsePage(JsonNode page) {
        if (page == null) return null;

        String id = page.path("id").asText();
        JsonNode properties = page.path("properties");

        String title = extractTitle(properties);
        List<String> visibility = extractMultiSelect(properties, "Visibility");
        String status = extractSelect(properties, "Status");
        List<String> tags = extractMultiSelect(properties, "Tags");
        String createdTime = page.path("created_time").asText();
        String lastEditedTime = page.path("last_edited_time").asText();
        String url = page.path("url").asText();

        return ContentResponse.builder()
                .id(id)
                .title(title)
                .content("")
                .visibility(visibility)
                .status(status)
                .tags(tags)
                .createdTime(parseDateTime(createdTime))
                .lastEditedTime(parseDateTime(lastEditedTime))
                .url(url)
                .build();
    }

    private String extractTitle(JsonNode properties) {
        JsonNode titleProp = properties.path("Title").path("title");
        if (titleProp.isArray() && !titleProp.isEmpty()) {
            return titleProp.get(0).path("plain_text").asText();
        }
        JsonNode altTitle = properties.path("Name").path("title");
        if (altTitle.isArray() && !altTitle.isEmpty()) {
            return altTitle.get(0).path("plain_text").asText();
        }
        return "Untitled";
    }

    private List<String> extractMultiSelect(JsonNode properties, String propertyName) {
        List<String> values = new ArrayList<>();
        JsonNode prop = properties.path(propertyName).path("multi_select");
        if (prop.isArray()) {
            for (JsonNode item : prop) {
                values.add(item.path("name").asText());
            }
        }
        return values;
    }

    private String extractSelect(JsonNode properties, String propertyName) {
        return properties.path(propertyName).path("select").path("name").asText();
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        try {
            return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_DATE_TIME);
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }

    private boolean isVisibleToRole(ContentResponse content, Role userRole) {
        if (content.getVisibility() == null || content.getVisibility().isEmpty()) {
            return true;
        }

        List<String> visUpper = content.getVisibility().stream().map(String::toUpperCase).toList();

        return switch (userRole) {
            case ADMIN -> visUpper.contains("ADMIN") ||
                           visUpper.contains("EDITOR") ||
                           visUpper.contains("VIEWER");
            case EDITOR -> visUpper.contains("EDITOR") ||
                            visUpper.contains("VIEWER");
            case VIEWER -> visUpper.contains("VIEWER");
        };
    }

    private List<ContentResponse> getFallbackDemoContent() {
        List<ContentResponse> demoList = new ArrayList<>();

        demoList.add(ContentResponse.builder()
                .id("page-notion-001")
                .title("Welcome to Notion CMS & Architecture Overview")
                .content("""
                        # Notion CMS Overview
                        
                        This Content Management System leverages Notion's flexible blocks and database structure as a headless CMS backend.
                        
                        ### Key Features:
                        - Dynamic Block Rendering: Headless delivery of rich text, callouts, and multimedia.
                        - Role-Based Access Control (RBAC): Secure access mapped from Single Sign-On providers.
                        - Stateless Tokens: Fast, decoupled API architecture using JWT tokens.
                        
                        All users with VIEWER, EDITOR, or ADMIN roles have permission to view this document.
                        """)
                .visibility(List.of("VIEWER", "EDITOR", "ADMIN"))
                .status("Published")
                .tags(List.of("Architecture", "Getting Started", "Overview"))
                .createdTime(LocalDateTime.now().minusDays(10))
                .lastEditedTime(LocalDateTime.now().minusHours(4))
                .url("https://www.notion.so")
                .build());

        demoList.add(ContentResponse.builder()
                .id("page-notion-002")
                .title("Editorial Style Guide & Publishing Workflows")
                .content("""
                        # Editorial Guidelines
                        
                        Welcome editors! When composing documentation and articles in Notion:
                        
                        1. Headers & Hierarchy: Ensure H1 is used only once per document.
                        2. Visibility Tags: Set multi-select tags accurately (VIEWER, EDITOR, ADMIN).
                        3. Status Workflow: Draft -> Under Review -> Published.
                        
                        *Note: Only users with EDITOR or ADMIN roles can view this guide.*
                        """)
                .visibility(List.of("EDITOR", "ADMIN"))
                .status("Published")
                .tags(List.of("Guidelines", "Editorial", "Workflows"))
                .createdTime(LocalDateTime.now().minusDays(5))
                .lastEditedTime(LocalDateTime.now().minusDays(1))
                .url("https://www.notion.so")
                .build());

        demoList.add(ContentResponse.builder()
                .id("page-notion-003")
                .title("Confidential: Infrastructure & Security Audit 2026")
                .content("""
                        # Security & Infrastructure Roadmap
                        
                        [CONFIDENTIAL - ADMIN ONLY]
                        
                        ### Security Findings:
                        - OAuth2 PKCE verification enabled on SSO callback endpoints.
                        - JWT secrets rotated using 512-bit HMAC keys.
                        - Role promotion audit logging enabled in PostgreSQL / H2 database.
                        
                        This document is strictly restricted to users holding the ADMIN role.
                        """)
                .visibility(List.of("ADMIN"))
                .status("Published")
                .tags(List.of("Security", "Infrastructure", "Confidential"))
                .createdTime(LocalDateTime.now().minusDays(2))
                .lastEditedTime(LocalDateTime.now().minusHours(1))
                .url("https://www.notion.so")
                .build());

        demoList.add(ContentResponse.builder()
                .id("page-notion-004")
                .title("Product Feature Roadmap (Q3-Q4)")
                .content("""
                        # Product Roadmap
                        
                        Upcoming releases for our digital experience platform:
                        
                        - Real-time Notion webhook synchronization
                        - Automated full-text indexing and caching layer
                        - Multi-tenant workspace separation
                        """)
                .visibility(List.of("EDITOR", "ADMIN"))
                .status("Published")
                .tags(List.of("Product", "Roadmap", "Strategy"))
                .createdTime(LocalDateTime.now().minusDays(8))
                .lastEditedTime(LocalDateTime.now().minusDays(2))
                .url("https://www.notion.so")
                .build());

        demoList.add(ContentResponse.builder()
                .id("page-notion-005")
                .title("Public Release Notes v1.0.0")
                .content("""
                        # Release Notes v1.0.0
                        
                        We are thrilled to announce the official release of the Notion-Powered CMS!
                        
                        - SSO Authentication via Google & GitHub
                        - Role-based visibility enforcement
                        - Real-time Notion API queries
                        """)
                .visibility(List.of("VIEWER", "EDITOR", "ADMIN"))
                .status("Published")
                .tags(List.of("Release", "Changelog", "Public"))
                .createdTime(LocalDateTime.now().minusDays(1))
                .lastEditedTime(LocalDateTime.now().minusHours(2))
                .url("https://www.notion.so")
                .build());

        return demoList;
    }
}
