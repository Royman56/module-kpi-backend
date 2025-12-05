package com.sixbell.monitoring.modulekpi.api.infrastructure.repository;

import com.sixbell.monitoring.modulekpi.api.domain.model.category.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
