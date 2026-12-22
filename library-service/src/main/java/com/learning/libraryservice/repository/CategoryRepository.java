package com.learning.libraryservice.repository;

import com.learning.libraryservice.dto.CategoryCount;
import com.learning.libraryservice.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

  boolean existsByCategoryName(String name);

  @Query("""
      select new com.learning.libraryservice.dto.CategoryCount(c.categoryName, count(b))
      from Category c left join c.books b on b.deleted = false
      group by c.categoryName
      order by c.categoryName""")
  List<CategoryCount> countBooksPerCategory();

  long deleteByCategoryNameStartingWith(String prefix);
}
