# Nhắc Con • YouTube Guard

**[Tải APK v1.2.1 cho Android TV / Google TV](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/download/v1.2.1/Nhac-Con-YouTube-Guard-v1.2.1.apk)** · [Xem các bản phát hành](https://github.com/lekkmphi/nhac-con-youtube-guard/releases)

Hỗ trợ Android 6.0 trở lên. Tải tệp `.apk` đã ký để cài trực tiếp trên TV.

Ứng dụng tiếng Việt giúp bố mẹ đặt lịch xem YouTube và các ứng dụng khác trên Android TV hoặc Google TV. Ứng dụng chạy ngoại tuyến, không cần tài khoản và không yêu cầu quyền Internet.

**Tác giả** [Lê Kim Phi (@lekkmphi)](https://github.com/lekkmphi) · **Giấy phép** [MIT](LICENSE)

## Bắt đầu trên TV

1. Tải APK bằng trình duyệt trên TV hoặc chép tệp vào USB. Mở tệp bằng trình quản lý tệp trên TV và chọn **Cài đặt**. Nếu TV yêu cầu, cấp quyền cài đặt cho ứng dụng đang mở tệp rồi tắt lại quyền này sau khi cài xong.
2. Cho phép hiển thị trên ứng dụng khác và truy cập dữ liệu sử dụng. Làm theo hướng dẫn cấp quyền bổ sung nếu TV hỗ trợ, rồi chọn **Hoàn tất**.
3. Màn hình chính chọn sẵn **Về màn hình chính**. Nhấn xuống một lần để chọn **Cài đặt (Bố mẹ)**.
4. Nhập mã bằng remote. Theo mặc định, mã gồm giờ và phút theo đồng hồ 24 giờ của TV. Ví dụ, lúc 08 giờ 05 phút hãy nhập `0805` rồi chọn **OK**.

**Lưu ý về mã mở khóa**

Bàn phím hiển thị giờ TV nên trẻ có thể đoán được mã mặc định. Trong **Bảo mật**, bố mẹ có thể chọn đảo thứ tự phút và giờ hoặc cộng thêm một số phút cố định. Mã theo thời gian phù hợp để nhắc trẻ nhỏ và không bảo vệ được thiết bị trước người có quyền quản trị.

## Thiết lập bằng remote

Nhấn lên hoặc xuống để chọn nhóm. Nhấn phải hoặc OK để chuyển cột. Dùng trái và phải để điều chỉnh giá trị. Nút Back đưa con trỏ về cột trái. Ứng dụng tự lưu thay đổi.

| Nhóm | Chức năng |
| --- | --- |
| Thời gian | Hạn mức riêng từng ngày từ 15 phút đến 6 giờ, ngày lễ, giờ đi ngủ, nghỉ trưa, giờ học tối và nghỉ mắt. |
| Hiển thị & Chặn | Vị trí và kiểu đồng hồ, lời nhắc, màn khóa, tự về Home sau 10 giây hoặc chỉ nhắc nhẹ. |
| Ứng dụng | Nhấn OK để bật hoặc tắt từng ứng dụng dùng chung hạn mức. |
| Bảo mật | Quy luật mã, ân hạn 0, 10 hoặc 20 giây, khóa bàn phím trong 30 giây sau 3 hoặc 5 lần sai. |
| Hệ thống | Bật nhanh ngày lễ, tạm khóa hôm nay, xem quyền, gỡ ứng dụng an toàn và xem thông tin tác giả. |

Bản chính thức mặc định cho xem 90 phút mỗi ngày. YouTube, YouTube Kids và YouTube Music dùng chung hạn mức nếu được cài đặt. Thời gian được tính khi màn hình bật và ứng dụng đã chọn đang ở tiền cảnh, kể cả lúc duyệt hoặc tạm dừng video. Về Home sẽ dừng bộ đếm.

Hạn mức **Tắt** cho xem không giới hạn số phút. Các khung cấm vẫn có hiệu lực. Khung giờ có thể kéo qua nửa đêm. Khi giờ bắt đầu trùng giờ kết thúc, khung đó không chặn. Chế độ **Chỉ hôm nay** và thời gian được bố mẹ cộng thêm hết hiệu lực lúc sang ngày mới theo giờ TV.

Khi hết hạn mức, bố mẹ có thể mở khóa để cho xem thêm 15, 30, 60 phút hoặc tự do đến hết ngày. Nếu nhiều quy tắc cùng áp dụng, ứng dụng ưu tiên tạm khóa, sau đó là khung giờ cấm, hạn mức ngày và nghỉ mắt.

## Biên dịch từ mã nguồn

Dùng JDK 17, Android SDK Platform 35 và Gradle Wrapper đi kèm. Đặt `ANDROID_HOME` trỏ đến Android SDK hoặc mở dự án bằng Android Studio. Lần build đầu tiên cần tải công cụ và thư viện.

```sh
git clone https://github.com/lekkmphi/nhac-con-youtube-guard.git
cd nhac-con-youtube-guard
./gradlew testDebugUnitTest lintDebug assembleDebug
```

APK thử nghiệm nằm tại `app/build/outputs/apk/debug/app-debug.apk`. Bản debug lưu dữ liệu thử riêng. Để build bản phát hành, chạy `./gradlew assembleRelease` và ký APK bằng khóa riêng. Kho mã không chứa khóa ký của tác giả. Android chỉ cho cập nhật tại chỗ khi chữ ký tương thích.

## Khi TV ẩn mục cấp quyền

Khi TV đã bật gỡ lỗi và cho phép ADB, dùng `adb devices -l` để kiểm tra đúng thiết bị. Thay `<target>` bằng mã thiết bị hiển thị trong danh sách.

```sh
TARGET='<target>'
adb -s "$TARGET" install -r app/build/outputs/apk/debug/app-debug.apk
adb -s "$TARGET" shell appops set com.ytguard.tv SYSTEM_ALERT_WINDOW allow
adb -s "$TARGET" shell appops set com.ytguard.tv GET_USAGE_STATS allow
```

Mở lại ứng dụng để kiểm tra quyền. Có thể tắt gỡ lỗi khi đã thiết lập xong. Một số TV không hỗ trợ quản trị viên thiết bị hoặc hạn chế dịch vụ sau khi khởi động lại.

## Quyền riêng tư và giấy phép

Ứng dụng lưu cấu hình và tổng thời gian từng ngày trong SharedPreferences trên TV. Việc nhận diện ứng dụng đang mở dùng UsageStatsManager. Ứng dụng không lưu tiêu đề video, lịch sử nội dung hay mã vừa nhập.

Mã nguồn được phát hành theo [giấy phép MIT](LICENSE). Hãy giữ thông báo bản quyền và điều khoản giấy phép khi phân phối lại. Đây là dự án độc lập của Lê Kim Phi.
