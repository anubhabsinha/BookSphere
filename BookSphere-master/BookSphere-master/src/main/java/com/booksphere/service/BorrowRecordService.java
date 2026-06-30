package com.booksphere.service;

import com.booksphere.model.BorrowRecord;
import java.util.List;

public interface BorrowRecordService {
    List<BorrowRecord> findAll(int page, int pageSize);
    List<BorrowRecord> findByStudent(Long studentId);
    List<BorrowRecord> findRecent(int limit);
    long               countActive();
    BorrowRecord       findById(Long id);
    void               borrow(Long studentId, Long bookId);
    void               returnBook(Long recordId);
}
