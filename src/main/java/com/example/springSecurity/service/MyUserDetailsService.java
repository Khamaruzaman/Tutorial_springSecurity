package com.example.springSecurity.service;

import com.example.springSecurity.entity.User;
import com.example.springSecurity.entity.UserPrinciple;
import com.example.springSecurity.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    UserRepo userRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepo.findByUsername(username);
        if (user == null) {
            System.out.println(username + " not found!!");
            throw new UsernameNotFoundException(username);
        }
        return new UserPrinciple(user);
    }
}
