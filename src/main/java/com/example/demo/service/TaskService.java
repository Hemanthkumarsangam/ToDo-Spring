package com.example.demo.service;

import com.example.demo.models.TaskModel;
import com.example.demo.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository){
        this.taskRepository = taskRepository;
    }

    @Transactional
    public void createTask(TaskModel taskModel, String user){
        try{
            taskModel.setUser(user);
            taskRepository.save(taskModel);
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    @Transactional(readOnly = true)
    public List<TaskModel> getTasksAfterDeadline(String user, LocalDate deadline){
        return taskRepository.findByUserAndDeadlineAfter(user, deadline);
    }

    @Transactional(readOnly = true)
    public List<TaskModel> getTasksBeforeDeadline(String user, LocalDate deadline){
        return taskRepository.findByUserAndDeadlineBefore(user, deadline);
    }

    @Transactional(readOnly = true)
    public Optional<TaskModel> getTaskByTitle(String user, String title){
        return taskRepository.findByUserAndTitle(user, title);
    }

    @Transactional(readOnly = true)
    public List<TaskModel> getTasksByUser(String user){
        return taskRepository.findByUser(user);
    }

    @Transactional
    public int updateTask(TaskModel task){
        return taskRepository.updateTaskByUserAndTitle(task.getUser(), task.getTitle(),
                task.getDescription(), task.getDeadline());
    }

    @Transactional
    public int deleteTask(String user, String title){
        return taskRepository.deleteByUserAndTitle(user, title);
    }

}
