# product-manager

### Esta app es la encargada de administrar los productos de la aplicacion.
### Posee integracion con RabbitMQ orientada a eventos, aplica el patron de diseño saga para compensar errores.

## Funcionalidades

> GET /product-manager/api/products/{product_id} Servicio que retorna un producto

> PUT /product-manager/api/products/{product_id} Servicio para la modificacion de un producto

> DELETE /product-manager/api/products/{product_id} Servicio para la eliminacion de un producto

> PUT /product-manager/api/products/saga/{product_id}/{cant} Servicio para la modificacion del stock de un producto devolucion

> PUT /product-manager/api/products/compra/{product_id}/{cant} Servicio para la modificacion del stock de un producto compra

> GET /product-manager/api/products Servicio que retorna todos los productos en el sistema

> POST /product-manager/api/products Servicio para la gestion de alta de un producto

> POST /product-manager/api/products/{seller_id}/products Servicio para la gestion de alta de un producto

> GET /product-manager/api/products/findBy{property_id} Servicio que retorna un producto mediante una busqueda por propiedad

> DELETE /product-manager/api/products/{seller_id}/products/{product_id} Servicio para la eliminacion de un producto

---

## Endpoints y ejemplos

> Algunos endpoints pueden requerir autenticación mediante JWT y validación de permisos.

> Detalles sobre los pedidos y respuestas a estos endpoints se pueden ver mediante [Swagger-UI](http://localhost:8082/swagger-ui/index.html#/), con el microservicio en ejecución.

> Si se ejecuta con el docker-compose de la entrega este microservicio usa el puerto 8083

# Todos los ejemplos de funcionalidad se encuentran en el de colecciones json

## Diagrama hexagonal

![Diagrama hexagonal de product-manager](docs/Modelo-Market-DDD-Microservicios-Product.drawio.png)

---


## Tecnologías

- Java 17
- Spring Boot
- Spring Data JPA
- Spring Boot Security
- RabbitMQ
- Checkstyle
- h2database
- Logback
- Lombok
- Maven
- Docker