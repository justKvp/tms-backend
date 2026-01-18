package org.acme.util;

import jakarta.ws.rs.core.Response;
import org.acme.dto.CommonError;

import java.util.UUID;

public class RUtil {

    /** 200 OK */
    public static Response ok(Object entity) {
        return Response.ok(entity).build();
    }

    /** 201 Created */
    public static Response created(Object entity) {
        return Response.status(Response.Status.CREATED)
                .entity(entity)
                .build();
    }

    /** 204 No Content */
    public static Response noContent() {
        return Response.noContent().build();
    }

    /** Любой кастомный код и сообщение */
    public static Response error(String message, int httpCode) {
        CommonError error = new CommonError();
        error.setQueryId(UUID.randomUUID().toString());
        error.setError(message);
        return Response.status(httpCode)
                .entity(error)
                .build();
    }

    /** Удобный alias для 400+ */
    public static Response badRequest(String message) {
        return error(message, 400);
    }

    /** Удобный alias для 404 */
    public static Response notFound(Long id) {
        return error(notFoundMessage(id), 404);
    }

    private static String notFoundMessage(Long id) {
        return "Entry with ID [" + id + "] not found";
    }
}
