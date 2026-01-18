package org.acme.service;

import io.quarkus.hibernate.reactive.panache.common.WithSession;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import org.acme.dto.tag.TagRequestDTO;
import org.acme.dto.tag.TagResponseDTO;
import org.acme.entity.Tag;
import org.acme.util.RUtil;

import java.util.stream.Collectors;

@ApplicationScoped
public class TagsService {

    // ===================== TAGS =====================
    @WithSession
    public Uni<Response> listTags() {
        return Tag.<Tag>listAll()
                .onItem().transform(list ->
                        RUtil.ok(list.stream().map(this::toTagResponse).collect(Collectors.toList()))
                );
    }

    @WithSession
    public Uni<Response> getTag(Long id) {
        return Tag.<Tag>findById(id)
                .onItem().transform(t -> t != null
                        ? RUtil.ok(toTagResponse(t))
                        : RUtil.notFound(id)
                );
    }

    @WithTransaction
    public Uni<Response> createTag(TagRequestDTO dto) {
        Tag t = new Tag();
        t.setName(dto.name());
        return t.persist()
                .onItem().transform(v -> RUtil.created(toTagResponse(t)));
    }

    @WithTransaction
    public Uni<Response> deleteTag(Long id) {
        return Tag.deleteById(id)
                .onItem().transform(deleted -> RUtil.noContent());
    }

    private TagResponseDTO toTagResponse(Tag t) {
        return new TagResponseDTO(t.getId(), t.getName());
    }
}
