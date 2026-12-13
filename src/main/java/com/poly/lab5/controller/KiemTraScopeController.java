package com.poly.lab5.controller;

import com.poly.lab5.scope.ApplicationScopeBean;
import com.poly.lab5.scope.RequestScopeBean;
import com.poly.lab5.scope.SessionScopeBean;
import com.poly.lab5.scope.SingletonScopeBean;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Trang quan sát bean scope.
 * Controller là singleton nhưng vẫn inject được bean session/request, vì Spring
 * đưa vào một đối tượng đại diện (proxy) và chuyển lời gọi đến đúng object thật.
 */
@Controller
public class KiemTraScopeController {

    @Autowired
    private SingletonScopeBean singletonScopeBean;

    @Autowired
    private ApplicationScopeBean applicationScopeBean;

    @Autowired
    private SessionScopeBean sessionScopeBean;

    @Autowired
    private RequestScopeBean requestScopeBean;

    @GetMapping("/scope")
    public String hienTrang(Model model) {
        singletonScopeBean.visit();
        applicationScopeBean.visit();
        sessionScopeBean.visit();
        requestScopeBean.visit();

        model.addAttribute("singletonBean", singletonScopeBean);
        model.addAttribute("applicationBean", applicationScopeBean);
        model.addAttribute("sessionBean", sessionScopeBean);
        model.addAttribute("requestBean", requestScopeBean);
        return "scope/index";
    }

    /** Lưu tên người dùng vào bean của phiên hiện tại. */
    @PostMapping("/scope/name")
    public String luuTen(@RequestParam("tenNguoiDung") String tenNguoiDung) {
        sessionScopeBean.setTenNguoiDung(tenNguoiDung.trim());
        return "redirect:/scope";
    }

    /** Hủy phiên hiện tại để quan sát bean session được tạo lại. */
    @PostMapping("/scope/reset")
    public String huyPhien(HttpSession session) {
        session.invalidate();
        return "redirect:/scope";
    }
}
