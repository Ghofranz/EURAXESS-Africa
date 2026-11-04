package com.euraxessafrica.contact.internal;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
class ContactExceptionHandler {

    @ExceptionHandler(ContactNotFoundException.class)
    ProblemDetail contactNotFound(ContactNotFoundException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problem.setTitle("Contact not found");
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
