package com.erp.workorder.infrastructure.web;

import com.erp.workorder.infrastructure.persistence.entity.HttpIdempotencyKeyEntity;
import com.erp.workorder.infrastructure.persistence.repository.SpringDataHttpIdempotencyKeyRepository;
import com.erp.workorder.infrastructure.persistence.rls.TenantContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

/**
 * Provides Idempotency-Key replay for POST mutations and emits X-Server-Time for offline delta sync.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 10)
public class IdempotencyKeyFilter extends OncePerRequestFilter {

    private static final String HEADER_IDEMPOTENCY_KEY = "Idempotency-Key";
    private static final String HEADER_REPLAYED = "X-Idempotency-Replayed";
    private static final String HEADER_SERVER_TIME = "X-Server-Time";

    private final SpringDataHttpIdempotencyKeyRepository repository;

    public IdempotencyKeyFilter(SpringDataHttpIdempotencyKeyRepository repository) {
        this.repository = repository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        response.setHeader(HEADER_SERVER_TIME, Instant.now().toString());

        String rawKey = request.getHeader(HEADER_IDEMPOTENCY_KEY);
        UUID tenantId = TenantContextHolder.getTenantId();
        if (!"POST".equalsIgnoreCase(request.getMethod())
                || rawKey == null || rawKey.isBlank()
                || tenantId == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String key = rawKey.trim();
        if (key.length() > 128) {
            key = key.substring(0, 128);
        }
        String path = request.getRequestURI();
        boolean isMultipart = request.getContentType() != null
                && request.getContentType().toLowerCase().startsWith("multipart/");

        HttpServletRequest reqToPass = isMultipart ? request : new ContentCachingRequestWrapper(request, 1024 * 1024);
        ContentCachingResponseWrapper respWrapper = new ContentCachingResponseWrapper(response);

        if (isMultipart) {
            String requestHash = sha256((request.getContentType() + ":" + request.getContentLengthLong())
                    .getBytes(StandardCharsets.UTF_8));
            if (handleExisting(tenantId, path, key, requestHash, response)) {
                return;
            }
            filterChain.doFilter(reqToPass, respWrapper);
            persistSuccess(tenantId, path, key, requestHash, respWrapper);
            respWrapper.copyBodyToResponse();
            return;
        }

        // Read & cache request body only if we don't already have a stored response;
        // ContentCachingRequestWrapper caches on read, so we check existing after reading if needed,
        // or execute controller on cache miss. To validate hash on replay we inspect existing first when possible.
        Optional<HttpIdempotencyKeyEntity> existingOpt =
                repository.findByTenantIdAndRequestMethodAndRequestPathAndIdempotencyKey(tenantId, "POST", path, key);
        if (existingOpt.isPresent()) {
            byte[] bodyBytes = reqToPass.getInputStream().readAllBytes();
            String requestHash = sha256(bodyBytes);
            HttpIdempotencyKeyEntity existing = existingOpt.get();
            if (!existing.getRequestHash().equals(requestHash)) {
                writeConflict(response, path);
                return;
            }
            replay(response, existing);
            return;
        }

        filterChain.doFilter(reqToPass, respWrapper);
        byte[] cachedInput = ((ContentCachingRequestWrapper) reqToPass).getContentAsByteArray();
        String requestHash = sha256(cachedInput);
        persistSuccess(tenantId, path, key, requestHash, respWrapper);
        respWrapper.copyBodyToResponse();
    }

    private boolean handleExisting(UUID tenantId, String path, String key, String requestHash,
                                   HttpServletResponse response) throws IOException {
        Optional<HttpIdempotencyKeyEntity> existingOpt =
                repository.findByTenantIdAndRequestMethodAndRequestPathAndIdempotencyKey(tenantId, "POST", path, key);
        if (existingOpt.isEmpty()) {
            return false;
        }
        HttpIdempotencyKeyEntity existing = existingOpt.get();
        if (!existing.getRequestHash().equals(requestHash)) {
            writeConflict(response, path);
            return true;
        }
        replay(response, existing);
        return true;
    }

    private void persistSuccess(UUID tenantId, String path, String key, String requestHash,
                                ContentCachingResponseWrapper respWrapper) {
        int status = respWrapper.getStatus();
        if (status < 200 || status >= 300) {
            return;
        }
        String body = new String(respWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);
        try {
            repository.save(new HttpIdempotencyKeyEntity(
                    UUID.randomUUID(), tenantId, key, "POST", path, requestHash,
                    status, respWrapper.getContentType(), body, Instant.now()
            ));
        } catch (DataIntegrityViolationException ignored) {
            // Concurrent duplicate request already persisted the record.
        }
    }

    private static void replay(HttpServletResponse response, HttpIdempotencyKeyEntity existing) throws IOException {
        response.setStatus(existing.getResponseStatus());
        if (existing.getResponseContentType() != null && !existing.getResponseContentType().isBlank()) {
            response.setContentType(existing.getResponseContentType());
        }
        response.setHeader(HEADER_REPLAYED, "true");
        if (existing.getResponseBody() != null && !existing.getResponseBody().isEmpty()) {
            response.getWriter().write(existing.getResponseBody());
        }
    }

    private static void writeConflict(HttpServletResponse response, String path) throws IOException {
        response.setStatus(HttpServletResponse.SC_CONFLICT);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.getWriter().write(
                "{\"type\":\"https://erp-automotive.pe/errors/idempotency-conflict\","
                        + "\"title\":\"Conflict\",\"status\":409,"
                        + "\"detail\":\"Idempotency-Key reused with different request payload\","
                        + "\"instance\":\"" + path + "\"}"
        );
    }

    private static String sha256(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(bytes != null ? bytes : new byte[0]));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
