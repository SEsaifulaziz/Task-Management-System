package com.devsaif.task.management.controller;

import com.devsaif.task.management.dto.TaskDashboardResponse;
import com.devsaif.task.management.dto.TaskRequest;
import com.devsaif.task.management.dto.TaskResponse;
import com.devsaif.task.management.entity.TaskPriority;
import com.devsaif.task.management.entity.TaskStatus;
import com.devsaif.task.management.service.TaskService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;


@Tag(
        name = "Task Management",
        description = "APIs for creating, updating, retrieving and deleting tasks"
)
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@AuthenticationPrincipal Jwt jwt,
                                                   @Valid @RequestBody TaskRequest taskRequest) {
        TaskResponse task = taskService.createTask(userId(jwt), taskRequest);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(task);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<TaskDashboardResponse> getDashboardStatistics(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(taskService.getDashBoardStatistics(userId(jwt)));
    }

    @GetMapping
    public ResponseEntity<Page<TaskResponse>> getAll(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {
        Page<TaskResponse> tasks =
                taskService.getTasks(userId(jwt), status, priority, pageable);

        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getById(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id){
        TaskResponse task = taskService.getTaskById(userId(jwt), id);
        return ResponseEntity.ok(task);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(@AuthenticationPrincipal Jwt jwt,
                                                   @PathVariable Long id,
                                                   @Valid @RequestBody TaskRequest taskRequest) {
        TaskResponse taskResponse = taskService.updateTask(userId(jwt), id, taskRequest);

        return ResponseEntity.ok(taskResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id){
        taskService.deleteTask(userId(jwt), id);
        return ResponseEntity.noContent().build();
    }

    // the token subject is the id of the signed-in user (see JwtTokenService).
    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}

