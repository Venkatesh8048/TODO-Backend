package com.example.SpringToDoApp.repo;

import com.example.SpringToDoApp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User,Integer> {

    public User findByUsername(String username);

    public User findByEmail(String email);

}
