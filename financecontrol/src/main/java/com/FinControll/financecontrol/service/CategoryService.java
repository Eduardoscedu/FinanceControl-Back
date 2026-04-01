package com.FinControll.financecontrol.service;

import com.FinControll.financecontrol.dto.CategoryRequestDTO;
import com.FinControll.financecontrol.dto.CategoryResponseDTO;
import com.FinControll.financecontrol.entity.Category;
import com.FinControll.financecontrol.exception.BusinessException;
import com.FinControll.financecontrol.exception.ResourceNotFoundException;
import com.FinControll.financecontrol.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public CategoryResponseDTO create(CategoryRequestDTO request) {
        categoryRepository.findByName(request.getName()).ifPresent(category -> {
            throw new BusinessException("Categoria já cadastrada");
        });

        Category category = new Category();
        category.setName(request.getName());
        category.setType(request.getType());

        Category savedCategory = categoryRepository.save(category);

        return new CategoryResponseDTO(
                savedCategory.getId(),
                savedCategory.getName(),
                savedCategory.getType()
        );
    }

    public List<CategoryResponseDTO> findAll() {
        return categoryRepository.findAll()
                .stream()
                .map(category -> new CategoryResponseDTO(
                        category.getId(),
                        category.getName(),
                        category.getType()
                ))
                .toList();
    }

    public CategoryResponseDTO findById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                category.getType()
        );
    }

    public CategoryResponseDTO update(Long id, CategoryRequestDTO request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        categoryRepository.findByName(request.getName()).ifPresent(existingCategory -> {
            if (!existingCategory.getId().equals(id)) {
                throw new BusinessException("Já existe uma categoria com esse nome");
            }
        });

        category.setName(request.getName());
        category.setType(request.getType());

        Category updatedCategory = categoryRepository.save(category);

        return new CategoryResponseDTO(
                updatedCategory.getId(),
                updatedCategory.getName(),
                updatedCategory.getType()
        );
    }

    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Categoria não encontrada");
        }

        categoryRepository.deleteById(id);
    }
}