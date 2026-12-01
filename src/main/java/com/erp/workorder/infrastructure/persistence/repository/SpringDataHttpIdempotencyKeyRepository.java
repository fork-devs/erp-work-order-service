package com.erp.workorder.infrastructure.persistence.repository;

import com.erp.workorder.infrastructure.persistence.entity.HttpIdempotencyKeyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataHttpIdempotencyKeyRepository extends JpaRepository<HttpIdempotencyKeyEntity, UUID> {
    Optional<HttpIdempotencyKeyEntity> findByTenantIdAndRequestMethodAndRequestPathAndIdempotencyKey(
            UUID tenantId, String requestMethod, String requestPath, String idempotencyKey);
}
