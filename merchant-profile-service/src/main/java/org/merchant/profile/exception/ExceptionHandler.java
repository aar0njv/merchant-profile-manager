
package org.merchant.profile.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.persistence.OptimisticLockException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.List;

public class ExceptionHandler {

    private static final Logger LOG = Logger.getLogger(ExceptionHandler.class);
    private static final String PROBLEM_JSON = "application/problem+json";

    private Response problem(Response.Status status, String title, String detail, UriInfo uriInfo) {
        ErrorResponse body = new ErrorResponse(
                title,
                status.getStatusCode(),
                detail,
                uriInfo.getRequestUri().getPath(),
                List.of()
        );
        return Response.status(status)
                .type(PROBLEM_JSON)
                .entity(body)
                .build();
    }

    @ServerExceptionMapper
    public Response handleNotFound(MerchantNotFoundException e, UriInfo uriInfo) {
        return problem(Response.Status.NOT_FOUND, "MERCHANT NOT FOUND", e.getMessage(), uriInfo);
    }

    @ServerExceptionMapper
    public Response handleDuplicate(DuplicateMerchantException e, UriInfo uriInfo) {
        return problem(Response.Status.CONFLICT, "CONFLICT", e.getMessage(), uriInfo);
    }

    @ServerExceptionMapper
    public Response handleConflictState(IllegalStateException e, UriInfo uriInfo) {
        return problem(Response.Status.CONFLICT, "CONFLICT", e.getMessage(), uriInfo);
    }

    @ServerExceptionMapper
    public Response handleOptimisticLock(OptimisticLockException e, UriInfo uriInfo) {
        return problem(Response.Status.CONFLICT, "CONFLICT",
                "Merchant was modified by another request. Please fetch the latest version and retry.", uriInfo);
    }

    @ServerExceptionMapper
    public Response handleBadRequest(IllegalArgumentException e, UriInfo uriInfo) {
        return problem(Response.Status.BAD_REQUEST, "BAD REQUEST", e.getMessage(), uriInfo);
    }

    @ServerExceptionMapper
    public Response handleJsonError(JsonProcessingException e, UriInfo uriInfo) {
        return problem(Response.Status.BAD_REQUEST, "BAD REQUEST",
                "Malformed JSON request or invalid field value", uriInfo);
    }

    @ServerExceptionMapper
    public Response handleWebApplicationException(WebApplicationException e, UriInfo uriInfo) {
        int statusCode = e.getResponse().getStatus();
        Response.Status status = Response.Status.fromStatusCode(statusCode);
        String title = (status != null) ? status.getReasonPhrase() : "REQUEST ERROR";
        return Response.status(statusCode)
                .type(PROBLEM_JSON)
                .entity(new ErrorResponse(title, statusCode, e.getMessage(), uriInfo.getRequestUri().getPath(), List.of()))
                .build();
    }

    @ServerExceptionMapper
    public Response handleGenericException(Exception e, UriInfo uriInfo) {
        LOG.errorf(e, "Unhandled exception on path %s", uriInfo.getRequestUri().getPath());
        return problem(Response.Status.INTERNAL_SERVER_ERROR, "INTERNAL SERVER ERROR",
                "An unexpected error occurred. Please try again later.", uriInfo);
    }
}