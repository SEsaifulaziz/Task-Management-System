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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceImplTest {


    // The signed-in user no whose behalf every call is made
    private static final Long USER_ID = 7L;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskServiceImpl taskService;

    @Test
    void shouldCreateTaskSuccessfully(){

        //Arrange
        TaskRequest request = new TaskRequest(
                "Complete Java assignment",
                "Finish Spring Boot project",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 1)
        );

        TaskEntity taskEntity = mock(TaskEntity.class);
        TaskEntity savedTask = mock(TaskEntity.class);

        TaskResponse expectedResponse = new TaskResponse(
                1L,
                "Complete Java assignment",
                "Finish Spring Boot project",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 1),
                LocalDateTime.of(2026, 11, 25, 10, 0)
        );

        when(taskMapper.toEntity(request)).thenReturn(taskEntity);
        when(taskRepository.save(taskEntity)).thenReturn(savedTask);
        when(taskMapper.toDto(savedTask)).thenReturn(expectedResponse);

        //Act
        TaskResponse actualResponse = taskService.createTask(USER_ID, request);

        //Assert
        assertEquals(expectedResponse, actualResponse);

        verify(taskEntity).setCreatedBy(USER_ID);
        verify(taskMapper).toEntity(request);
        verify(taskRepository).save(taskEntity);
        verify(taskMapper).toDto(savedTask);
    }

    @Test
    void shouldListOnlyTheTasksOfTheCurrentUser() {
        //Arrange
        Pageable pageable = PageRequest.of(0, 10);
        TaskEntity task = mock(TaskEntity.class);
        TaskResponse response = mock(TaskResponse.class);

        when(taskRepository.findByFilters(USER_ID, TaskStatus.TODO, null, pageable))
                .thenReturn(new PageImpl<>(List.of(task), pageable, 1));
        when(taskMapper.toDto(task)).thenReturn(response);

        //Act
        Page<TaskResponse> result =
                taskService.getTasks(USER_ID, TaskStatus.TODO, null, pageable);

        //Assert
        assertEquals(1, result.getTotalElements());
        assertEquals(response, result.getContent().get(0));
        verify(taskRepository).findByFilters(USER_ID, TaskStatus.TODO, null, pageable);
    }

    @Test
    void shouldThrowExceptionWhenTaskDoesNotExistsOrBelongsToSomeoneElse() {

        //Arrange
        Long taskId = 100L;

        when(taskRepository.findByIdAndCreatedBy(taskId, USER_ID))
                .thenReturn(Optional.empty());

        //Act + Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTaskById(USER_ID, taskId)
        );

        assertEquals(
                "Task with id 100 not found",
                exception.getMessage()
        );

        verify(taskRepository).findByIdAndCreatedBy(taskId, USER_ID);

        verifyNoInteractions(taskMapper);
    }


    @Test
    void shouldUpdateTaskSuccessfully() {

        //Arrange
        Long taskId = 1L;

        TaskRequest request = new TaskRequest(
                "Update Java assignment",
                "Complete Spring Boot testing",
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 5)
        );

        TaskEntity existingTask = mock(TaskEntity.class);

        TaskResponse expectedResponse = new TaskResponse(
                1L,
                "Update Java assignment",
                "Complete Spring Boot testing",
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 5),
                LocalDateTime.of(2026, 11, 25, 10, 0)
        );

    when(taskRepository.findByIdAndCreatedBy(taskId, USER_ID))
                .thenReturn(Optional.of(existingTask));

        when(taskRepository.save(existingTask))
                .thenReturn(existingTask);

        when(taskMapper.toDto(existingTask))
                .thenReturn(expectedResponse);

        // Act
        TaskResponse actualResponse =
                taskService.updateTask(USER_ID, taskId, request);

        // Assert
        assertEquals(expectedResponse, actualResponse);

        verify(taskRepository).findByIdAndCreatedBy(taskId, USER_ID);

        verify(existingTask).setTitle(request.title());
        verify(existingTask).setDescription(request.description());
        verify(existingTask).setStatus(request.status());
        verify(existingTask).setPriority(request.priority());
        verify(existingTask).setDueDate(request.dueDate());

        verify(taskRepository).save(existingTask);
        verify(taskMapper).toDto(existingTask);
    }

    @Test
    void shouldKeepStatusAndPriorityWhenOmittedOnUpdate() {

        // Arrange
        Long taskId = 1L;

        TaskRequest request = new TaskRequest(
                "Only the title changes",
                null,
                null,
                null,
                null
        );

        TaskEntity existingTask = mock(TaskEntity.class);
        TaskResponse expectedResponse = mock(TaskResponse.class);

        when(taskRepository.findByIdAndCreatedBy(taskId, USER_ID))
                .thenReturn(Optional.of(existingTask));
        when(taskRepository.save(existingTask)).thenReturn(existingTask);
        when(taskMapper.toDto(existingTask)).thenReturn(expectedResponse);

        // Act
        taskService.updateTask(USER_ID, taskId, request);

        // Assert
        verify(existingTask).setTitle("Only the title changes");
        verify(existingTask, never()).setStatus(any());
        verify(existingTask, never()).setPriority(any());
        verify(taskRepository).save(existingTask);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingTask() {

        // Arrange
        Long taskId = 100L;

        TaskRequest request = new TaskRequest(
                "Updated task",
                "Updated description",
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 5)
        );

        when(taskRepository.findByIdAndCreatedBy(taskId, USER_ID))
                .thenReturn(Optional.empty());

        // Act + Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(USER_ID, taskId, request)
        );

        assertEquals(
                "Task with id 100 not found",
                exception.getMessage()
        );

        verify(taskRepository).findByIdAndCreatedBy(taskId, USER_ID);

        verify(taskRepository, never()).save(any(TaskEntity.class));

        verifyNoInteractions(taskMapper);

    }


    @Test
    void shouldDeleteTaskSuccessfully() {
        //Arrange
        Long taskId = 1L;
        TaskEntity taskEntity = mock(TaskEntity.class);

    when(taskRepository.findByIdAndCreatedBy(taskId, USER_ID))
                .thenReturn(Optional.of(taskEntity));

        // Act
        taskService.deleteTask(USER_ID, taskId);

        // Assert
        verify(taskRepository).findByIdAndCreatedBy(taskId, USER_ID);
        verify(taskRepository).delete(taskEntity);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingTask() {
        // Arrange
        Long taskId = 100L;

        when(taskRepository.findByIdAndCreatedBy(taskId, USER_ID))
                .thenReturn(Optional.empty());

        // Act + Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.deleteTask(USER_ID, taskId)
        );

        assertEquals(
                "task with id 100 not found",
                exception.getMessage()
        );

        verify(taskRepository).findByIdAndCreatedBy(taskId, USER_ID);

        verify(taskRepository, never()).delete(any(TaskEntity.class));
    }

    @Test
    void shouldReturnDashBoardStatisticsSuccessfully() {
        //Arrange

        when(taskRepository.countByCreatedBy(USER_ID)).thenReturn(10L);

        when(taskRepository.countByCreatedByAndStatus(USER_ID, TaskStatus.COMPLETED))
                .thenReturn(3L);

        when(taskRepository.countByCreatedByAndStatus(USER_ID, TaskStatus.IN_PROGRESS))
                .thenReturn(2L);

        when(taskRepository.countByCreatedByAndStatus(USER_ID, TaskStatus.TODO))
                .thenReturn(5L);

        when(taskRepository.countByCreatedByAndPriority(USER_ID, TaskPriority.HIGH))
                .thenReturn(4L);

        when(taskRepository.countByCreatedByAndDueDateBeforeAndStatusNot(
                eq(USER_ID), any(LocalDate.class), eq(TaskStatus.COMPLETED)))
                .thenReturn(2L);

        TaskDashboardResponse expectedResponse =
                new TaskDashboardResponse(10L, 3L, 2L, 5L, 4L, 2L);

        TaskDashboardResponse actualResponse =
                taskService.getDashBoardStatistics(USER_ID);

        //Assert
        assertEquals(expectedResponse, actualResponse);

        verify(taskRepository).countByCreatedBy(USER_ID);
        verify(taskRepository).countByCreatedByAndStatus(USER_ID, TaskStatus.COMPLETED);
        verify(taskRepository).countByCreatedByAndStatus(USER_ID, TaskStatus.IN_PROGRESS);
        verify(taskRepository).countByCreatedByAndStatus(USER_ID, TaskStatus.TODO);
        verify(taskRepository).countByCreatedByAndPriority(USER_ID, TaskPriority.HIGH);

        verify(taskRepository).countByCreatedByAndDueDateBeforeAndStatusNot(
            eq(USER_ID), any(LocalDate.class), eq(TaskStatus.COMPLETED)
        );


    }
}