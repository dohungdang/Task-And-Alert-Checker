package org.tasktracker.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationRequest {
    @NotBlank(message = "Tên không được để trống")
    @Size(max = 50)
    private String firstName;

    @NotBlank(message = "Họ không được để trống")
    @Size(max = 50)
    private String lastName;

    @NotBlank(message = "Username không được để trống")
    @Size(min = 6, max = 18)
    private String username;

    @NotBlank(message = "Password không được để trống")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$",
            message = "Password phải có ít nhất 8 ký tự, gồm chữ hoa, chữ thường, số và ký tự đặc biệt"
    )
    private String password;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;

    @NotNull(message = "Telegram Id không được để trống")
//    Phát triển tính năng xác thực sau
    private Long telegramChatId;
}
