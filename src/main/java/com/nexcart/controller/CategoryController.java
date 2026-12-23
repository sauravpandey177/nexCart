package com.nexcart.controller;

import com.nexcart.dto.requestDto.CategoryRequestDto;
import com.nexcart.dto.responseDto.CategoryResponseDto;
import com.nexcart.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class CategoryController {

    private final CategoryService categoryService;

    // CREATE CATEGORY
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/categories")
    public ResponseEntity<CategoryResponseDto> createCategory(
            @Valid @RequestBody CategoryRequestDto categoryRequestDto) {

        CategoryResponseDto responseDto =
                categoryService.createCategory(categoryRequestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDto);
    }

    // GET CATEGORY BY ID
    @GetMapping("/categories/{id}")
    public ResponseEntity<CategoryResponseDto> getCategoryById(
            @PathVariable Long id) {

        CategoryResponseDto responseDto =
                categoryService.getCategoryById(id);

        return ResponseEntity.ok(responseDto);
    }

    // GET ALL CATEGORIES
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponseDto>> getAllCategories() {

        List<CategoryResponseDto> responseDto =
                categoryService.getAllCategories();

        return ResponseEntity.ok(responseDto);
    }

    // UPDATE CATEGORY
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/categories/{id}")
    public ResponseEntity<CategoryResponseDto> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequestDto categoryRequestDto) {

        CategoryResponseDto responseDto =
                categoryService.updateCategory(id, categoryRequestDto);

        return ResponseEntity.ok(responseDto);
    }

    // DELETE CATEGORY
    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long id) {

        categoryService.deleteCategory(id);

        return ResponseEntity.noContent().build();
    }
}
