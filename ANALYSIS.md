# Phân tích Quyết định Phân quyền cấp Phương thức: `@Secured` vs `@PreAuthorize`

## 1. Yêu cầu nghiệp vụ đặc biệt
> **Nghiệp vụ:** "Chỉ người tạo ra một tác vụ (creator/owner) hoặc Product Owner (PO) mới được phép xóa tác vụ đó."

Đây là một yêu cầu phân quyền **ở cấp độ dữ liệu (Data-level/Instance-level Authorization)**, thay vì chỉ kiểm tra vai trò người dùng một cách đơn thuần (Role-based Access Control - RBAC). Để đưa ra quyết định, ta cần kiểm tra mối quan hệ giữa đối tượng cần thao tác (`taskId`) và thông tin người dùng đang thực hiện request (`authentication.name`).

---

## 2. So sánh giữa `@Secured` và `@PreAuthorize`

| Tiêu chí | `@Secured` | `@PreAuthorize` (Khuyên dùng) |
| :--- | :--- | :--- |
| **Cú pháp** | Nhận vào mảng các chuỗi đại diện cho vai trò (Roles). | Sử dụng biểu thức Spring Expression Language (SpEL). |
| **Độ linh hoạt** | Rất thấp. Chỉ kiểm tra được tĩnh các vai trò/quyền hạn. | Cực kỳ cao. Có thể kết hợp nhiều điều kiện logic phức tạp (`and`, `or`, `not`). |
| **Truy cập tham số** | Không thể truy cập các tham số truyền vào phương thức. | Truy cập trực tiếp qua tên tham số (ví dụ: `#taskId`). |
| **Gọi Service phụ trợ** | Không hỗ trợ. | Hỗ trợ gọi trực tiếp các Spring Bean khác để kiểm tra db (ví dụ: `@taskService.getTaskCreator(#taskId)`). |
| **Ví dụ sử dụng** | `@Secured("ROLE_PO")` | `@PreAuthorize("hasRole('PO') or @taskService.getTaskCreator(#taskId) == authentication.name")` |

---

## 3. Lý do lựa chọn `@PreAuthorize` cho trường hợp này
Chúng ta **ưu tiên và bắt buộc phải sử dụng `@PreAuthorize`** vì những lý do sau:

1. **Khả năng tham chiếu tham số đầu vào**: Phương thức xóa task nhận vào `taskId`. `@PreAuthorize` cho phép chúng ta lấy giá trị `taskId` này thông qua cú pháp `#taskId` để làm tham số cho các bước kiểm tra dữ liệu tiếp theo.
2. **Khả năng gọi logic nghiệp vụ từ Service**: Để biết ai là người tạo task, hệ thống cần truy vấn cơ sở dữ liệu. `@PreAuthorize` cho phép nhúng trực tiếp Spring Bean `taskService` vào biểu thức bảo mật để kiểm tra: `@taskService.getTaskCreator(#taskId)`.
3. **So sánh động với User đang đăng nhập**: Biểu thức `@PreAuthorize` cho phép lấy tên tài khoản hiện tại thông qua `authentication.name` hoặc `principal.username` để so sánh với người tạo task.
4. **Kết hợp điều kiện (Logical Operations)**: Cho phép kết hợp quyền quản trị của PO (`hasRole('PO')`) HOẶC quyền sở hữu của creator (`getTaskCreator(#taskId) == authentication.name`). Điều này `@Secured` hoàn toàn bất khả thi.
