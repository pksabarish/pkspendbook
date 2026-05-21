package com.pkspendbook.config;

import com.pkspendbook.entity.PkspendbookCategory;
import com.pkspendbook.entity.TransactionType;
import com.pkspendbook.repository.PkspendbookCategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PkspendbookDataInitializer {

    @Bean
    CommandLineRunner seedCategories(PkspendbookCategoryRepository categoryRepository) {
        return args -> {
            seed(categoryRepository, "Food", TransactionType.EXPENSE, "#f97316");
            seed(categoryRepository, "Travel", TransactionType.EXPENSE, "#0ea5e9");
            seed(categoryRepository, "Shopping", TransactionType.EXPENSE, "#a855f7");
            seed(categoryRepository, "Bills", TransactionType.EXPENSE, "#64748b");
            seed(categoryRepository, "Health", TransactionType.EXPENSE, "#22c55e");
            seed(categoryRepository, "Investment", TransactionType.INVESTMENT, "#6366f1");
        };
    }

    private void seed(
            PkspendbookCategoryRepository repo, String name, TransactionType type, String color) {
        if (!repo.existsByNameIgnoreCase(name)) {
            PkspendbookCategory c = new PkspendbookCategory();
            c.setName(name);
            c.setType(type);
            c.setColorHex(color);
            repo.save(c);
        }
    }
}
