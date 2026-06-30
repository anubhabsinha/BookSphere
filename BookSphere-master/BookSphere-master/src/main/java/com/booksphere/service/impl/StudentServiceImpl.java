package com.booksphere.service.impl;

import com.booksphere.dao.StudentDao;
import com.booksphere.model.Student;
import com.booksphere.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private static final Logger LOG = LoggerFactory.getLogger(StudentServiceImpl.class);

    @Autowired private StudentDao studentDao;

    @Override
    @Transactional(readOnly = true)
    public List<Student> findAll(String keyword, int page, int pageSize) {
        LOG.info("BookSphere :: getStudents(keyword='{}', page={}, size={})", keyword, page, pageSize);
        return studentDao.findAll(keyword, page, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public long count(String keyword) {
        return studentDao.count(keyword);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return studentDao.count("");
    }

    @Override
    @Transactional(readOnly = true)
    public Student findById(Long id) {
        LOG.info("BookSphere :: getStudentById({})", id);
        return studentDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Student findByEmail(String email) {
        LOG.info("BookSphere :: getStudentByMail({})", email);
        return studentDao.findByEmail(email);
    }

    @Override
    public void save(Student student) {
        LOG.info("BookSphere :: saveStudent({})", student.getFullName());
        studentDao.save(student);
    }

    @Override
    public void delete(Long id) {
        LOG.info("BookSphere :: deleteStudent({})", id);
        studentDao.delete(id);
    }
}
