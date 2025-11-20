package com.nchlfellow.blogplatform.service;

import com.nchlfellow.blogplatform.model.Users;
import com.nchlfellow.blogplatform.repository.UsersRepository;
//import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsersService {
    private final UsersRepository usersRepository;
//    private final PasswordEncoder passwordEncoder;

    public UsersService(UsersRepository userRepo) {
        this.usersRepository = userRepo;
//        this.passwordEncoder = passwordEncoder;
    }

    public Optional<Users> getUserById(int id) {
        return usersRepository.findById(id);
    }

    public void addUser(Users u) {
//        u.setPassword(.encode(u.getPassword()));
        usersRepository.save(u);
    }

    public void removeUsersById(int id) {
        usersRepository.deleteById(id);
    }
}
