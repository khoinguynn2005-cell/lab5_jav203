package com.poly.lab5.model;

import lombok.Data;

/**
 * Dữ liệu sinh viên nhập trên form đăng ký (chưa kiểm tra).
 */
@Data
public class FormDangKy {
    private String mssv;
    private String hoTen;
    private String email;
    private String soDienThoai;
}
