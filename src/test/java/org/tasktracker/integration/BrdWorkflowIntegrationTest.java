package org.tasktracker.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.tasktracker.model.AlertAuditLog;
import org.tasktracker.model.AlertChanel;
import org.tasktracker.model.AlertStatus;
import org.tasktracker.model.Priority;
import org.tasktracker.model.Role;
import org.tasktracker.model.Task;
import org.tasktracker.model.TaskStatus;
import org.tasktracker.model.User;
import org.tasktracker.repository.AlertAuditLogRepository;
import org.tasktracker.repository.TaskRepository;
import org.tasktracker.repository.UserRepository;
import org.tasktracker.service.JWTService;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BrdWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private AlertAuditLogRepository alertAuditLogRepository;
    @Autowired
    private JWTService jwtService;

    private User intern121;
    private User intern122;
    private String memberToken;
    private String managerToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        intern121 = userRepository.findByUsername("intern121").orElseThrow();
        intern122 = userRepository.findByUsername("intern122").orElseThrow();

        memberToken = "Bearer " + jwtService.generateToken("intern121");
        managerToken = "Bearer " + jwtService.generateToken("manager123");
        adminToken = "Bearer " + jwtService.generateToken("admin");

        Task taskFor121 = taskRepository.save(Task.builder()
                .rootTaskId("TASK_LOG_121")
                .title("Task for 121")
                .description("Desc")
                .dueDate(LocalDateTime.now().plusHours(2))
                .priority(Priority.HIGH)
                .status(TaskStatus.TODO)
                .isActive(true)
                .isAlerted(false)
                .version(1)
                .assignees(new HashSet<>(Set.of(intern121)))
                .tags(new HashSet<>())
                .build());

        Task taskFor122 = taskRepository.save(Task.builder()
                .rootTaskId("TASK_LOG_122")
                .title("Task for 122")
                .description("Desc")
                .dueDate(LocalDateTime.now().minusHours(1))
                .priority(Priority.MEDIUM)
                .status(TaskStatus.TODO)
                .isActive(true)
                .isAlerted(true)
                .version(1)
                .assignees(new HashSet<>(Set.of(intern122)))
                .tags(new HashSet<>())
                .build());

        alertAuditLogRepository.save(AlertAuditLog.builder()
                .alertTask(taskFor121)
                .sentToUser(intern121)
                .sentAt(LocalDateTime.now())
                .chanelAlert(AlertChanel.TELEGRAM)
                .status(AlertStatus.SUCCEEDED)
                .messageContent("Alert 121")
                .build());

        alertAuditLogRepository.save(AlertAuditLog.builder()
                .alertTask(taskFor122)
                .sentToUser(intern122)
                .sentAt(LocalDateTime.now())
                .chanelAlert(AlertChanel.TELEGRAM)
                .status(AlertStatus.FAILED)
                .messageContent("Alert 122")
                .errorMessage("Chat not found")
                .build());
    }

    @Test
    void memberCanSearchTasksAndViewOnlyOwnAlertLogsAndStopAlertsOnDone() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/search")
                        .header("Authorization", memberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mockMvc.perform(get("/api/v1/alert-logs")
                        .header("Authorization", memberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].rootTaskId", hasItem("TASK_LOG_121")))
                .andExpect(jsonPath("$.content[*].rootTaskId", not(hasItem("TASK_LOG_122"))));

        mockMvc.perform(get("/api/v1/alert-logs")
                        .param("rootTaskId", "TASK_LOG_121")
                        .header("Authorization", memberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].rootTaskId").value("TASK_LOG_121"))
                .andExpect(jsonPath("$.content[0].messageContent").value("Alert 121"));

        mockMvc.perform(get("/api/v1/alert-logs/task/TASK_LOG_122")
                        .header("Authorization", memberToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/v1/tasks/TASK_LOG_121/status")
                        .header("Authorization", memberToken)
                        .param("status", "DONE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.isAlerted").value(true));
    }

    @Test
    void managerCanViewAllAlertLogsAndCreateTagsButCannotAccessAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/alert-logs")
                        .header("Authorization", managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].rootTaskId", hasItem("TASK_LOG_121")))
                .andExpect(jsonPath("$.content[*].rootTaskId", hasItem("TASK_LOG_122")));

        mockMvc.perform(post("/api/v1/tags")
                        .header("Authorization", managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Urgent", "color", "#FF5500"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Urgent"));

        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", managerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanListUsersAssignRoleAndViewAdminAlertLogs() throws Exception {
        User adminUser = userRepository.findByUsername("admin").orElseThrow();

        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].username", hasItem("intern121")));

        mockMvc.perform(patch("/api/v1/admin/users/" + intern121.getId() + "/role")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("role", Role.MANAGER.name()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("intern121"))
                .andExpect(jsonPath("$.role").value("MANAGER"));

        mockMvc.perform(delete("/api/v1/admin/users/" + intern121.getId() + "/role")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("intern121"))
                .andExpect(jsonPath("$.role").value("MEMBER"));

        // Không được gán role ADMIN
        mockMvc.perform(patch("/api/v1/admin/users/" + intern121.getId() + "/role")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("role", Role.ADMIN.name()))))
                .andExpect(status().isBadRequest());

        // Không được sửa hoặc xóa role của tài khoản ADMIN
        mockMvc.perform(patch("/api/v1/admin/users/" + adminUser.getId() + "/role")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("role", Role.MANAGER.name()))))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/admin/users/" + adminUser.getId() + "/role")
                        .header("Authorization", adminToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/alert-logs")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].rootTaskId", hasItem("TASK_LOG_121")))
                .andExpect(jsonPath("$.content[*].rootTaskId", hasItem("TASK_LOG_122")));
    }

    @Test
    void memberCannotCreateTags() throws Exception {
        mockMvc.perform(post("/api/v1/tags")
                        .header("Authorization", memberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Denied"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/tags")
                        .header("Authorization", memberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", not(hasItem("Denied"))));
    }

    @Test
    void missingOrInvalidTokenReturns401UnauthorizedInsteadOf403() throws Exception {
        mockMvc.perform(get("/api/v1/admin/users"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());
    }
}
