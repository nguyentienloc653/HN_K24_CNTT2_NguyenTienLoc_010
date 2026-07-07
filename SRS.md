# TÀI LIỆU ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS)
### Chức năng: Kiểm soát eKYC cho Chuyển tiền Quốc tế (Cross-border Transfer)

---

## 1. Giới thiệu

Tài liệu này đặc tả yêu cầu nghiệp vụ và kỹ thuật cho tính năng kiểm soát tuân thủ phòng chống rửa tiền (AML) đối với giao dịch chuyển tiền quốc tế (Cross-border Transfer) trong hệ thống Core Banking, theo yêu cầu của Giám đốc Tuân thủ (Compliance).

**Mục tiêu:** đảm bảo mọi giao dịch chuyển khoản quốc tế có giá trị quy đổi vượt quá 1.000 USD chỉ được thực hiện khi khách hàng đã hoàn tất xác minh danh tính điện tử (eKYC).

---

## 2. Thiết kế dữ liệu

### 2.1. Enum KYC_Status

Trạng thái xác minh danh tính được lưu trữ dưới dạng Enum, gắn trực tiếp vào Entity `Customer` (quan hệ 1-1, không cần bảng riêng):

| Giá trị | Ý nghĩa | Được phép chuyển quốc tế > $1000? |
|---|---|---|
| `UNVERIFIED` | Khách hàng chưa nộp/xác minh hồ sơ định danh. | Không |
| `PENDING` | Hồ sơ định danh đã nộp, đang chờ bộ phận Compliance/eKYC xét duyệt. | Không |
| `VERIFIED` | Khách hàng đã được xác minh danh tính (eKYC) thành công. | Có |

### 2.2. Cột bổ sung trong bảng `customers`

| Cột | Kiểu dữ liệu | Bắt buộc | Ghi chú |
|---|---|---|---|
| `kyc_status` | VARCHAR(20) / Enum | Có | Lưu 1 trong 3 giá trị: `UNVERIFIED`, `PENDING`, `VERIFIED`. Mặc định = `UNVERIFIED` khi tạo khách hàng mới. |

---

## 3. Quy tắc nghiệp vụ (Business Rule)

- Tỷ giá quy đổi tạm thời dùng để đối chiếu ngưỡng: **1 USD = 25.000 VND**.
- Ngưỡng bắt buộc xác minh KYC: số tiền quy đổi ra USD **> 1.000 USD**.
- Nếu số tiền **<= 1.000 USD**: luôn cho phép giao dịch, không phân biệt trạng thái KYC.
- Nếu số tiền **> 1.000 USD**: chỉ khách hàng có trạng thái `VERIFIED` mới được phép giao dịch; `UNVERIFIED` hoặc `PENDING` sẽ bị chặn và yêu cầu cập nhật hồ sơ định danh.

---

## 4. Luồng kiểm tra rẽ nhánh (Flowchart dạng chữ)

Sơ đồ dưới đây mô tả toàn bộ luồng xử lý khi hệ thống nhận một lệnh chuyển khoản quốc tế, bao gồm 2 điểm rẽ nhánh chính: **(1)** so sánh mức giao dịch với ngưỡng $1.000, và **(2)** kiểm tra trạng thái KYC.

```
BẮT ĐẦU: Nhận yêu cầu chuyển tiền quốc tế (amount, currency)
│
▼
[Bước 1] Xác thực khách hàng qua JWT → lấy Customer từ email
│
▼
[Bước 2] Quy đổi amount → USD  (VND: amount / 25.000 | USD: giữ nguyên)
│
▼
◆ [Quyết định 1] amount_USD > 1.000 ?
   ├── KHÔNG (<= $1.000)
   │      └─▶ Cho phép giao dịch ngay, không cần kiểm tra KYC
   │            └─▶ Trả về HTTP 200 (SUCCESS)  ──▶ KẾT THÚC
   │
   └── CÓ (> $1.000)
          └─▶ ◆ [Quyết định 2] Customer.kyc_status = ?
                 ├── VERIFIED
                 │      └─▶ Cho phép giao dịch
                 │            └─▶ Trả về HTTP 200 (SUCCESS)  ──▶ KẾT THÚC
                 │
                 └── UNVERIFIED hoặc PENDING
                        └─▶ Chặn giao dịch, ném BusinessException
                              └─▶ Trả về HTTP 403 Forbidden
                                    "Giao dịch bị từ chối do tài khoản chưa hoàn tất
                                     xác minh danh tính eKYC"
                                    └─▶ KẾT THÚC
```

---

## 5. Ma trận quyết định (Decision Matrix)

Bảng tổng hợp toàn bộ các trường hợp kết hợp giữa mức giao dịch và trạng thái KYC:

| Số tiền quy đổi (USD) | KYC = UNVERIFIED | KYC = PENDING | KYC = VERIFIED |
|---|---|---|---|
| <= $1.000 | ✅ Cho phép (200) | ✅ Cho phép (200) | ✅ Cho phép (200) |
| > $1.000 | ❌ Từ chối (403) | ❌ Từ chối (403) | ✅ Cho phép (200) |

---

## 6. Xử lý ngoại lệ

Toàn bộ lỗi nghiệp vụ được xử lý tập trung qua `GlobalExceptionHandler` (`@RestControllerAdvice`), đảm bảo trả về đúng mã lỗi HTTP và không in stack-trace ra console:

| Tình huống | HTTP Status | Thông báo trả về |
|---|---|---|
| Vượt $1.000 nhưng KYC chưa VERIFIED | 403 Forbidden | "Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC" |
| Đơn vị tiền tệ không hỗ trợ | 400 Bad Request | "Đơn vị tiền tệ không được hỗ trợ: {currency}" |
| Không tìm thấy khách hàng | 404 Not Found | "Không tìm thấy khách hàng với email: {email}" |
| Dữ liệu đầu vào không hợp lệ (amount/currency trống) | 400 Bad Request | Danh sách lỗi validate theo từng field (`MethodArgumentNotValidException`) |

---

## 7. API liên quan

- **POST** `/api/v1/transfers/international` — Khởi tạo lệnh chuyển tiền quốc tế.
- **Request body:** `fromAccountNumber`, `beneficiaryAccountNumber`, `amount`, `currency`.
- **Xác thực:** yêu cầu Bearer Token (JWT) hợp lệ; khách hàng được xác định qua email trong token.
