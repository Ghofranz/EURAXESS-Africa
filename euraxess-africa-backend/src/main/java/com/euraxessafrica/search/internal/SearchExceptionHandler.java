package com.euraxessafrica.search.internal;

import com.euraxessafrica.auth.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
class SearchExceptionHandler {

    @ExceptionHandler(InvalidSearchSortException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError invalidSort(
            InvalidSearchSortException ex,
            HttpServletRequest request
    ) {
        return new ApiError(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                Map.of()
        );
    }
}
