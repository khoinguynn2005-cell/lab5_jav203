package com.poly.lab5.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Kết quả Service trả về cho Controller sau khi xử lý đăng ký.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class KetQuaDangKy {
    private final boolean thanhCong;
    private final String loiNhan;
    /** Chỉ có giá trị khi đăng ký thành công. */
    private final LuotDangKy luotDangKy;
    /** Thông báo đã gửi, chỉ có giá trị khi đăng ký thành công. */
    private final NoiDungThongBao thongBao;

    public static KetQuaDangKy thanhCong(String loiNhan, LuotDangKy luotDangKy,
                                             NoiDungThongBao thongBao) {
        return new KetQuaDangKy(true, loiNhan, luotDangKy, thongBao);
    }

    public static KetQuaDangKy thatBai(String loiNhan) {
        return new KetQuaDangKy(false, loiNhan, null, null);
    }
}
