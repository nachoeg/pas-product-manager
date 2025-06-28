package com.archpatterns.productmanager.controller;

import com.archpatterns.productmanager.dto.*;
import com.archpatterns.productmanager.exceptions.ProductManagerException;
import com.archpatterns.productmanager.model.Product;
import com.archpatterns.productmanager.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("product-manager/api/products")
@Tag(name = "Producto")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "Servicio que retorna todos los productos en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Product>> productList() throws ProductManagerException {
        return ResponseEntity.ok(productService.productList());
    }

    @Operation(summary = "Servicio que retorna un producto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping(path = "/{product_id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Product> productFindById(@PathVariable(required = false, name = "product_id") Long id) throws ProductManagerException {
        return ResponseEntity.ok(productService.productFindById(id));
    }

    @Operation(summary = "Servicio que retorna un producto mediante una busqueda por propiedad")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping(path = "/findBy{property_id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Product>> productSearch(@PathVariable(required = false, name = "property_id") String propId,
                                                       @RequestParam(required = false, name = "prop_name") String propName)
            throws ProductManagerException {
        return ResponseEntity.ok(productService.searchProduct(propId, propName));
    }

    @Operation(summary = "Servicio para la gestion de alta de un producto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response<Product>> createProduct(@RequestBody(required = false) ProductRequest request,
                                                           @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {
        return ResponseEntity.ok(new Response<>("producto creado correctamente",
                productService.createProduct(request, null, token)));
    }

    @Operation(summary = "Servicio para la gestion de alta de un producto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping(path = "/{seller_id}/products", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response<Product>> createProductWithUser(@PathVariable(required = false, name = "seller_id") Long sellerId,
                                                                   @RequestBody(required = false) ProductRequest request) {
        return ResponseEntity.ok(new Response<>("producto creado correctamente",
                productService.createProduct(request, sellerId, null)));
    }

    @Operation(summary = "Servicio para la modificacion de un producto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @PutMapping(path = "/{product_id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response<Product>> modifyProduct(@PathVariable(required = false, name = "product_id") Long id,
                                                           @RequestBody(required = false) ProductRequest request) {
        return ResponseEntity.ok(new Response<>("producto editado correctamente",
                productService.modifyProduct(id, request)));
    }

    @Operation(summary = "Servicio para la eliminacion de un producto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @DeleteMapping(path = "/{product_id}")
    public ResponseEntity<Response<String>> deleteProduct(@PathVariable(required = false, name = "product_id") Long id) {
        return ResponseEntity.ok(new Response<>("producto eliminado", productService.deleteProduct(id, null)));
    }

    @Operation(summary = "Servicio para la eliminacion de un producto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @DeleteMapping(path = "/{seller_id}/products/{product_id}")
    public ResponseEntity<Response<String>> deleteProductWithSellerId(@PathVariable(required = false, name = "product_id") Long id,
                                                                      @PathVariable(required = false, name = "seller_id") Long sellerId) {
        return ResponseEntity.ok(new Response<>("producto eliminado", productService.deleteProduct(id, sellerId)));
    }

    @Operation(summary = "Servicio para la modificacion del stock de un producto compra")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @PutMapping(path = "/compra/{product_id}/{cant}")
    public ResponseEntity<Response<Product>> comprarProd(@PathVariable(required = false, name = "product_id") Long id,
                                                         @PathVariable(required = false, name = "cant") Integer cant) {
        return ResponseEntity.ok(new Response<>("stock del producto modificado correctamente",
                productService.comprarProd(cant, id)));
    }

    @Operation(summary = "Servicio para la modificacion del stock de un producto devolucion")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @PutMapping(path = "/saga/{product_id}/{cant}")
    public ResponseEntity<Response<Product>> sagaDevolucionProd(@PathVariable(required = false, name = "product_id") Long id,
                                                                @PathVariable(required = false, name = "cant") Integer cant) {
        return ResponseEntity.ok(new Response<>("stock del producto modificado correctamente",
                productService.sagaDevolucionProd(cant, id)));
    }
}
