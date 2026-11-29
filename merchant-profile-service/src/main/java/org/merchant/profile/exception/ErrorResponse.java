
package org.merchant.profile.exception;

import java.util.List;

public record ErrorResponse(
        String title,
        int status,
        String detail,
        String instance,
        List<ValidationError> errors
) {
    public record ValidationError(
            String field,
            String message
    ) {}
}