package com.ex02.service;

import com.ex02.entity.Product;
import com.ex02.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ProductServiceTest {
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);

        productService = new ProductService(productRepository);
    }

    @Test
    void updateStock_shouldIncreaseStock_whenProductExists() {
        Product product = new Product("P001", 10);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        int result = productService.updateStock("P001", 5);

        assertThat(result).isEqualTo(15);

        assertThat(product.getStockQuantity())
                .isEqualTo(15);

        verify(productRepository).findById("P001");

        verify(productRepository).save(product);
    }

    @Test
    void updateStock_shouldDecreaseStock_whenStockEnough() {
        Product product = new Product("P002", 20);
        when(productRepository.findById("P002"))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        int result = productService.updateStock("P002", -7);

        assertThat(result).isEqualTo(13);

        assertThat(product.getStockQuantity())
                .isEqualTo(13);

        verify(productRepository).save(product);
    }

    @Test
    void updateStock_shouldThrowException_whenStockNegative() {
        Product product = new Product("P003", 10);

        when(productRepository.findById("P003"))
                .thenReturn(Optional.of(product));

        assertThatThrownBy(() ->
                productService.updateStock("P003", -15)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Resulting stock would be negative");

        verify(productRepository, never())
                .save(any(Product.class));
    }

    @Test
    void updateStock_shouldThrowException_whenProductNotFound() {
        when(productRepository.findById("P404"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                productService.updateStock("P404", 5)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: P404");

        verify(productRepository, never())
                .save(any(Product.class));
    }

    @Test
    void updateStock_shouldSaveUpdatedProduct() {
        Product product = new Product("P005", 30);

        when(productRepository.findById("P005"))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        productService.updateStock("P005", -10);

        ArgumentCaptor<Product> captor =
                ArgumentCaptor.forClass(Product.class);

        verify(productRepository)
                .save(captor.capture());

        Product savedProduct = captor.getValue();

        assertThat(savedProduct.getStockQuantity())
                .isEqualTo(20);
    }
}