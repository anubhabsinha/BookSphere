package com.booksphere.dao.impl;

import com.booksphere.dao.UserDao;
import com.booksphere.model.User;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class UserDaoImpl implements UserDao {

    @Autowired private SessionFactory sessionFactory;

    @Override
    public User findByUsername(String username) {
        // Parameterised HQL — NEVER concatenate user input into a query string
        return sessionFactory.getCurrentSession()
                .createQuery("FROM User u WHERE u.username = :username", User.class)
                .setParameter("username", username)
                .uniqueResult();
    }

    @Override
    public void save(User user) {
        sessionFactory.getCurrentSession().persist(user);
    }
}
