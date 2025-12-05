package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.domain.model.category.Category;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public ResponseBase<List<Category>> getCategories(Pageable pageable) {
        return ResponseBase.of(categoryRepository.findAll(pageable));
    }
}
