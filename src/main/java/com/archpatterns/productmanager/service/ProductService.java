package com.archpatterns.productmanager.service;

import com.archpatterns.productmanager.dto.DataQueue;
import com.archpatterns.productmanager.dto.ErrorDto;
import com.archpatterns.productmanager.dto.Listdata;
import com.archpatterns.productmanager.dto.ProductRequest;
import com.archpatterns.productmanager.exceptions.ProductManagerException;
import com.archpatterns.productmanager.model.Product;
import com.archpatterns.productmanager.model.User;
import com.archpatterns.productmanager.repository.ProductRepository;
import com.archpatterns.productmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static com.archpatterns.productmanager.utils.Util.*;
import static java.util.Objects.nonNull;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public List<Product> productList() {
        var list = productRepository.findAll();
        if (list.isEmpty()) {
            throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("No existen productos a mostrar").build());
        }
        return list;
    }

    public Product productFindById(Long id) {
        var result = productRepository.findById(id);
        if (result.isPresent()) {
            return result.get();
        } else {
            throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("El id no pertenece a un producto valido").build());
        }
    }

    public List<Product> searchProduct(String propId, String propName) {
        validFieldProduct(propId, propName);
        List<Product> listProd = switch (propId) {
            case "1" -> productRepository.findAllByNameContainingIgnoreCase(propName);
            case "2" -> productRepository.findAllByDescriptionContainingIgnoreCase(propName);
            case "3" -> productRepository.findAllByCategoryContainingIgnoreCase(propName);
            default -> throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("El id de property es valido, debe elegir un numero entre 1 y 3").build());
        };
        if (nonNull(listProd) && !listProd.isEmpty()) {
            return listProd;
        } else {
            throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("No se encontro ningun producto con las especificaciones indicadas").build());
        }
    }

    public Product createProduct(ProductRequest request, Long userId, String token) {
        try {
            validProductReq(request);
            var productBuilder = Product.builder()
                    .name(request.getNombre())
                    .description(request.getDescripcion())
                    .category(request.getCategoria())
                    .unitaryPrice(request.getPrecio())
                    .stock(request.getCantidad());
            if (nonNull(userId)) {
                productBuilder.user(searchUser(userId));
            } else {
                var email = jwtService.extractEmail(token.substring(7));
                productBuilder.user(searchUserByEmail(email));
            }
            return productRepository.saveAndFlush(productBuilder.build());
        } catch (ProductManagerException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public Product modifyProduct(Long id, ProductRequest request) {
        isPresentId(id);
        var prod = productFindById(id);
        modifyProduct(prod, request);
        return productRepository.saveAndFlush(prod);
    }

    private static void modifyProduct(Product prod, ProductRequest request) {
        Optional.ofNullable(request.getNombre()).ifPresent(prod::setName);
        Optional.ofNullable(request.getCantidad()).ifPresent(prod::setStock);
        Optional.ofNullable(request.getPrecio()).ifPresent(prod::setUnitaryPrice);
        Optional.ofNullable(request.getDescripcion()).ifPresent(prod::setDescription);
        Optional.ofNullable(request.getCategoria()).ifPresent(prod::setCategory);
    }

    @Transactional
    public String deleteProduct(Long id, Long sellerId) {
        try {
            isPresentId(id);
            var prod = productFindById(id);
            if (nonNull(sellerId)) {
                var user = searchUser(sellerId);
                if (!user.equals(prod.getUser())) {
                    throw new ProductManagerException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                            .message("No es posible eliminar el producto porque pertenence a otro usuario").build());
                }
            }
            productRepository.delete(prod);
            productRepository.flush();
            return String.format("%s, %s", prod.getName(), prod.getDescription());
        } catch (ProductManagerException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    private User searchUser(Long id) {
        var userOptional = userRepository.findById(id);
        if (userOptional.isPresent()) {
            return userOptional.get();
        } else {
            throw new UsernameNotFoundException("Usuario no encontrado");
        }
    }

    private User searchUserByEmail(String email) {
        var userOptional = userRepository.findByEmail(email);
        if (userOptional.isPresent()) {
            return userOptional.get();
        } else {
            throw new UsernameNotFoundException("Usuario no encontrado");
        }
    }

    private Product actualizarStock(Long id, Integer cant) {
        isPresentId(id);
        try {
            var prod = productFindById(id);
            prod.setStock(prod.getStock() + cant);
            return productRepository.saveAndFlush(prod);
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public Product sagaDevolucionProd(Integer cant, Long id) {
        return actualizarStock(id, cant);
    }

    public Product comprarProd(Integer cant, Long id) {
        return actualizarStock(id, -cant);
    }

    public Boolean siHayStockComprar(Listdata list) {
        var listProd = productRepository.findAllById(list.getListData().stream().map(DataQueue::getProdId).toList());
        var hayStock = listProd.stream().allMatch(p -> hayStockProd(p,list));
        if (hayStock) {
            listProd.forEach(p -> {
                var data = findData(p,list);
                comprarProd(data.getQuantity(), data.getProdId());
                data.setSellerId(p.getUser().getId());
                data.setPriceTotal(p.getUnitaryPrice() * data.getQuantity());
            });
            return true;
        }
        return false;
    }

    private static DataQueue findData(Product prod, Listdata list) {
        return list.getListData().stream().filter(d -> d.getProdId().equals(prod.getId())).findFirst().orElse(null);
    }

    private static Boolean hayStockProd(Product prod, Listdata list) {
        var data = findData(prod, list);
        if (nonNull(data)) {
            if ((prod.getStock() - data.getQuantity()) >= 0) {
                return true;
            }
        }
        return false;
    }
}
