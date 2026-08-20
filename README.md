# Notion-Powered CMS with SSO

A full-stack Content Management System that uses **Notion as the CMS backend** with **Single Sign-On (SSO)** authentication and **Role-Based Access Control (RBAC)**.

---

## Table of Contents

1. [Architecture](#architecture)
2. [Features](#features)
3. [Tech Stack](#tech-stack)
4. [Prerequisites](#prerequisites)
5. [Notion Setup](#notion-setup)
6. [Project Structure](#project-structure)
7. [Environment Variables](#environment-variables)
8. [API Endpoints](#api-endpoints)
9. [Role Hierarchy](#role-hierarchy)
10. [Backend Source Code](#backend-source-code)
11. [Frontend Source Code](#frontend-source-code)
12. [How to Run](#how-to-run)

---

## Architecture

```
+-------------+      +------------------+      +-------------+
|   React     |------>  Spring Boot     |------>   Notion    |
|  Frontend   |<-----|   Backend (Java) |<-----|    API      |
+-------------+      +------------------+      +-------------+
                            |
                            v
                     +-------------+
                     |  OAuth2/    |
                     |  OIDC (SSO) |
                     +-------------+
```

---

## Features

1. **SSO Login** -- OAuth2/OIDC login via Google/GitHub/Okta
2. **Notion as CMS** -- All content lives in Notion; fetched via Notion API
3. **Role-Based Visibility** -- Content filtered by user role (ADMIN, EDITOR, VIEWER)
4. **JWT Security** -- Stateless authentication with JWT tokens
5. **CORS Enabled** -- Frontend-backend communication secured

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React 18 + Vite |
| Backend | Spring Boot 3 + Java 17 |
| Security | Spring Security OAuth2 + JWT |
| CMS Backend | Notion API |
| Database | H2 (users/roles) -- swap to PostgreSQL in prod |

---

## Prerequisites

- Java 17+
- Node.js 18+
- Maven
- Notion Integration Token
- OAuth2 credentials (Google/GitHub)

---

## Notion Setup

1. Go to [Notion Integrations](https://www.notion.so/my-integrations) -> Create integration
2. Copy the **Internal Integration Token**
3. Create a Notion database with these properties:
   - `Title` (title)
   - `Content` (rich text)
   - `Visibility` (multi_select): ADMIN, EDITOR, VIEWER
   - `Status` (select): Published, Draft
   - `Tags` (multi_select)
4. Share the database with your integration
5. Copy the **Database ID** from the URL

---

## Project Structure

```
notion-cms-sso/
├── README.md
├── backend/
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/notioncms/
│           │   ├── NotionCmsApplication.java
│           │   ├── config/
│           │   │   ├── SecurityConfig.java
│           │   │   └── NotionProperties.java
│           │   ├── controller/
│           │   │   ├── AuthController.java
│           │   │   ├── ContentController.java
│           │   │   └── AdminController.java
│           │   ├── dto/
│           │   │   ├── UserDto.java
│           │   │   └── ContentResponse.java
│           │   ├── model/
│           │   │   ├── Role.java
│           │   │   └── User.java
│           │   ├── repository/
│           │   │   └── UserRepository.java
│           │   ├── security/
│           │   │   ├── UserPrincipal.java
│           │   │   ├── JwtTokenProvider.java
│           │   │   ├── JwtAuthenticationFilter.java
│           │   │   ├── CustomUserDetailsService.java
│           │   │   ├── CustomOAuth2UserService.java
│           │   │   ├── OAuth2AuthenticationSuccessHandler.java
│           │   │   └── OAuth2AuthenticationFailureHandler.java
│           │   └── service/
│           │       ├── NotionService.java
│           │       └── UserService.java
│           └── resources/
│               └── application.yml
└── frontend/
    ├── index.html
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── main.jsx
        ├── App.jsx
        ├── index.css
        ├── components/
        │   ├── Login.jsx
        │   ├── ContentViewer.jsx
        │   ├── ContentDetail.jsx
        │   ├── Navbar.jsx
        │   └── ProtectedRoute.jsx
        └── services/
            ├── api.js
            └── auth.js
```

---

## Environment Variables

### Backend (`backend/src/main/resources/application.yml`)

```yaml
server:
  port: 8080

spring:
  application:
    name: notion-cms-sso

  datasource:
    url: jdbc:h2:mem:notioncms
    driver-class-name: org.h2.Driver
    username: sa
    password:

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true

  h2:
    console:
      enabled: true
      path: /h2-console

  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
            scope:
              - email
              - profile
            redirect-uri: "{baseUrl}/oauth2/callback/{registrationId}"
          github:
            client-id: ${GITHUB_CLIENT_ID}
            client-secret: ${GITHUB_CLIENT_SECRET}
            scope:
              - read:user
              - user:email
            redirect-uri: "{baseUrl}/oauth2/callback/{registrationId}"

notion:
  token: ${NOTION_TOKEN}
  database-id: ${NOTION_DATABASE_ID}
  version: "2022-06-28"

app:
  jwt:
    secret: ${JWT_SECRET:Y291cnNlLWFuZC1yZXN0LWFyZS1qdXN0LWdvb2QtZnJpZW5kcy13aG8taGVscC1lYWNoLW90aGVy}
    expiration-ms: 86400000
  oauth2:
    authorized-redirect-uri: http://localhost:5173/oauth2/redirect
```

### Frontend

Create `.env` in `frontend/`:

```
VITE_API_URL=http://localhost:8080
```

---

## API Endpoints

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/oauth2/authorization/google` | GET | No | Initiate Google SSO |
| `/oauth2/authorization/github` | GET | No | Initiate GitHub SSO |
| `/api/auth/me` | GET | JWT | Get current user |
| `/api/auth/providers` | GET | No | List OAuth providers |
| `/api/content` | GET | JWT | List visible content |
| `/api/content/{id}` | GET | JWT | Get single page |
| `/api/content/admin/all` | GET | ADMIN | List all content (no filter) |
| `/api/admin/users` | GET | ADMIN | List all users |
| `/api/admin/users/{id}/role` | PUT | ADMIN | Update user role |

---

## Role Hierarchy

- **ADMIN** -- View all content + manage users
- **EDITOR** -- View EDITOR and VIEWER content
- **VIEWER** -- View only VIEWER content

---

## Backend Source Code

### `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>
    <groupId>com.notioncms</groupId>
    <artifactId>notion-cms-sso</artifactId>
    <version>1.0.0</version>
    <name>Notion CMS with SSO</name>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-oauth2-client</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.12.3</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### `NotionCmsApplication.java`

```java
package com.notioncms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NotionCmsApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotionCmsApplication.class, args);
    }
}
```

### `model/Role.java`

```java
package com.notioncms.model;

public enum Role {
    ADMIN,
    EDITOR,
    VIEWER
}
```

### `model/User.java`

```java
package com.notioncms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String name;

    private String pictureUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(unique = true)
    private String providerId;

    private String provider;

    private LocalDateTime createdAt;

    private LocalDateTime lastLogin;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (role == null) {
            role = Role.VIEWER;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        lastLogin = LocalDateTime.now();
    }
}
```

### `dto/UserDto.java`

```java
package com.notioncms.dto;

import com.notioncms.model.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDto {
    private Long id;
    private String email;
    private String name;
    private String pictureUrl;
    private Role role;
}
```

### `dto/ContentResponse.java`

```java
package com.notioncms.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ContentResponse {
    private String id;
    private String title;
    private String content;
    private List<String> visibility;
    private String status;
    private List<String> tags;
    private LocalDateTime createdTime;
    private LocalDateTime lastEditedTime;
    private String url;
}
```

### `repository/UserRepository.java`

```java
package com.notioncms.repository;

import com.notioncms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByProviderId(String providerId);
    boolean existsByEmail(String email);
}
```

### `security/UserPrincipal.java`

```java
package com.notioncms.security;

import com.notioncms.model.Role;
import com.notioncms.model.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

@Getter
public class UserPrincipal implements OAuth2User, UserDetails {

    private final Long id;
    private final String email;
    private final String name;
    private final String pictureUrl;
    private final Role role;
    private final Collection<? extends GrantedAuthority> authorities;
    private Map<String, Object> attributes;

    public UserPrincipal(Long id, String email, String name, String pictureUrl, Role role,
                         Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.pictureUrl = pictureUrl;
        this.role = role;
        this.authorities = authorities;
    }

    public static UserPrincipal create(User user) {
        return new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getPictureUrl(),
                user.getRole(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }

    public static UserPrincipal create(User user, Map<String, Object> attributes) {
        UserPrincipal userPrincipal = create(user);
        userPrincipal.setAttributes(attributes);
        return userPrincipal;
    }

    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    @Override
    public String getPassword() { return null; }

    @Override
    public String getUsername() { return email; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }

    @Override
    public Map<String, Object> getAttributes() { return attributes; }
}
```

### `security/JwtTokenProvider.java`

```java
package com.notioncms.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Slf4j
@Component
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Date expiryDate = new Date(System.currentTimeMillis() + jwtExpirationMs);

        return Jwts.builder()
                .subject(userPrincipal.getId().toString())
                .claim("email", userPrincipal.getEmail())
                .claim("name", userPrincipal.getName())
                .claim("role", userPrincipal.getRole().name())
                .issuedAt(new Date())
                .expiration(expiryDate)
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    public String generateTokenFromUserId(Long userId, String email, String name, String role) {
        Date expiryDate = new Date(System.currentTimeMillis() + jwtExpirationMs);

        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("name", name)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(expiryDate)
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }

    public String getUserRoleFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("role", String.class);
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (SecurityException | MalformedJwtException ex) {
            log.error("Invalid JWT signature");
        } catch (ExpiredJwtException ex) {
            log.error("Expired JWT token");
        } catch (UnsupportedJwtException ex) {
            log.error("Unsupported JWT token");
        } catch (IllegalArgumentException ex) {
            log.error("JWT claims string is empty");
        }
        return false;
    }

    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
```

### `security/JwtAuthenticationFilter.java`

```java
package com.notioncms.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                Long userId = tokenProvider.getUserIdFromToken(jwt);

                UserDetails userDetails = customUserDetailsService.loadUserById(userId);
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            log.error("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
```

### `security/CustomUserDetailsService.java`

```java
package com.notioncms.security;

import com.notioncms.model.User;
import com.notioncms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        return UserPrincipal.create(user);
    }

    @Transactional
    public UserDetails loadUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + id));
        return UserPrincipal.create(user);
    }
}
```

### `security/CustomOAuth2UserService.java`

```java
package com.notioncms.security;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        return super.loadUser(userRequest);
    }
}
```

### `security/OAuth2AuthenticationSuccessHandler.java`

```java
package com.notioncms.security;

import com.notioncms.model.Role;
import com.notioncms.model.User;
import com.notioncms.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    @Value("${app.oauth2.authorized-redirect-uri:http://localhost:5173/oauth2/redirect}")
    private String authorizedRedirectUri;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String targetUrl = determineTargetUrl(request, response, authentication);

        if (response.isCommitted()) {
            log.debug("Response has already been committed. Unable to redirect to {}", targetUrl);
            return;
        }

        clearAuthenticationAttributes(request, response);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    protected String determineTargetUrl(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) {
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oauth2User = oauthToken.getPrincipal();

        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String picture = oauth2User.getAttribute("picture");
        String providerId = oauth2User.getAttribute("sub");
        String provider = oauthToken.getAuthorizedClientRegistrationId();

        if (email == null) {
            email = oauth2User.getAttribute("login") + "@" + provider + ".com";
        }
        if (name == null) {
            name = oauth2User.getAttribute("login");
        }
        if (picture == null) {
            picture = oauth2User.getAttribute("avatar_url");
        }
        if (providerId == null) {
            providerId = oauth2User.getAttribute("id").toString();
        }

        Optional<User> userOptional = userRepository.findByEmail(email);
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();
            user.setName(name);
            user.setPictureUrl(picture);
            user.setLastLogin(java.time.LocalDateTime.now());
        } else {
            user = User.builder()
                    .email(email)
                    .name(name)
                    .pictureUrl(picture)
                    .providerId(providerId)
                    .provider(provider)
                    .role(Role.VIEWER)
                    .build();
        }

        userRepository.save(user);

        String token = tokenProvider.generateTokenFromUserId(
                user.getId(), user.getEmail(), user.getName(), user.getRole().name()
        );

        return UriComponentsBuilder.fromUriString(authorizedRedirectUri)
                .queryParam("token", token)
                .build().toUriString();
    }
}
```

### `security/OAuth2AuthenticationFailureHandler.java`

```java
package com.notioncms.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Slf4j
@Component
public class OAuth2AuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    @Value("${app.oauth2.authorized-redirect-uri:http://localhost:5173/oauth2/redirect}")
    private String authorizedRedirectUri;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        String targetUrl = UriComponentsBuilder.fromUriString(authorizedRedirectUri)
                .queryParam("error", exception.getLocalizedMessage())
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
```

### `config/SecurityConfig.java`

```java
package com.notioncms.config;

import com.notioncms.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;
    private final OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler;
    private final CustomUserDetailsService customUserDetailsService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/error", "/favicon.ico", "/oauth2/**").permitAll()
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/content/**").authenticated()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth2 -> oauth2
                .authorizationEndpoint(endpoint -> endpoint
                    .baseUri("/oauth2/authorize")
                )
                .redirectionEndpoint(endpoint -> endpoint
                    .baseUri("/oauth2/callback/*")
                )
                .userInfoEndpoint(userInfo -> userInfo
                    .userService(customOAuth2UserService())
                )
                .successHandler(oAuth2AuthenticationSuccessHandler)
                .failureHandler(oAuth2AuthenticationFailureHandler)
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CustomOAuth2UserService customOAuth2UserService() {
        return new CustomOAuth2UserService();
    }
}
```

### `config/NotionProperties.java`

```java
package com.notioncms.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "notion")
public class NotionProperties {
    private String token;
    private String databaseId;
    private String version = "2022-06-28";
}
```

### `service/NotionService.java`

```java
package com.notioncms.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notioncms.config.NotionProperties;
import com.notioncms.dto.ContentResponse;
import com.notioncms.model.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotionService {

    private final NotionProperties notionProperties;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String NOTION_API_BASE = "https://api.notion.com/v1";

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + notionProperties.getToken());
        headers.set("Notion-Version", notionProperties.getVersion());
        headers.set("Content-Type", "application/json");
        return headers;
    }

    public List<ContentResponse> fetchAllContent() {
        String url = NOTION_API_BASE + "/databases/" + notionProperties.getDatabaseId() + "/query";
        HttpEntity<String> entity = new HttpEntity<>("{}", createHeaders());

        try {
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, JsonNode.class);
            return parseResults(response.getBody());
        } catch (Exception e) {
            log.error("Error fetching Notion content", e);
            return Collections.emptyList();
        }
    }

    public List<ContentResponse> fetchContentByRole(Role userRole) {
        List<ContentResponse> allContent = fetchAllContent();
        return allContent.stream()
                .filter(content -> isVisibleToRole(content, userRole))
                .toList();
    }

    public ContentResponse fetchPageById(String pageId, Role userRole) {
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
            log.error("Error fetching Notion page", e);
            return null;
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
        if (titleProp.isArray() && titleProp.size() > 0) {
            return titleProp.get(0).path("plain_text").asText();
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
            return null;
        }
    }

    private boolean isVisibleToRole(ContentResponse content, Role userRole) {
        if (content.getVisibility() == null || content.getVisibility().isEmpty()) {
            return true;
        }

        return switch (userRole) {
            case ADMIN -> content.getVisibility().contains("ADMIN") ||
                           content.getVisibility().contains("EDITOR") ||
                           content.getVisibility().contains("VIEWER");
            case EDITOR -> content.getVisibility().contains("EDITOR") ||
                            content.getVisibility().contains("VIEWER");
            case VIEWER -> content.getVisibility().contains("VIEWER");
        };
    }
}
```

### `service/UserService.java`

```java
package com.notioncms.service;

import com.notioncms.dto.UserDto;
import com.notioncms.model.Role;
import com.notioncms.model.User;
import com.notioncms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDto(user);
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public UserDto updateUserRole(Long id, Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRole(role);
        userRepository.save(user);
        return mapToDto(user);
    }

    private UserDto mapToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .pictureUrl(user.getPictureUrl())
                .role(user.getRole())
                .build();
    }
}
```

### `controller/AuthController.java`

```java
package com.notioncms.controller;

import com.notioncms.dto.UserDto;
import com.notioncms.model.User;
import com.notioncms.repository.UserRepository;
import com.notioncms.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal == null) {
            return ResponseEntity.status(401).body("Not authenticated");
        }

        User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserDto dto = UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .pictureUrl(user.getPictureUrl())
                .role(user.getRole())
                .build();

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/providers")
    public ResponseEntity<?> getOAuthProviders() {
        Map<String, String> providers = new HashMap<>();
        providers.put("google", "/oauth2/authorize/google");
        providers.put("github", "/oauth2/authorize/github");
        return ResponseEntity.ok(providers);
    }
}
```

### `controller/ContentController.java`

```java
package com.notioncms.controller;

import com.notioncms.dto.ContentResponse;
import com.notioncms.model.User;
import com.notioncms.repository.UserRepository;
import com.notioncms.security.UserPrincipal;
import com.notioncms.service.NotionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/content")
@RequiredArgsConstructor
public class ContentController {

    private final NotionService notionService;
    private final UserRepository userRepository;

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
```

### `controller/AdminController.java`

```java
package com.notioncms.controller;

import com.notioncms.dto.UserDto;
import com.notioncms.model.Role;
import com.notioncms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/users/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> updateUserRole(@PathVariable Long id,
                                                   @RequestParam Role role) {
        return ResponseEntity.ok(userService.updateUserRole(id, role));
    }
}
```

---

## Frontend Source Code

### `frontend/package.json`

```json
{
  "name": "notion-cms-frontend",
  "private": true,
  "version": "1.0.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "react": "^18.2.0",
    "react-dom": "^18.2.0",
    "react-router-dom": "^6.20.0",
    "axios": "^1.6.2"
  },
  "devDependencies": {
    "@types/react": "^18.2.43",
    "@types/react-dom": "^18.2.17",
    "@vitejs/plugin-react": "^4.2.1",
    "vite": "^5.0.8"
  }
}
```

### `frontend/index.html`

```html
<!DOCTYPE html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Notion CMS with SSO</title>
  </head>
  <body>
    <div id="root"></div>
    <script type="module" src="/src/main.jsx"></script>
  </body>
</html>
```

### `frontend/vite.config.js`

```js
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      }
    }
  }
})
```

### `frontend/src/main.jsx`

```jsx
import React from 'react'
import ReactDOM from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import App from './App.jsx'
import './index.css'

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </React.StrictMode>,
)
```

### `frontend/src/index.css`

```css
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen,
    Ubuntu, Cantarell, sans-serif;
  background: #f5f5f5;
  color: #333;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
}

.navbar {
  background: #fff;
  border-bottom: 1px solid #e0e0e0;
  padding: 1rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.navbar-brand {
  font-size: 1.5rem;
  font-weight: bold;
  color: #000;
}

.navbar-user {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}

.btn {
  padding: 0.6rem 1.2rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.95rem;
  transition: all 0.2s;
}

.btn-primary {
  background: #000;
  color: #fff;
}

.btn-primary:hover {
  background: #333;
}

.btn-danger {
  background: #dc3545;
  color: #fff;
}

.btn-outline {
  background: transparent;
  border: 1px solid #ddd;
  color: #333;
}

.login-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 80vh;
  gap: 2rem;
}

.login-card {
  background: #fff;
  padding: 3rem;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  text-align: center;
  min-width: 360px;
}

.provider-btn {
  width: 100%;
  margin: 0.5rem 0;
  padding: 0.8rem;
  border: 1px solid #e0e0e0;
  background: #fff;
  border-radius: 6px;
  cursor: pointer;
  font-size: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.provider-btn:hover {
  background: #f5f5f5;
}

.content-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 1.5rem;
  margin-top: 2rem;
}

.content-card {
  background: #fff;
  border-radius: 10px;
  padding: 1.5rem;
  border: 1px solid #e8e8e8;
  cursor: pointer;
  transition: box-shadow 0.2s;
}

.content-card:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.content-card h3 {
  margin-bottom: 0.5rem;
  font-size: 1.1rem;
}

.badge {
  display: inline-block;
  padding: 0.25rem 0.6rem;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  margin-right: 0.5rem;
}

.badge-admin { background: #dc3545; color: #fff; }
.badge-editor { background: #fd7e14; color: #fff; }
.badge-viewer { background: #28a745; color: #fff; }
.badge-published { background: #e3f2fd; color: #1976d2; }

.loading {
  text-align: center;
  padding: 3rem;
  color: #666;
}

.error {
  background: #ffebee;
  color: #c62828;
  padding: 1rem;
  border-radius: 6px;
  margin: 1rem 0;
}

.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #666;
}

.detail-view {
  background: #fff;
  border-radius: 12px;
  padding: 2rem;
  margin-top: 2rem;
  border: 1px solid #e8e8e8;
}

.detail-meta {
  display: flex;
  gap: 1rem;
  margin: 1rem 0;
  flex-wrap: wrap;
}

.detail-content {
  line-height: 1.8;
  color: #444;
  margin-top: 1.5rem;
  white-space: pre-wrap;
}
```

### `frontend/src/services/auth.js`

```js
const TOKEN_KEY = 'notion_cms_token';
const USER_KEY = 'notion_cms_user';

export const getToken = () => localStorage.getItem(TOKEN_KEY);
export const setToken = (token) => localStorage.setItem(TOKEN_KEY, token);
export const removeToken = () => localStorage.removeItem(TOKEN_KEY);

export const getUser = () => {
  const user = localStorage.getItem(USER_KEY);
  return user ? JSON.parse(user) : null;
};

export const setUser = (user) => localStorage.setItem(USER_KEY, JSON.stringify(user));
export const removeUser = () => localStorage.removeItem(USER_KEY);

export const isAuthenticated = () => !!getToken();

export const logout = () => {
  removeToken();
  removeUser();
  window.location.href = '/';
};

export const handleOAuthRedirect = () => {
  const urlParams = new URLSearchParams(window.location.search);
  const token = urlParams.get('token');
  const error = urlParams.get('error');

  if (error) {
    return { error };
  }

  if (token) {
    setToken(token);
    window.history.replaceState({}, document.title, window.location.pathname);
    return { token };
  }

  return {};
};
```

### `frontend/src/services/api.js`

```js
import axios from 'axios';
import { getToken, logout } from './auth';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 || error.response?.status === 403) {
      logout();
    }
    return Promise.reject(error);
  }
);

export const fetchCurrentUser = () => api.get('/api/auth/me');
export const fetchContent = () => api.get('/api/content');
export const fetchContentById = (id) => api.get(`/api/content/${id}`);
export const fetchAllUsers = () => api.get('/api/admin/users');

export default api;
```

### `frontend/src/components/Login.jsx`

```jsx
import { useEffect } from 'react';
import { handleOAuthRedirect, setUser } from '../services/auth';
import { fetchCurrentUser } from '../services/api';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

export default function Login() {
  useEffect(() => {
    const result = handleOAuthRedirect();
    if (result.token) {
      fetchCurrentUser()
        .then((res) => {
          setUser(res.data);
          window.location.href = '/';
        })
        .catch(() => {
          window.location.href = '/';
        });
    }
  }, []);

  const loginWithGoogle = () => {
    window.location.href = `${API_URL}/oauth2/authorize/google`;
  };

  const loginWithGitHub = () => {
    window.location.href = `${API_URL}/oauth2/authorize/github`;
  };

  return (
    <div className="login-container">
      <div className="login-card">
        <h2>Notion CMS</h2>
        <p style={{ margin: '1rem 0', color: '#666' }}>
          Sign in to access role-based content from Notion
        </p>

        <button className="provider-btn" onClick={loginWithGoogle}>
          <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
            <path d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92a5.06 5.06 0 0 1-2.2 3.32v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.1z"/>
            <path d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" fill="#34A853"/>
            <path d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z" fill="#FBBC05"/>
            <path d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z" fill="#EA4335"/>
          </svg>
          Continue with Google
        </button>

        <button className="provider-btn" onClick={loginWithGitHub}>
          <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 0C5.37 0 0 5.37 0 12c0 5.31 3.435 9.795 8.205 11.385.6.105.825-.255.825-.57 0-.285-.015-1.23-.015-2.235-3.015.555-3.795-.735-4.035-1.41-.135-.345-.72-1.41-1.23-1.695-.42-.225-1.02-.78-.015-.795.945-.015 1.62.87 1.845 1.23 1.08 1.815 2.805 1.305 3.495.99.105-.78.42-1.305.765-1.605-2.67-.3-5.46-1.335-5.46-5.925 0-1.305.465-2.385 1.23-3.225-.12-.3-.54-1.53.12-3.18 0 0 1.005-.315 3.3 1.23.96-.27 1.98-.405 3-.405s2.04.135 3 .405c2.295-1.56 3.3-1.23 3.3-1.23.66 1.65.24 2.88.12 3.18.765.84 1.23 1.905 1.23 3.225 0 4.605-2.805 5.625-5.475 5.925.435.375.81 1.095.81 2.22 0 1.605-.015 2.895-.015 3.3 0 .315.225.69.825.57A12.02 12.02 0 0 0 24 12c0-6.63-5.37-12-12-12z"/>
          </svg>
          Continue with GitHub
        </button>
      </div>
    </div>
  );
}
```

### `frontend/src/components/Navbar.jsx`

```jsx
import { Link } from 'react-router-dom';
import { getUser, logout } from '../services/auth';

export default function Navbar() {
  const user = getUser();

  return (
    <nav className="navbar">
      <Link to="/" className="navbar-brand" style={{ textDecoration: 'none', color: '#000' }}>
        Notion CMS
      </Link>

      {user ? (
        <div className="navbar-user">
          <span style={{ fontSize: '0.9rem', color: '#666' }}>
            {user.role}
          </span>
          <img
            src={user.pictureUrl || 'https://via.placeholder.com/36'}
            alt={user.name}
            className="avatar"
          />
          <span style={{ fontWeight: 500 }}>{user.name}</span>
          <button className="btn btn-outline" onClick={logout}>
            Logout
          </button>
        </div>
      ) : (
        <Link to="/login">
          <button className="btn btn-primary">Login</button>
        </Link>
      )}
    </nav>
  );
}
```

### `frontend/src/components/ContentViewer.jsx`

```jsx
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { fetchContent } from '../services/api';

export default function ContentViewer() {
  const [content, setContent] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    loadContent();
  }, []);

  const loadContent = async () => {
    try {
      setLoading(true);
      const res = await fetchContent();
      setContent(res.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load content');
    } finally {
      setLoading(false);
    }
  };

  const getRoleBadgeClass = (role) => {
    switch (role?.toUpperCase()) {
      case 'ADMIN': return 'badge-admin';
      case 'EDITOR': return 'badge-editor';
      case 'VIEWER': return 'badge-viewer';
      default: return 'badge-viewer';
    }
  };

  if (loading) return <div className="loading">Loading content from Notion...</div>;
  if (error) return <div className="error">{error}</div>;

  return (
    <div className="container">
      <h1>Content Library</h1>
      <p style={{ color: '#666', marginTop: '0.5rem' }}>
        Role-filtered content powered by Notion
      </p>

      {content.length === 0 ? (
        <div className="empty-state">
          <h3>No content available</h3>
          <p>Your role does not have access to any published content.</p>
        </div>
      ) : (
        <div className="content-grid">
          {content.map((item) => (
            <div
              key={item.id}
              className="content-card"
              onClick={() => navigate(`/content/${item.id}`)}
            >
              <h3>{item.title}</h3>
              <div style={{ marginTop: '0.75rem' }}>
                {item.visibility?.map((role) => (
                  <span key={role} className={`badge ${getRoleBadgeClass(role)}`}>
                    {role}
                  </span>
                ))}
                {item.status && (
                  <span className="badge badge-published">{item.status}</span>
                )}
              </div>
              {item.tags?.length > 0 && (
                <p style={{ marginTop: '0.75rem', fontSize: '0.85rem', color: '#666' }}>
                  {item.tags.join(', ')}
                </p>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
```

### `frontend/src/components/ContentDetail.jsx`

```jsx
import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { fetchContentById } from '../services/api';

export default function ContentDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [content, setContent] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    loadDetail();
  }, [id]);

  const loadDetail = async () => {
    try {
      setLoading(true);
      const res = await fetchContentById(id);
      setContent(res.data);
    } catch (err) {
      setError(err.response?.data || 'Failed to load content');
    } finally {
      setLoading(false);
    }
  };

  const getRoleBadgeClass = (role) => {
    switch (role?.toUpperCase()) {
      case 'ADMIN': return 'badge-admin';
      case 'EDITOR': return 'badge-editor';
      case 'VIEWER': return 'badge-viewer';
      default: return 'badge-viewer';
    }
  };

  if (loading) return <div className="loading">Loading...</div>;
  if (error) return <div className="error">{error}</div>;
  if (!content) return <div className="empty-state">Content not found</div>;

  return (
    <div className="container">
      <button className="btn btn-outline" onClick={() => navigate('/')}>
        &larr; Back to Library
      </button>

      <div className="detail-view">
        <h1>{content.title}</h1>

        <div className="detail-meta">
          {content.visibility?.map((role) => (
            <span key={role} className={`badge ${getRoleBadgeClass(role)}`}>
              {role}
            </span>
          ))}
          {content.status && (
            <span className="badge badge-published">{content.status}</span>
          )}
        </div>

        <div className="detail-content">
          {content.content || 'No content available.'}
        </div>

        {content.url && (
          <p style={{ marginTop: '2rem' }}>
            <a href={content.url} target="_blank" rel="noopener noreferrer">
              Open in Notion &rarr;
            </a>
          </p>
        )}
      </div>
    </div>
  );
}
```

### `frontend/src/components/ProtectedRoute.jsx`

```jsx
import { Navigate } from 'react-router-dom';
import { isAuthenticated } from '../services/auth';

export default function ProtectedRoute({ children }) {
  if (!isAuthenticated()) {
    return <Navigate to="/login" replace />;
  }
  return children;
}
```

### `frontend/src/App.jsx`

```jsx
import { Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar';
import Login from './components/Login';
import ContentViewer from './components/ContentViewer';
import ContentDetail from './components/ContentDetail';
import ProtectedRoute from './components/ProtectedRoute';

export default function App() {
  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route
          path="/"
          element={
            <ProtectedRoute>
              <ContentViewer />
            </ProtectedRoute>
          }
        />
        <Route
          path="/content/:id"
          element={
            <ProtectedRoute>
              <ContentDetail />
            </ProtectedRoute>
          }
        />
      </Routes>
    </>
  );
}
```

---

## How to Run

### 1. Environment Variables

Create a `.env` file in the `backend` directory or export these:

```bash
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret
export GITHUB_CLIENT_ID=your-github-client-id
export GITHUB_CLIENT_SECRET=your-github-client-secret
export NOTION_TOKEN=secret_your_notion_integration_token
export NOTION_DATABASE_ID=your-database-id
export JWT_SECRET=$(openssl rand -base64 64)
```

### 2. Start Backend

```bash
cd backend
./mvnw spring-boot:run
```

### 3. Start Frontend

```bash
cd frontend
npm install
npm run dev
```

### 4. Configure OAuth Redirects

- **Google**: Add `http://localhost:8080/oauth2/callback/google` to authorized redirect URIs
- **GitHub**: Add `http://localhost:8080/oauth2/callback/github` to callback URLs

---

## Summary

You now have a complete **Notion-Powered CMS with SSO** using:

| Component | File Count |
|-----------|-----------|
| README | 1 |
| Backend (Java/Spring Boot) | 18 files |
| Frontend (React/Vite) | 10 files |

**Key features implemented:**
- SSO via Google/GitHub OAuth2
- JWT stateless authentication
- Notion API integration for content fetching
- Role-based content filtering (ADMIN/EDITOR/VIEWER hierarchy)
- H2 database for user/role persistence
- CORS-enabled REST API
- Protected React routes
- OAuth redirect handling with token extraction

The content lives **only in Notion** -- the backend fetches it dynamically and filters based on the authenticated user's role.
