# StudyFlow — Quản lý Học tập & Đồng hồ Pomodoro

## 1. Giới thiệu ứng dụng
**StudyFlow** là ứng dụng di động Android được xây dựng theo phương pháp **vibe coding** với **Google AI Studio**, hỗ trợ sinh viên quản lý thời gian học tập hiệu quả theo phương pháp **Pomodoro**, kết hợp quản lý danh sách nhiệm vụ/bài tập theo môn học và theo dõi thống kê tiến độ học tập hằng ngày.

### Ý tưởng phát triển
Sinh viên thường gặp khó khăn trong việc duy trì sự tập trung khi tự học và dễ bị quá tải khi có nhiều bài tập thuộc các môn học khác nhau. StudyFlow được xây dựng theo hướng tối giản, hiện đại, hoạt động hoàn toàn ngoại tuyến (offline) để người dùng có thể bắt đầu phiên học tập ngay lập tức mà không bị phân tâm.

## 2. Chức năng chính
- **Đồng hồ Pomodoro (`Tập trung`)**:
  - Hỗ trợ 3 chế độ: *Tập trung* (25 phút), *Nghỉ ngắn* (5 phút), *Nghỉ dài* (15 phút).
  - Vòng tròn tiến độ trực quan vẽ bằng Jetpack Compose `Canvas` với hiệu ứng chuyển động mượt mà.
  - Gắn trực tiếp nhiệm vụ đang học vào phiên tập trung.
  - Tùy chỉnh linh hoạt thời lượng từ 1 đến 60 phút cho từng chế độ.
  - Tự động ghi nhận số phiên Pomodoro và số phút học khi hoàn thành phiên Tập trung.
- **Quản lý nhiệm vụ học tập (`Nhiệm vụ`)**:
  - Thêm, sửa, xóa nhiệm vụ kèm tên môn học và mức độ ưu tiên (*Cao*, *Trung bình*, *Thấp*).
  - Lọc nhanh theo trạng thái: *Tất cả*, *Đang làm*, *Đã xong*.
  - Nút **Chọn học** để chuyển nhanh sang đồng hồ Pomodoro cùng nhiệm vụ đó.
- **Thống kê học tập (`Thống kê`)**:
  - Thẻ KPI tổng quan: Phút học hôm nay, Phiên Pomodoro, Nhiệm vụ đã xong.
  - Thanh tiến độ **Mục tiêu ngày** (mặc định 120 phút/ngày).
  - Biểu đồ cột 7 ngày trong tuần (`T2` – `CN`) vẽ trực tiếp bằng Jetpack Compose `Canvas`.
  - Danh sách lịch sử các phiên tập trung gần đây.
- **Giao diện Sáng / Tối**: Chuyển đổi nhanh ngay trên thanh tiêu đề và tự động lưu lựa chọn.

## 3. Công nghệ sử dụng
- **Ngôn ngữ**: Kotlin (`2.0.21`)
- **Giao diện**: Jetpack Compose + Material Design 3 (Compose BOM `2024.10.01`)
- **Kiến trúc**: Single-Activity (`MainActivity`), `ViewModel` + `StateFlow`
- **Lưu trữ cục bộ**: `SharedPreferences` kết hợp `org.json` (`JSONObject` / `JSONArray`), hoạt động hoàn toàn offline
- **Cấu hình build**: Gradle Kotlin DSL, AGP `8.7.3`, `compileSdk = 35`, `targetSdk = 35`, `minSdk = 24`, JVM `17`
- **Công cụ**: Google AI Studio, Android Studio, Android Emulator, Git & GitHub

## 4. Cấu trúc thư mục
```text
laptrinhmobilebaiso2tnt/
├── app/                      # Mã nguồn Android (Kotlin, Compose, res, Manifest)
├── gradle/                   # Version catalog & Gradle wrapper properties
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── README.md
├── nhatky.md                 # Nhật ký thực hiện kèm ảnh minh chứng
└── images/                   # Ảnh chụp màn hình các bước thực hiện
```

## 5. Cách mở và biên dịch bằng Android Studio
1. Mở Android Studio → chọn **Open** và trỏ tới thư mục repo `laptrinhmobilebaiso2tnt`.
2. Chờ Android Studio hoàn tất **Gradle Sync** (tự động tải Gradle 8.9 theo `gradle/wrapper/gradle-wrapper.properties`).
3. Chọn **Build → Build Bundle(s) / APK(s) → Build APK(s)** để biên dịch file `.apk`, hoặc nhấn **Run** để chạy trên Android Emulator / điện thoại thật.

## 6. Nhật ký thực hiện
Xem chi tiết quá trình xây dựng prompt, sinh mã nguồn bằng Google AI Studio, push GitHub, biên dịch APK và chạy thử kèm ảnh minh họa tại [nhatky.md](nhatky.md).

## 7. Thông tin tác giả
- **Họ và tên**: Trương Nam Tú
- **MSSV**: `K235520201142`
- **Lớp**: `K59HTĐ.K01`
- **Học phần**: Phát triển ứng dụng trên thiết bị di động (Android) — Mã `TEE0419`
- **Bài tập**: Bài tập số 2 — Vibe coding ứng dụng Android với AI Studio
