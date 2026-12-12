package com.devsaif.task.management.repository;

import com.devsaif.task.management.entity.TaskEntity;
import com.devsaif.task.management.entity.TaskPriority;
import com.devsaif.task.management.entity.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;


//   Every query is limited to the tasks created by one user, so a user can never reach another user's tasks.


@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    @Query(""" 
            SELECT t FROM TaskEntity t
            WHERE t.createdBy = :createdBy
            AND (:status IS NULL OR t.status = :status)
            AND (:priority IS NULL OR t.priority = :priority)
            """)
   Page<TaskEntity> findByFilters(
           @Param("createdBy") Long createdBy,
           @Param("status") TaskStatus status,
           @Param("priority") TaskPriority priority,
           Pageable pageable
   );

    Optional<TaskEntity> findByIdAndCreatedBy(Long id, Long createdBy);

    long countByCreatedBy(long createdBy);

    long countByCreatedByAndStatus(Long createdBy, TaskStatus taskStatus);

    long countByCreatedByAndPriority(Long createdBy, TaskPriority taskPriority);

    long countByCreatedByAndDueDateBeforeAndStatusNot(
            Long createdBy,
            LocalDate date,
            TaskStatus taskStatus
    );
}
