// TaskResponse.java
package com.example.taskflow.dto;
import com.example.taskflow.domain.Priority;
import com.example.taskflow.domain.Task;
import java.time.Instant;

public record TaskResponse(Long id, String title, String description,
    boolean done, Priority priority, Instant createdAt) {
    public static TaskResponse from(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(),
            t.isDone(), t.getPriority(), t.getCreatedAt());
    }
}