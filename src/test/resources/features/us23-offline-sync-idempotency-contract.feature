@US23 @EP09 @erp-work-order-service
# User Story: US23 - Operate offline in service bay and synchronize changes upon network recovery
Feature: Offline-First Bay Synchronization, Delta Sync, and Idempotency Contract
  As a workshop mechanic operating in areas without connectivity
  I want queued mobile updates to replay safely using idempotency keys, delta sync cursors, and optimistic ETags once connectivity resumes
  So that no task progress or work order data is lost, duplicated, or silently overwritten

  Background:
    Given the "erp-work-order-service" REST API is available at "/api/v1"

  @US23 @happy-path @CA1
  # User Story: US23 CA1 - Incremental delta sync for locally cached work orders
  Scenario: Mobile client performs incremental delta sync using updatedSince and X-Server-Time
    Given an authenticated mechanic or customer with cached work orders synced up to "2026-12-01T10:00:00Z"
    When the mobile client sends a "GET" request to "/api/v1/work-orders/me?updatedSince=2026-12-01T10:00:00Z"
    Then the response status code should be 200
    And the response header "X-Server-Time" should be a valid ISO-8601 UTC timestamp
    And only work orders updated at or after "2026-12-01T10:00:00Z" are returned

  @US23 @happy-path @CA2
  # User Story: US23 CA2 - Replay offline queued task completion idempotently
  Scenario: Replaying an offline-queued task completion with Idempotency-Key succeeds without duplication
    Given an authenticated mechanic with an in-progress task "task-offline-01"
    And a unique idempotency key "offline-sync-key-12345"
    When the mobile client sends a "POST" request to "/api/v1/work-order-tasks/task-offline-01/complete" with header "Idempotency-Key: offline-sync-key-12345"
    Then the response status code should be 200
    And the response header "X-Server-Time" should be present
    And the JSON response field "status" should equal "COMPLETED"
    When the mobile client retries the exact same request with header "Idempotency-Key: offline-sync-key-12345"
    Then the response status code should be 200
    And the response header "X-Idempotency-Replayed" should equal "true"
    And no duplicate completion event is recorded

  @US23 @negative @CA2
  # User Story: US23 CA2 - Reject reused Idempotency-Key with a different payload
  Scenario: Reusing an Idempotency-Key with a different request payload returns HTTP 409 Conflict
    Given a previously succeeded "POST" request to "/api/v1/work-orders" with header "Idempotency-Key: offline-create-key-01"
    When the mobile client sends a "POST" request to "/api/v1/work-orders" with header "Idempotency-Key: offline-create-key-01" and a different JSON payload
    Then the response status code should be 409
    And the response content type should be "application/problem+json"

  @US23 @negative @CA3
  # User Story: US23 CA3 - Detect version conflict when stale ETag arrives via If-Match
  Scenario: Syncing an offline update with a stale ETag via If-Match returns HTTP 412 Precondition Failed
    Given a work order "wo-active-01" whose current server ETag is "\"1733050000000-IN_PROGRESS\""
    When the mobile client sends an offline-queued "PUT" request to "/api/v1/work-orders/wo-active-01" with header "If-Match: \"1733040000000-RECEIVED\""
    Then the response status code should be 412
    And the mobile client retains the local change for manual conflict resolution
