package com.poly.lab5.service.notification;

import com.poly.lab5.model.LuotDangKy;
import com.poly.lab5.model.Workshop;

/**
 * Interface chung cho mọi cách gửi thông báo đăng ký workshop.
 * Thêm một cách gửi mới chỉ cần viết thêm một class thực hiện interface này.
 */
public interface ThongBaoService {
    /** Tên kênh hiển thị trên giao diện. */
    String getTenKenh();

    /** Soạn nội dung thông báo theo kiểu của kênh. */
    String soanMessage(Workshop workshop, LuotDangKy luotDangKy);
}
