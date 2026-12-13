package com.poly.lab5.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Workshop kèm tình trạng chỗ ngồi để hiển thị trên giao diện.
 */
@Getter
@AllArgsConstructor
public class  WorkshopKemSoCho {
    private final Workshop workshop;
    private final int soDaDangKy;
    /** Số người được nhận: sức chứa của workshop nhưng không vượt giới hạn cấu hình. */
    private final int gioiHanCho;

    /** Số chỗ còn lại được tính từ danh sách đăng ký, không lưu riêng. */
    public int getSoChoConLai() {
        return Math.max(0, gioiHanCho - soDaDangKy);
    }

    public boolean isHetCho() {
        return getSoChoConLai() == 0;
    }
}
