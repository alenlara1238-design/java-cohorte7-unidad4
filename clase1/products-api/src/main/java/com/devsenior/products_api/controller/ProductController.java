package com.devsenior.products_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.devsenior.products_api.model.Product;
import com.devsenior.products_api.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service){
        this.service = service;
    }

    //GET: obtener todos los productos
    @GetMapping
    public List<Product> findAll(){
        return this.service.findAll();
    }


    // GET: obtener un producto por ID
    @GetMapping("/{id}")
    public Product findById(@PathVariable Long id){
        return this.service.findById(id);
    }

    //POST: crear producto
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product save(@RequestBody Product product){
        return this.service.save(product);
    }

    @PutMapping("/{id}")
    public Product update(
        @PathVariable Long id,
        @RequestBody Product updatedProduct
    ){
        return this.service.update(id, updatedProduct);
    }


    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id){
        this.service.eliminar(id);
    }




}


