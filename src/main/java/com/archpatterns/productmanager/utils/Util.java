package com.archpatterns.productmanager.utils;

import com.archpatterns.productmanager.dto.*;
import com.archpatterns.productmanager.exceptions.ProductManagerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import static java.util.Objects.isNull;

@Slf4j
public class Util {

    public static ProductManagerException genericError(Exception ex) {
        log.error("Se produjo el siguiente error: {}", ex.getMessage());
        return new ProductManagerException(ErrorDto.builder()
                .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Se produjo un error inesperado en la ejecucion del proceso")
                .detail(ex.getMessage())
                .localizedException(ex.getClass().getName() + ":" + ex.getCause())
                .build());
    }

    public static void isPresentId(Long id) {
        if (isNull(id)) {
            throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("El id es un valor obligatorio").build());
        }
    }

    public static void validFieldProduct(String propId, String propName) {
        if (isNull(propId)) {
            throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("El campo property_id es obligatorio").build());
        }
        if (isNull(propName)) {
            throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("El campo prop_name es obligatorio").build());
        }
    }

    public static void validProductReq(ProductRequest req) {
        if (isNull(req.getCantidad())) {
            throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("El campo cantidad es obligatorio").build());
        }
        if (isNull(req.getCategoria())) {
            throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("El campo categoria es obligatorio").build());
        }
        if (isNull(req.getDescripcion())) {
            throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("El campo descripcion es obligatorio").build());
        }
        if (isNull(req.getPrecio())) {
            throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("El campo precio es obligatorio").build());
        }
        if (isNull(req.getNombre())) {
            throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("El campo nombre es obligatorio").build());
        }
    }
}
