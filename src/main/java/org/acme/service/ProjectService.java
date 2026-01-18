package org.acme.service;

import io.quarkus.hibernate.reactive.panache.common.WithSession;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import org.acme.dto.project.ProjectRequestDTO;
import org.acme.dto.project.ProjectResponseDTO;
import org.acme.entity.Project;
import org.acme.util.RUtil;

import java.time.Instant;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProjectService {

    // ===================== PROJECTS =====================
    @WithSession
    public Uni<Response> listProjects() {
        return Project.<Project>listAll()
                .onItem().transform(list ->
                        RUtil.ok(list.stream().map(this::toProjectResponse).collect(Collectors.toList()))
                );
    }

    @WithSession
    public Uni<Response> getProject(Long id) {
        return Project.<Project>findById(id)
                .onItem().transform(p -> p != null
                        ? RUtil.ok(toProjectResponse(p))
                        : RUtil.notFound(id)
                );
    }

    @WithTransaction
    public Uni<Response> createProject(ProjectRequestDTO dto) {
        Project p = new Project();
        p.setName(dto.name());
        p.setDescription(dto.description());
        p.setStatus(dto.status() == null ? "active" : dto.status());
        p.setCreatedAt(Instant.now());
        p.setUpdatedAt(Instant.now());

        return p.persist()
                .onItem().transform(v -> RUtil.created(toProjectResponse(p)));
    }

    @WithTransaction
    public Uni<Response> updateProject(Long id, ProjectRequestDTO dto) {
        return Project.<Project>findById(id)
                .onItem().transformToUni(p -> {
                    if (p == null) return Uni.createFrom().item(RUtil.notFound(id));
                    p.setName(dto.name());
                    p.setDescription(dto.description());
                    p.setStatus(dto.status() == null ? p.getStatus() : dto.status());
                    p.setUpdatedAt(Instant.now());
                    return p.persist()
                            .onItem().transform(v -> RUtil.ok(toProjectResponse(p)));
                });
    }

    @WithTransaction
    public Uni<Response> deleteProject(Long id) {
        return Project.deleteById(id)
                .onItem().transform(deleted -> RUtil.noContent());
    }

    private ProjectResponseDTO toProjectResponse(Project p) {
        return new ProjectResponseDTO(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getStatus(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
