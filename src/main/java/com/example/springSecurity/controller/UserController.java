package com.example.springSecurity.controller;

import com.example.springSecurity.entity.User;
import com.example.springSecurity.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class UserController {

    @Autowired
    UserService userService;

    @PostMapping("/register")
    public void saveUser(@RequestBody User user) {
        userService.saveUser(user);
    }

    @GetMapping("/register")
    public Map<String, List<String>> getUsers() {
        Map<String, List<String>> usernameList = new HashMap<>();
        usernameList.put("users", userService.getAllUsernames());
        return usernameList;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody User user) {
        Map<String,String> jwtResponse = new HashMap<>();

        jwtResponse.put("token", userService.varifyUser(user));
        jwtResponse.put("username", user.getUsername());
        jwtResponse.put("type", "Bearer");

        System.out.println(jwtResponse);
        return jwtResponse;
    }
}
