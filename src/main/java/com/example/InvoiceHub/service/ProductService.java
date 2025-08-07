package com.example.InvoiceHub.service;

import com.example.InvoiceHub.Repository.ProductRepository;
import com.example.InvoiceHub.dto.ProductResponse;
import com.example.InvoiceHub.entity.Product;
import com.example.InvoiceHub.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<ProductResponse> getAllActiveProducts(User user) {
        return productRepository.findByUserAndActiveOrderByNameAsc(user, true)
                .stream()
                .map(ProductResponse::from)
                .collect(Collectors.toList());
    }

    public Page<ProductResponse> getAllProductsPaginated(User user, Pageable pageable) {
        return productRepository.findByUser(user, pageable)
                .map(ProductResponse::from);
    }

    public Page<ProductResponse> getActiveProductsPaginated(User user, Boolean active, Pageable pageable) {
        return productRepository.findByUserAndActive(user, active, pageable)
                .map(ProductResponse::from);
    }

    public Page<ProductResponse> searchProducts(User user, Boolean active, String searchTerm, Pageable pageable) {
        return productRepository.findByUserAndActiveAndSearchTerm(user, active, searchTerm, pageable)
                .map(ProductResponse::from);
    }

    public Optional<ProductResponse> getProductById(Long id, User user) {
        return productRepository.findByIdAndUser(id, user)
                .map(ProductResponse::from);
    }

    public ProductResponse createProduct(Product product, User user) {
        product.setUser(user);
        product.setActive(true);
        Product savedProduct = productRepository.save(product);
        return ProductResponse.from(savedProduct);
    }

    public ProductResponse updateProduct(Long id, Product productDetails, User user) {
        Product product = productRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setUnitPrice(productDetails.getUnitPrice());
        product.setType(productDetails.getType());
        product.setUnit(productDetails.getUnit());
        product.setActive(productDetails.getActive());

        Product updatedProduct = productRepository.save(product);
        return ProductResponse.from(updatedProduct);
    }

    public void deleteProduct(Long id, User user) {
        Product product = productRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        if (product.getInvoiceItems() != null && !product.getInvoiceItems().isEmpty()) {
            product.setActive(false);
            productRepository.save(product);
        } else {
            productRepository.delete(product);
        }
    }

    public void toggleProductStatus(Long id, User user) {
        Product product = productRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        product.setActive(!product.getActive());
        productRepository.save(product);
    }
}
