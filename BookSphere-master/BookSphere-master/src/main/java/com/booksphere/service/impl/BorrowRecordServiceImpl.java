package com.booksphere.service.impl;

import com.booksphere.dao.BookDao;
import com.booksphere.dao.BorrowRecordDao;
import com.booksphere.dao.StudentDao;
import com.booksphere.exception.BookSphereException;
import com.booksphere.model.Book;
import com.booksphere.model.BorrowRecord;
import com.booksphere.model.Student;
import com.booksphere.service.BorrowRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BorrowRecordServiceImpl implements BorrowRecordService {

    private static final Logger LOG = LoggerFactory.getLogger(BorrowRecordServiceImpl.class);

    @Autowired private BorrowRecordDao borrowRecordDao;
    @Autowired private BookDao         bookDao;
    @Autowired private StudentDao      studentDao;

    @Override @Transactional(readOnly = true)
    public List<BorrowRecord> findAll(int page, int pageSize) {
        LOG.info("BookSphere :: getBorrowRecords(page={})", page);
        return borrowRecordDao.findAll(page, pageSize);
    }

    @Override @Transactional(readOnly = true)
    public List<BorrowRecord> findByStudent(Long studentId) { return borrowRecordDao.findByStudent(studentId); }

    @Override @Transactional(readOnly = true)
    public List<BorrowRecord> findRecent(int limit) { return borrowRecordDao.findRecent(limit); }

    @Override @Transactional(readOnly = true)
    public long countActive() { return borrowRecordDao.countActive(); }

    @Override @Transactional(readOnly = true)
    public BorrowRecord findById(Long id) { return borrowRecordDao.findById(id); }

    /**
     * Business logic for borrowing a book:
     * 1. Check the book has available copies — throw if not.
     * 2. Decrement available copies.
     * 3. Create and persist a BorrowRecord with status=BORROWED.
     *
     * All three steps run in a single @Transactional context.  If any step
     * throws, the entire transaction rolls back — no half-states in the DB.
     */
    @Override
    public void borrow(Long studentId, Long bookId) {
        LOG.info("BookSphere :: borrow(student={}, book={})", studentId, bookId);

        Book book = bookDao.findById(bookId);
        if (book == null) throw new BookSphereException("Book not found: " + bookId);
        if (book.getAvailableCopies() < 1) throw new BookSphereException("No available copies of: " + book.getTitle());

        Student student = studentDao.findById(studentId);
        if (student == null) throw new BookSphereException("Student not found: " + studentId);

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookDao.save(book);

        BorrowRecord record = new BorrowRecord();
        record.setStudent(student);
        record.setBook(book);
        record.setBorrowDate(LocalDate.now());
        record.setStatus("BORROWED");
        borrowRecordDao.save(record);
    }

    /** Marks the record as RETURNED and increments available copies. */
    @Override
    public void returnBook(Long recordId) {
        LOG.info("BookSphere :: returnBook(record={})", recordId);

        BorrowRecord record = borrowRecordDao.findById(recordId);
        if (record == null) throw new BookSphereException("Borrow record not found: " + recordId);
        if ("RETURNED".equals(record.getStatus())) throw new BookSphereException("Book already returned.");

        record.setReturnDate(LocalDate.now());
        record.setStatus("RETURNED");
        borrowRecordDao.update(record);

        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookDao.save(book);
    }
}
