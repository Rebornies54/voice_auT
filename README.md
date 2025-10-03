# Voice Chat App

Ứng dụng ghi âm và trò chuyện thoại được xây dựng bằng Kotlin và Jetpack Compose.

## Tính năng

- Giao diện hiện đại với gradient background
- Nút điều khiển ghi âm chính
- Menu tùy chọn bên phải (night mode, type, transcript)
- Thiết kế responsive và thân thiện với người dùng

## Cấu trúc dự án

```
app/
├── src/main/java/com/example/voicechat/
│   ├── MainActivity.kt          # Activity chính
│   └── ui/theme/               # Theme và styling
├── src/main/res/
│   ├── values/                 # Resources
│   └── xml/                    # Backup và data extraction rules
└── build.gradle               # Dependencies
```

## Cài đặt

1. Mở project trong Android Studio
2. Sync Gradle files
3. Chạy ứng dụng trên thiết bị hoặc emulator

## Yêu cầu

- Android API 24+ (Android 7.0)
- Kotlin 1.9.10
- Jetpack Compose
- Android Gradle Plugin 8.1.4

## Permissions

Ứng dụng yêu cầu các quyền sau:
- `RECORD_AUDIO`: Để ghi âm
- `WRITE_EXTERNAL_STORAGE`: Để lưu file âm thanh
