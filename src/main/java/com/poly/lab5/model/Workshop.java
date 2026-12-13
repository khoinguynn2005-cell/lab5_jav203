package com.poly.lab5.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Thông tin một workshop. Đây là đối tượng dữ liệu, không phải Spring Bean.
 */
@Data
@AllArgsConstructor
public class Workshop {
    private int ma;
    private String tenWorkshop;
    private String dienGia;
    private LocalDateTime thoiGianBatDau;
    private String diaDiem;
    private int sucChua;
}
