package com.FinControll.financecontrol.controller;

import com.FinControll.financecontrol.dto.CategoryRequestDTO;
import com.FinControll.financecontrol.dto.CategoryResponseDTO;
import com.FinControll.financecontrol.service.CategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@Tag(name = "Categories", description = "Gerenciamento de categorias do usuário")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponseDTO create(Authentication authentication,
                                      @Valid @RequestBody CategoryRequestDTO request) {
        return categoryService.create(authentication.getName(), request);
    }

    @GetMapping
    public List<CategoryResponseDTO> findAll(Authentication authentication) {
        return categoryService.findAll(authentication.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication,
                       @PathVariable Long id) {
        categoryService.delete(authentication.getName(), id);
    }
}