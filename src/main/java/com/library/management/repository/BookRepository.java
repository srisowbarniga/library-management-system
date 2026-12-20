package com.library.management.repository;

import com.library.management.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findByCategoryContainingIgnoreCase(String category);

    List<Book> findByAvailableTrue();

    long countByAvailableTrue();

    /** Combined filter: any field left empty is ignored. status = all | available | issued. */
    @Query("""
            SELECT b FROM Book b
            WHERE (:title = '' OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')))
              AND (:author = '' OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%')))
              AND (:category = '' OR LOWER(COALESCE(b.category, '')) LIKE LOWER(CONCAT('%', :category, '%')))
              AND (:status = 'all'
                   OR (:status = 'available' AND b.available = true)
                   OR (:status = 'issued' AND b.available = false))
            """)
    Page<Book> search(@Param("title") String title,
                      @Param("author") String author,
                      @Param("category") String category,
                      @Param("status") String status,
                      Pageable pageable);
}
