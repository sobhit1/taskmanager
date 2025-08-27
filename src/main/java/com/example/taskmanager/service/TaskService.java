package com.example.taskmanager.service;

import com.example.taskmanager.dto.CreateTaskRequest;
import com.example.taskmanager.dto.TaskDTO;
import com.example.taskmanager.dto.UpdateTaskRequest;
import com.example.taskmanager.entity.Project;
import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.repository.ProjectRepository;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class for handling business logic related to Tasks.
 */
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final MapperUtil mapperUtil;

    @Transactional
    public TaskDTO createTask(Long projectId, CreateTaskRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .dueDate(request.getDueDate())
                .status(TaskStatus.TO_DO) // Default status
                .project(project)
                .build();

        Task savedTask = taskRepository.save(task);
        return mapperUtil.toTaskDTO(savedTask);
    }

    @Transactional(readOnly = true)
    public Page<TaskDTO> getTasksByProjectId(Long projectId, Pageable pageable) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project", "id", projectId);
        }
        Page<Task> tasks = taskRepository.findByProjectId(projectId, pageable);
        return tasks.map(mapperUtil::toTaskDTO);
    }

    @Transactional(readOnly = true)
    public TaskDTO getTaskById(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        return mapperUtil.toTaskDTO(task);
    }

    @Transactional
    public TaskDTO updateTask(Long taskId, UpdateTaskRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());

        Task updatedTask = taskRepository.save(task);
        return mapperUtil.toTaskDTO(updatedTask);
    }

    @Transactional
    public TaskDTO updateTaskStatus(Long taskId, TaskStatus status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        task.setStatus(status);
        Task updatedTask = taskRepository.save(task);
        return mapperUtil.toTaskDTO(updatedTask);
    }

    @Transactional
    public TaskDTO assignTaskToUser(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        task.setAssignee(user);
        Task updatedTask = taskRepository.save(task);
        return mapperUtil.toTaskDTO(updatedTask);
    }
    
    @Transactional
    public TaskDTO unassignTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        task.setAssignee(null);
        Task updatedTask = taskRepository.save(task);
        return mapperUtil.toTaskDTO(updatedTask);
    }

    @Transactional
    public void deleteTask(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException("Task", "id", taskId);
        }
        taskRepository.deleteById(taskId);
    }

    // --- Security Methods ---

    @Transactional(readOnly = true)
    public boolean isProjectOwnerOfTask(Long taskId, String userEmail) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        return task.getProject().getOwner().getEmail().equals(userEmail);
    }

    @Transactional(readOnly = true)
    public boolean isAssignee(Long taskId, String userEmail) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        return task.getAssignee() != null && task.getAssignee().getEmail().equals(userEmail);
    }

    @Transactional(readOnly = true)
    public boolean canViewTask(Long taskId, String userEmail) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        
        boolean isOwner = task.getProject().getOwner().getEmail().equals(userEmail);
        boolean isAssignee = task.getAssignee() != null && task.getAssignee().getEmail().equals(userEmail);
        
        return isOwner || isAssignee;
    }
}