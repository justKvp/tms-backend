package org.acme.dto.user;

/** Для создания пользователя */
public record UserRequestDTO(
        String username,
        String email,
        String password, // plain text
        String fullName,
        String role
) {}