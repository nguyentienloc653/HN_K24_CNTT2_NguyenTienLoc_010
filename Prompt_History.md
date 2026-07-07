# PROMPT HISTORY: HỆ THỐNG KIỂM TRA ĐIỀU KIỆN GIAO DỊCH QUỐC TẾ & eKYC (UPDATED)
## 📝 PROMPT 1: PHÂN TÍCH & ĐẶC TẢ YÊU CẦU (SRS)
* **Mục tiêu:** Thiết kế cấu trúc cơ sở dữ liệu và dựng luồng flowchart nghiệp vụ.

> **Nội dung Prompt:**
> Bạn là một Business Analyst kiêm Solution Architect chuyên nghiệp. Dựa vào yêu cầu hệ thống, hãy thực hiện hai nhiệm vụ sau:
>
> 1. Thiết kế cấu trúc bảng Database và mã nguồn Enum để lưu trữ trạng thái `KYC_Status` với 3 giá trị nghiêm ngặt: `UNVERIFIED` (Chưa xác minh), `PENDING` (Chờ duyệt), và `VERIFIED` (Đã xác minh hoàn tất) gắn liền với Entity `Customer`. Hãy mô tả rõ các trường thông tin trong bảng, kiểu dữ liệu, và mối quan hệ.
> 2. Viết luồng kiểm tra điều kiện (Flowchart dạng chữ - Step-by-step) chi tiết khi một lệnh chuyển khoản quốc tế được yêu cầu. Luồng xử lý phải bao gồm các bước: Nhận request -> Kiểm tra thông tin Customer -> Kiểm tra trạng thái KYC_Status -> Kiểm tra số tiền quy đổi sang USD -> Nếu thỏa mãn, xử lý thành công và trả về mã HTTP Status 200 (OK).

---

## 💻 PROMPT 2: LẬP TRÌNH TÍNH NĂNG BỔ SUNG
* **Mục tiêu:** Triển khai viết mã nguồn sạch (Clean Code), định nghĩa Entity, cấu hình API Endpoint với đầy đủ các trường nghiệp vụ thực tế.

> **Nội dung Prompt:**
> Bạn là một Senior Backend Developer. Hãy viết mã nguồn sạch (Clean Code), áp dụng ngôn ngữ Java Spring Boot để thực hiện các yêu cầu sau:
>
> 1. Tạo Enum `KYCStatus` với các giá trị (`UNVERIFIED`, `PENDING`, `VERIFIED`) và Entity `Customer` chứa thông tin khách hàng cùng trạng thái KYC tương ứng.
> 2. Viết một REST API với phương thức POST tại `TransferController.java` để khởi tạo một lệnh chuyển tiền quốc tế. API nhận đầu vào (Request Body) là đối tượng `InternationalTransferRequest` dạng JSON, bắt buộc phải có đủ 4 trường sau: `fromAccountNumber` (Số tài khoản gửi), `beneficiaryAccountNumber` (Số tài khoản thụ hưởng), `amount` (Số tiền giao dịch), và `currency` (Loại tiền tệ, ví dụ: VND, USD, EUR...).
> 3. Thêm logic điều kiện `If/Else` để kiểm tra điều kiện KYC dựa trên thông tin `Customer` đang thực hiện giao dịch. Hệ thống cần tự động quy đổi số tiền từ loại tiền tệ đầu vào sang USD để tính toán, mặc định tỷ giá quy đổi cố định: 1 USD = 25.000 VND. Nếu giao dịch hợp lệ, lưu xuống hệ thống và phản hồi về Client với mã HTTP Status 200 (OK).

---

## 🛠️ PROMPT 3: TỐI ƯU VÀ XỬ LÝ NGOẠI LỆ (EXCEPTION HANDLING)
* **Mục tiêu:** Áp dụng bộ bắt lỗi tập trung, trả về HTTP 403, đồng thời cấu hình ghi Log an toàn trên Server.

> **Nội dung Prompt:**
> Tiếp tục với mã nguồn ở nhiệm vụ 2, hãy tối ưu hóa việc xử lý ngoại lệ (Exception Handling) theo các tiêu chuẩn Best Practice:
>
> 1. Thiết kế và sử dụng một cơ chế xử lý lỗi tập trung (Global Exception Handler thông qua `@RestControllerAdvice`).
> 2. Khi hệ thống kiểm tra thấy giao dịch vi phạm quy tắc: "Số tiền sau quy đổi vượt quá $1000 (1000 USD) mà tài khoản Customer chưa hoàn tất xác minh KYC (trạng thái khác VERIFIED)", hãy ném ra một `BusinessException` tùy biến.
> 3. Cấu hình để Global Exception Handler bắt được lỗi này, chặn đứng quá trình xử lý và phản hồi về phía Client với đúng mã HTTP Status là 403 (Forbidden), kèm theo một cấu trúc dữ liệu JSON thông báo lỗi nhất quán: "Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC".
> 4. **Yêu cầu về Log trên Server:** Sử dụng thư viện Logger (như `@Slf4j`) để in ra một dòng log cảnh báo (`log.warn`) ngắn gọn, sạch sẽ trên console hiển thị rõ thông tin tài khoản và số tiền vi phạm trên một dòng duy nhất. Tuyệt đối không sử dụng `e.printStackTrace()` và không in ra toàn bộ mã Stack-trace rác làm bẩn hệ thống log của Server.