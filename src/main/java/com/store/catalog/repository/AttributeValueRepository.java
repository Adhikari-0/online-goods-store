package com.store.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.catalog.entity.AttributeValue;

import java.util.List;

public interface AttributeValueRepository extends JpaRepository<AttributeValue, Long> {

    List<AttributeValue> findAllByAttributeIdOrderBySortOrderAsc(Long attributeId);
}