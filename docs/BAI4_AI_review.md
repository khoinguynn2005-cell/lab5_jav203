# Bài 4: Dùng AI review Spring Bean và Dependency Injection

## Cách làm

1. Mở một cuộc trò chuyện với ChatGPT hoặc Gemini.
2. Lần lượt chép từng khối **Prompt đã hỏi** (đã kèm code) và gửi, giữ cùng một cuộc trò chuyện.
3. Dán **nguyên văn** phản hồi vào mục "Phản hồi của AI".
4. Kiểm chứng trước khi tin. AI có thể trả lời sai.
5. Điền bảng góp ý: áp dụng hay không, vì sao. Từ chối một góp ý có lý do cũng là kết quả tốt.
6. Nếu sửa code, chạy lại ứng dụng rồi ghi code trước và sau.

Mã nguồn trong các prompt được chép từ project lúc tạo file này.

## Câu 1: Review cách tổ chức Controller - Service - Repository giả lập

### Prompt đã hỏi

````text
Tôi là sinh viên đang học Spring Boot. Đây là bài lab đăng ký workshop, dữ liệu chỉ lưu trong bộ nhớ, không dùng database. Hãy review cách tổ chức Controller - Service - Repository giả lập:
1. Có tầng nào đang làm việc không thuộc vai trò của nó không?
2. Có lỗi nào khi nhiều người đăng ký cùng lúc không?
3. Đề xuất tối đa 3 cải tiến phù hợp với bài lab, mỗi cải tiến kèm lý do và code.

// ===== DangKyWorkshopController.java =====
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

// ===== DangKyService.java =====
/**
 * Nghiệp vụ đăng ký workshop. Controller chỉ làm việc qua interface này.
 */
public interface DangKyService {
    /** Danh sách workshop kèm số chỗ còn lại. */
    List<WorkshopKemSoCho> layDanhSachWorkshop();

    /** Một workshop kèm số chỗ còn lại. */
    Optional<WorkshopKemSoCho> timWorkshop(int maWorkshop);

    /** Kiểm tra các quy tắc nghiệp vụ và ghi nhận đăng ký. */
    KetQuaDangKy dangKy(int maWorkshop, FormDangKy form);

    /** Danh sách các lượt đăng ký. */
    List<LuotDangKy> layDanhSachDangKy();

    /** Tên workshop theo mã, dùng khi hiển thị danh sách đăng ký. */
    Map<Integer, String> layTenCacWorkshop();
}

// ===== DangKyServiceImpl.java =====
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

// ===== DangKyRepository.java =====
public interface DangKyRepository {
    /** Lưu lượt đăng ký mới và cấp mã cho nó. */
    LuotDangKy luu(LuotDangKy luotDangKy);

    /** Lấy toàn bộ lượt đăng ký. */
    List<LuotDangKy> layTatCa();

    /** Đếm số lượt đăng ký của một workshop. */
    int demTheoWorkshop(int maWorkshop);

    /** Kiểm tra sinh viên đã đăng ký workshop này chưa. */
    boolean daDangKy(int maWorkshop, String mssv);
}

// ===== DangKyTrongBoNhoRepository.java =====
/**
 * Repository giả lập: danh sách đăng ký lưu trong bộ nhớ, mất khi tắt ứng dụng.
 * Bean này là singleton nên dùng collection an toàn khi nhiều request truy cập cùng lúc.
 */
@Repository
public class DangKyTrongBoNhoRepository implements DangKyRepository {

    private final List<LuotDangKy> cacLuotDangKy = new CopyOnWriteArrayList<>();
    private final AtomicInteger boDemMa = new AtomicInteger();

    @Override
    public LuotDangKy luu(LuotDangKy luotDangKy) {
        luotDangKy.setMa(boDemMa.incrementAndGet());
        cacLuotDangKy.add(luotDangKy);
        return luotDangKy;
    }

