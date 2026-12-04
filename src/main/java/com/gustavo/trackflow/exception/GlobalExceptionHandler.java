package com.gustavo.trackflow.exception;

import com.gustavo.trackflow.dto.ErrorResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponseDTO handlerUnexpectedError() {
        var code = HttpStatus.INTERNAL_SERVER_ERROR.value();
        var message = "Unexpected error occurred on the server";
        return new ErrorResponseDTO(code, message, null);
    }
}
