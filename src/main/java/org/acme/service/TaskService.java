package org.acme.service;

import io.quarkus.hibernate.reactive.panache.common.WithSession;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import org.acme.dto.task.TaskRequestDTO;
import org.acme.dto.task.TaskResponseDTO;
import org.acme.entity.Task;
import org.acme.util.RUtil;

import java.time.Instant;
import java.util.stream.Collectors;

@ApplicationScoped
public class TaskService {

    // ===================== TASKS =====================
    @WithSession
    public Uni<Response> listTasks() {
        return Task.<Task>listAll().onItem().transform(list -> RUtil.ok(list.stream().map(this::toTaskResponse).collect(Collectors.toList())));
    }

    @WithSession
    public Uni<Response> getTask(Long id) {
        return Task.<Task>findById(id).onItem().transform(t -> t != null ? RUtil.ok(toTaskResponse(t)) : RUtil.notFound(id));
    }

    @WithTransaction
    public Uni<Response> createTask(TaskRequestDTO dto) {
        Task t = new Task();
        t.setTitle(dto.title());
        t.setDescription(dto.description());
        t.setStatus(dto.status() == null ? "new" : dto.status());
        t.setPriority(dto.priority() == null ? "medium" : dto.priority());
        t.setAssigneeId(dto.assigneeId());
        t.setProjectId(dto.projectId());
        t.setDueDate(dto.dueDate());
        t.setCreatedAt(Instant.now());
        t.setUpdatedAt(Instant.now());

        return t.persist().onItem().transform(v -> RUtil.created(toTaskResponse(t)));
    }

    @WithTransaction
    public Uni<Response> updateTask(Long id, TaskRequestDTO dto) {
        return Task.<Task>findById(id).onItem().transformToUni(t -> {
            if (t == null) return Uni.createFrom().item(RUtil.notFound(id));
            t.setTitle(dto.title());
            t.setDescription(dto.description());
            t.setStatus(dto.status() == null ? t.getStatus() : dto.status());
            t.setPriority(dto.priority() == null ? t.getPriority() : dto.priority());
            t.setAssigneeId(dto.assigneeId());
            t.setProjectId(dto.projectId());
            t.setDueDate(dto.dueDate());
            t.setUpdatedAt(Instant.now());
            return t.persist().onItem().transform(v -> RUtil.ok(toTaskResponse(t)));
        });
    }

    @WithTransaction
    public Uni<Response> deleteTask(Long id) {
        return Task.deleteById(id).onItem().transform(deleted -> RUtil.noContent());
    }

    private TaskResponseDTO toTaskResponse(Task t) {
        return new TaskResponseDTO(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(), t.getPriority(), t.getAssigneeId(), t.getProjectId(), t.getDueDate(), t.getCreatedAt(), t.getUpdatedAt());
    }
}
