package com.poly.lab5.repository;

import com.poly.lab5.model.LuotDangKy;

import java.util.List;

public interface DangKyRepository {
    /** Lưu lượt đăng ký mới và cấp mã cho nó. */
    LuotDangKy luu(LuotDangKy luotDangKy);

    /** Lấy toàn bộ lượt đăng ký. */
    List<LuotDangKy> layTatCa();

    /** Đếm số lượt đăng ký của một workshop. */
    int demTheoWorkshop(int maWorkshop);

    /** Kiểm tra sinh viên đã đăng ký workshop này chưa. */
    boolean daDangKy(int maWorkshop, String mssv);
}
