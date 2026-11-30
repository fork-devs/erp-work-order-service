package com.erp.workorder.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The read view of the order aggregate in the {@code work_orders} table.
 * The domain model never becomes this: the persistence mapper translates
 * between the two, so the aggregate keeps no JPA annotation.
 */
@Entity
@Table(name = "work_orders")
public class WorkOrderJpaEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false)
    private String number;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "vehicle_id", nullable = false)
    private UUID vehicleId;

    @Column(name = "branch_id", nullable = false)
    private UUID branchId;

    @Column(name = "mechanic_id")
    private UUID mechanicId;

    @Column(nullable = false)
    private String status;

    @Column
    private String diagnosis;

    @Column(name = "opened_at", nullable = false)
    private Instant openedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "appointment_id")
    private UUID appointmentId;

    @Column(name = "mileage_in")
    private Integer mileageIn;

    @Column(name = "entry_inspection_images")
    private String entryInspectionImages;

    @Column(length = 200)
    private String title;

    @Column(name = "customer_concern")
    private String customerConcern;

    @Column(name = "mileage_out")
    private Integer mileageOut;

    @Column(name = "promised_at")
    private Instant promisedAt;

    @OneToMany(mappedBy = "order", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    private List<WorkOrderItemJpaEntity> items = new ArrayList<>();

    public WorkOrderJpaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public void setCustomerId(UUID customerId) {
        this.customerId = customerId;
    }

    public UUID getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(UUID vehicleId) {
        this.vehicleId = vehicleId;
    }

    public UUID getBranchId() {
        return branchId;
    }

    public void setBranchId(UUID branchId) {
        this.branchId = branchId;
    }

    public UUID getMechanicId() {
        return mechanicId;
    }

    public void setMechanicId(UUID mechanicId) {
        this.mechanicId = mechanicId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public void setOpenedAt(Instant openedAt) {
        this.openedAt = openedAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    public List<WorkOrderItemJpaEntity> getItems() {
        return items;
    }

    public void setItems(List<WorkOrderItemJpaEntity> items) {
        this.items = items;
    }

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(UUID appointmentId) {
        this.appointmentId = appointmentId;
    }

    public Integer getMileageIn() {
        return mileageIn;
    }

    public void setMileageIn(Integer mileageIn) {
        this.mileageIn = mileageIn;
    }

    public String getEntryInspectionImages() {
        return entryInspectionImages;
    }

    public void setEntryInspectionImages(String entryInspectionImages) {
        this.entryInspectionImages = entryInspectionImages;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCustomerConcern() {
        return customerConcern;
    }

    public void setCustomerConcern(String customerConcern) {
        this.customerConcern = customerConcern;
    }

    public Integer getMileageOut() {
        return mileageOut;
    }

    public void setMileageOut(Integer mileageOut) {
        this.mileageOut = mileageOut;
    }

    public Instant getPromisedAt() {
        return promisedAt;
    }

    public void setPromisedAt(Instant promisedAt) {
        this.promisedAt = promisedAt;
    }
}
