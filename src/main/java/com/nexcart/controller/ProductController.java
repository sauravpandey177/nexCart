package com.nexcart.controller;

import com.nexcart.dto.requestDto.ProductRequestDto;
import com.nexcart.dto.responseDto.ProductResponseDto;
import com.nexcart.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/products")
    public ResponseEntity<Page<ProductResponseDto>> getAllProducts(Pageable pageable){

        Page<ProductResponseDto> allProducts = productService.getAllProducts(pageable);
        return ResponseEntity.ok(allProducts);
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ProductResponseDto> getProduct(@PathVariable Long id){
        ProductResponseDto productById = productService.getProductById(id);
        return ResponseEntity.ok(productById);
    }

    @PostMapping("/products")
    public ResponseEntity<ProductResponseDto> createProduct(
            @Valid  @RequestBody ProductRequestDto requestDto){
        ProductResponseDto responseDto = productService.createProduct(requestDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDto);
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<ProductResponseDto> updateProduct(
            @Valid
            @PathVariable Long id,
            @RequestBody  ProductRequestDto requestDto){

        ProductResponseDto responseDto = productService.updateProduct(id, requestDto);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);

    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id){
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();

    }

    @GetMapping("products/search")
    public ResponseEntity<Page<ProductResponseDto>> searchProducts(
            @RequestParam("keyword") String keyword,
            Pageable pageable){

        Page<ProductResponseDto> responseDtos = productService.searchProducts(keyword,pageable);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(responseDtos);


    }

}
