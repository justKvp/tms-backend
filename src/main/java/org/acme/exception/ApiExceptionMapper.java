package org.acme.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.acme.util.RUtil;

@Provider
public class ApiExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof ApiException apiEx) {
            return RUtil.error(apiEx.getMessage(), apiEx.getHttpCode());
        } else if (exception instanceof jakarta.ws.rs.BadRequestException) {
            return RUtil.error(exception.getMessage(), 400);
        } else if (exception instanceof jakarta.ws.rs.NotFoundException) {
            return RUtil.error(exception.getMessage(), 404);
        } else if (exception instanceof jakarta.ws.rs.ForbiddenException) {
            return RUtil.error(exception.getMessage(), 403);
        } else {
            // Любые непредвиденные ошибки → 500
            return RUtil.error(exception.getMessage(), 500);
        }
    }
}