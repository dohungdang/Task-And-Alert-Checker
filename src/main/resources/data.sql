INSERT INTO users (first_name, last_name, username, password, email, telegram_chat_id, role)
VALUES ('Đăng', 'Đỗ Hùng', 'intern121', '$2a$10$PjDLq7bBWwk1awNcpLtD/OqDBOGyk9VK9OP8B4HoyE5jFsH/QVZ/6', 'tracking121@gmail.com', 123456781, 'MEMBER');

INSERT INTO users (first_name, last_name, username, password, email, telegram_chat_id, role)
VALUES ('Minh', 'Nguyễn Quang', 'intern122', '$2a$10$PjDLq7bBWwk1awNcpLtD/OqDBOGyk9VK9OP8B4HoyE5jFsH/QVZ/6', 'tracking122@gmail.com', 123456782, 'MEMBER');

INSERT INTO users (first_name, last_name, username, password, email, telegram_chat_id, role)
VALUES ('Anh', 'Trần Tuấn', 'intern123', '$2a$10$PjDLq7bBWwk1awNcpLtD/OqDBOGyk9VK9OP8B4HoyE5jFsH/QVZ/6', 'tracking123@gmail.com', 123456783, 'MEMBER');

INSERT INTO users (first_name, last_name, username, password, email, telegram_chat_id, role)
VALUES ('Dũng', 'Lê Hoàng', 'intern124', '$2a$10$PjDLq7bBWwk1awNcpLtD/OqDBOGyk9VK9OP8B4HoyE5jFsH/QVZ/6', 'tracking124@gmail.com', 123456784, 'MEMBER');

INSERT INTO users (first_name, last_name, username, password, email, telegram_chat_id, role)
VALUES ('Phúc', 'Phạm Hồng', 'intern125', '$2a$10$PjDLq7bBWwk1awNcpLtD/OqDBOGyk9VK9OP8B4HoyE5jFsH/QVZ/6', 'tracking125@gmail.com', 123456785, 'MEMBER');

INSERT INTO users (first_name, last_name, username, password, email, telegram_chat_id, role)
VALUES ('Hải', 'Vũ Minh', 'intern126', '$2a$10$PjDLq7bBWwk1awNcpLtD/OqDBOGyk9VK9OP8B4HoyE5jFsH/QVZ/6', 'tracking126@gmail.com', 123456786, 'MEMBER');

INSERT INTO users (first_name, last_name, username, password, email, telegram_chat_id, role)
VALUES ('Long', 'Hoàng Đức', 'intern127', '$2a$10$PjDLq7bBWwk1awNcpLtD/OqDBOGyk9VK9OP8B4HoyE5jFsH/QVZ/6', 'tracking127@gmail.com', 123456787, 'MEMBER');

INSERT INTO users (first_name, last_name, username, password, email, telegram_chat_id, role)
VALUES ('Khuê', 'Đặng Bảo', 'intern128', '$2a$10$PjDLq7bBWwk1awNcpLtD/OqDBOGyk9VK9OP8B4HoyE5jFsH/QVZ/6', 'tracking128@gmail.com', 123456788, 'MEMBER');

INSERT INTO users (first_name, last_name, username, password, email, telegram_chat_id, role)
VALUES ('Đăng', 'Đỗ Hùng', 'admin', '$2a$10$PjDLq7bBWwk1awNcpLtD/OqDBOGyk9VK9OP8B4HoyE5jFsH/QVZ/6', 'admin123@gmail.com', 999999999, 'ADMIN');

INSERT INTO users (first_name, last_name, username, password, email, telegram_chat_id, role)
VALUES ('Đăng', 'Đỗ Hùng', 'manager123', '$2a$10$PjDLq7bBWwk1awNcpLtD/OqDBOGyk9VK9OP8B4HoyE5jFsH/QVZ/6', 'manager121@gmail.com', 123456799, 'MANAGER');

