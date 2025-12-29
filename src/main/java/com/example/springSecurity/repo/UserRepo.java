package com.example.springSecurity.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.springSecurity.entity.User;
public interface UserRepo extends JpaRepository<User,Integer> {

    User findByUsername(String username);
}
