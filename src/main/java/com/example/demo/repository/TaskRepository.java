package com.example.demo.repository;

import com.example.demo.models.TaskModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<TaskModel, Long> {
    List<TaskModel> findByUserAndDeadlineBefore(String user, LocalDate deadline);
    List<TaskModel> findByUserAndDeadlineAfter(String user, LocalDate deadline);
    List<TaskModel> findByUser(String user);
    Optional<TaskModel> findByUserAndTitle(String user, String title);
    int deleteByUserAndTitle(String user, String title);

    @Modifying
    @Transactional
    @Query(value = "UPDATE tasks set description=?3, deadline=?4 where user=?1 and title=?2", nativeQuery = true)
    int updateTaskByUserAndTitle(String user, String title, String description, LocalDate deadline);
}
