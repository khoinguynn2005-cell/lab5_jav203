package com.poly.lab5.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Số lượng đăng ký tối đa cho mỗi workshop. Được tạo bằng @Bean.
 */
@Getter
@AllArgsConstructor
public class GioiHanDangKy {
    private final int toiDaMoiWorkshop;
}
