package com.devsaif.task.management.service;

import com.devsaif.task.management.dto.TaskDashboardResponse;
import com.devsaif.task.management.dto.TaskRequest;
import com.devsaif.task.management.dto.TaskResponse;
import com.devsaif.task.management.entity.TaskPriority;
import com.devsaif.task.management.entity.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


/** Every method works on the tasks of one user (userId). A task that belongs to someone else
         is reported as "not found", so its existence is not revealed.
**/

public interface TaskService {

    TaskResponse createTask(Long userId, TaskRequest taskRequest);

    Page<TaskResponse> getTasks(
            Long userId,
            TaskStatus status,
            TaskPriority priority,
            Pageable pageable
    );

    TaskResponse getTaskById(Long userId, Long id);

    void deleteTask(Long userId, Long id);

    TaskResponse updateTask(Long userId, Long id, TaskRequest taskRequest);

    TaskDashboardResponse getDashBoardStatistics(Long userId);
}