    @Override
    public List<LuotDangKy> layTatCa() {
        return List.copyOf(cacLuotDangKy);
    }

    @Override
    public int demTheoWorkshop(int maWorkshop) {
        return (int) cacLuotDangKy.stream()
                .filter(r -> r.getMaWorkshop() == maWorkshop)
                .count();
    }

    @Override
    public boolean daDangKy(int maWorkshop, String mssv) {
        return cacLuotDangKy.stream()
                .anyMatch(r -> r.getMaWorkshop() == maWorkshop
                        && r.getMssv().equalsIgnoreCase(mssv));
    }
}

// ===== WorkshopTrongBoNhoRepository.java =====
/**
 * Repository giả lập: danh sách workshop mẫu lưu trong bộ nhớ.
 * Dữ liệu chỉ được ghi trong constructor, sau đó chỉ đọc.
 */
@Repository
public class WorkshopTrongBoNhoRepository implements WorkshopRepository {

    private final Map<Integer, Workshop> cacWorkshop = new LinkedHashMap<>();

    public WorkshopTrongBoNhoRepository() {
        themWorkshop(new Workshop(1, "Spring Boot cho người mới bắt đầu", "ThS. Nguyễn Văn An",
                LocalDateTime.of(2026, 12, 5, 8, 30), "Phòng P.301", 30));
        themWorkshop(new Workshop(2, "Làm việc nhóm với Git và GitHub", "KS. Trần Thị Bình",
                LocalDateTime.of(2026, 12, 8, 13, 30), "Phòng Lab L.202", 2));
        themWorkshop(new Workshop(3, "Thiết kế REST API", "ThS. Lê Minh Châu",
                LocalDateTime.of(2026, 12, 12, 8, 30), "Phòng P.405", 25));
        themWorkshop(new Workshop(4, "Ứng dụng AI trong lập trình", "TS. Phạm Quốc Dũng",
                LocalDateTime.of(2026, 12, 19, 9, 0), "Hội trường A", 50));
    }

    private void themWorkshop(Workshop workshop) {
        cacWorkshop.put(workshop.getMa(), workshop);
    }

    @Override
    public List<Workshop> layTatCa() {
        return new ArrayList<>(cacWorkshop.values());
    }

    @Override
    public Optional<Workshop> timTheoMa(int ma) {
        return Optional.ofNullable(cacWorkshop.get(ma));
    }
}
````

### Cách tự kiểm chứng câu trả lời

- Đối chiếu từng góp ý với code: chỗ AI nhắc đến có thật không?
- Sau khi sửa, thử lại: đăng ký đúng, đăng ký trùng, đăng ký khi hết chỗ.

### Phản hồi của AI

- Công cụ (ChatGPT/Gemini):
- Ngày hỏi:

> Dán nguyên văn phản hồi vào đây.

### Phần sinh viên tự chỉnh sửa

| Góp ý của AI | Áp dụng? | Lý do của em | File đã sửa |
|---|---|---|---|
|  |  |  |  |
|  |  |  |  |

Code trước khi sửa:

```java
```

Code sau khi sửa:

```java
```

## Câu 2: Kiểm tra cách dùng @Autowired, @Service, @Repository, @Component

### Prompt đã hỏi

````text
Tiếp tục project trên. Hãy kiểm tra cách tôi dùng @Autowired, @Service, @Repository, @Component và @Configuration/@Bean:
1. Có class nào dùng sai annotation không?
2. Tôi đang inject vào field. So với inject qua constructor thì khác gì, bài lab này nên dùng cách nào?
3. @Component, @Service, @Repository khác nhau thực sự ở đâu?

// ===== QuanLyThongBaoService.java =====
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

// ===== WorkshopConfig.java =====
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
        return new DonViToChuc("Câu lạc bộ Lập trình Java", "clb.java@example.com");
    }
}

// ===== SingletonScopeBean.java =====
/**
 * Scope mặc định: cả ứng dụng chỉ có một object, tạo ngay lúc khởi động.
 */
