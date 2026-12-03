package com.store.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.catalog.entity.VariantAttributeValue;

import java.util.List;

public interface VariantAttributeValueRepository extends JpaRepository<VariantAttributeValue, Long> {

    List<VariantAttributeValue> findAllByVariantId(Long variantId);

    void deleteAllByVariantId(Long variantId);
}