package com.example.otp.dao;

import com.example.otp.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {

    User create(User user);

    Optional<User> findById(long id);

    Optional<User> findByLogin(String login);

    boolean existsAdmin();

    List<User> findAllNonAdmins();

    void deleteById(long id);
}
