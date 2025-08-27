package com.example.taskmanager.service;

import com.example.taskmanager.dto.CreateSubtaskRequest;
import com.example.taskmanager.dto.SubtaskDTO;
import com.example.taskmanager.dto.UpdateSubtaskRequest;
import com.example.taskmanager.entity.Subtask;
import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.repository.SubtaskRepository;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for handling business logic related to Subtasks.
 */
@Service
@RequiredArgsConstructor
public class SubtaskService {

    private final SubtaskRepository subtaskRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final MapperUtil mapperUtil;

    @Transactional
    public SubtaskDTO createSubtask(Long taskId, CreateSubtaskRequest request) {
        Task parentTask = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        Subtask subtask = Subtask.builder()
                .title(request.getTitle())
                .status(TaskStatus.TO_DO)
                .parentTask(parentTask)
                .build();

        Subtask savedSubtask = subtaskRepository.save(subtask);
        return mapperUtil.toSubtaskDTO(savedSubtask);
    }

    @Transactional(readOnly = true)
    public List<SubtaskDTO> getSubtasksByTaskId(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException("Task", "id", taskId);
        }
        List<Subtask> subtasks = subtaskRepository.findByParentTaskId(taskId);
        return subtasks.stream()
                .map(mapperUtil::toSubtaskDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SubtaskDTO getSubtaskById(Long subtaskId) {
        Subtask subtask = subtaskRepository.findById(subtaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", subtaskId));
        return mapperUtil.toSubtaskDTO(subtask);
    }

    @Transactional
    public SubtaskDTO updateSubtask(Long subtaskId, UpdateSubtaskRequest request) {
        Subtask subtask = subtaskRepository.findById(subtaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", subtaskId));
        subtask.setTitle(request.getTitle());
        Subtask updatedSubtask = subtaskRepository.save(subtask);
        return mapperUtil.toSubtaskDTO(updatedSubtask);
    }

    @Transactional
    public void deleteSubtask(Long subtaskId) {
        if (!subtaskRepository.existsById(subtaskId)) {
            throw new ResourceNotFoundException("Subtask", "id", subtaskId);
        }
        subtaskRepository.deleteById(subtaskId);
    }
    
    @Transactional
    public SubtaskDTO updateSubtaskStatus(Long subtaskId, TaskStatus status) {
        Subtask subtask = subtaskRepository.findById(subtaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", subtaskId));
        subtask.setStatus(status);
        Subtask updatedSubtask = subtaskRepository.save(subtask);
        return mapperUtil.toSubtaskDTO(updatedSubtask);
    }
    
    @Transactional
    public SubtaskDTO assignSubtaskToUser(Long subtaskId, Long userId) {
        Subtask subtask = subtaskRepository.findById(subtaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", subtaskId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        subtask.setAssignee(user);
        Subtask updatedSubtask = subtaskRepository.save(subtask);
        return mapperUtil.toSubtaskDTO(updatedSubtask);
    }

    // --- Security Methods ---

    @Transactional(readOnly = true)
    public boolean isProjectOwnerOfSubtask(Long subtaskId, String userEmail) {
        Subtask subtask = subtaskRepository.findById(subtaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", subtaskId));
        return subtask.getParentTask().getProject().getOwner().getEmail().equals(userEmail);
    }

    @Transactional(readOnly = true)
    public boolean isAssignee(Long subtaskId, String userEmail) {
        Subtask subtask = subtaskRepository.findById(subtaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", subtaskId));
        return subtask.getAssignee() != null && subtask.getAssignee().getEmail().equals(userEmail);
    }
    
    @Transactional(readOnly = true)
    public boolean canViewSubtask(Long subtaskId, String userEmail) {
        Subtask subtask = subtaskRepository.findById(subtaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", subtaskId));
        
        Task parentTask = subtask.getParentTask();
        
        // Check if project owner
        boolean isOwner = parentTask.getProject().getOwner().getEmail().equals(userEmail);
        if (isOwner) return true;
        
        // Check if assigned to the parent task
        boolean isParentAssignee = parentTask.getAssignee() != null && parentTask.getAssignee().getEmail().equals(userEmail);
        if (isParentAssignee) return true;

        // Check if assigned to the subtask itself
        return subtask.getAssignee() != null && subtask.getAssignee().getEmail().equals(userEmail);
    }
}