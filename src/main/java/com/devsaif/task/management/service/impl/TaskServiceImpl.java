package com.devsaif.task.management.service.impl;


import com.devsaif.task.management.dto.TaskDashboardResponse;
import com.devsaif.task.management.dto.TaskRequest;
import com.devsaif.task.management.dto.TaskResponse;
import com.devsaif.task.management.entity.TaskEntity;
import com.devsaif.task.management.entity.TaskPriority;
import com.devsaif.task.management.entity.TaskStatus;
import com.devsaif.task.management.exception.ResourceNotFoundException;
import com.devsaif.task.management.mapper.TaskMapper;
import com.devsaif.task.management.repository.TaskRepository;
import com.devsaif.task.management.service.TaskService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
@AllArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;


    @Override
    public TaskResponse createTask(Long userId, TaskRequest taskRequest) {
        TaskEntity task = taskMapper.toEntity(taskRequest);
        task.setCreatedBy(userId);
        TaskEntity savedTask = taskRepository.save(task);

        return taskMapper.toDto(savedTask);

    }

    @Override
    public Page<TaskResponse> getTasks(
            Long userId,
            TaskStatus status,
            TaskPriority priority,
            Pageable pageable
    ) {
        return taskRepository.findByFilters(userId, status, priority, pageable)
                .map(taskMapper::toDto);
    }

    @Override
    public TaskResponse getTaskById(Long userId, Long id) {
        return findOwnedTask(userId, id)
                .map(taskMapper::toDto).orElseThrow(() ->
                        new ResourceNotFoundException("Task with id " +id+ " not found"));
    }

    @Override
    public void deleteTask(Long userId, Long id) {
         TaskEntity task =  findOwnedTask(userId, id)
                .orElseThrow(() -> new ResourceNotFoundException("task with id " +id+ " not found"));
        taskRepository.delete(task);
    }

    @Override
    public TaskResponse updateTask(Long userId, Long id, TaskRequest taskRequest) {

        TaskEntity taskEntity = findOwnedTask(userId, id)
                .orElseThrow(() -> new ResourceNotFoundException("Task with id " +id+ " not found"));

        taskEntity.setDescription(taskRequest.description());
        taskEntity.setDueDate(taskRequest.dueDate());
        taskEntity.setTitle(taskRequest.title());

        if(taskRequest.status() !=null){
            taskEntity.setStatus(taskRequest.status());
        }
        if(taskRequest.priority() !=null){
            taskEntity.setPriority(taskRequest.priority());
        }

        TaskEntity newTask = taskRepository.save(taskEntity);
        return taskMapper.toDto(newTask);
    }

    @Override
    public TaskDashboardResponse getDashBoardStatistics(Long userId) {

        long totalTasks = taskRepository.countByCreatedBy(userId);

        long completedTasks =
                taskRepository.countByCreatedByAndStatus(userId, TaskStatus.COMPLETED);

        long inProgressTasks =
                taskRepository.countByCreatedByAndStatus(userId, TaskStatus.IN_PROGRESS);

        long pendingTasks =
                taskRepository.countByCreatedByAndStatus(userId, TaskStatus.TODO);

        long highPriorityTasks =
                taskRepository.countByCreatedByAndPriority(userId, TaskPriority.HIGH);

        long overdueTasks =
                taskRepository.countByCreatedByAndDueDateBeforeAndStatusNot(
                        userId,
                        LocalDate.now(),
                        TaskStatus.COMPLETED
                );
        return new TaskDashboardResponse(
                totalTasks,
                completedTasks,
                inProgressTasks,
                pendingTasks,
                highPriorityTasks,
                overdueTasks
        );
    }


    // A task of another user is treated exactly like a task that does not exist.
    private Optional<TaskEntity> findOwnedTask(Long userId, Long id) {
        return taskRepository.findByIdAndCreatedBy(id, userId);
    }

}
