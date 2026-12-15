package org.tasktracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TagRequest {

    @NotBlank(message = "Tên thẻ không được để trống")
    @Size(max = 50, message = "Tên thẻ tối đa 50 ký tự")
    private String name;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Màu sắc phải theo định dạng hex (#RRGGBB)")
    private String color;
}
