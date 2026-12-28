# Nhật ký thực hiện Bài tập số 2: StudyFlow

- **Sinh viên:** Trương Nam Tú
- **MSSV:** `K235520201142`
- **Lớp:** `K59HTĐ.K01`
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) — Mã `TEE0419`
- **Tên sản phẩm:** StudyFlow — Ứng dụng Quản lý Học tập & Đồng hồ Pomodoro
- **Repository:** https://github.com/k235520201142-namtu/laptrinhmobilebaiso2tnt

---

## Bước 1. Xây dựng ý tưởng và tinh chỉnh prompt

### 1.1. Ý tưởng ban đầu và yêu cầu đặt ra
Em muốn xây dựng một ứng dụng Android hữu ích cho sinh viên, giao diện đẹp, hiện đại, dễ biên dịch và chạy ổn định trên **máy ảo Android Emulator** mà không phụ thuộc API bên ngoài hay kết nối Internet.

Các yêu cầu chính đặt ra cho ứng dụng **StudyFlow**:
- Giao diện hoàn toàn bằng **tiếng Việt**, thiết kế **Material 3** (hỗ trợ cả chế độ Sáng và Tối).
- Gồm 3 màn hình chính qua thanh điều hướng dưới (Bottom Navigation Bar):
  1. **Tập trung (Pomodoro):** vòng tròn đếm ngược mượt mà (25 / 5 / 15 phút), điều khiển Bắt đầu / Tạm dừng / Đặt lại / Chuyển chế độ, hiển thị nhiệm vụ đang tập trung.
  2. **Nhiệm vụ:** thêm, sửa, xóa, đánh dấu hoàn thành; gắn nhãn môn học, mức độ ưu tiên (*Cao*, *Trung bình*, *Thấp*); lọc theo trạng thái (*Tất cả*, *Đang làm*, *Đã xong*).
  3. **Thống kê:** thẻ tóm tắt tiến độ và biểu đồ cột thời gian học 7 ngày gần nhất vẽ bằng `Canvas`.
- Có sẵn **dữ liệu mẫu tiếng Việt** khi mở app lần đầu.
- Lưu trữ offline bằng `SharedPreferences` + `org.json` để tránh lỗi xung đột thư viện (KSP/kapt/Room) khi build bằng Android Studio.

### 1.2. Quá trình tinh chỉnh prompt
Ban đầu em phác thảo các tính năng chính, sau đó nhờ AI tinh chỉnh lại prompt để bổ sung rõ:
- Cấu hình Gradle Kotlin DSL, phiên bản Kotlin/AGP/Compose BOM ổn định và tương thích với Android Studio hiện hành.
- Giới hạn không dùng thư viện ngoài nặng (không Hilt, không Room, không Retrofit, không MPAndroidChart) nhằm đảm bảo biên dịch APK trơn tru.
- Yêu cầu rõ cấu trúc file Android chuẩn, dữ liệu mẫu, thiết kế màu sắc, bo góc và file `README.md` kèm thông tin tác giả.

### 1.3. Prompt cuối cùng dùng cho Google AI Studio

