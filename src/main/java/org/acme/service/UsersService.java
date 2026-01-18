package org.acme.service;

import io.quarkus.hibernate.reactive.panache.common.WithSession;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import org.acme.dto.user.UserRequestDTO;
import org.acme.dto.user.UserResponseDTO;
import org.acme.entity.User;
import org.acme.util.PasswordUtil;
import org.acme.util.RUtil;

import java.time.Instant;
import java.util.stream.Collectors;

@ApplicationScoped
public class UsersService {

    // ===================== USERS =====================
    @WithSession
    public Uni<Response> listUsers() {
        return User.<User>listAll()
                .onItem().transform(list ->
                        RUtil.ok(list.stream().map(this::toUserResponse).collect(Collectors.toList()))
                );
    }

    @WithSession
    public Uni<Response> getUser(Long id) {
        return User.<User>findById(id)
                .onItem().transform(u -> u != null
                        ? RUtil.ok(toUserResponse(u))
                        : RUtil.notFound(id)
                );
    }

    @WithTransaction
    public Uni<Response> createUser(UserRequestDTO dto) {
        if (dto.password() == null || dto.password().isBlank()) {
            return Uni.createFrom().item(RUtil.badRequest("Password is required"));
        }

        User user = new User();
        user.setUsername(dto.username());
        user.setEmail(dto.email());
        byte[] salt = PasswordUtil.generateSalt();
        user.setSalt(salt);
        user.setPasswordHash(PasswordUtil.hashPassword(dto.password(), salt));
        user.setFullName(dto.fullName());
        user.setRole(dto.role() == null ? "user" : dto.role());
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());

        return user.persist()
                .onItem().transform(v -> RUtil.created(toUserResponse(user)));
    }

    @WithTransaction
    public Uni<Response> updateUser(Long id, UserRequestDTO dto) {
        return User.<User>findById(id)
                .onItem().transformToUni(u -> {
                    if (u == null) return Uni.createFrom().item(RUtil.notFound(id));
                    u.setUsername(dto.username());
                    u.setEmail(dto.email());
                    if (dto.password() != null) {
                        byte[] salt = PasswordUtil.generateSalt();
                        u.setSalt(salt);
                        u.setPasswordHash(PasswordUtil.hashPassword(dto.password(), salt));
                    }
                    u.setFullName(dto.fullName());
                    u.setRole(dto.role() == null ? u.getRole() : dto.role());
                    u.setUpdatedAt(Instant.now());
                    return u.persist()
                            .onItem().transform(v -> RUtil.ok(toUserResponse(u)));
                });
    }

    @WithTransaction
    public Uni<Response> deleteUser(Long id) {
        return User.deleteById(id)
                .onItem().transform(deleted -> RUtil.noContent());
    }

    private UserResponseDTO toUserResponse(User u) {
        return new UserResponseDTO(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getFullName(),
                u.getRole(),
                u.getCreatedAt(),
                u.getUpdatedAt()
        );
    }
}
