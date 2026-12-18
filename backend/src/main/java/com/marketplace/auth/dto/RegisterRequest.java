package com.marketplace.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO nhận dữ liệu đăng ký từ client. Backend validate ở đây; frontend validate
 * chỉ là UX.
 */
public record RegisterRequest(
        @NotBlank(message = "Email không được để trống") @Email(message = "Email không hợp lệ") @Size(max = 320, message = "Email quá dài") String email,

        @NotBlank(message = "Mật khẩu không được để trống") @Size(min = 8, max = 72, message = "Mật khẩu phải từ 8 đến 72 ký tự") String password,

        @NotBlank(message = "Tên hiển thị không được để trống") @Size(max = 100, message = "Tên hiển thị tối đa 100 ký tự") String displayName) {
}
