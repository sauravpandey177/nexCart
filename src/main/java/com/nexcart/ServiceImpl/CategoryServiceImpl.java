package com.nexcart.ServiceImpl;

import com.nexcart.dto.requestDto.CategoryRequestDto;
import com.nexcart.dto.responseDto.CategoryResponseDto;
import com.nexcart.entity.Category;
import com.nexcart.exception.CategoryNotFoundException;
import com.nexcart.repository.CategoryRepository;
import com.nexcart.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository  categoryRepository;
    private final ModelMapper modelMapper;

    @Override
    public CategoryResponseDto createCategory(CategoryRequestDto categoryRequestDto) {
        Category category = modelMapper.map(categoryRequestDto, Category.class);
        Category savedCategory = categoryRepository.save(category);
        CategoryResponseDto responseDto = modelMapper.map(savedCategory, CategoryResponseDto.class);
        return responseDto;

    }

    @Override
    public CategoryResponseDto getCategoryById(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(
                () -> new CategoryNotFoundException("category not found with id : " + id)
        );
        CategoryResponseDto responseDto = modelMapper.map(category, CategoryResponseDto.class);
        return responseDto;

    }

    @Override
    public List<CategoryResponseDto> getAllCategories() {
        List<Category> categoryList = categoryRepository.findAll();

        List<CategoryResponseDto> responseList = new ArrayList<>();
        for(Category c: categoryList){
            CategoryResponseDto responseDto = modelMapper.map(c, CategoryResponseDto.class);
            responseList.add(responseDto);
        }
        return responseList;
    }

//    @Override
//    public CategoryResponseDto updateCategory(Long id, CategoryRequestDto categoryRequestDto) {
//        Category category = categoryRepository.findById(id).orElseThrow(
//                () -> new CategoryNotFoundException("category not found with id : " + id)
//        );
//
//        Category mappedCategory = modelMapper.map(categoryRequestDto, category);
//        return modelMapper.map(mappedCategory, CategoryResponseDto.class);
//
//
//    }

    @Override
    public CategoryResponseDto updateCategory(Long id, CategoryRequestDto categoryRequestDto) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new CategoryNotFoundException(
                                "category not found with id : " + id)
                );

        modelMapper.map(categoryRequestDto, category);
        Category updatedCategory = categoryRepository.save(category);
        return modelMapper.map(updatedCategory, CategoryResponseDto.class);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(
                () -> new CategoryNotFoundException("category not found with id : " + id)
        );

        categoryRepository.delete(category);


    }
}
