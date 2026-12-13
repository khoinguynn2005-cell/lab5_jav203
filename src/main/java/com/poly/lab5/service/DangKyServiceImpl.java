package com.poly.lab5.service;

import com.poly.lab5.model.NoiDungThongBao;
import com.poly.lab5.model.LuotDangKy;
import com.poly.lab5.model.FormDangKy;
import com.poly.lab5.model.GioiHanDangKy;
import com.poly.lab5.model.KetQuaDangKy;
import com.poly.lab5.model.MessageThanhCong;
import com.poly.lab5.model.Workshop;
import com.poly.lab5.model.WorkshopKemSoCho;
import com.poly.lab5.repository.DangKyRepository;
import com.poly.lab5.repository.WorkshopRepository;
import com.poly.lab5.service.notification.QuanLyThongBaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class DangKyServiceImpl implements DangKyService {

    private static final Pattern MAU_MSSV = Pattern.compile("[A-Z0-9]{4,15}");
    private static final Pattern MAU_EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final Pattern MAU_SO_DIEN_THOAI = Pattern.compile("0\\d{9}");
    private static final int DO_DAI_TEN_TOI_DA = 100;

    @Autowired
    private WorkshopRepository workshopRepository;

    @Autowired
    private DangKyRepository dangKyRepository;

    @Autowired
    private QuanLyThongBaoService quanLyThongBaoService;

    // Hai bean dưới đây được tạo bằng @Bean trong WorkshopConfig
    @Autowired
    private GioiHanDangKy gioiHanDangKy;

    @Autowired
    private MessageThanhCong messageThanhCong;

    @Override
    public List<WorkshopKemSoCho> layDanhSachWorkshop() {
        return workshopRepository.layTatCa().stream()
                .map(this::tinhSoCho)
                .toList();
    }

    @Override
    public Optional<WorkshopKemSoCho> timWorkshop(int maWorkshop) {
        return workshopRepository.timTheoMa(maWorkshop).map(this::tinhSoCho);
    }

    /**
     * synchronized: bean này là singleton, dùng chung cho mọi request. Việc kiểm tra
     * chỗ trống và lưu đăng ký phải diễn ra liền nhau để không vượt quá số chỗ.
     */
    @Override
    public synchronized KetQuaDangKy dangKy(int maWorkshop, FormDangKy form) {
        // Quy tắc 1: workshop phải tồn tại
        Optional<Workshop> timThay = workshopRepository.timTheoMa(maWorkshop);
        if (timThay.isEmpty()) {
            return KetQuaDangKy.thatBai("Không tìm thấy workshop.");
        }
        Workshop workshop = timThay.get();

        String mssv = lamSach(form.getMssv()).toUpperCase(Locale.ROOT);
        String hoTen = lamSach(form.getHoTen());
        String email = lamSach(form.getEmail());
        String soDienThoai = lamSach(form.getSoDienThoai());

        // Quy tắc 2: nhập đủ và đúng định dạng
        Optional<String> loi = kiemTraDuLieu(mssv, hoTen, email, soDienThoai);
        if (loi.isPresent()) {
            return KetQuaDangKy.thatBai(loi.get());
        }

        // Quy tắc 3: một MSSV chỉ đăng ký một workshop một lần
        if (dangKyRepository.daDangKy(maWorkshop, mssv)) {
            return KetQuaDangKy.thatBai(
                    "MSSV " + mssv + " đã đăng ký workshop này rồi.");
        }

        // Quy tắc 4: còn chỗ
        if (tinhSoCho(workshop).isHetCho()) {
            return KetQuaDangKy.thatBai(
                    "Đăng ký thất bại: workshop \"" + workshop.getTenWorkshop() + "\" đã hết chỗ.");
        }

        LuotDangKy daLuu = dangKyRepository.luu(LuotDangKy.builder()
                .maWorkshop(maWorkshop)
                .mssv(mssv)
                .hoTen(hoTen)
                .email(email)
                .soDienThoai(soDienThoai)
                .thoiDiemDangKy(LocalDateTime.now())
                .build());

        // Chỉ gửi thông báo khi đã đăng ký thành công
        NoiDungThongBao thongBao = quanLyThongBaoService.guiThongBao(workshop, daLuu);

        return KetQuaDangKy.thanhCong(
                "Đăng ký thành công workshop \"" + workshop.getTenWorkshop() + "\" cho sinh viên "
                        + hoTen + " (" + mssv + "). " + messageThanhCong.getNoiDung(),
                daLuu,
                thongBao);
    }

    @Override
    public List<LuotDangKy> layDanhSachDangKy() {
        return dangKyRepository.layTatCa();
    }

    @Override
    public Map<Integer, String> layTenCacWorkshop() {
        return workshopRepository.layTatCa().stream()
                .collect(Collectors.toMap(Workshop::getMa, Workshop::getTenWorkshop));
    }

    private WorkshopKemSoCho tinhSoCho(Workshop workshop) {
        int gioiHanCho = Math.min(workshop.getSucChua(), gioiHanDangKy.getToiDaMoiWorkshop());
        return new WorkshopKemSoCho(workshop,
                dangKyRepository.demTheoWorkshop(workshop.getMa()),
                gioiHanCho);
    }

    /** Trả về thông báo lỗi đầu tiên, hoặc rỗng nếu dữ liệu hợp lệ. */
    private Optional<String> kiemTraDuLieu(String mssv, String hoTen, String email, String soDienThoai) {
        if (mssv.isEmpty() || hoTen.isEmpty() || email.isEmpty() || soDienThoai.isEmpty()) {
            return Optional.of("Vui lòng nhập đầy đủ MSSV, họ tên, email và số điện thoại.");
        }
        if (!MAU_MSSV.matcher(mssv).matches()) {
            return Optional.of("MSSV chỉ gồm chữ cái không dấu và chữ số, dài 4 đến 15 ký tự.");
        }
        if (hoTen.length() > DO_DAI_TEN_TOI_DA) {
            return Optional.of("Họ tên không được dài quá " + DO_DAI_TEN_TOI_DA + " ký tự.");
        }
        if (!MAU_EMAIL.matcher(email).matches()) {
            return Optional.of("Email không đúng định dạng.");
        }
        if (!MAU_SO_DIEN_THOAI.matcher(soDienThoai).matches()) {
            return Optional.of("Số điện thoại phải gồm 10 chữ số và bắt đầu bằng số 0.");
        }
        return Optional.empty();
    }

    private static String lamSach(String giaTri) {
        return giaTri == null ? "" : giaTri.trim();
    }
}
