package com.poly.lab5.config;

import com.poly.lab5.model.DonViToChuc;
import com.poly.lab5.model.GioiHanDangKy;
import com.poly.lab5.model.HocKy;
import com.poly.lab5.model.MessageThanhCong;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình hệ thống workshop. Spring gọi từng hàm @Bean một lần khi khởi động
 * và giữ object trả về. Tên bean chính là tên hàm.
 * Muốn đổi cấu hình thì sửa tại đây, không phải sửa Service hay Controller.
 */
@Configuration
public class WorkshopConfig {

    @Bean
    public HocKy hocKy() {
        return new HocKy("Fall 2026", "2026 - 2027");
    }

    @Bean
    public GioiHanDangKy gioiHanDangKy() {
        return new GioiHanDangKy(30);
    }

    @Bean
    public MessageThanhCong messageThanhCong() {
        return new MessageThanhCong("Cảm ơn bạn đã đăng ký. Hẹn gặp bạn tại workshop!");
    }

    @Bean
    public DonViToChuc donViToChuc() {
        return new DonViToChuc("Khoy", "clb.java@example.com");
    }
}
