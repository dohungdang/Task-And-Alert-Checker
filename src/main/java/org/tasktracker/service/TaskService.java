package org.tasktracker.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.tasktracker.dto.request.TaskCreateRequest;
import org.tasktracker.dto.request.TaskFilterRequest;
import org.tasktracker.dto.response.TaskResponse;
import org.tasktracker.exceptions.AppExceptions;
import org.tasktracker.model.*;
import org.tasktracker.repository.TagRepository;
import org.tasktracker.repository.TaskRepository;
import org.tasktracker.repository.TaskSpecification;
import org.tasktracker.repository.UserRepository;
import org.tasktracker.utils.MentionExtractorUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class TaskService {
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TagRepository tagRepository;

    @Transactional
    public TaskResponse createTask(TaskCreateRequest taskCreateRequest) {
        Task task = new Task();
        task.setVersion(1);
        task.setIsActive(true);
        task.setRootTaskId("Temp");
        task.setTitle(taskCreateRequest.getTitle());
        task.setDescription(taskCreateRequest.getDescription());
        task.setDueDate(taskCreateRequest.getDueDate());
        task.setPriority(taskCreateRequest.getPriority());
        task.setStatus(TaskStatus.TODO);
        List<User> mentionedUsers = extractAndGetMentionedUsers(task.getDescription());
        if (taskCreateRequest.getAssigneesId() != null && !taskCreateRequest.getAssigneesId().isEmpty()) {
            List<User> assignees = userRepository.findAllById(taskCreateRequest.getAssigneesId());
            task.setAssignees(new HashSet<>(assignees));
        }
        if (taskCreateRequest.getTagsId() != null && !taskCreateRequest.getTagsId().isEmpty()) {
            List<Tag> tags = tagRepository.findAllById(taskCreateRequest.getTagsId());
            task.setTags(new HashSet<>(tags));
        }
        task = taskRepository.save(task);
        task.setRootTaskId("TASK_" + task.getId());
        return mapToTaskResponse(task);
    }

    public List<TaskResponse> getTaskByUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Bạn chưa đăng nhập!");
        }
        String currentUsername = authentication.getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy thông tin người dùng: " + currentUsername));
        List<Task> myTasks = taskRepository.findMyTasksByUserId(currentUser.getId());
        return myTasks.stream()
                .map(this::mapToTaskResponse)
                .toList();
    }
    public TaskResponse getTaskById(Long taskId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Bạn chưa đăng nhập!");
        }
        String currentUsername = authentication.getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy thông tin người dùng !"));
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy Task này!"));
        if(task.getCreatedBy() == null || !task.getCreatedBy().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Bạn không có quyền truy cập Task này");
        }
        return mapToTaskResponse(task);
    }

    public TaskResponse getTaskByRootTaskId(String rootTaskId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Bạn chưa đăng nhập!");
        }
        String currentUsername = authentication.getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy thông tin người dùng !"));
        Task task = taskRepository.findByRootTaskIdAndIsActiveTrue(rootTaskId)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy Task này!"));
        boolean isAdmin = currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.MANAGER;
        boolean isCreator = task.getCreatedBy() != null && task.getCreatedBy().getId().equals(currentUser.getId());
        boolean isAssignee = task.getAssignees() != null && task.getAssignees().contains(currentUser);

        if (!isAdmin && !isCreator && !isAssignee) {
            throw new AppExceptions.AccessDeniedException("Bạn không có quyền truy cập Task này");
        }
        return mapToTaskResponse(task);
    }
    public List<TaskResponse> getTaskHistory(String rootTaskId) {
        List<Task> taskHistory = taskRepository.findByRootTaskIdOrderByVersionDesc(rootTaskId);
        if (taskHistory.isEmpty()) {
            throw new AppExceptions.ResourceNotFoundException("Không tìm thấy lịch sử Task này!");
        }
        return taskHistory.stream()
                .map(task -> mapToTaskResponse(task))
                .collect(Collectors.toList());
    }
    @Transactional
    public TaskResponse updateTask(String rootTaskId, TaskCreateRequest taskCreateRequest) {
        Task currentTask = taskRepository.findByRootTaskIdAndIsActiveTrue(rootTaskId)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy Task này!"));
        currentTask.setIsActive(false);
        taskRepository.save(currentTask);
        Task newTask = new Task();
        newTask.setIsActive(true);
        newTask.setVersion(currentTask.getVersion() + 1);
        newTask.setRootTaskId(rootTaskId);
        newTask.setTitle(taskCreateRequest.getTitle());
        newTask.setDescription(taskCreateRequest.getDescription());
        newTask.setDueDate(taskCreateRequest.getDueDate());
        newTask.setPriority(taskCreateRequest.getPriority());
        TaskStatus nextStatus = taskCreateRequest.getStatus() != null
                ? taskCreateRequest.getStatus()
                : currentTask.getStatus();
        newTask.setStatus(nextStatus);
        if (nextStatus == TaskStatus.DONE || nextStatus == TaskStatus.CANCELLED) {
            newTask.setIsAlerted(true);
        }
        if (taskCreateRequest.getAssigneesId() != null && !taskCreateRequest.getAssigneesId().isEmpty()) {
            List<User> assignees = userRepository.findAllById(taskCreateRequest.getAssigneesId());
            newTask.setAssignees(new HashSet<>(assignees));
        } else {
            newTask.setAssignees(new HashSet<>());
        }
        if (taskCreateRequest.getTagsId() != null && !taskCreateRequest.getTagsId().isEmpty()) {
            List<Tag> tags = tagRepository.findAllById(taskCreateRequest.getTagsId());
            newTask.setTags(new HashSet<>(tags));
        } else {
            newTask.setTags(new HashSet<>());
        }
        taskRepository.save(newTask);
        return mapToTaskResponse(newTask);
    }
    @Transactional
    public TaskResponse updateTaskStatus(String rootTaskId, String status) {
        Task task = taskRepository.findByRootTaskIdAndIsActiveTrue(rootTaskId)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy Task này!"));
        TaskStatus newStatus;
        try {
            newStatus = TaskStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new AppExceptions.BadRequestException("Trạng thái không hợp lệ. Vui lòng sử dụng: TODO, IN_PROGRESS, DONE, CANCELLED.");
        }
        task.setStatus(newStatus);
        if (newStatus == TaskStatus.DONE || newStatus == TaskStatus.CANCELLED) {
            // Dừng hoàn toàn việc quét cảnh báo trễ hạn cho task đã hoàn thành hoặc bị hủy
            task.setIsAlerted(true);
        }
        taskRepository.save(task);
        return mapToTaskResponse(task);
    }
    @Transactional
    public void deleteTask(String rootTaskId) {
        List<Task> versionDesc = taskRepository.findByRootTaskIdOrderByVersionDesc(rootTaskId);
        if (versionDesc.isEmpty()) {
            throw new AppExceptions.ResourceNotFoundException("Không tìm thấy Task này!");
        }
        versionDesc.forEach(task -> task.setIsActive(false));
        taskRepository.saveAll(versionDesc);
    }
    @Transactional(readOnly = true)
    public Page<TaskResponse> getTasksWithFilter(TaskFilterRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Bạn chưa đăng nhập!");
        }
        String currentUsername = authentication.getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy thông tin người dùng: " + currentUsername));
        String sortBy = (request.getSortBy() != null && !request.getSortBy().isBlank())
                ? request.getSortBy() : "dueDate";
        Sort sort = "DESC".equalsIgnoreCase(request.getSortDirection())
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);
        Specification<Task> spec = TaskSpecification.getFilterSpec(request, currentUser);
        Page<Task> taskPage = taskRepository.findAll(spec, pageable);
        return taskPage.map(this::mapToTaskResponse);

    }
    private TaskResponse mapToTaskResponse(Task task) {
        TaskResponse taskResponse = new TaskResponse();
        taskResponse.setRootTaskId(task.getRootTaskId());
        taskResponse.setTitle(task.getTitle());
        taskResponse.setDescription(task.getDescription());
        taskResponse.setDueDate(task.getDueDate());
        taskResponse.setPriority(task.getPriority());
        taskResponse.setStatus(task.getStatus());
        taskResponse.setIsAlerted(task.getIsAlerted());
        taskResponse.setVersion(task.getVersion());
        taskResponse.setActive(task.getIsActive());
        if (task.getTags() != null) {
            String[] tagNames = task.getTags().stream()
                    .map(Tag::getName)
                    .sorted()
                    .toArray(String[]::new);
            taskResponse.setTags(tagNames);
        }
        if (task.getCreatedBy() != null) {
            User creator = task.getCreatedBy();
            String fullName = (creator.getLastName() != null ? creator.getLastName() : "")
                    + " "
                    + (creator.getFirstName() != null ? creator.getFirstName() : "");
            taskResponse.setCreatedBy(fullName.trim() + " (" + creator.getUsername() + ")");
        }
        if(task.getAssignees() != null){
            List<String> assigneeNames = task.getAssignees().stream()
                    .map(assignee -> {
                        String fullName = (assignee.getLastName() != null ? assignee.getLastName() : "")
                                + " "
                                + (assignee.getFirstName() != null ? assignee.getFirstName() : "");
                        return fullName.trim() + " (" + assignee.getUsername() + ")";
                    })
                    .collect(Collectors.toList());
            taskResponse.setAssignees(assigneeNames);
        }
        return taskResponse;
    }
    private List<User> extractAndGetMentionedUsers(String description) {
        if (description == null || description.isBlank()) {
            return List.of();
        }
        Set<String> usernames = MentionExtractorUtils.extractMentionedUsername(description);
        if (usernames.isEmpty()) {
            return List.of();
        }
        return userRepository.findAllByUsernameIn(usernames);
    }

//    private Set<Tag> extractAndSaveTagsFromDescription(String description) {
//        if (description == null || description.isBlank()) {
//            return new HashSet<>();
//        }
//
//        Set<Tag> tags = new HashSet<>();
//        // Regex tìm các từ bắt đầu bằng # (ví dụ: #Security, #Backend)
//        Pattern pattern = Pattern.compile("#(\\w+)");
//        Matcher matcher = pattern.matcher(description);
//
//        while (matcher.find()) {
//            String tagName = matcher.group(1);
//
//            Tag tag = tagRepository.findByName(tagName)
//                    .orElseGet(() -> {
//                        Tag newTag = new Tag();
//                        newTag.setName(tagName);
//                        return tagRepository.save(newTag);
//                    });
//            tags.add(tag);
//        }
//        return tags;
//    }

}
