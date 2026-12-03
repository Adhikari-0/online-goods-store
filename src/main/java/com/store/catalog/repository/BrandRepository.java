package com.store.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.catalog.entity.Brand;

import java.util.List;
import java.util.Optional;

public interface BrandRepository extends JpaRepository<Brand, Long> {

    Optional<Brand> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Brand> findAllByActiveTrue();
}