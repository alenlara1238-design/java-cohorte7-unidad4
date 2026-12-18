package com.devsenior.gestion.mapper;

import org.springframework.stereotype.Component;

import com.devsenior.gestion.model.dto.ProductoRequest;
import com.devsenior.gestion.model.dto.ProductoResponse;
import com.devsenior.gestion.model.entity.Producto;

@Component
public class ProductoMapper {
    public Producto toEntity(ProductoRequest request){
        Producto producto = new Producto();
        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());

        return producto;
    }

    public ProductoResponse toResponse(Producto producto){
        ProductoResponse response = new ProductoResponse();

        response.setId(producto.getId());
        response.setNombre(producto.getNombre());
        response.setPrecio(producto.getPrecio());
        response.setStock(producto.getStock());

        return response;
    }
}
