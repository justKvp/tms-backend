package org.acme.service;

import io.quarkus.hibernate.reactive.panache.common.WithSession;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import org.acme.dto.tag.TaskTagRequestDTO;
import org.acme.dto.tag.TaskTagResponseDTO;
import org.acme.entity.Tag;
import org.acme.entity.Task;
import org.acme.entity.TaskTag;
import org.acme.util.RUtil;

import java.util.stream.Collectors;

@ApplicationScoped
public class TaskTagsService {

    /* ===================== READ ===================== */

    @WithSession
    public Uni<Response> listTaskTags() {
        return TaskTag.<TaskTag>listAll()
                .onItem()
                .transform(list -> RUtil.ok(
                        list.stream()
                                .map(this::toTaskTagResponse)
                                .collect(Collectors.toList())
                ));
    }

    @WithSession
    public Uni<Response> getTaskTag(Long id) {
        return TaskTag.<TaskTag>findById(id)
                .onItem()
                .transform(tt -> tt != null
                        ? RUtil.ok(toTaskTagResponse(tt))
                        : RUtil.notFound(id)
                );
    }

    /* ===================== WRITE ===================== */

    @WithTransaction
    public Uni<Response> createTaskTag(TaskTagRequestDTO dto) {
        // последовательная проверка в одной транзакции
        return Task.findById(dto.taskId())
                .flatMap(task -> {
                    if (task == null) {
                        return Uni.createFrom().item(RUtil.badRequest("Task not found: id=" + dto.taskId()));
                    }
                    return Tag.findById(dto.tagId())
                            .flatMap(tag -> {
                                if (tag == null) {
                                    return Uni.createFrom().item(RUtil.badRequest("Tag not found: id=" + dto.tagId()));
                                }
                                // проверяем существование TaskTag в той же транзакции
                                return TaskTag.count("taskId = ?1 and tagId = ?2", dto.taskId(), dto.tagId())
                                        .flatMap(count -> {
                                            if (count > 0) {
                                                return Uni.createFrom().item(
                                                        Response.status(Response.Status.CONFLICT)
                                                                .entity("TaskTag already exists")
                                                                .build()
                                                );
                                            }
                                            TaskTag tt = new TaskTag();
                                            tt.setTaskId(dto.taskId());
                                            tt.setTagId(dto.tagId());
                                            return tt.persist()
                                                    .onItem().transform(v -> RUtil.created(toTaskTagResponse(tt)));
                                        });
                            });
                });
    }

    @WithTransaction
    public Uni<Response> deleteTaskTag(Long id) {
        return TaskTag.<TaskTag>findById(id)
                .onItem().transformToUni(tt -> {
                    if (tt == null) {
                        // идемпотентный DELETE
                        return Uni.createFrom().item(RUtil.noContent());
                    }

                    Long taskId = tt.getTaskId();
                    Long tagId = tt.getTagId();

                    return TaskTag.deleteById(id)
                            .onItem().transform(v -> RUtil.noContent());
                });
    }

    /* ===================== MAPPER ===================== */

    private TaskTagResponseDTO toTaskTagResponse(TaskTag tt) {
        return new TaskTagResponseDTO(
                tt.getId(),
                tt.getTaskId(),
                tt.getTagId()
        );
    }
}
