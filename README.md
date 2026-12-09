# Module Lịch Âm Việt Nam cho HyperOS Nội Địa (LSPosed)

Module Xposed/LSPosed giúp hiển thị **Âm lịch Việt Nam (múi giờ UTC+7, thuật toán Hồ Ngọc Đức)** trực tiếp trên màn hình khóa và thanh thông báo của **HyperOS nội địa (China ROM)**.

## Vì sao dùng LSPosed thay vì chỉ flash Magisk?
HyperOS nội địa tích hợp sẵn lịch âm Trung Quốc (UTC+8, tiếng Trung) và không có chuỗi tiếng Việt hay thuật toán lịch âm UTC+7 trong `SystemUI`. Module LSPosed sẽ hook trực tiếp vào `com.android.systemui` để chèn hoặc thay thế bằng Âm lịch Việt Nam mà không cần sửa file hệ thống (APK gốc).

## Cách biên dịch ra file `.apk`
1. **Cách nhanh (không cần cài Android Studio):**
   - Giải nén file `.zip`, đẩy toàn bộ mã nguồn lên một repo GitHub (có thể để Private).
   - Vào tab **Actions** trên GitHub -> chạy workflow **Build LSPosed APK** -> tải về file `HyperOS-LichAm-LSPosed-apk` chứa `app-debug.apk`.
2. **Cách dùng Android Studio:**
   - Mở thư mục dự án bằng Android Studio -> chọn **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Cài đặt trên máy HyperOS nội địa
1. Máy đã root (**Magisk** / **KernelSU** / **APatch**) và cài **Zygisk + LSPosed**.
2. Cài đặt file `app-debug.apk`.
3. Mở **LSPosed Manager** -> mục **Modules** -> bật **Lịch Âm HyperOS**.
4. Trong danh sách phạm vi (Scope), tick chọn **Giao diện hệ thống (`com.android.systemui`)**.
5. Khởi động lại máy (hoặc Restart SystemUI) và mở app **Lịch Âm HyperOS** để tùy chỉnh định dạng hiển thị.
