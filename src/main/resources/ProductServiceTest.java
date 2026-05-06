package org.example.ecommerce.product;
import org.example.ecommerce.common.exception.ResourceNotFoundException;
import org.example.ecommerce.product.dto.ProductRequest;
import org.example.ecommerce.product.dto.ProductResponse;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock ProductRepository productRepository;
    @Mock CategoryRepository categoryRepository;
    @InjectMocks ProductService productService;

    private Category category() {
        return Category.builder().id(1L).name("Electronics").slug("electronics").build();
    }

    private Product product() {
        return Product.builder()
                .id(1L).name("Laptop").price(new BigDecimal("999.99"))
                .stockQuantity(10).active(true).category(category())
                .build();
    }

    @Test
    void getAllProducts_returnsMappedPage() {
        Page<Product> page = new PageImpl<>(List.of(product()));
        when(productRepository.findByActiveTrue(any(Pageable.class))).thenReturn(page);

        Page<ProductResponse> result = productService.getAllProducts(0, 10, "name");

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Laptop");
    }

    @Test
    void getById_notFound_throws() {
        when(productRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_withValidData_savesProduct() {
        ProductRequest req = new ProductRequest();
        req.setName("Laptop"); req.setPrice(new BigDecimal("999.99"));
        req.setStockQuantity(10); req.setCategoryId(1L);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category()));
        when(productRepository.save(any(Product.class))).thenReturn(product());

        ProductResponse result = productService.create(req);

        assertThat(result.getName()).isEqualTo("Laptop");
        verify(productRepository).save(any(Product.class));
    }
}