package com.store.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.catalog.entity.Attribute;

import java.util.Optional;

public interface AttributeRepository extends JpaRepository<Attribute, Long> {

    Optional<Attribute> findByCode(String code);

    boolean existsByCode(String code);
}