```text
Hãy đóng vai Senior Android Developer. Tạo cho tôi trọn bộ mã nguồn một ứng dụng Android Studio hoàn chỉnh, chạy được ngay và biên dịch ra APK không lỗi, tên là "StudyFlow" (Quản lý Học tập & Đồng hồ Pomodoro).

1. THÔNG TIN DỰ ÁN & CẤU HÌNH KỸ THUẬT
- Ngôn ngữ: Kotlin
- UI Framework: Jetpack Compose + Material 3 (chỉ 1 Activity duy nhất: MainActivity)
- Package name: com.tnt.studyflow
- Tên hiển thị ứng dụng: StudyFlow
- Cấu hình Gradle Kotlin DSL (settings.gradle.kts, build.gradle.kts gốc, app/build.gradle.kts, gradle/libs.versions.toml):
  - AGP: 8.7.3
  - Kotlin: 2.0.21 (dùng plugin org.jetbrains.kotlin.plugin.compose)
  - compileSdk = 35, targetSdk = 35, minSdk = 24
  - Java/JVM target: 17
  - Compose BOM: 2024.10.01
  - Chỉ dùng thư viện cơ bản: androidx.core:core-ktx, androidx.lifecycle:lifecycle-runtime-ktx, androidx.activity:activity-compose, androidx.compose.material3:material3, androidx.compose.material:material-icons-extended, androidx.lifecycle:lifecycle-viewmodel-compose.
- KHÔNG dùng Room, KHÔNG dùng KSP/kapt, KHÔNG dùng Hilt/Dagger, KHÔNG dùng Retrofit, KHÔNG dùng thư viện biểu đồ bên thứ 3, KHÔNG cần quyền INTERNET.
- Lưu trữ dữ liệu cục bộ (offline): dùng SharedPreferences + org.json (JSONArray/JSONObject) có sẵn trong Android SDK.
- Kiến trúc gọn gàng: StateFlow + ViewModel đơn giản (hoặc state holder rõ ràng).

2. NGÔN NGỮ & GIAO DIỆN (UI/UX)
- 100% giao diện, nhãn nút, hộp thoại, thông báo và dữ liệu mẫu bằng tiếng Việt tự nhiên.
- Thiết kế hiện đại, tối giản theo Material 3:
  - Tông màu chủ đạo: Indigo (#4F46E5) kết hợp Teal (#0D9488) làm màu nhấn nghỉ ngơi, nền sáng dịu (#F6F8FC) và hỗ trợ đầy đủ Dark Mode.
  - Card bo góc 20.dp, shadow nhẹ, khoảng cách thoáng đãng, font chữ phân cấp rõ ràng.
  - Thanh Bottom Navigation Bar 3 tab: "Tập trung", "Nhiệm vụ", "Thống kê".
  - Trên TopAppBar có tiêu đề tab và nút chuyển nhanh giao diện Sáng / Tối.

3. CHỨC NĂNG CHI TIẾT CỦA 3 MÀN HÌNH
- Tab 1 — "Tập trung" (Pomodoro Timer):
  - 3 chip chuyển chế độ: "Tập trung" (25 phút), "Nghỉ ngắn" (5 phút), "Nghỉ dài" (15 phút).
  - Vòng tròn tiến độ đếm ngược vẽ bằng Jetpack Compose Canvas (có animateFloatAsState mượt mà), ở giữa hiển thị thời gian MM:SS cỡ lớn và trạng thái.
  - Thẻ hiển thị nhiệm vụ đang chọn để tập trung (bấm để chọn nhanh từ danh sách nhiệm vụ chưa xong).
  - Hàng nút điều khiển: Đặt lại, Bắt đầu / Tạm dừng (nút tròn nổi bật ở giữa), Chuyển phiên tiếp theo.
  - Khi hết giờ một phiên Tập trung: tự động tăng bộ đếm phiên hoàn thành hôm nay, cộng phút học vào thống kê ngày tương ứng, hiển thị Snackbar chúc mừng.
  - Cho phép bấm biểu tượng bánh răng/chỉnh sửa để tùy chỉnh thời lượng 3 chế độ (ví dụ 1–60 phút để dễ kiểm thử trên máy ảo).
- Tab 2 — "Nhiệm vụ" (Quản lý bài tập/học tập):
  - Hàng bộ lọc chip: "Tất cả", "Đang làm", "Đã xong".
  - Danh sách Card nhiệm vụ gồm: Checkbox hoàn thành, tiêu đề, tên môn học (chip nhỏ), mức độ ưu tiên với badge màu riêng ("Cao" đỏ dịu, "Trung bình" cam dịu, "Thấp" xanh lá dịu), nút sửa và xóa.
  - Nút FloatingActionButton (+) mở Modal Dialog thêm/sửa nhiệm vụ (nhập tiêu đề, môn học, chọn mức ưu tiên; có kiểm tra không để trống tiêu đề).
  - Nút "Chọn học" nhanh trên mỗi nhiệm vụ chưa xong để chuyển sang tab Tập trung với nhiệm vụ đó.
- Tab 3 — "Thống kê":
  - 3 thẻ KPI tổng quan: "Phút học hôm nay", "Phiên Pomodoro", "Nhiệm vụ đã xong".
  - Biểu đồ cột 7 ngày trong tuần (T2 đến CN) vẽ bằng Jetpack Compose Canvas, có nhãn ngày, số phút trên đỉnh cột, tô nổi bật cột ngày hôm nay.
  - Thẻ "Mục tiêu ngày" kèm thanh tiến độ LinearProgressIndicator (mặc định 120 phút/ngày).
  - Danh sách tóm tắt phiên tập trung gần đây.

4. DỮ LIỆU MẪU KHỞI TẠO LẦN ĐẦU
Khi mở ứng dụng lần đầu (chưa có dữ liệu trong SharedPreferences), tự động nạp sẵn:
- 5 nhiệm vụ tiếng Việt thực tế cho sinh viên (ví dụ: "Hoàn thành Bài tập số 2 Android", "Ôn tập Jetpack Compose", "Làm slide báo cáo nhóm", "Đọc chương 4 Kỹ thuật đo", "Luyện 30 từ vựng Tiếng Anh") với môn học và mức ưu tiên đa dạng (1–2 nhiệm vụ đã đánh dấu xong).
- Dữ liệu thống kê 7 ngày mẫu (ví dụ T2..CN từ 45 đến 135 phút) để biểu đồ cột hiển thị sinh động ngay khi mở app.

5. YÊU CẦU ĐẦU RA
- Liệt kê cây thư mục dự án trước.
- Xuất đầy đủ nội dung từng file kèm đường dẫn tương đối rõ ràng, không cắt bớt code, không dùng chú thích kiểu "// TODO" hay "... giữ nguyên":
  - settings.gradle.kts
  - build.gradle.kts
  - gradle.properties
  - gradle/libs.versions.toml
  - app/build.gradle.kts
  - app/src/main/AndroidManifest.xml
  - app/src/main/res/values/strings.xml, themes.xml, colors.xml (nếu cần)
  - Toàn bộ file Kotlin trong app/src/main/java/com/tnt/studyflow/ (tách hợp lý: model, data, ui/theme, ui/screens, MainActivity.kt, StudyFlowViewModel.kt)
- Xuất thêm file README.md giới thiệu dự án StudyFlow (tên ứng dụng, ý tưởng, chức năng chính, công nghệ) và thông tin tác giả:
  - Họ và tên: Trương Nam Tú
  - MSSV: K235520201142
  - Lớp: K59HTĐ.K01
  - Học phần: Phát triển ứng dụng trên thiết bị di động (Android) - Mã TEE0419
- Đảm bảo mọi import đều chính xác, không tham chiếu icon/tài nguyên không tồn tại (chỉ dùng Material Icons có sẵn trong material-icons-extended), không dùng API bị lỗi thời hoặc yêu cầu quyền thừa.
```

