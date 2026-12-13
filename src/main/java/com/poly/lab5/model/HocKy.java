package com.poly.lab5.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Thông tin học kỳ hiện tại. Class không có annotation Spring:
 * object được tạo bằng @Bean trong WorkshopConfig.
 */
@Getter
@AllArgsConstructor
public class HocKy {
    private final String ten;
    private final String namHoc;
}
