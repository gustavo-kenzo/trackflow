package com.gustavo.trackflow.domain.repository;

import com.gustavo.trackflow.domain.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
