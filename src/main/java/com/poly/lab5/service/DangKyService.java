package com.poly.lab5.service;

import com.poly.lab5.model.LuotDangKy;
import com.poly.lab5.model.FormDangKy;
import com.poly.lab5.model.KetQuaDangKy;
import com.poly.lab5.model.WorkshopKemSoCho;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Nghiệp vụ đăng ký workshop. Controller chỉ làm việc qua interface này.
 */
public interface DangKyService {
    /** Danh sách workshop kèm số chỗ còn lại. */
    List<WorkshopKemSoCho> layDanhSachWorkshop();

    /** Một workshop kèm số chỗ còn lại. */
    Optional<WorkshopKemSoCho> timWorkshop(int maWorkshop);

    /** Kiểm tra các quy tắc nghiệp vụ và ghi nhận đăng ký. */
    KetQuaDangKy dangKy(int maWorkshop, FormDangKy form);

    /** Danh sách các lượt đăng ký. */
    List<LuotDangKy> layDanhSachDangKy();

    /** Tên workshop theo mã, dùng khi hiển thị danh sách đăng ký. */
    Map<Integer, String> layTenCacWorkshop();
}
