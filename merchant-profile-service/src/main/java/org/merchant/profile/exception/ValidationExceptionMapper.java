
package org.merchant.profile.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.Comparator;
import java.util.List;

public class ValidationExceptionMapper {

    private static final String PROBLEM_JSON = "application/problem+json";

    private String extractFieldName(ConstraintViolation<?> violation) {
        String path = violation.getPropertyPath().toString();
        int lastDot = path.lastIndexOf('.');
        return (lastDot >= 0 && lastDot < path.length() - 1)
                ? path.substring(lastDot + 1)
                : path;
    }

    @ServerExceptionMapper
    public Response handleValidationException(ConstraintViolationException e, UriInfo uriInfo) {
        List<ErrorResponse.ValidationError> errors = e.getConstraintViolations().stream()
                .map(v -> new ErrorResponse.ValidationError(extractFieldName(v), v.getMessage()))
                .sorted(Comparator.comparing(ErrorResponse.ValidationError::field))
                .toList();

        ErrorResponse body = new ErrorResponse(
                "Validation Failed",
                Response.Status.BAD_REQUEST.getStatusCode(),
                "One or more request fields failed validation",
                uriInfo.getRequestUri().getPath(),
                errors
        );

        return Response.status(Response.Status.BAD_REQUEST)
                .type(PROBLEM_JSON)
                .entity(body)
                .build();
    }
}