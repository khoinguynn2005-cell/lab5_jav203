package com.poly.lab5.service.notification;

import com.poly.lab5.model.LuotDangKy;
import com.poly.lab5.model.Workshop;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * SMS giả lập: tin nhắn ngắn gửi đến số điện thoại của sinh viên.
 */
@Service("thongBaoSms")
public class ThongBaoSmsService implements ThongBaoService {

    private static final DateTimeFormatter DINH_DANG_THOI_GIAN = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    @Override
    public String getTenKenh() {
        return "SMS";
    }

    @Override
    public String soanMessage(Workshop workshop, LuotDangKy luotDangKy) {
        return "SMS đến %s: %s đã đăng ký \"%s\", %s tại %s.".formatted(
                luotDangKy.getSoDienThoai(),
                luotDangKy.getMssv(),
                workshop.getTenWorkshop(),
                workshop.getThoiGianBatDau().format(DINH_DANG_THOI_GIAN),
                workshop.getDiaDiem());
    }
}
