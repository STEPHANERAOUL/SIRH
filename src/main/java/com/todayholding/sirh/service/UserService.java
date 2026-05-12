package com.todayholding.sirh.service;


import com.todayholding.sirh.model.Signature;
import com.todayholding.sirh.model.User;
import java.util.List;
import java.util.Optional;

public interface UserService {
    User createUser(User user);
    List<User> getAllUsers();
    User getUserById(Long id);
    User updateUser(Long id, User userDetails);
    void deleteUser(Long id);

    Optional<Signature> getUserByUsername(String username);
}
