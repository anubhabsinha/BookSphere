package com.booksphere.service;

import com.booksphere.model.Student;
import java.util.List;

public interface StudentService {
    List<Student> findAll(String keyword, int page, int pageSize);
    long          count(String keyword);
    long          countAll();
    Student       findById(Long id);
    Student       findByEmail(String email);
    void          save(Student student);
    void          delete(Long id);
}
