package com.revpay.service;

import com.revpay.model.User;
import com.revpay.enums.UserStatus;

import java.util.List;

public interface IUserService {

    void createUser(User user);   // validate + security logic

    User getById(Long userId);

    User getByEmail(String email);

    User getByPhone(String phone);

    List<User> getAllUsers();

    void updateUser(User user);

    void updateStatus(Long userId, UserStatus status);

    void deleteUser(Long userId);
}
