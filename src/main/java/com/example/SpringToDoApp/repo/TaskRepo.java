package com.example.SpringToDoApp.repo;

import com.example.SpringToDoApp.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepo extends JpaRepository<Task,Integer> {

    public List<Task> getTaskByUserId(int user_id);
}
