package com.poly.lab5.service.notification;

import com.poly.lab5.model.LuotDangKy;
import com.poly.lab5.model.Workshop;
import org.springframework.stereotype.Service;

/**
 * Thông báo nội bộ hiển thị ngay trên website.
 */
@Service("thongBaoWeb")
public class ThongBaoWebService implements ThongBaoService {

    @Override
    public String getTenKenh() {
        return "Thông báo trên website";
    }

    @Override
    public String soanMessage(Workshop workshop, LuotDangKy luotDangKy) {
        return "Xin chào %s (%s), chỗ của bạn tại workshop \"%s\" đã được ghi nhận.".formatted(
                luotDangKy.getHoTen(),
                luotDangKy.getMssv(),
                workshop.getTenWorkshop());
    }
}
