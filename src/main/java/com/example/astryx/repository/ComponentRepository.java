package com.example.astryx.repository;

import com.example.astryx.entity.Component;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComponentRepository extends JpaRepository<Component, Long> {

    List<Component> findByCategory(String category);

    List<Component> findByCategoryAndSocketType(String category, String socketType);

    List<Component> findByCategoryAndRamType(String category, String ramType);
}