package com.booksphere.dao;

import com.booksphere.model.Student;

import java.util.List;

public interface StudentDao {
    List<Student> findAll(String keyword, int page, int pageSize);

    long count(String keyword);

    Student findById(Long id);

    Student findByEmail(String email);

    void save(Student student);

    void delete(Long id);
}
