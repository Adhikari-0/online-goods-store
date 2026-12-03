package com.store.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.catalog.entity.ProductImage;

import java.util.List;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findAllByProductIdOrderBySortOrderAsc(Long productId);

    void deleteAllByProductId(Long productId);
}