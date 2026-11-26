package com.taller.ordenes.repository;

import com.taller.ordenes.entity.CategoriaServicio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<CategoriaServicio, Long> {
}
