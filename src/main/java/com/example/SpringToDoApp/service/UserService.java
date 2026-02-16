package com.example.SpringToDoApp.service;

import com.example.SpringToDoApp.entity.User;
import com.example.SpringToDoApp.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private MailService mailService;

    public void addUser(User user){
        String rawPassword = user.getPassword();
        user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        userRepo.save(user);

        mailService.sendMail(
                user.getEmail(),
                "User Registration",
                "Hello " + user.getUsername() + ",\n\n" +
                        "You have been successfully added to the system.\n\n" +
                        "Username: " + user.getUsername() + "\n" +
                        "Password: " + rawPassword
        );
    }

    public List<User> getAllUser(){
        return userRepo.findAll();
    }

    public void updateUser(User user,int id){
        User u = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        u.setUsername(user.getUsername());
        u.setEmail(user.getEmail());
        u.setRole(user.getRole());

        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            u.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        }

        userRepo.save(u);
    }

    public void deleteUser(int id){
        userRepo.deleteById(id);
    }

    public User getUserById(int id){
       User u =userRepo.findById(id).get();
       return u;
    }


}
