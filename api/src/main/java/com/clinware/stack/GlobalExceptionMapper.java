package com.clinware.stack;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

/** Converts uncaught exceptions into the JSON error shape described in the README. */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class);

    @Override
    public Response toResponse(Exception e) {
        if (e instanceof StackEmptyException) {
            return error(Response.status(Response.Status.CONFLICT), "STACK_EMPTY", e.getMessage());
        }
        if (e instanceof InvalidValueException) {
            return error(Response.status(Response.Status.BAD_REQUEST), "INVALID_VALUE", e.getMessage());
        }
        if (e instanceof WebApplicationException web && web.getResponse().getStatus() < 500) {
            // Unknown path, wrong method and so on: keep the status and headers Quarkus chose.
            return error(Response.fromResponse(web.getResponse()), "REQUEST_FAILED", web.getMessage());
        }
        LOG.error("Request failed", e);
        return error(Response.serverError(), "INTERNAL_ERROR", "Something went wrong");
    }

    private static Response error(Response.ResponseBuilder response, String code, String message) {
        return response.type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(code, message))
                .build();
    }
}
