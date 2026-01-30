package com.revpay.service.impl;

import com.revpay.dao.IUserDao;
import com.revpay.dao.impl.UserDaoImpl;
import com.revpay.enums.UserStatus;
import com.revpay.model.User;
import com.revpay.service.IUserService;

import java.util.List;

public class UserServiceImpl implements IUserService {

    private final IUserDao userDao = new UserDaoImpl();

    @Override
    public void createUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        if (user.getRole() == null) {
            throw new IllegalArgumentException("UserRole is required");
        }
        if (user.getStatus() == null) {
            throw new IllegalArgumentException("UserStatus is required");
        }

        userDao.save(user);
    }

    @Override
    public User getById(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        return userDao.findById(userId);
    }

    @Override
    public User getByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        return userDao.findByEmailOrPhone(email);
    }

    @Override
    public User getByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone cannot be empty");
        }
        return userDao.findByEmailOrPhone(phone);
    }

    @Override
    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    @Override
    public void updateUser(User user) {
        if (user == null || user.getUserId() == null) {
            throw new IllegalArgumentException("User or UserId cannot be null");
        }
        userDao.update(user);
    }

    @Override
    public void updateStatus(Long userId, UserStatus status) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        if (status == null) {
            throw new IllegalArgumentException("UserStatus cannot be null");
        }

        userDao.updateStatus(userId, status.name());
    }

    @Override
    public void deleteUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        userDao.deleteById(userId);
    }
}
