package com.poly.lab5.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Đơn vị tổ chức workshop. Được tạo bằng @Bean.
 */
@Getter
@AllArgsConstructor
public class DonViToChuc {
    private final String ten;
    private final String email;
}
