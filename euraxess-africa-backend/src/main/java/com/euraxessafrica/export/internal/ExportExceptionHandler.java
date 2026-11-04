package com.euraxessafrica.export.internal;

import com.euraxessafrica.auth.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
class ExportExceptionHandler {

    @ExceptionHandler({
            InvalidExportSortException.class,
            ExportLimitExceededException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError badRequest(
            RuntimeException ex,
            HttpServletRequest request
    ) {
        return error(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    @ExceptionHandler(ExportNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ApiError notFound(
            ExportNotFoundException ex,
            HttpServletRequest request
    ) {
        return error(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    private ApiError error(
            HttpStatus status,
            String message,
            String path
    ) {
        return new ApiError(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                Map.of()
        );
    }
}
