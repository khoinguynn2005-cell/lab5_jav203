package com.poly.lab5.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Thông điệp mặc định hiển thị khi đăng ký thành công. Được tạo bằng @Bean.
 */
@Getter
@AllArgsConstructor
public class MessageThanhCong {
    private final String noiDung;
}
