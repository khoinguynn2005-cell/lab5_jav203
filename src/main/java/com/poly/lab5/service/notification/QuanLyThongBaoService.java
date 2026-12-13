package com.poly.lab5.service.notification;

import com.poly.lab5.model.NoiDungThongBao;
import com.poly.lab5.model.LuotDangKy;
import com.poly.lab5.model.Workshop;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Giữ lựa chọn kênh thông báo của giảng viên/admin và gửi thông báo qua kênh đó.
 * Bean này là singleton nên lựa chọn áp dụng cho mọi người dùng.
 */
@Service
public class QuanLyThongBaoService {

    private static final Logger log = LoggerFactory.getLogger(QuanLyThongBaoService.class);

    /** Spring đưa vào tất cả bean kiểu ThongBaoService: khóa là tên bean. */
    @Autowired
    private Map<String, ThongBaoService> cacKenh;

    /** Có 3 bean cùng kiểu, @Qualifier chỉ rõ bean dùng làm mặc định. */
    @Autowired
    @Qualifier("thongBaoWeb")
    private ThongBaoService kenhMacDinh;

    /** null nghĩa là admin chưa chọn. volatile để mọi request thấy giá trị mới nhất. */
    private volatile ThongBaoService kenhDangChon;

    public Map<String, ThongBaoService> getCacKenh() {
        return cacKenh;
    }

    public ThongBaoService layKenhDangChon() {
        ThongBaoService daChon = kenhDangChon;
        return daChon != null ? daChon : kenhMacDinh;
    }

    /**
     * Đổi kênh đang dùng.
     *
     * @return false nếu không có kênh mang tên bean này
     */
    public boolean chonKenh(String tenBean) {
        ThongBaoService kenh = cacKenh.get(tenBean);
        if (kenh == null) {
            return false;
        }
        kenhDangChon = kenh;
        return true;
    }

    /** Gửi thông báo (giả lập) cho một lượt đăng ký thành công. */
    public NoiDungThongBao guiThongBao(Workshop workshop, LuotDangKy luotDangKy) {
        NoiDungThongBao thongBao = taoThongBao(workshop, luotDangKy);
        log.info("Gửi giả lập qua kênh {}:\n{}", thongBao.getTenKenh(), thongBao.getNoiDung());
        return thongBao;
    }

    /** Xem trước nội dung của kênh đang chọn bằng dữ liệu mẫu, không gửi. */
    public NoiDungThongBao xemTruoc() {
        Workshop workshop = new Workshop(0, "Workshop mẫu", "Diễn giả mẫu",
                LocalDateTime.of(2026, 12, 5, 8, 30), "Phòng P.301", 30);
        LuotDangKy luotDangKy = LuotDangKy.builder()
                .mssv("PS00000")
                .hoTen("Nguyễn Văn A")
                .email("sinhvien@example.com")
                .soDienThoai("0900000000")
                .build();
        return taoThongBao(workshop, luotDangKy);
    }

    private NoiDungThongBao taoThongBao(Workshop workshop, LuotDangKy luotDangKy) {
        // Lấy kênh một lần để tên kênh và nội dung luôn khớp nhau
        ThongBaoService kenh = layKenhDangChon();
        return new NoiDungThongBao(kenh.getTenKenh(),
                kenh.soanMessage(workshop, luotDangKy));
    }
}
