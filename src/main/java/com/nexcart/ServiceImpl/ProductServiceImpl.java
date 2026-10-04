package com.nexcart.ServiceImpl;

import com.nexcart.dto.requestDto.ProductRequestDto;
import com.nexcart.dto.responseDto.ProductResponseDto;
import com.nexcart.entity.Category;
import com.nexcart.entity.Product;
import com.nexcart.exception.CategoryNotFoundException;
import com.nexcart.exception.ProductNotFoundException;
import com.nexcart.repository.CategoryRepository;
import com.nexcart.repository.ProductRepository;
import com.nexcart.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;
    private final CategoryRepository categoryRepository;




    @Override
    public ProductResponseDto createProduct(ProductRequestDto productRequestDto) {

        Category category = categoryRepository
                .findById(productRequestDto.getCategoryId())
                .orElseThrow(() -> new CategoryNotFoundException(
                        "category not found with id: "
                                + productRequestDto.getCategoryId()
                ));

        // DTO -> Entity
        Product product = modelMapper.map(productRequestDto, Product.class);

        product.setCategory(category);

        System.out.println("PRODUCT ID BEFORE SAVE = " + product.getId());

        Product savedProduct = productRepository.save(product);

        // Entity -> DTO
        ProductResponseDto responseDto =
                modelMapper.map(savedProduct, ProductResponseDto.class);

        responseDto.setCategoryId(
                savedProduct.getCategory().getId()
        );

        return responseDto;
    }

    @Override
    public ProductResponseDto getProductById(Long id) {
        Product product  = productRepository.findById(id).orElseThrow(
                ()-> new ProductNotFoundException("product not found with id: "+id)
        );

        ProductResponseDto responseDto = modelMapper.map(product, ProductResponseDto.class);
        return responseDto;


    }

    @Override
    public Page<ProductResponseDto> getAllProducts(Pageable pageable) {

        Page<Product> productPage =
                productRepository.findAll(pageable);

        return productPage.map(
                product -> modelMapper.map(
                        product,
                        ProductResponseDto.class)
        );
    }

    @Override
    public ProductResponseDto updateProduct(Long id, ProductRequestDto productRequestDto) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found with id: " + id));

        // DTO → Existing Product
        modelMapper.map(productRequestDto, product);

        // Update in database
        Product savedProduct = productRepository.save(product);

        // Entity → Response DTO
        return modelMapper.map(savedProduct, ProductResponseDto.class);
    }

    @Override
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id).orElseThrow(
                () -> new ProductNotFoundException("product not found with id: " + id)
        );

        productRepository.delete(product);
    }

    @Override
    public Page<ProductResponseDto> searchProducts(String keyword, Pageable pageable) {
        Page<Product> productPage = productRepository.findByNameContainingIgnoreCase(keyword, pageable);

        return productPage.map(product -> modelMapper.map(product, ProductResponseDto.class));
    }




}
