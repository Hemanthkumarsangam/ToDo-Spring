package com.example.demo.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String user;

    @Column(nullable = false)
    @Size(min = 5, max = 50, message = "Title must be 5 - 50 characters long")
    private String title;

    @Column(nullable = false)
    @Size(min = 5, max = 512, message = "Description must be 5 - 50 characters long")
    private String description;

    @Column
    private LocalDate deadline;

}
