package com.booksphere.dao.impl;

import com.booksphere.dao.StudentDao;
import com.booksphere.model.Student;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class StudentDaoImpl implements StudentDao {

    @Autowired
    private SessionFactory sessionFactory;

    private Session session() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public List<Student> findAll(String keyword, int page, int pageSize) {
        String hql = keyword.isBlank()
                ? "FROM Student s ORDER BY s.lastName, s.firstName"
                : "FROM Student s WHERE lower(s.firstName) LIKE :kw OR lower(s.lastName) LIKE :kw OR lower(s.department) LIKE :kw ORDER BY s.lastName, s.firstName";

        var query = session().createQuery(hql, Student.class);
        if (!keyword.isBlank()) query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        return query.setFirstResult((page - 1) * pageSize)
                .setMaxResults(pageSize)
                .list();
    }

    @Override
    public long count(String keyword) {
        String hql = keyword.isBlank()
                ? "SELECT COUNT(s) FROM Student s"
                : "SELECT COUNT(s) FROM Student s WHERE lower(s.firstName) LIKE :kw OR lower(s.lastName) LIKE :kw OR lower(s.department) LIKE :kw";

        var query = session().createQuery(hql, Long.class);
        if (!keyword.isBlank()) query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        return query.uniqueResult();
    }

    @Override
    public Student findById(Long id) {
        return session().get(Student.class, id);
    }

    @Override
    public Student findByEmail(String email) {
        return session().createQuery("FROM Student WHERE email = :email", Student.class)
                .setParameter("email", email)
                .uniqueResult();
    }

    @Override
    public void save(Student student) {
        // merge handles both INSERT (id == null) and UPDATE (id set)
        session().merge(student);
    }

    @Override
    public void delete(Long id) {
        Student student = session().get(Student.class, id);
        if (student != null) session().remove(student);
    }
}
