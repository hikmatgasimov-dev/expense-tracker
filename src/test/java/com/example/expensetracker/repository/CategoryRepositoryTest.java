package com.example.expensetracker.repository;

import com.example.expensetracker.TestcontainersConfiguration;
import com.example.expensetracker.entity.Category;
import com.example.expensetracker.entity.Role;
import com.example.expensetracker.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    private User saveUser(String email) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash("hash");
        user.setRole(Role.USER);
        return userRepository.save(user);
    }

    private Category newCategory(String name, User owner) {
        Category category = new Category();
        category.setName(name);
        category.setOwner(owner);
        return category;
    }

    @Test
    void findByOwnerEmailOrderByNameAsc_returnsOnlyOwnCategoriesSortedByName() {
        User anna = saveUser("anna@example.com");
        User bob = saveUser("bob@example.com");
        categoryRepository.save(newCategory("Travel", anna));
        categoryRepository.save(newCategory("Food", anna));
        categoryRepository.save(newCategory("Bobs secret", bob));

        List<Category> result = categoryRepository.findByOwnerEmailOrderByNameAsc("anna@example.com");

        assertThat(result).extracting(Category::getName).containsExactly("Food", "Travel");
    }

    @Test
    void findByIdAndOwnerEmail_returnsEmptyForAnotherUsersCategory() {
        User anna = saveUser("anna@example.com");
        saveUser("bob@example.com");
        Category annas = categoryRepository.save(newCategory("Food", anna));

        assertThat(categoryRepository.findByIdAndOwnerEmail(annas.getId(), "anna@example.com")).isPresent();
        assertThat(categoryRepository.findByIdAndOwnerEmail(annas.getId(), "bob@example.com")).isEmpty();
    }

    @Test
    void existsByOwnerEmailAndNameIgnoreCase_ignoresCaseAndOwner() {
        User anna = saveUser("anna@example.com");
        saveUser("bob@example.com");
        categoryRepository.save(newCategory("Food", anna));

        assertThat(categoryRepository.existsByOwnerEmailAndNameIgnoreCase("anna@example.com", "food")).isTrue();
        assertThat(categoryRepository.existsByOwnerEmailAndNameIgnoreCase("bob@example.com", "food")).isFalse();
    }

    @Test
    void existsByOwnerEmailAndNameIgnoreCaseAndIdNot_excludesTheCategoryItself() {
        User anna = saveUser("anna@example.com");
        Category food = categoryRepository.save(newCategory("Food", anna));

        assertThat(categoryRepository.existsByOwnerEmailAndNameIgnoreCaseAndIdNot(
                "anna@example.com", "FOOD", food.getId())).isFalse();
        assertThat(categoryRepository.existsByOwnerEmailAndNameIgnoreCaseAndIdNot(
                "anna@example.com", "FOOD", food.getId() + 1)).isTrue();
    }

    @Test
    void database_rejectsTheSameNameTwiceForOneUserEvenWithOtherCase() {
        User anna = saveUser("anna@example.com");
        categoryRepository.saveAndFlush(newCategory("Food", anna));

        assertThatThrownBy(() -> categoryRepository.saveAndFlush(newCategory("food", anna)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void database_allowsTheSameNameForDifferentUsers() {
        User anna = saveUser("anna@example.com");
        User bob = saveUser("bob@example.com");
        categoryRepository.saveAndFlush(newCategory("Food", anna));

        categoryRepository.saveAndFlush(newCategory("Food", bob));

        assertThat(categoryRepository.count()).isEqualTo(2);
    }
}