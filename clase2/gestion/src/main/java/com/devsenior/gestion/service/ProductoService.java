package com.devsenior.gestion.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.devsenior.gestion.mapper.ProductoMapper;
import com.devsenior.gestion.model.dto.ProductoRequest;
import com.devsenior.gestion.model.dto.ProductoResponse;
import com.devsenior.gestion.model.entity.Producto;
import com.devsenior.gestion.repository.ProductoRepository;


@Service
public class ProductoService {
    private final ProductoRepository repo;

    private  final ProductoMapper mapper;

    public ProductoService(ProductoRepository repo, ProductoMapper mapper){
        this.repo = repo;
        this.mapper = mapper;
    }

    public List<Producto> listarProductos(){
        return this.repo.findAll();
    }

    // TODO: implementar el consultar por id

    
    public Producto guardarProducto(Producto producto){
        return repo.save(producto);
    }

    public ProductoResponse guardarProductoConMapper(ProductoRequest request){
        Producto producto = this.mapper.toEntity(request);
        Producto productoGuardado = repo.save(producto);
        return this.mapper.toResponse(productoGuardado);

    }

    public Producto actualizarProducto(Long id, Producto producto){
        Producto productoExistente = this.repo.findById(id).orElse(null);

        if(productoExistente == null){
            return null;
        }

        productoExistente.setNombre(producto.getNombre());
        productoExistente.setDescripcion(producto.getDescripcion());
        productoExistente.setPrecio(producto.getPrecio());
        productoExistente.setStock(producto.getStock());

        return this.repo.save(productoExistente);
    }

    public void eliminarProducto(Long id){
        this.repo.deleteById(id);
    }
    
    
}
