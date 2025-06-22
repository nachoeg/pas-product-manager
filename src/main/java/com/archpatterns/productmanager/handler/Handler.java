package com.archpatterns.productmanager.handler;

import com.archpatterns.productmanager.dto.ErrorDto;
import com.archpatterns.productmanager.exceptions.ProductManagerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class Handler {

    @ExceptionHandler(ProductManagerException.class)
    public ResponseEntity<ErrorDto> restClientError(ProductManagerException ex) {
        log.error("Handler Error: {} ", ex.getError().getMessage());
        return ResponseEntity.status(HttpStatus.valueOf(ex.getError().getCode())).body(ex.getError());
    }
}
