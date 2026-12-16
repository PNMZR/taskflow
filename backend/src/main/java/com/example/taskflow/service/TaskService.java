package com.example.taskflow.service;

import com.example.taskflow.client.PriorityClient;
import com.example.taskflow.domain.*;
import com.example.taskflow.dto.*;
import com.example.taskflow.exception.ApiException;
import com.example.taskflow.repository.TaskRepository;
import com.example.taskflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final PriorityClient priorityClient;

    public Page<TaskResponse> list(String email, int page, int size) {
        User user = userByEmail(email);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return taskRepository.findByOwnerId(user.getId(), pageable).map(TaskResponse::from);
    }

    @Transactional
    public TaskResponse create(String email, TaskRequest req) {
        User user = userByEmail(email);
        Priority priority = predictPriority(req);
        Task task = Task.builder()
            .title(req.title()).description(req.description())
            .done(req.done()).priority(priority).owner(user).build();
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(String email, Long id, TaskRequest req) {
        Task task = ownedTask(email, id);
        task.setTitle(req.title());
        task.setDescription(req.description());
        task.setDone(req.done());
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(String email, Long id) {
        taskRepository.delete(ownedTask(email, id));
    }

    private Priority predictPriority(TaskRequest req) {
        try {
            int urgent = containsUrgent(req.title()) ? 1 : 0;
            int hour = LocalDateTime.now().getHour();
            PredictRequest features = new PredictRequest(
                req.title().length(),
                req.description() == null ? 0 : req.description().length(),
                urgent, hour);
            PredictResponse res = priorityClient.predict(features);
            return Priority.valueOf(res.priority());
        } catch (Exception ex) {
            return Priority.MEDIUM; // 优雅降级
        }
    }

    private boolean containsUrgent(String title) {
        return title != null && (title.contains("紧急") || title.contains("urgent")
            || title.contains("ASAP"));
    }

    private Task ownedTask(String email, Long id) {
        User user = userByEmail(email);
        return taskRepository.findById(id)
            .filter(t -> t.getOwner().getId().equals(user.getId()))
            .orElseThrow(() -> new ApiException(404, "任务不存在"));
    }

    private User userByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ApiException(404, "用户不存在"));
    }
}