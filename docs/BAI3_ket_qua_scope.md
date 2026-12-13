# Bài 3: Kết quả quan sát Bean Scope

## 1. Cách kiểm tra

Chạy ứng dụng và mở trang `/scope`. Số liệu dưới đây lấy từ một lần chạy file jar ngày 25/11/2026:

- Mỗi "trình duyệt" (A, B) là một script gửi request với kho cookie riêng.
- "Tab mới" dùng chung kho cookie với A. Trường hợp này cũng đã kiểm lại bằng hai tab thật.
- Mã bean đổi ở mỗi lần chạy. Điều cần so sánh là mã **giữ nguyên hay thay đổi**.

> Việc cần làm trước khi nộp: tự thao tác lại bằng trình duyệt thật (ví dụ Chrome và Edge,
> hoặc một cửa sổ ẩn danh) rồi chèn ảnh chụp vào mục 6.

## 2. Kết quả

| Bước | Thao tác | Singleton | Application | Session | Request |
|---|---|---|---|---|---|
| 1 | A mở trang lần đầu | `cb18e4b4` | `d6ccb38a` | `8e30a497` | `8e710b3a` |
| 2 | A refresh | giữ | giữ | giữ | `830f7507` (mới) |
| 3 | A mở tab mới | giữ | giữ | giữ | `bec29a78` (mới) |
| 4 | Trình duyệt B | giữ | giữ | `323f7f04` (khác A) | `b4967ee4` (mới) |
| 5 | A hủy phiên | giữ | giữ | `67802274` (mới) | `d685bc44` (mới) |
| 6 | B xem lại sau khi A hủy phiên | giữ | giữ | `323f7f04` (giữ) | mới |
| 7 | Khởi động lại server | `ccd8aac2` (mới) | `9a7db5ba` (mới) | `fc93e785` (*) | `5735d086` (mới) |

(*) Bước 7 dùng một trình duyệt mới, nên phép thử này chỉ chứng minh singleton và application được
tạo lại. Việc session cũ mất khi tắt server (vì nằm trong bộ nhớ) chưa được kiểm bằng cùng một cookie.

**Hai người dùng khác nhau:** A lưu tên "Lan", B lưu tên "Minh". Khi xem lại, A vẫn thấy "Lan",
B vẫn thấy "Minh". Sau khi A hủy phiên, tên của A mất, tên của B còn nguyên.

**Số lượt truy cập** (trước khi khởi động lại): bean singleton và application đếm gộp mọi người
(đến 9 lượt). Bean session của A đếm 5 lượt, của B đếm 3 lượt. Bean request luôn là 1.

## 3. Trả lời câu hỏi

**Bean nào dùng chung?**
Singleton và application. Mọi tab, mọi trình duyệt, mọi người dùng thấy cùng một mã.

**Bean nào thay đổi theo request?**
Request scope. Mỗi lần tải trang là một object mới, bị hủy ngay khi trả trang xong.

**Bean nào được giữ theo session?**
Session scope. Nó giữ nguyên khi refresh hay mở tab mới vì các tab gửi cùng cookie `JSESSIONID`.
Trình duyệt khác có cookie khác nên nhận object khác. Bean bị hủy khi session bị hủy hoặc hết hạn.

**Khi nào dùng loại nào?**

| Scope | Dùng khi | Ví dụ | Cần tránh |
|---|---|---|---|
| Singleton | Xử lý hoặc dữ liệu chung, không thuộc riêng ai | Service, Repository, `QuanLyThongBaoService`, cấu hình | Lưu dữ liệu riêng của một người dùng vào biến |
| Request | Dữ liệu chỉ cần trong một lần xử lý | Thông tin theo dõi của một request | Mong dữ liệu còn ở request sau |
| Session | Dữ liệu riêng của từng người qua nhiều trang | Tên người dùng, đăng nhập, giỏ hàng | Lưu dữ liệu lớn, vì mỗi người một bản |

**Singleton khác application thế nào?**
Singleton là một object trong mỗi Spring container, được tạo ngay lúc khởi động. Application là một
object trong mỗi ứng dụng web (ServletContext). Trong lần chạy trên, bean singleton tạo lúc
22:13:51, còn bean application đến 22:13:55 mới được tạo, tức là khi trang `/scope` được mở lần đầu.

## 4. Vòng đời bean

`ScopeInfo` ghi log bằng `@PostConstruct` (sau khi tạo) và `@PreDestroy` (trước khi hủy).
Trích console:

```text
[main]            TẠO bean SingletonScopeBean mã cb18e4b4
[nio-8081-exec-7] TẠO bean ApplicationScopeBean mã d6ccb38a
[nio-8081-exec-7] TẠO bean SessionScopeBean mã 8e30a497
[nio-8081-exec-7] TẠO bean RequestScopeBean mã 8e710b3a
[nio-8081-exec-7] HỦY bean RequestScopeBean mã 8e710b3a
...
[nio-8081-exec-6] HỦY bean SessionScopeBean mã 8e30a497     <- khi bấm "Hủy phiên"
```

Bean session và request được tạo **khi được dùng lần đầu**, không phải ngay lúc phiên hoặc request
bắt đầu.

## 5. Bean tạo bằng annotation và bean tạo bằng class cấu hình

| | Annotation (`@Service`, `@Component`...) | `@Bean` trong `@Configuration` |
|---|---|---|
| Đặt ở đâu | Trên class | Trên hàm |
| Ai gọi `new` | Spring | Code trong hàm |
| Tên mặc định | Tên class, viết thường chữ đầu | Tên hàm |
| Trong bài | `DangKyServiceImpl`, `QuanLyThongBaoService`, 4 bean scope | `hocKy`, `gioiHanDangKy`, `messageThanhCong`, `donViToChuc` |
| Phù hợp khi | Class do mình viết, chứa xử lý | Cần tự đưa giá trị vào, hoặc class từ thư viện |

Các bean cấu hình được dùng ở:

| Bean | Nơi inject | Hiển thị |
|---|---|---|
| `gioiHanDangKy` | Service, Controller | Giới hạn chỗ và dòng thông tin ở trang danh sách |
| `messageThanhCong` | Service | Cuối thông báo đăng ký thành công |
| `donViToChuc` | Controller, Thymeleaf (`${@donViToChuc...}`) | Email liên hệ, đầu trang |
| `hocKy` | Thymeleaf (`${@hocKy...}`) | Đầu trang |

## 6. Ảnh chụp của sinh viên

- [ ] Refresh trang
- [ ] Tab mới
- [ ] Trình duyệt khác hoặc cửa sổ ẩn danh
- [ ] Hai người dùng (hai tên khác nhau)
