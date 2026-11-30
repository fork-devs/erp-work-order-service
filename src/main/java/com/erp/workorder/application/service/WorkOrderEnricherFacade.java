package com.erp.workorder.application.service;

import com.erp.workorder.domain.model.WorkOrder;
import com.erp.workorder.infrastructure.persistence.entity.WorkOrderJpaEntity;
import com.erp.workorder.infrastructure.persistence.repository.SpringDataWorkOrderRepository;
import com.erp.workorder.interfaces.rest.controller.WorkOrderTaskController;
import com.erp.workorder.interfaces.rest.dto.response.TaskResponse;
import com.erp.workorder.interfaces.rest.dto.response.WorkOrderDetailResponse;
import com.erp.workorder.interfaces.rest.dto.response.WorkOrderSummaryResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Facade responsible for enriching WorkOrder REST responses with entry metadata,
 * nested tasks, and computed totals (SRP / Facade pattern).
 */
@Component
public class WorkOrderEnricherFacade {

    private final SpringDataWorkOrderRepository jpaRepository;
    private final ManageWorkOrderTaskUseCase taskUseCase;

    public WorkOrderEnricherFacade(SpringDataWorkOrderRepository jpaRepository,
                                   ManageWorkOrderTaskUseCase taskUseCase) {
        this.jpaRepository = jpaRepository;
        this.taskUseCase = taskUseCase;
    }

    public WorkOrderSummaryResponse enrichSummary(WorkOrder order) {
        Optional<WorkOrderJpaEntity> entityOpt = jpaRepository.findById(order.id());
        String title = entityOpt.map(WorkOrderJpaEntity::getTitle).orElse(null);
        String customerConcern = entityOpt.map(WorkOrderJpaEntity::getCustomerConcern).orElse(null);
        Instant promisedAt = entityOpt.map(WorkOrderJpaEntity::getPromisedAt).orElse(null);
        return new WorkOrderSummaryResponse(
                order.id(),
                order.number().value(),
                order.status().name(),
                title,
                customerConcern,
                promisedAt,
                order.customer().id(),
                order.vehicle().id(),
                order.branch().id()
        );
    }

    public WorkOrderDetailResponse enrich(WorkOrder order) {
        Optional<WorkOrderJpaEntity> entityOpt = jpaRepository.findById(order.id());
        UUID appointmentId = entityOpt.map(WorkOrderJpaEntity::getAppointmentId).orElse(null);
        Integer mileageIn = entityOpt.map(WorkOrderJpaEntity::getMileageIn).orElse(null);
        Integer mileageOut = entityOpt.map(WorkOrderJpaEntity::getMileageOut).orElse(null);
        String title = entityOpt.map(WorkOrderJpaEntity::getTitle).orElse(null);
        String customerConcern = entityOpt.map(WorkOrderJpaEntity::getCustomerConcern).orElse(null);
        Instant promisedAt = entityOpt.map(WorkOrderJpaEntity::getPromisedAt).orElse(null);
        List<String> entryImages = entityOpt.map(WorkOrderJpaEntity::getEntryInspectionImages)
                .filter(s -> s != null && !s.isBlank())
                .map(s -> Arrays.stream(s.split(",")).map(String::trim).filter(v -> !v.isEmpty()).toList())
                .orElse(List.of());

        List<TaskResponse> tasks = taskUseCase.listTasks(order.tenantId().id(), order.id(), null, false).stream()
                .map(WorkOrderTaskController::toResponse)
                .toList();

        BigDecimal itemsTotal = order.items().stream()
                .map(i -> i.laborPrice() != null ? i.laborPrice() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tasksTotal = tasks.stream()
                .map(t -> t.totalAmount() != null ? t.totalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new WorkOrderDetailResponse(
                order.id(),
                order.number().value(),
                order.status().name(),
                title,
                customerConcern,
                order.diagnosis(),
                order.customer().id(),
                order.vehicle().id(),
                order.branch().id(),
                order.mechanic().map(com.erp.workorder.domain.model.MechanicRef::id).orElse(null),
                order.openedAt(),
                promisedAt,
                order.closedAt().orElse(null),
                order.items().stream()
                        .map(item -> new WorkOrderDetailResponse.ItemResponse(
                                item.sparePart().id(), item.quantity(), item.laborPrice()))
                        .toList(),
                order.history().stream()
                        .map(entry -> new WorkOrderDetailResponse.HistoryEntryResponse(
                                entry.transition() == null ? null : entry.transition().origin().name(),
                                entry.transition() == null ? order.status().name() : entry.transition().destination().name(),
                                entry.changedBy(),
                                entry.changedAt()))
                        .toList(),
                appointmentId,
                mileageIn,
                mileageOut,
                entryImages,
                itemsTotal.add(tasksTotal),
                tasks
        );
    }
}
