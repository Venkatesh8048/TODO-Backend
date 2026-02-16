package com.example.SpringToDoApp.controller;

import com.example.SpringToDoApp.entity.Task;
import com.example.SpringToDoApp.entity.User;
import com.example.SpringToDoApp.service.TaskService;
import com.example.SpringToDoApp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    @PostMapping("/addTask")
    public ResponseEntity<?> addTask(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("status") String status,
            @RequestParam("userId") int userId,
            @RequestParam("image") MultipartFile file
    ) throws IOException {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Image is required");
        }

        // 📁 Path to static/images
        String uploadDir = "D:/uploads/images/";
        File uploadFolder = new File(uploadDir);

        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        // 📌 Unique file name
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

        Path filePath = Paths.get(uploadDir + fileName);
        Files.write(filePath, file.getBytes());

        // 👤 Get user
        User user = userService.getUserById(userId);

        // 📝 Save task
        Task task = new Task();
        task.setName(name);
        task.setDescription(description);
        task.setStatus(status);
        task.setImage(fileName);
        task.setUser(user);

        taskService.addTask(task);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Task added Successfully");

        return ResponseEntity.ok(response);
    }


    @GetMapping("/allTask")
    public  List<Task> getAllTask(){
        return taskService.getAllTask();
    }

    @PutMapping("/updateTask/{id}")
    public ResponseEntity<?> updateTask(
            @PathVariable("id") int id,
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("status") String status,
            @RequestParam("userId") int userId,
            @RequestParam(value = "image", required = false) MultipartFile file
    ) throws IOException {

        // 1. Fetch the existing task from the DB
        Task existingTask = taskService.getTaskById(id);
        if (existingTask == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task not found");
        }

        // 2. Update text fields
        existingTask.setName(name);
        existingTask.setDescription(description);
        existingTask.setStatus(status);
        User newUser = userService.getUserById(userId);
        existingTask.setUser(newUser);

        // 3. Handle Image (Only if a new one is uploaded)
        if (file != null && !file.isEmpty()) {
            String uploadDir = "D:/uploads/images/";

            // Optional: Delete the old image file here to save space

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir + fileName);
            Files.write(filePath, file.getBytes());

            existingTask.setImage(fileName);
        }

        // 4. Save the updated entity
        taskService.updateTask(existingTask,id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Task updated Successfully");

        return ResponseEntity.ok(response);

    }

    @DeleteMapping("/deleteTask/{id}")
    public ResponseEntity<Map<String, String>> deleteTask(@PathVariable int id) {

        taskService.deleteTask(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Task deleted successfully");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/getTaskById/{user_id}")
    public List<Task> getTaskByUser(@PathVariable("user_id") int id){
        return taskService.getTaskByUserId(id);
    }
}
