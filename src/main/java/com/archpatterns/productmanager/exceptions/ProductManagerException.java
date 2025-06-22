package com.archpatterns.productmanager.exceptions;

import com.archpatterns.productmanager.dto.ErrorDto;
import lombok.Getter;

@Getter
public class ProductManagerException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final transient ErrorDto error;

    public ProductManagerException(ErrorDto error) {
        this.error = error;
    }
}
