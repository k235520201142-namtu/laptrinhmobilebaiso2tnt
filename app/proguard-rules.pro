# Quy tắc ProGuard/R8 cho ứng dụng StudyFlow.
# Dự án chỉ dùng Android SDK thuần (SharedPreferences + org.json) và Jetpack Compose
# nên không cần cấu hình giữ class bổ sung cho reflection bên thứ ba.

-keepattributes SourceFile,LineNumberTable
