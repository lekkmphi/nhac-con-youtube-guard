# Nhắc Con Mobile

**[Tải APK Mobile v1.0.0 đã ký · 153.359 byte](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/download/mobile-v1.0.0/Nhac-Con-Mobile-v1.0.0.apk)** · [GitHub Releases](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/tag/mobile-v1.0.0) · [Bản Android TV](../README.md#android-tv-và-google-tv)

Ứng dụng cảm ứng cho **điện thoại và máy tính bảng Android 6.0 trở lên**. Dùng riêng trên từng máy, không cần đăng nhập, không điều khiển TV và không đồng bộ qua mạng. Bản 1.0.0 dùng mã gói `com.ytguard.mobile`. Dữ liệu của bản TV vẫn ở trên TV.

| Điện thoại | Máy tính bảng |
| --- | --- |
| <img src="images/phone.jpg" alt="Thời gian còn lại trên điện thoại" width="210"> | <img src="images/tablet.jpg" alt="Màn hình chính trên máy tính bảng" width="500"> |

[Điện thoại ngang](images/phone-landscape.jpg) · [Máy tính bảng dọc](images/tablet-portrait.jpg) · [Màn hình cấp quyền](images/setup.jpg)

## Cài đặt

1. [Tải Nhac-Con-Mobile-v1.0.0.apk](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/download/mobile-v1.0.0/Nhac-Con-Mobile-v1.0.0.apk) rồi mở tệp trên máy của con. Nếu Android hỏi, chỉ cho phép cài từ ứng dụng đang mở tệp. Tắt lại quyền cài từ nguồn ngoài sau khi cài xong.
2. Mở **Nhắc Con**, lần lượt chọn **Hiện trên ứng dụng khác** và **Truy cập dữ liệu sử dụng**. Tìm Nhắc Con trong từng danh sách và bật. Hai quyền này dùng để hiện màn hình nghỉ và tính thời gian ứng dụng ở phía trước.
3. Trên Android 13 trở lên có thể cho phép thông báo trạng thái. Mục này cũng có trong cài đặt ứng dụng của Android. Trở lại Nhắc Con và kiểm tra dòng **Đang hoạt động**.
4. Chọn **Cài đặt bố mẹ**. Mã ban đầu gồm giờ và phút trên máy theo dạng 24 giờ, ví dụ 08 giờ 05 phút nhập `0805` rồi nhấn **OK**.

> [!WARNING]
> Trẻ có thể đoán mã theo giờ trên thanh trạng thái. Trong **Bảo mật**, bố mẹ có thể đảo phút và giờ hoặc cộng thêm số phút đã chọn. Mã thời gian chỉ giúp hạn chế thao tác ngoài ý muốn. Người có quyền vào cài đặt Android vẫn có thể thu hồi quyền, dừng hoặc gỡ ứng dụng.

## Đặt lịch

- **Thời gian** mặc định 90 phút mỗi ngày. Chọn lịch riêng từng ngày từ 15 phút đến 6 giờ hoặc không giới hạn. Có lịch ngày lễ, nghỉ mắt, giờ đi ngủ, nghỉ trưa và giờ học tối.
- **Ứng dụng** mặc định tính chung YouTube, YouTube Kids và YouTube Music nếu có cài. Có thể thêm ứng dụng khác trong danh sách. Khi một ứng dụng được chọn ở phía trước, thời gian duyệt và tạm dừng cũng được tính. Về Home hoặc tắt màn hình để dừng tính.
- **Hiển thị và chặn** cho phép đổi vị trí đồng hồ, lời nhắc và hành vi hết giờ. Màn hình nghỉ che ứng dụng được quản lý. Máy vẫn dùng được cho việc khác. Bản di động không tắt nguồn hoặc yêu cầu quyền quản trị viên thiết bị.
- **Cài đặt bố mẹ** cho phép tạm khóa, cộng 15, 30, 60 phút hoặc xem tự do hôm nay. Vào **Hệ thống** để đặt lại số đã xem hôm nay. Cộng giờ không tự bỏ khung giờ cấm.

## Shorts và kênh YouTube

Hai chức năng thử nghiệm này chỉ áp dụng cho ứng dụng YouTube chính thức trên Android. Không cần bật để dùng bộ đếm giờ.

- **Shorts** — Vào **Ứng dụng**, bật **Chặn YouTube Shorts** và cấp **Trợ năng cho Shorts**. Nhắc Con tìm mã giao diện trình phát để quay lại. Không ẩn danh sách đề xuất. Nếu YouTube thay đổi giao diện hoặc không cung cấp mã, Shorts có thể vẫn phát.
- **Chặn kênh** — Mở **Truy cập thông báo**, cho phép **Nhắc Con • Nhận diện kênh YouTube**, kiểm tra **Chặn kênh YouTube** và **Nút chặn khi tạm dừng** đều bật. Tạm dừng video đang phát. Nếu YouTube gửi tên kênh cho Android, chọn **Chặn kênh**, kiểm tra tên rồi xác nhận. Khi phát lại, Nhắc Con yêu cầu tạm dừng và đưa về Home.
- **Bỏ chặn** — Nhập mã bố mẹ, vào **Ứng dụng → Kênh đã chặn**, chọn kênh rồi xác nhận.

[Ảnh minh họa nút chặn với trình phát mẫu](images/pause-demo.jpg)

Truy cập thông báo là quyền rộng của Android. Nhắc Con dùng quyền này để truy cập phiên phát YouTube và không xử lý nội dung thông báo. Tên kênh được so khớp theo thông tin phiên phát, có thể thiếu, trùng hoặc thay đổi. Trợ năng chỉ nhận sự kiện giao diện của `com.google.android.youtube`. Không ghi lịch sử xem, phím bấm hoặc mã mở khóa.

Nếu Android hạn chế cấp quyền cho APK ngoài cửa hàng, chỉ tiếp tục khi tin tưởng nguồn tệp. Sau khi khởi động lại máy, nếu không thấy bộ đếm, mở Nhắc Con và kiểm tra các quyền cùng giới hạn chạy nền. Chế độ chia đôi màn hình và video nổi có thể làm thay đổi ứng dụng Android báo đang ở phía trước.

## Kiểm thử và biên dịch

Đã chạy trên máy ảo Android 15 với kích thước điện thoại và máy tính bảng theo cả hai hướng. Đã thử bộ đếm, Home, khóa, mã bố mẹ và mở khóa. Chặn kênh và Shorts được thử bằng trình phát mẫu có tên kênh và mã giao diện mô phỏng. Chưa xác nhận trên YouTube thật hoặc phần cứng di động.

Chạy từ thư mục gốc của dự án với JDK 17 và Android SDK 35.

```sh
./gradlew :mobile:testDebugUnitTest :mobile:lintDebug :mobile:assembleDebug :mobile:assembleRelease
```

Khi biên dịch, mô-đun `mobile` dùng chung quy tắc lịch, tính giờ, xác thực mã và hình minh họa với bản TV. Phần nhận diện kênh nằm trong mô-đun Mobile. Bản thử có đuôi gói `.debug`. APK phát hành nằm trong `mobile/build/outputs/apk/release/`. Khi tự biên dịch cần ký bằng khóa của mình.

## Kiểm tra tệp tải về

SHA-256 của `Nhac-Con-Mobile-v1.0.0.apk` đã ký

```text
2bc13a2a30f455b4f20713eb13111fa2c35327a49f5a53538781223a38647230
```

Chỉ dùng mã này cho bản Mobile v1.0.0. Nếu kết quả khác, hãy tải lại từ trang phát hành trước khi cài.

Tác giả Lê Kim Phi (@lekkmphi) · [Giấy phép MIT](../LICENSE).
