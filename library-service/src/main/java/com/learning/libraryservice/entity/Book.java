package com.learning.libraryservice.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "book")
@Getter
@Setter
@NoArgsConstructor
public class Book {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false)
  private String isbn;

  @Column(nullable = false)
  private String title;

  @Column
  private Integer publishedYear;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "author_id", nullable = false)
  private Author author;

  @Column(nullable = false)
  private long totalCopies;

  @Column(nullable = false)
  private long availableCopies;

  @ManyToMany
  @JoinTable(name = "book_category",
      joinColumns = @JoinColumn(name = "book_id"),
      inverseJoinColumns = @JoinColumn(name = "category_id"))
  private Set<Category> categories = new HashSet<>();

  @Column
  private boolean deleted;

  // Parent side of a composition: reviews live and die with their book.
  // cascade = ALL      -> persist/merge/remove on the book is applied to its reviews
  // orphanRemoval=true -> a review removed from this list is DELETEd
  @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Review> reviews = new ArrayList<>();

  // Incremented by Hibernate on every UPDATE of this entity; the UPDATE says "... WHERE id=? AND version=?".
// 0 rows updated -> someone else changed the row since we read it -> OptimisticLockException.
  @Version
  @ColumnDefault("0")          // org.hibernate.annotations.ColumnDefault: rows inserted by data.sql get 0, not NULL
  private Long version;        // no initializer! Spring Data uses "version == null" to decide new vs existing

  public void addReview(Review review) {
    reviews.add(review);
    review.setBook(this);          // owning side - this fills review.book_id
  }

  public void removeReview(Review review) {
    reviews.remove(review);
    review.setBook(null);
  }
}
