package com.erp.workorder.application.service;

import com.erp.workorder.application.exception.TaskNotFoundException;
import com.erp.workorder.domain.model.TaskId;
import com.erp.workorder.domain.model.TaskStatus;
import com.erp.workorder.domain.model.TenantId;
import com.erp.workorder.domain.model.WorkOrderStatus;
import com.erp.workorder.domain.model.WorkOrderTask;
import com.erp.workorder.domain.port.UnitOfWork;
import com.erp.workorder.domain.port.WorkOrderRepositoryPort;
import com.erp.workorder.domain.port.WorkOrderTaskRepositoryPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Handles technician task execution lifecycle: assignment, starting, completing, and reopening.
 */
@Component
public class ExecuteWorkOrderTaskUseCase {

    private final WorkOrderTaskRepositoryPort taskRepository;
    private final UnitOfWork unitOfWork;
    private final WorkOrderRepositoryPort workOrderRepository;

    public ExecuteWorkOrderTaskUseCase(WorkOrderTaskRepositoryPort taskRepository, UnitOfWork unitOfWork) {
        this(taskRepository, unitOfWork, null);
    }

    @Autowired
    public ExecuteWorkOrderTaskUseCase(WorkOrderTaskRepositoryPort taskRepository,
                                       UnitOfWork unitOfWork,
                                       @Autowired(required = false) WorkOrderRepositoryPort workOrderRepository) {
        this.taskRepository = taskRepository;
        this.unitOfWork = unitOfWork;
        this.workOrderRepository = workOrderRepository;
    }

    public WorkOrderTask assignTechnician(UUID tenantId, UUID taskId, UUID technicianId) {
        return unitOfWork.callInTransaction(() -> {
            TenantId tId = new TenantId(tenantId);
            WorkOrderTask task = taskRepository.findById(tId, TaskId.of(taskId))
                    .orElseThrow(() -> new TaskNotFoundException("Task not found: " + taskId));
            task.assignTechnician(technicianId);
            return taskRepository.save(task);
        });
    }

    public WorkOrderTask startTask(UUID tenantId, UUID taskId) {
        return unitOfWork.callInTransaction(() -> {
            TenantId tId = new TenantId(tenantId);
            WorkOrderTask task = taskRepository.findById(tId, TaskId.of(taskId))
                    .orElseThrow(() -> new TaskNotFoundException("Task not found: " + taskId));
            requireOrderInProgress(tenantId, task.workOrderId());
            task.start();
            return taskRepository.save(task);
        });
    }

    public WorkOrderTask completeTask(UUID tenantId, UUID taskId) {
        return unitOfWork.callInTransaction(() -> {
            TenantId tId = new TenantId(tenantId);
            WorkOrderTask task = taskRepository.findById(tId, TaskId.of(taskId))
                    .orElseThrow(() -> new TaskNotFoundException("Task not found: " + taskId));
            requireOrderInProgress(tenantId, task.workOrderId());
            task.complete();
            WorkOrderTask saved = taskRepository.save(task);
            markOrderReadyIfAllTasksCompleted(tenantId, task.workOrderId());
            return saved;
        });
    }

    private void requireOrderInProgress(UUID tenantId, UUID workOrderId) {
        if (workOrderRepository == null) {
            return;
        }
        workOrderRepository.findById(tenantId, workOrderId).ifPresent(order -> {
            if (order.status() != WorkOrderStatus.IN_PROGRESS
                    && order.status() != WorkOrderStatus.IN_QUALITY_CONTROL) {
                throw new IllegalStateException(
                        "Cannot execute task while work order is in status " + order.status()
                                + "; customer approval (IN_PROGRESS) is required first");
            }
        });
    }

    private void markOrderReadyIfAllTasksCompleted(UUID tenantId, UUID workOrderId) {
        if (workOrderRepository == null) {
            return;
        }
        List<WorkOrderTask> tasks = taskRepository.findByWorkOrderId(new TenantId(tenantId), workOrderId);
        if (tasks.isEmpty() || !tasks.stream().allMatch(t -> t.status() == TaskStatus.COMPLETED)) {
            return;
        }
        workOrderRepository.findById(tenantId, workOrderId).ifPresent(order -> {
            if (order.status() == WorkOrderStatus.IN_PROGRESS) {
                Instant now = Instant.now();
                order.transitionTo(WorkOrderStatus.IN_QUALITY_CONTROL, null, now);
                order.transitionTo(WorkOrderStatus.READY, null, now);
                workOrderRepository.updateStatus(order);
            }
        });
    }

    public WorkOrderTask reopenTask(UUID tenantId, UUID taskId) {
        return unitOfWork.callInTransaction(() -> {
            TenantId tId = new TenantId(tenantId);
            WorkOrderTask task = taskRepository.findById(tId, TaskId.of(taskId))
                    .orElseThrow(() -> new TaskNotFoundException("Task not found: " + taskId));
            task.reopen();
            return taskRepository.save(task);
        });
    }
}
