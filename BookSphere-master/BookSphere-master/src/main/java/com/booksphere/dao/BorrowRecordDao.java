package com.booksphere.dao;

import com.booksphere.model.BorrowRecord;
import java.util.List;

public interface BorrowRecordDao {
    List<BorrowRecord> findAll(int page, int pageSize);
    List<BorrowRecord> findByStudent(Long studentId);
    List<BorrowRecord> findRecent(int limit);
    long               countActive();
    BorrowRecord       findById(Long id);
    void               save(BorrowRecord record);
    void               update(BorrowRecord record);
}
