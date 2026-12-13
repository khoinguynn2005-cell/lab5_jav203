package com.poly.lab5.controller;

import com.poly.lab5.model.DonViToChuc;
import com.poly.lab5.model.FormDangKy;
import com.poly.lab5.model.GioiHanDangKy;
import com.poly.lab5.model.KetQuaDangKy;
import com.poly.lab5.model.WorkshopKemSoCho;
import com.poly.lab5.service.DangKyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Chỉ nhận request, gọi Service và chọn view. Không chứa quy tắc nghiệp vụ.
 */
@Controller
public class DangKyWorkshopController {

    @Autowired
    private DangKyService dangKyService;

    @Autowired
    private DonViToChuc donViToChuc;

    @Autowired
    private GioiHanDangKy gioiHanDangKy;

    @GetMapping("/")
    public String trangChu() {
        return "redirect:/workshops";
    }

    @GetMapping("/workshops")
    public String hienDanhSach(Model model) {
        model.addAttribute("danhSachWorkshop", dangKyService.layDanhSachWorkshop());
        model.addAttribute("donVi", donViToChuc);
        model.addAttribute("gioiHan", gioiHanDangKy);
        return "workshop/list";
    }

    @GetMapping("/workshops/{maWorkshop}/register")
    public String hienFormDangKy(@PathVariable int maWorkshop, Model model, RedirectAttributes chuyenHuong) {
        model.addAttribute("form", new FormDangKy());
        return trangForm(maWorkshop, model, chuyenHuong);
    }

    @PostMapping("/workshops/{maWorkshop}/register")
    public String xuLyDangKy(@PathVariable int maWorkshop,
                             @ModelAttribute("form") FormDangKy form,
                             Model model,
                             RedirectAttributes chuyenHuong) {
        KetQuaDangKy ketQua = dangKyService.dangKy(maWorkshop, form);
        if (ketQua.isThanhCong()) {
            // Redirect sau khi POST để refresh trang không gửi lại đăng ký
            chuyenHuong.addFlashAttribute("thongBaoThanhCong", ketQua.getLoiNhan());
            chuyenHuong.addFlashAttribute("thongBao", ketQua.getThongBao());
            return "redirect:/workshops";
        }
        model.addAttribute("thongBaoLoi", ketQua.getLoiNhan());
        return trangForm(maWorkshop, model, chuyenHuong);
    }

    @GetMapping("/registrations")
    public String hienDanhSachDaDangKy(Model model) {
        model.addAttribute("danhSachDangKy", dangKyService.layDanhSachDangKy());
        model.addAttribute("tenCacWorkshop", dangKyService.layTenCacWorkshop());
        return "workshop/registrations";
    }

    private String trangForm(int maWorkshop, Model model, RedirectAttributes chuyenHuong) {
        Optional<WorkshopKemSoCho> thongTin = dangKyService.timWorkshop(maWorkshop);
        if (thongTin.isEmpty()) {
            chuyenHuong.addFlashAttribute("thongBaoLoi", "Không tìm thấy workshop.");
            return "redirect:/workshops";
        }
        model.addAttribute("thongTin", thongTin.get());
        return "workshop/register";
    }
}
