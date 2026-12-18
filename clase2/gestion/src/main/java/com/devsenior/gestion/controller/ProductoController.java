package com.devsenior.gestion.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.service.annotation.GetExchange;

import com.devsenior.gestion.model.dto.ProductoRequest;
import com.devsenior.gestion.model.dto.ProductoResponse;
import com.devsenior.gestion.model.entity.Producto;
import com.devsenior.gestion.service.ProductoService;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    private final ProductoService service;

    public ProductoController(ProductoService service){
        this.service = service;
    }

    @GetMapping
    public List<Producto> listarProductos(){
        return this.service.listarProductos();
    }

    @PostMapping
    public Producto guardarProducto(@RequestBody Producto producto){
        return this.service.guardarProducto(producto);
    }

    /*
    descomentar una vez creado el metodo correspondiente en service
    @GetMapping("/{id}")
    public Producto buscarPorId(@PathVariable long id){
        return this.service.buscarPorId(id);
    }*/

    @PostMapping("/dto")
    public ProductoResponse guardarProductoConDto(@RequestBody ProductoRequest request){
        return this.service.guardarProductoConMapper(request);
    }

    @PutMapping("/{id}")
    public Producto actualizarProducto(
        @PathVariable Long id,
        @RequestBody Producto producto
    ){
        return this.service.actualizarProducto(id, producto);
    }

    @DeleteMapping("/{id}")
    public void eliminarProducto(@PathVariable Long id){
        this.service.eliminarProducto(id);
    }

}
