package com.archpatterns.productmanager.repository;

import com.archpatterns.productmanager.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByNameContainingIgnoreCase(String name);

    List<Product> findAllByDescriptionContainingIgnoreCase(String description);

    List<Product> findAllByCategoryContainingIgnoreCase(String category);
}
