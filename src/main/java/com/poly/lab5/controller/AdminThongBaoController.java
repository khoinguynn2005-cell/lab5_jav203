package com.poly.lab5.controller;

import com.poly.lab5.service.notification.QuanLyThongBaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Màn hình để giảng viên/admin chọn kiểu thông báo. Bài lab không yêu cầu đăng nhập.
 */
@Controller
public class AdminThongBaoController {

    @Autowired
    private QuanLyThongBaoService quanLyThongBaoService;

    @GetMapping("/admin/notification")
    public String hienTrang(Model model) {
        model.addAttribute("cacKenh", quanLyThongBaoService.getCacKenh());
        model.addAttribute("kenhDangChon", quanLyThongBaoService.layKenhDangChon());
        model.addAttribute("xemTruoc", quanLyThongBaoService.xemTruoc());
        return "admin/notification";
    }

    @PostMapping("/admin/notification")
    public String doiKenh(@RequestParam(name = "maKenh", required = false) String maKenh,
                         RedirectAttributes chuyenHuong) {
        if (quanLyThongBaoService.chonKenh(maKenh)) {
            chuyenHuong.addFlashAttribute("thongBaoThanhCong", "Đã đổi kiểu thông báo.");
        } else {
            chuyenHuong.addFlashAttribute("thongBaoLoi", "Kiểu thông báo không hợp lệ.");
        }
        return "redirect:/admin/notification";
    }
}
