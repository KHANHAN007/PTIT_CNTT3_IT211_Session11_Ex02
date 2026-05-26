package com.ex02.repository;

import com.ex02.entity.Product;

import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(String id);

    Product save(Product product);
}