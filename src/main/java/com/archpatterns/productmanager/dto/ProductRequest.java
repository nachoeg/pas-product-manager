package com.archpatterns.productmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequest {
    private String nombre;
    private String descripcion;
    private String categoria;
    private Integer cantidad;
    private Double precio;
}
