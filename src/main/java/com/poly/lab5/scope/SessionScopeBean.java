package com.poly.lab5.scope;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

/**
 * Mỗi phiên làm việc (session) có một object riêng, nên lưu được dữ liệu của từng người.
 */
@Component
@SessionScope
public class SessionScopeBean extends ScopeInfo {

    private volatile String tenNguoiDung;

    public String getTenNguoiDung() {
        return tenNguoiDung;
    }

    public void setTenNguoiDung(String tenNguoiDung) {
        this.tenNguoiDung = tenNguoiDung;
    }
}