### 1.4. Ảnh minh chứng Bước 1

<img src="images/1-y-tuong-prompt.png" width="600" alt="Đưa prompt hoàn chỉnh vào Google AI Studio">

---

## Bước 2. Sinh mã nguồn bằng Google AI Studio và đẩy lên GitHub

### 2.1. Sinh mã nguồn trên Google AI Studio
Mở [Google AI Studio](https://aistudio.google.com), dán bản prompt hoàn chỉnh ở Bước 1 vào khung chat (**Gemini Hydrogen**), để mô hình sinh trọn bộ mã nguồn Android Studio (Kotlin + Jetpack Compose + Material 3) và file `README.md`.

Sau lượt sinh đầu tiên, em gửi thêm prompt bổ sung: *"Tiếp tục xuất đầy đủ các file còn lại, không rút gọn."* để AI Studio xuất nốt các file cấu hình phụ trợ (`gradle/wrapper/gradle-wrapper.properties`, `app/proguard-rules.pro`, `values-night/themes.xml`, `.gitignore`, `app/.gitignore`).

Em cũng kiểm tra lại toàn bộ mã nguồn và tinh chỉnh nhỏ hai chỗ để đảm bảo hiển thị chuẩn:
- Trong `TasksScreen.kt`: sửa hàm `priorityColors` chỉ phụ thuộc trạng thái `darkTheme` của ứng dụng (tránh bị trộn màu tối khi hệ thống bật Dark Mode nhưng người dùng chọn Light Mode trong app).
- Trong `FocusScreen.kt`: thay toán tử `!!` bằng biến cục bộ `val selectedTask = uiState.selectedTask` để an toàn hơn khi biên dịch và chạy.

<img src="images/2-aistudio-sinh-code.png" width="600" alt="Cây thư mục dự án StudyFlow do Google AI Studio sinh ra">

<img src="images/3-aistudio-sinh-code.png" width="600" alt="Google AI Studio sinh cấu hình Gradle và mã nguồn">

### 2.2. Đẩy mã nguồn lên GitHub
Tổ chức đầy đủ mã nguồn, `README.md`, `nhatky.md` và thư mục `images/`, sau đó push lên repository Public tại [laptrinhmobilebaiso2tnt](https://github.com/k235520201142-namtu/laptrinhmobilebaiso2tnt).

<img src="images/4-push-github.png" width="600" alt="Push mã nguồn lên GitHub">

---

## Bước 3. Pull mã nguồn và biên dịch bằng Android Studio

1. Clone / Pull mã nguồn từ GitHub về máy tính bằng Android Studio.
2. Chờ Gradle Sync hoàn tất và tiến hành biên dịch ứng dụng ra file APK (**Build → Build Bundle(s) / APK(s) → Build APK(s)**).
3. Kiểm tra kết quả `BUILD SUCCESSFUL`.

<img src="images/5-android-studio-build.png" width="600" alt="Biên dịch APK thành công trong Android Studio">

---

## Bước 4. Chạy thử ứng dụng trên máy ảo Android Emulator

Khởi động máy ảo Android Emulator trong Android Studio và chạy ứng dụng **StudyFlow** để kiểm tra các chức năng chính:
- Đồng hồ Pomodoro (Tập trung / Nghỉ ngắn / Nghỉ dài).
- Quản lý nhiệm vụ học tập (thêm, sửa, xóa, lọc, đánh dấu hoàn thành).
- Thống kê 7 ngày và chuyển đổi giao diện Sáng / Tối.

<img src="images/6-app-chay-tren-may-ao.png" width="400" alt="Ứng dụng StudyFlow chạy trên Android Emulator">

---

## Kết luận
Qua bài tập này, em đã trải nghiệm đầy đủ quy trình **vibe coding** ứng dụng Android: từ xác định ý tưởng, tinh chỉnh prompt, dùng Google AI Studio sinh mã nguồn, quản lý phiên bản trên GitHub đến biên dịch APK và kiểm thử thực tế trên Android Emulator.
