package com.poly.lab5.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Một lượt đăng ký đã được ghi nhận.
 */
@Data
@Builder
public class LuotDangKy {
    private Integer ma;
    private int maWorkshop;
    private String mssv;
    private String hoTen;
    private String email;
    private String soDienThoai;
    private LocalDateTime thoiDiemDangKy;
}
