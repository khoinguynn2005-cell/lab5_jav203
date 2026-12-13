package com.poly.lab5.service.notification;

import com.poly.lab5.model.LuotDangKy;
import com.poly.lab5.model.Workshop;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * Email giả lập: chỉ soạn nội dung, không gửi thư thật.
 */
@Service("thongBaoEmail")
public class ThongBaoEmailService implements ThongBaoService {

    private static final DateTimeFormatter DINH_DANG_THOI_GIAN = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public String getTenKenh() {
        return "Email";
    }

    @Override
    public String soanMessage(Workshop workshop, LuotDangKy luotDangKy) {
        return """
                Đến: %s
                Tiêu đề: Xác nhận đăng ký workshop "%s"

                Chào %s,
                Bạn đã đăng ký thành công workshop "%s".
                Thời gian: %s
                Địa điểm: %s""".formatted(
                luotDangKy.getEmail(),
                workshop.getTenWorkshop(),
                luotDangKy.getHoTen(),
                workshop.getTenWorkshop(),
                workshop.getThoiGianBatDau().format(DINH_DANG_THOI_GIAN),
                workshop.getDiaDiem());
    }
}
