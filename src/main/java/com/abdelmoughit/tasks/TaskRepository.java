package com.abdelmoughit.tasks;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
interface TaskRepository extends JpaRepository<Task,Long> {
    List<Task> findAllByOwnerIdOrderByIdDesc(Long ownerId);
    Optional<Task> findByIdAndOwnerId(Long id, Long ownerId);
}
