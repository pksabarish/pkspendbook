package com.pkspendbook.repository;

import com.pkspendbook.entity.PkspendbookCategory;
import com.pkspendbook.entity.TransactionType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PkspendbookCategoryRepository extends JpaRepository<PkspendbookCategory, Long> {

    Optional<PkspendbookCategory> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    Optional<PkspendbookCategory> findByNameIgnoreCaseAndType(String name, TransactionType type);
}