@Component
public class SingletonScopeBean extends ScopeInfo {
}
````

### Cách tự kiểm chứng câu trả lời

- Thử đổi một annotation theo lời AI, chạy lại và xem ứng dụng có còn hoạt động không.
- So với slide 5: cách inject vào field, constructor và tham số.

### Phản hồi của AI

- Công cụ (ChatGPT/Gemini):
- Ngày hỏi:

> Dán nguyên văn phản hồi vào đây.

### Phần sinh viên tự chỉnh sửa

| Góp ý của AI | Áp dụng? | Lý do của em | File đã sửa |
|---|---|---|---|
|  |  |  |  |
|  |  |  |  |

Code trước khi sửa:

```java
```

Code sau khi sửa:

```java
```

## Câu 3: Khi nào cần dùng @Qualifier

### Prompt đã hỏi

````text
Khi nào cần dùng @Qualifier trong Spring? Dựa trên code sau, hãy giải thích:
1. Nếu bỏ @Qualifier("thongBaoWeb") thì chuyện gì xảy ra, vì sao?
2. @Qualifier khác @Primary thế nào?
3. Inject Map<String, ThongBaoService> hoạt động ra sao?

// ===== ThongBaoService.java =====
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

// ===== ThongBaoEmailService.java =====
/**
 * Email giả lập: chỉ soạn nội dung, không gửi thư thật.
 */
@Service("thongBaoEmail")
public class ThongBaoEmailService implements ThongBaoService {

    private static final DateTimeFormatter DINH_DANG_THOI_GIAN = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public String getTenKenh() {
        return "Email";
    }

    @Override
    public String soanMessage(Workshop workshop, LuotDangKy luotDangKy) {
        return """
                Đến: %s
                Tiêu đề: Xác nhận đăng ký workshop "%s"

                Chào %s,
                Bạn đã đăng ký thành công workshop "%s".
                Thời gian: %s
                Địa điểm: %s""".formatted(
                luotDangKy.getEmail(),
                workshop.getTenWorkshop(),
                luotDangKy.getHoTen(),
                workshop.getTenWorkshop(),
                workshop.getThoiGianBatDau().format(DINH_DANG_THOI_GIAN),
                workshop.getDiaDiem());
    }
}

// ===== ThongBaoSmsService.java =====
/**
 * SMS giả lập: tin nhắn ngắn gửi đến số điện thoại của sinh viên.
 */
@Service("thongBaoSms")
public class ThongBaoSmsService implements ThongBaoService {

    private static final DateTimeFormatter DINH_DANG_THOI_GIAN = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    @Override
    public String getTenKenh() {
        return "SMS";
    }

    @Override
    public String soanMessage(Workshop workshop, LuotDangKy luotDangKy) {
        return "SMS đến %s: %s đã đăng ký \"%s\", %s tại %s.".formatted(
                luotDangKy.getSoDienThoai(),
                luotDangKy.getMssv(),
                workshop.getTenWorkshop(),
                workshop.getThoiGianBatDau().format(DINH_DANG_THOI_GIAN),
                workshop.getDiaDiem());
    }
}

// ===== ThongBaoWebService.java =====
/**
 * Thông báo nội bộ hiển thị ngay trên website.
 */
@Service("thongBaoWeb")
public class ThongBaoWebService implements ThongBaoService {

    @Override
    public String getTenKenh() {
        return "Thông báo trên website";
    }

    @Override
    public String soanMessage(Workshop workshop, LuotDangKy luotDangKy) {
        return "Xin chào %s (%s), chỗ của bạn tại workshop \"%s\" đã được ghi nhận.".formatted(
                luotDangKy.getHoTen(),
                luotDangKy.getMssv(),
                workshop.getTenWorkshop());
    }
}

// ===== QuanLyThongBaoService.java =====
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
````

### Cách tự kiểm chứng câu trả lời

