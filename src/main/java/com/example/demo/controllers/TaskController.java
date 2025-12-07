package com.example.demo.controllers;

import com.example.demo.models.TaskModel;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService taskService;
    private final JwtUtil jwt;

    public TaskController(TaskService taskService, JwtUtil jwt){
        this.taskService = taskService;
        this.jwt = jwt;
    }

    @PostMapping("/addTask")
    public ResponseEntity<?> addTask(@Valid @RequestBody TaskModel taskModel,@RequestHeader String Authorization){
        try{
            String token = Authorization.substring(7);
            String username = jwt.extractUsername(token);
            if (taskService.getTaskByTitle(username, taskModel.getTitle()).isPresent())
                return ResponseEntity.ok().body(Collections.singletonMap("error", "Task with same title already exists"));
            taskService.createTask(taskModel, username);
            return ResponseEntity.ok().body(Collections.singletonMap("message", "Task added successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Unexpected server error"));
        }
    }

    @GetMapping("/viewAllTasks")
    public ResponseEntity<?> viewAllTasks(@Valid @RequestHeader String Authorization){
        try {
            String token = Authorization.substring(7);
            String username = jwt.extractUsername(token);
            List<TaskModel> tasks = taskService.getTasksByUser(username);
            if(tasks.isEmpty())
                return ResponseEntity.ok().body(Collections.singletonMap("error", "No tasks found"));
            return ResponseEntity.ok().body(Collections.singletonMap("tasks", tasks));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("error", "Invalid token or Server error"));
        }
    }

    @DeleteMapping("/deleteTask")
    public ResponseEntity<?> deleteTask(@Valid @RequestBody String title, @RequestHeader String Authorization){
        try{
            String token = Authorization.substring(7);
            String username = jwt.extractUsername(token);
            int rows = taskService.deleteTask(username, title);
            if(rows == 0)
                return ResponseEntity.ok().body(Collections.singletonMap("error", "No suck task is present"));
            return ResponseEntity.ok().body(Collections.singletonMap("message", "Task deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("error", "Invalid token or Server error"));
        }
    }

}
