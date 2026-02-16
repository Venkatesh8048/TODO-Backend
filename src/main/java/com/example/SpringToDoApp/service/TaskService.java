package com.example.SpringToDoApp.service;

import com.example.SpringToDoApp.entity.Task;
import com.example.SpringToDoApp.entity.User;
import com.example.SpringToDoApp.repo.TaskRepo;
import com.example.SpringToDoApp.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    @Autowired
    private TaskRepo taskRepo;

    @Autowired
    private MailService mailService;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private UserService userService;

    public void addTask(Task task){

        taskRepo.save(task);

        User user = task.getUser();

        if (user == null) {
            throw new RuntimeException("User not assigned to task");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new RuntimeException("User email not available");
        }

        mailService.sendMail(
                user.getEmail(),
                "Task Assignment",
                "Hello " + user.getUsername() + ",\n\n" +
                        "Task assign to you and there details are following.\n\n" +
                        "Task id: " + task.getId() + "\n" +
                        "Task Name: " + task.getName() + "\n" +
                        "Description: " + task.getDescription() + "\n" +
                        "Status: " + task.getStatus()
        );
    }

    public List<Task> getAllTask(){
        return taskRepo.findAll();
    }

    public void updateTask(Task task,int id){
        Task t = taskRepo.findById(id).get();

        t.setName(task.getName());
        t.setDescription(task.getDescription());
        t.setStatus(task.getStatus());
        t.setUser(task.getUser());
        t.setImage(task.getImage());

        taskRepo.save(t);

        User user = task.getUser();

        if (user == null) {
            throw new RuntimeException("User not assigned to task");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new RuntimeException("User email not available");
        }
        mailService.sendMail(
                user.getEmail(),
                "Task Assignment(Updated)",
                "Hello " + user.getUsername() + ",\n\n" +
                        "Task update to you and there details are following.\n\n" +
                        "Task id: " + task.getId() + "\n" +
                        "Task Name: " + task.getName() + "\n" +
                        "Description: " + task.getDescription()
        );
    }

    public Task getTaskById(int id){
        Task t = taskRepo.findById(id).get();
        return t;
    }

    public void deleteTask(int id){
        taskRepo.deleteById(id);
    }

    public List<Task> getTaskByUserId(int id){
        return taskRepo.getTaskByUserId(id);
    }
}
