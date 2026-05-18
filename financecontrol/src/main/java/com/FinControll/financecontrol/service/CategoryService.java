package com.FinControll.financecontrol.service;

import com.FinControll.financecontrol.dto.CategoryRequestDTO;
import com.FinControll.financecontrol.dto.CategoryResponseDTO;
import com.FinControll.financecontrol.entity.Category;
import com.FinControll.financecontrol.entity.User;
import com.FinControll.financecontrol.exception.BusinessException;
import com.FinControll.financecontrol.exception.ResourceNotFoundException;
import com.FinControll.financecontrol.repository.CategoryRepository;
import com.FinControll.financecontrol.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public CategoryResponseDTO create(String email, CategoryRequestDTO request) {
        User user = getUserByEmail(email);

        String normalizedName = request.getName().trim();

        boolean exists = categoryRepository.existsByNameIgnoreCaseAndTypeAndUserId(
                normalizedName,
                request.getType(),
                user.getId()
        );

        if (exists) {
            throw new BusinessException("Já existe uma categoria com esse nome para esse tipo para este usuário");
        }

        Category category = new Category();
        category.setName(normalizedName);
        category.setType(request.getType());
        category.setUser(user);

        Category saved = categoryRepository.save(category);

        return toResponse(saved);
    }

    public List<CategoryResponseDTO> findAll(String email) {
        User user = getUserByEmail(email);

        return categoryRepository.findByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CategoryResponseDTO findById(String email, Long id) {
        User user = getUserByEmail(email);

        Category category = categoryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        return toResponse(category);
    }

    public void delete(String email, Long id) {
        User user = getUserByEmail(email);

        Category category = categoryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        category.setActive(false);
        categoryRepository.save(category);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
    }

    private CategoryResponseDTO toResponse(Category category) {
        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                category.getType()
        );
    }
}