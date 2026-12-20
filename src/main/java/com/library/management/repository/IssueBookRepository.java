package com.library.management.repository;

import com.library.management.entity.IssueBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface IssueBookRepository extends JpaRepository<IssueBook, Long> {

    List<IssueBook> findByReturnDateIsNullOrderByDueDateAsc();

    List<IssueBook> findByReturnDateIsNotNullOrderByReturnDateDesc();

    long countByReturnDateIsNull();

    long countByReturnDateIsNullAndDueDateBefore(LocalDate date);

    List<IssueBook> findByReturnDateIsNullAndDueDateBeforeOrderByDueDateAsc(LocalDate date);

    List<IssueBook> findByMemberIdOrderByBorrowIdDesc(Long memberId);

    List<IssueBook> findByBookIdInAndReturnDateIsNull(Collection<Long> bookIds);

    long countByMemberIdAndReturnDateIsNull(Long memberId);
}
