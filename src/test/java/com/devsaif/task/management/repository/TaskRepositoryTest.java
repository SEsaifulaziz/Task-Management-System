package com.devsaif.task.management.repository;

import com.devsaif.task.management.entity.TaskEntity;
import com.devsaif.task.management.entity.TaskPriority;
import com.devsaif.task.management.entity.TaskStatus;
import com.devsaif.task.management.entity.UserEntity;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    private Long aliId;
    private Long saraId;

    @BeforeEach
    void setUp() {
        aliId = createUser("ali@example.com");
        saraId = createUser("sara@example.com");
    }

    private Long createUser(String email) {
        return userRepository.saveAndFlush(UserEntity.builder()
                .name("User")
                .email(email)
                .passwordHash("hash")
                .build()).getId();
    }

    private TaskEntity createTask(Long ownerId, TaskStatus status, TaskPriority priority, LocalDate dueDate) {

        return taskRepository.saveAndFlush(TaskEntity.builder()
                .title("Task")
                .description("Description")
                .status(status)
                .priority(priority)
                .dueDate(dueDate)
                .createdBy(ownerId)
                .build());
    }

    @Test
    void shouldListOnlyTasksOfTheGivenUser() {
        createTask(aliId, TaskStatus.TODO, TaskPriority.LOW, null);
        createTask(aliId, TaskStatus.COMPLETED, TaskPriority.HIGH, null);
        createTask(saraId, TaskStatus.TODO, TaskPriority.LOW, null);

        Page<TaskEntity> page = taskRepository.findByFilters(aliId, null, null, PageRequest.of(0, 10));

        assertEquals(2, page.getTotalElements());
        assertTrue(page.getContent().stream().allMatch(t -> t.getCreatedBy().equals(aliId)));
    }

    @Test
    void shouldFilterByStatusAndPriorityWithinTheUsersTasks() {
        createTask(aliId, TaskStatus.TODO, TaskPriority.LOW, null);
        createTask(aliId, TaskStatus.COMPLETED, TaskPriority.HIGH, null);
        createTask(saraId, TaskStatus.COMPLETED, TaskPriority.HIGH, null);

        Page<TaskEntity> page = taskRepository.findByFilters(
                aliId, TaskStatus.COMPLETED, TaskPriority.HIGH, PageRequest.of(0, 10));

        assertEquals(1, page.getTotalElements());
    }

    @Test
    void shouldNotFindATaskThroughAnotherUser() {
        TaskEntity aliTask = createTask(aliId, TaskStatus.TODO, TaskPriority.LOW, null);

        assertTrue(taskRepository.findByIdAndCreatedBy(aliTask.getId(), aliId).isPresent());
        assertTrue(taskRepository.findByIdAndCreatedBy(aliTask.getId(), saraId).isEmpty());
    }

    @Test
    void shouldCountOnlyTheUsersOwnTasks() {
        LocalDate yesterday = LocalDate.now().minusDays(1);

        createTask(aliId, TaskStatus.TODO, TaskPriority.HIGH, yesterday); // overdue
        createTask(aliId, TaskStatus.COMPLETED, TaskPriority.HIGH, yesterday); // done, so not overdue
        createTask(aliId, TaskStatus.IN_PROGRESS, TaskPriority.LOW, null);
        createTask(saraId, TaskStatus.TODO, TaskPriority.HIGH, yesterday); // someone else's

        assertEquals(3, taskRepository.countByCreatedBy(aliId));
        assertEquals(1, taskRepository.countByCreatedByAndStatus(aliId, TaskStatus.COMPLETED));
        assertEquals(2, taskRepository.countByCreatedByAndPriority(aliId, TaskPriority.HIGH));
        assertEquals(1, taskRepository.countByCreatedByAndDueDateBeforeAndStatusNot(
                aliId, LocalDate.now(), TaskStatus.COMPLETED));
    }

    @Test
    void shouldSetUpdatedAtWhenSaving() {
        TaskEntity task = createTask(aliId, TaskStatus.TODO, TaskPriority.LOW, null);

        assertTrue(task.getCreatedAt() != null && task.getUpdatedAt() != null);
    }



}