- Tạm xóa dòng `@Qualifier("thongBaoWeb")`, chạy lại, đọc thông báo lỗi và so với lời AI. Xong thì hoàn tác.

### Phản hồi của AI

- Công cụ (ChatGPT/Gemini):
- Ngày hỏi:

> Dán nguyên văn phản hồi vào đây.

### Phần sinh viên tự chỉnh sửa

| Góp ý của AI | Áp dụng? | Lý do của em | File đã sửa |
|---|---|---|---|
|  |  |  |  |
|  |  |  |  |

Code trước khi sửa:

```java
```

Code sau khi sửa:

```java
```

## Câu 4: Khác nhau giữa singleton, request scope, session scope

### Prompt đã hỏi

````text
Hãy giải thích sự khác nhau giữa singleton, request scope và session scope dựa trên code sau. Cho biết khi refresh, mở tab mới, mở trình duyệt khác thì mã của từng bean thay đổi thế nào, vì sao một controller singleton lại inject được bean session và request, và khi nào nên dùng từng loại.

// ===== ScopeInfo.java =====
/**
 * Phần chung của các bean dùng để quan sát scope. Class này không phải bean.
 * Mỗi object có mã và thời điểm tạo riêng: mã đổi nghĩa là Spring đã tạo object mới.
 */
public abstract class ScopeInfo {

    private static final Logger log = LoggerFactory.getLogger(ScopeInfo.class);

    private final String ma = UUID.randomUUID().toString().substring(0, 8);
    private final LocalDateTime thoiDiemTao = LocalDateTime.now();
    private final AtomicInteger soLuotTruyCap = new AtomicInteger();

    /** Spring gọi sau khi tạo bean. */
    @PostConstruct
    void khiTao() {
        log.info("TẠO bean {} mã {}", getClass().getSimpleName(), ma);
    }

    /** Spring gọi trước khi hủy bean. */
    @PreDestroy
    void khiHuy() {
        log.info("HỦY bean {} mã {}", getClass().getSimpleName(), ma);
    }

    /** Ghi nhận thêm một lượt truy cập vào object này. */
    public void visit() {
        soLuotTruyCap.incrementAndGet();
    }

    public String getMa() {
        return ma;
    }

    public LocalDateTime getThoiDiemTao() {
        return thoiDiemTao;
    }

    public int getSoLuotTruyCap() {
        return soLuotTruyCap.get();
    }
}

// ===== SingletonScopeBean.java =====
/**
 * Scope mặc định: cả ứng dụng chỉ có một object, tạo ngay lúc khởi động.
 */
@Component
public class SingletonScopeBean extends ScopeInfo {
}

// ===== ApplicationScopeBean.java =====
/**
 * Một object cho cả ứng dụng web, tạo khi được dùng lần đầu.
 */
@Component
@ApplicationScope
public class ApplicationScopeBean extends ScopeInfo {
}

// ===== SessionScopeBean.java =====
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

// ===== RequestScopeBean.java =====
/**
 * Mỗi request có một object mới, bị hủy khi request kết thúc.
 */
@Component
@RequestScope
public class RequestScopeBean extends ScopeInfo {
}

// ===== KiemTraScopeController.java =====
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
````

### Cách tự kiểm chứng câu trả lời

- So lời AI với bảng quan sát trong `BAI3_ket_qua_scope.md` và với trang `/scope`.

### Phản hồi của AI

- Công cụ (ChatGPT/Gemini):
- Ngày hỏi:

> Dán nguyên văn phản hồi vào đây.

### Phần sinh viên tự chỉnh sửa

| Góp ý của AI | Áp dụng? | Lý do của em | File đã sửa |
|---|---|---|---|
|  |  |  |  |
|  |  |  |  |

Code trước khi sửa:

```java
```

Code sau khi sửa:

```java
```

## Kết luận của sinh viên

- Điều em học được:
- Góp ý của AI mà em thấy sai hoặc không phù hợp:
