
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

    private static final String TYPE_BAD_REQUEST = "BAD_REQUEST";
    private static final String TYPE_NOT_FOUND = "MERCHANT NOT FOUND";
    private static final String TYPE_CONFLICT = "CONFLICT";
    private static final String TYPE_INTERNAL = "INTERNAL SERVER ERROR";

    private Response problem(Response.Status status, String type, String title, String detail, UriInfo uriInfo) {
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
        return problem(Response.Status.NOT_FOUND, TYPE_NOT_FOUND, "Merchant Not Found", e.getMessage(), uriInfo);
    }

    @ServerExceptionMapper
    public Response handleDuplicate(DuplicateMerchantException e, UriInfo uriInfo) {
        return problem(Response.Status.CONFLICT, TYPE_CONFLICT, "Conflict", e.getMessage(), uriInfo);
    }

    @ServerExceptionMapper
    public Response handleConflictState(IllegalStateException e, UriInfo uriInfo) {
        return problem(Response.Status.CONFLICT, TYPE_CONFLICT, "Conflict", e.getMessage(), uriInfo);
    }

    @ServerExceptionMapper
    public Response handleOptimisticLock(OptimisticLockException e, UriInfo uriInfo) {
        return problem(Response.Status.CONFLICT, TYPE_CONFLICT, "Conflict",
                "Merchant was modified by another request. Please fetch the latest version and retry.", uriInfo);
    }

    @ServerExceptionMapper
    public Response handleBadRequest(IllegalArgumentException e, UriInfo uriInfo) {
        return problem(Response.Status.BAD_REQUEST, TYPE_BAD_REQUEST, "Bad Request", e.getMessage(), uriInfo);
    }

    @ServerExceptionMapper
    public Response handleJsonError(JsonProcessingException e, UriInfo uriInfo) {
        return problem(Response.Status.BAD_REQUEST, TYPE_BAD_REQUEST, "Bad Request",
                "Malformed JSON request or invalid field value", uriInfo);
    }

    @ServerExceptionMapper
    public Response handleWebApplicationException(WebApplicationException e, UriInfo uriInfo) {
        int statusCode = e.getResponse().getStatus();
        Response.Status status = Response.Status.fromStatusCode(statusCode);
        String title = (status != null) ? status.getReasonPhrase() : "Request Error";
        String type = (statusCode == 404) ? TYPE_NOT_FOUND : TYPE_BAD_REQUEST;
        return Response.status(statusCode)
                .type(PROBLEM_JSON)
                .entity(new ErrorResponse(title, statusCode, e.getMessage(), uriInfo.getRequestUri().getPath(), List.of()))
                .build();
    }

    @ServerExceptionMapper
    public Response handleGenericException(Exception e, UriInfo uriInfo) {
        LOG.errorf(e, "Unhandled exception on path %s", uriInfo.getRequestUri().getPath());
        return problem(Response.Status.INTERNAL_SERVER_ERROR, TYPE_INTERNAL, "Internal Server Error",
                "An unexpected error occurred. Please try again later.", uriInfo);
    }
}