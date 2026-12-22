package com.learning.libraryservice.service;

import com.learning.libraryservice.dto.CategoryResponse;
import com.learning.libraryservice.dto.CreateCategoryRequest;
import com.learning.libraryservice.entity.Category;
import com.learning.libraryservice.exception.BusinessRuleException;
import com.learning.libraryservice.exception.NotFoundException;
import com.learning.libraryservice.repository.BookRepository;
import com.learning.libraryservice.repository.CategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)   // default for every method; write methods override with @Transactional
public class CategoryService {

  private final CategoryRepository categoryRepository;
  private final BookRepository bookRepository;

  public CategoryService(CategoryRepository categoryRepository,
                         BookRepository bookRepository) {
    this.categoryRepository = categoryRepository;
    this.bookRepository = bookRepository;
  }

  @Transactional
  public CategoryResponse create(CreateCategoryRequest request) {
    // TODO W1: duplicate name -> BusinessRuleException (409).
    //  Without it the unique constraint still fails -> DataIntegrityViolationException -> 409 from the handler,
    //  but with a technical message. Hint: a derived query existsByCategoryName(String name).
    if (categoryRepository.existsByCategoryName(request.name())) {
      throw new BusinessRuleException("Category with name " + request.name() + " already exists");
    }

    Category category = new Category();
    category.setCategoryName(request.name());
    return CategoryResponse.from(categoryRepository.save(category));
  }

  public List<CategoryResponse> findAll() {
    return categoryRepository.findAll(Sort.by("categoryName")).stream()
        .map(CategoryResponse::from)
        .toList();
  }

  public CategoryResponse findById(Long id) {
    return CategoryResponse.from(getCategory(id));
  }

  @Transactional
  public void delete(Long id) {
    Category category = getCategory(id);
    // TODO W2: a category still used by any book cannot be deleted -> BusinessRuleException.
    //  Hint: BookRepository.existsByCategoriesId(Long categoryId) - check the SQL it generates (a join on book_category).
    //  Without the rule, the FK from book_category makes the delete fail at commit -> 409 from the handler.
    if (bookRepository.existsByCategoriesId(id)) {
      throw new BusinessRuleException("Books with id " + id + " still exists");
    }
    categoryRepository.delete(category);
  }

  private Category getCategory(Long id) {
    return categoryRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Category", id));
  }
}
