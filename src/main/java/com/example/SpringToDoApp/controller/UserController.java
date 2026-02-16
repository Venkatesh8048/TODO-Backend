package com.example.SpringToDoApp.controller;

import com.example.SpringToDoApp.dto.LoginRequest;
import com.example.SpringToDoApp.entity.User;
import com.example.SpringToDoApp.repo.UserRepo;
import com.example.SpringToDoApp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepo userRepo;

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        User user = userRepo.findByUsername(userDetails.getUsername());

        Map<String, String> response = new HashMap<>();
        response.put("message", "Login Successful");
        response.put("role", userDetails.getAuthorities()
                .iterator()
                .next()
                .getAuthority());
        response.put("userId",  String.valueOf(user.getId()));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/addUser")
    public ResponseEntity<Map<String, String>> addUser(@RequestBody User user) {
        userService.addUser(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User added successfully");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/getAllUser")
    public List<User> getAllUser(){
        return userService.getAllUser();
    }

    @PutMapping("/editUser/{id}")
    public ResponseEntity<Map<String, String>> updateUser(@RequestBody User user,
                                                          @PathVariable("id") int id) {
        userService.updateUser(user,id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User updated successfully");

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/deleteUser/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable int id) {

        userService.deleteUser(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User deleted successfully");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/email-exists")
    public boolean emailExists(
            @RequestParam String email,
            @RequestParam(required = false) Integer userId) {

        User existingUser = userRepo.findByEmail(email);

        if (existingUser == null) {
            return false; // email not used
        }

        // same user updating own email → allow
        if (userId != null && existingUser.getId() == userId.intValue()) {
            return false;
        }

        return true; // email belongs to another user
    }




}
