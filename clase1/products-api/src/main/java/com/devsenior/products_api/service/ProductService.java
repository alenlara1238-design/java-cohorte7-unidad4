package com.devsenior.products_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.devsenior.products_api.model.Product;
import com.devsenior.products_api.repository.ProductoRepository;

@Service
public class ProductService {

        private final ProductoRepository repo;

        public ProductService(ProductoRepository repo){
            this.repo = repo;
        }

        //obtener todos los productos
        public List<Product> findAll(){
            return this.repo.findAll();
        }

        //buscar por id
        public Product findById(Long id){
            return this.repo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Producto no encontado"));
        }

        //crear producto
        public Product save(Product product){
            return this.repo.save(product);
        }

        //actualizar un producto
        public Product update(Long id, Product updatedProduct){
            this.findById(id);

            return this.repo.update(id, updatedProduct);

        }


        public void eliminar(Long id){
            findById(id);

            this.repo.eliminarById(id);
        }


}
