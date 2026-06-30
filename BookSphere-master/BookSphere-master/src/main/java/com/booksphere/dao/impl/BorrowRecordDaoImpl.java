package com.booksphere.dao.impl;

import com.booksphere.dao.BorrowRecordDao;
import com.booksphere.model.BorrowRecord;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class BorrowRecordDaoImpl implements BorrowRecordDao {

    @Autowired private SessionFactory sessionFactory;

    private Session session() { return sessionFactory.getCurrentSession(); }

    @Override
    public List<BorrowRecord> findAll(int page, int pageSize) {
        // JOIN FETCH to load student and book in one query (avoids N+1 selects)
        return session().createQuery(
                "SELECT br FROM BorrowRecord br JOIN FETCH br.student JOIN FETCH br.book ORDER BY br.borrowDate DESC",
                BorrowRecord.class)
                .setFirstResult((page - 1) * pageSize)
                .setMaxResults(pageSize)
                .list();
    }

    @Override
    public List<BorrowRecord> findByStudent(Long studentId) {
        return session().createQuery(
                "SELECT br FROM BorrowRecord br JOIN FETCH br.book WHERE br.student.id = :sid ORDER BY br.borrowDate DESC",
                BorrowRecord.class)
                .setParameter("sid", studentId)
                .list();
    }

    @Override
    public List<BorrowRecord> findRecent(int limit) {
        return session().createQuery(
                "SELECT br FROM BorrowRecord br JOIN FETCH br.student JOIN FETCH br.book ORDER BY br.borrowDate DESC",
                BorrowRecord.class)
                .setMaxResults(limit)
                .list();
    }

    @Override
    public long countActive() {
        return session().createQuery(
                "SELECT COUNT(br) FROM BorrowRecord br WHERE br.status = 'BORROWED'", Long.class)
                .uniqueResult();
    }

    @Override
    public BorrowRecord findById(Long id) {
        return session().get(BorrowRecord.class, id);
    }

    @Override
    public void save(BorrowRecord record) {
        session().persist(record);
    }

    @Override
    public void update(BorrowRecord record) {
        session().merge(record);
    }
}
