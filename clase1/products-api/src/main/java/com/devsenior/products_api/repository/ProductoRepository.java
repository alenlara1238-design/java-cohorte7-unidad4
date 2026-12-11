package com.devsenior.products_api.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.devsenior.products_api.model.Product;

@Repository
public class ProductoRepository {

    private final List<Product> products = new ArrayList<>();

    //obtener todos los productos
    public List<Product> findAll(){
        return this.products;
    }

    //Buscar un producto por su id
    public Optional<Product> findById(Long id){
        return products.stream()
                .filter(product -> product.getId().equals(id))
                .findFirst();
    }

    //Guardar un producto
    public Product save(Product product){
        products.add(product);

        return product;
    }

    //Actualizar producto
    public Product update(Long id, Product updatedProduct){

        //1. verificamos exisytencia del producto a editar
        Optional<Product> productoExistente = this.findById(id);

        if(productoExistente.isPresent()){
            Product product = productoExistente.get();

            product.setName(updatedProduct.getName());
            product.setPrice(updatedProduct.getPrice());

            return product;
        }
        return null;
    }

    //elimminar producto
    public boolean eliminarById(Long id){
        return products.removeIf(product -> product.getId().equals(id));
    }




}
