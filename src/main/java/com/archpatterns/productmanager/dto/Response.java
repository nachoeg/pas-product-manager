package com.archpatterns.productmanager.dto;

public record Response<T>(String mensaje, T data) {
}
