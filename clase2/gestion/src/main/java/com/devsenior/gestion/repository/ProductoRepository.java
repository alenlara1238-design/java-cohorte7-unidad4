package com.devsenior.gestion.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devsenior.gestion.model.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long>{

}
