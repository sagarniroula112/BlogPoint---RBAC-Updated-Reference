package com.nchlfellow.blogplatform.repository;

import com.nchlfellow.blogplatform.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users, Integer> {
    Optional<Users> findById(int id);
    void deleteById(int id);
    Optional<Users> findByEmail(String email);
}