-- Chèn 25 mẫu Task
INSERT INTO tasks (root_task_id, title, description, due_date, priority, status, is_alerted, is_active, version, created_at, updated_at)
VALUES
    ('TASK_1', 'Phân tích yêu cầu hệ thống Task Tracker', 'Rà soát toàn bộ các tài liệu BRD và lập danh sách tính năng backend cần thực hiện cho dự án.', '2026-10-15 17:00:00', 'HIGH', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_2', 'Thiết kế CSDL PostgreSQL cho dự án', 'Tạo các bảng users, tasks, tags, alert_logs và thiết lập các khóa ngoại quan hệ.', '2026-10-20 12:00:00', 'CRITICAL', 'IN_PROGRESS', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_3', 'Tích hợp Spring Security và JWT', 'Cấu hình Filter xác thực Access Token, mã hóa mật khẩu bằng BCrypt và viết API đăng nhập.', '2026-10-18 09:30:00', 'HIGH', 'DONE', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_4', 'Xây dựng tính năng Refresh Token Rotation', 'Cấp lại Access Token mới khi hết hạn và thu hồi Refresh Token cũ để nâng cao bảo mật.', '2026-10-22 15:00:00', 'MEDIUM', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_5', 'Viết API CRUD cho Task Management', 'Triển khai các endpoint tạo task, cập nhật tiến độ, xem chi tiết và xóa task theo versioning.', '2026-10-25 18:00:00', 'HIGH', 'IN_PROGRESS', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_6', 'Tạo API tìm kiếm và lọc Task nâng cao', 'Sử dụng JPA Specification để lọc task theo status, priority, khoảng thời gian và phân trang.', '2026-10-12 10:00:00', 'HIGH', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_7', 'Cấu hình Swagger UI cho tài liệu API', 'Tích hợp Springdoc OpenAPI để xuất giao diện test API trực quan cho lập trình viên frontend.', '2026-10-05 16:00:00', 'LOW', 'DONE', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_8', 'Tích hợp Telegram Bot gửi cảnh báo trễ hạn', 'Xây dựng Bot Telegram kết nối API để bắn tin nhắn nhắc nhở trực tiếp cho người thực hiện.', '2026-10-30 11:00:00', 'CRITICAL', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_9', 'Xây dựng Scheduler tự động quét Task quá hạn', 'Lên lịch chạy background job 5 phút một lần tìm các task quá hạn và đánh dấu isAlerted.', '2026-11-01 08:00:00', 'HIGH', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_10', 'Ghi nhận nhật ký cảnh báo Alert Audit Log', 'Lưu lịch sử chi tiết mỗi lần hệ thống gửi thông báo Telegram thành công hoặc thất bại vào DB.', '2026-11-05 14:30:00', 'MEDIUM', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_11', 'Viết Unit Test cho lớp AuthServiceImpl', 'Kiểm thử các trường hợp đăng ký tài khoản trùng username, đăng nhập sai mật khẩu.', '2026-10-14 17:00:00', 'LOW', 'CANCELLED', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_12', 'Viết Unit Test cho TaskSpecification', 'Sử dụng JUnit 5 và Mockito kiểm tra tính chính xác của các câu truy vấn động CriteriaBuilder.', '2026-10-19 16:00:00', 'MEDIUM', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_13', 'Tối ưu hóa chỉ mục Database (Indexing)', 'Đánh index cho các cột root_task_id, due_date và status để tăng tốc độ truy vấn khi dữ liệu lớn.', '2026-11-10 10:00:00', 'MEDIUM', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_14', 'Sửa lỗi H2 Console không hiển thị iframe', 'Cấu hình Spring Security allow frameOptions để truy cập giao diện H2 Database khi debug.', '2026-10-02 12:00:00', 'LOW', 'DONE', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_15', 'Bổ sung tính năng User Mentions trong mô tả Task', 'Trích xuất danh sách username dạng @[fullname](username) khi người dùng nhập mô tả công việc.', '2026-10-16 15:30:00', 'MEDIUM', 'IN_PROGRESS', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_16', 'Kiểm tra hiệu năng API lấy danh sách Task', 'Sử dụng JMeter giả lập 500 truy vấn đồng thời để đo thời gian phản hồi của API Lọc Task.', '2026-11-12 09:00:00', 'HIGH', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_17', 'Refactor lại Global Exception Handler', 'Chuẩn hóa định dạng JSON trả về cho các lỗi Validation, BadRequest, NotFound và Unauthorized.', '2026-10-08 11:00:00', 'LOW', 'DONE', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_18', 'Cấu hình Cors Configuration cho Frontend Integration', 'Cho phép ReactJS/VueJS truy cập API từ domain localhost:3000 với đầy đủ HTTP Headers.', '2026-10-21 14:00:00', 'MEDIUM', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_19', 'Rà soát bảo mật OWASP Top 10 cho Backend', 'Kiểm tra lỗ hổng SQL Injection, XSS và Broken Object Level Authorization trong các endpoint.', '2026-11-15 16:30:00', 'CRITICAL', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_20', 'Viết file Dockerfile và docker-compose', 'Đóng gói ứng dụng Spring Boot và PostgreSQL container để triển khai nhanh trên server staging.', '2026-11-20 17:00:00', 'HIGH', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_21', 'Hướng dẫn intern thực tập làm quen dự án', 'Tổ chức buổi chia sẻ kiến trúc Spring Boot, Git Flow và quy trình Code Review cho các bạn intern.', '2026-10-03 10:00:00', 'LOW', 'DONE', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_22', 'Nghiên cứu nâng cấp Java 17 lên Java 21', 'Đánh giá lợi ích của Virtual Threads (Project Loom) đối với các tác vụ bắn cảnh báo bất đồng bộ.', '2026-12-01 08:30:00', 'LOW', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_23', 'Thiết lập pipeline CI/CD GitHub Actions', 'Tự động hóa quy trình build maven, chạy test case và kiểm tra chất lượng code SonarQube khi push.', '2026-11-25 13:00:00', 'MEDIUM', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_24', 'Chuẩn bị báo cáo tiến độ tuần cho Manager', 'Tổng hợp danh sách task đã hoàn thành, các rủi ro kỹ thuật phát sinh và đề xuất hướng xử lý.', '2026-10-09 16:00:00', 'HIGH', 'IN_PROGRESS', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('TASK_25', 'Họp nghiệm thu dự án Task Tracker giai đoạn 1', 'Demo toàn bộ tính năng quản lý công việc và cơ chế tự động bắn cảnh báo qua Telegram cho phòng ban.', '2026-12-15 09:00:00', 'CRITICAL', 'TODO', false, true, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Chèn quan hệ phân công công việc (Task Assignees)
INSERT INTO task_assignees (task_id, user_id) VALUES
                                                  (1, 1), (1, 9),
                                                  (2, 1),
                                                  (3, 2), (3, 3),
                                                  (4, 2),
                                                  (5, 3), (5, 4),
                                                  (6, 1),
                                                  (7, 5),
                                                  (8, 1), (8, 6),
                                                  (9, 6), (9, 7),
                                                  (10, 7),
                                                  (11, 8),
                                                  (12, 8), (12, 2),
                                                  (13, 9),
                                                  (14, 1),
                                                  (15, 3), (15, 5),
                                                  (16, 4), (16, 6),
                                                  (17, 2),
                                                  (18, 5),
                                                  (19, 9), (19, 10),
                                                  (20, 10),
                                                  (21, 10), (21, 1),
                                                  (22, 9),
                                                  (23, 10),
                                                  (24, 1), (24, 2), (24, 3),
                                                  (25, 9), (25, 10), (25, 1);
