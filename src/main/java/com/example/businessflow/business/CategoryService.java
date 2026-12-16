package com.example.businessflow.business;



import com.example.businessflow.common.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final BusinessRepository businessRepository;

    public List<CategoryResponse> list() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest r) {
        if (r.getCode() == null || r.getCode().isBlank()) {
            throw fieldError("code", "Code required");
        }
        String code = r.getCode().trim().toUpperCase();

        if (categoryRepository.existsByCodeIgnoreCase(code)) {
            throw fieldError("code", "Category with this code already exists");
        }

        Category saved = categoryRepository.save(Category.builder()
                .code(code)
                .name(r.getName().trim())
                .active(r.getActive() == null || r.getActive())
                .build());
        return toResponse(saved);
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest r) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));

        category.setName(r.getName().trim());
        if (r.getActive() != null) {
            category.setActive(r.getActive());
        }
        return toResponse(categoryRepository.save(category));
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getCode(), c.getName(), c.isActive(),
                businessRepository.countByType(c.getCode()));
    }

    private ApiException fieldError(String field, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST,
                "Please correct the highlighted fields", Map.of(field, message));
    }
}
