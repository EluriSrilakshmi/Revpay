package com.revpay.dao;

import com.revpay.model.User;

import java.util.List;

public interface IUserDao {

    void save(User user);

    User findById(Long userId);

    User findByEmailOrPhone(String identifier);

    void updateStatus(Long userId, String status);

    List<User> findAll();
    void update(User user);
    void deleteById(Long userId);

}
