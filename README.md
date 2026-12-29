# Nhắc Con • YouTube Guard

Ứng dụng tiếng Việt giúp bố mẹ đặt lịch xem YouTube trên **Android TV và Google TV từ Android 6.0**. Điều khiển bằng remote, hoạt động ngoại tuyến và lưu dữ liệu ngay trên TV. Không cần tài khoản hay điện thoại.

**[Tải APK v1.3.0 đã ký](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/download/v1.3.0/Nhac-Con-YouTube-Guard-v1.3.0.apk)** · [Các bản phát hành](https://github.com/lekkmphi/nhac-con-youtube-guard/releases) · [Tác giả Lê Kim Phi (@lekkmphi)](https://github.com/lekkmphi) · [Giấy phép MIT](LICENSE)

| Thời gian còn lại | Màn hình hết giờ |
| --- | --- |
| [![Màn hình chính với hạn mức 15 phút](docs/images/dashboard.jpg)](docs/images/dashboard.jpg) | [![Màn hình chú công an với lời nhắc và bộ đếm ở góc phải](docs/images/lock.jpg)](docs/images/lock.jpg) |

Ảnh chụp trên Mi Box dùng lịch minh họa 15 phút. Nhấn vào ảnh để xem lớn. Khi cài mới, hạn mức mặc định là **90 phút mỗi ngày**.

## Cài đặt và cập nhật

### Dùng USB hoặc trình duyệt trên TV

1. Mở [trang tải bản mới nhất](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/latest). Trong **Assets**, chọn tệp có đuôi `.apk`. Hai tệp **Source code** dành cho người muốn tự biên dịch.
2. Tải trực tiếp bằng trình duyệt trên TV hoặc tải về máy tính, chép tệp vào USB và cắm vào TV. Dùng trình quản lý tệp trên TV mở APK.
3. Nếu Android yêu cầu, mở **Cài đặt → Ứng dụng → Quyền truy cập đặc biệt → Cài ứng dụng không rõ nguồn gốc**. Cho phép riêng trình quản lý tệp hoặc trình duyệt vừa dùng. Trên một số TV, mục này nằm trong **Bảo mật và hạn chế**.
4. Quay lại tệp APK, chọn **Cài đặt** và **Mở**. Tắt lại quyền cài từ nguồn ngoài sau khi hoàn tất.
5. Khi cập nhật, mở APK mới và chọn **Cập nhật** để giữ lịch cùng thời gian đã xem. Nếu Android báo xung đột chữ ký, kiểm tra nguồn APK trước khi tiếp tục. Gỡ bản cũ sẽ làm mất dữ liệu cục bộ.

### Cấp quyền lần đầu

Mở **Nhắc Con • YouTube Guard** trong danh sách ứng dụng. Chọn từng dòng bằng **OK**, bật quyền cho Nhắc Con rồi nhấn **Back** để quay lại.

| Quyền | Công dụng |
| --- | --- |
| Hiện trên ứng dụng khác | Cần để hiển thị đồng hồ góc và thông báo khi đang xem. |
| Truy cập dữ liệu sử dụng | Cần để nhận biết ứng dụng nào đang ở phía trước. |
| Cho phép thông báo | Trên Android 13 trở lên, cho phép xem trạng thái dịch vụ theo dõi. |
| Quản trị viên thiết bị | Tùy chọn trên máy hỗ trợ. Cho phép yêu cầu khóa màn hình khi đếm về 0 và hạn chế gỡ ứng dụng. |

Sau khi cấp hai quyền đầu, chọn **Hoàn tất**. Kiểm tra dòng **Đang hoạt động** ở góc trên bên phải. Muốn xem lại quyền, vào **Cài đặt (Bố mẹ) → Hệ thống → Quyền hệ thống**.

<details>
<summary>Cài bằng ADB hoặc xử lý khi TV ẩn menu cấp quyền</summary>

Dùng máy tính có [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools). Trên TV, mở **Giới thiệu**, nhấn **OK** 7 lần ở **Số bản dựng** nếu cần để hiện **Tùy chọn nhà phát triển**. Bật gỡ lỗi và xác nhận cho phép máy tính của bạn. Với gỡ lỗi không dây, ghép nối và kết nối theo địa chỉ cùng cổng TV hiển thị.

Trong thư mục chứa APK, chạy `adb devices -l`. Thay `<target>` bằng mã thiết bị có trạng thái `device`. Các lệnh dưới dùng cú pháp shell trên macOS hoặc Linux.

```sh
TARGET='<target>'
adb -s "$TARGET" install -r Nhac-Con-YouTube-Guard-v1.3.0.apk
adb -s "$TARGET" shell appops set com.ytguard.tv SYSTEM_ALERT_WINDOW allow
adb -s "$TARGET" shell appops set com.ytguard.tv GET_USAGE_STATS allow
adb -s "$TARGET" shell am start -n com.ytguard.tv/.MainActivity
```

Bỏ qua dòng cài đặt nếu đã cài APK. Chọn **Hoàn tất**, sau đó tắt gỡ lỗi khi không dùng nữa. Quyền quản trị viên do bố mẹ bật trực tiếp trên TV nếu hệ thống có hỗ trợ.

</details>

## Dùng remote và mở khóa

- Ở màn hình chính, nút **Về màn hình chính** đưa về Home của TV. Nhấn **▼** một lần rồi **OK** để vào **Cài đặt (Bố mẹ)**.
- Mặc định, nhập bốn số theo giờ TV ở dạng 24 giờ. Ví dụ, 08 giờ 05 nhập `0805`, 16 giờ 30 nhập `1630`. Dùng các phím số hoặc phím mũi tên để chọn từng chữ số. Chọn **Xóa** để sửa, chọn **OK** trên bàn phím để xác nhận.
- Trong Cài đặt, dùng **▲ ▼** chọn nhóm bên trái, **▶** hoặc **OK** sang cột phải. Nhấn **◀ ▶** đổi giá trị, **OK** bật hoặc tắt. Cuộn xuống để thấy các dòng còn lại. **Back** quay lại cột trái. Thay đổi được lưu ngay.
- Khi hết giờ, chọn **Mở khóa (Bố mẹ)**, nhập đúng mã rồi chọn **+15 phút**, **+30 phút**, **+60 phút**, **Cho xem tự do hôm nay** hoặc **Vào Cài đặt**. Khi đang tạm khóa hoặc nghỉ mắt, ứng dụng hiện thao tác tương ứng.

| Nhập mã trên màn hình khóa | Cộng thời gian cho hôm nay |
| --- | --- |
| [![Bàn phím số dùng remote](docs/images/pin.jpg)](docs/images/pin.jpg) | [![Các lựa chọn gia hạn sau khi nhập đúng mã](docs/images/extend.jpg)](docs/images/extend.jpg) |

**Lưu ý về mã mở khóa** — Bàn phím có hiển thị giờ TV. Trẻ biết quy luật có thể đoán được mã mặc định. Trong **Bảo mật**, bố mẹ có thể chọn **Đảo ngược (mmHH)** hoặc **Cộng thêm N phút**, đặt ân hạn chuyển phút là 0, 10 hoặc 20 giây và chọn khóa bàn phím 30 giây sau 3 hoặc 5 lần sai liên tiếp. Nếu TV bị lệch giờ, chọn **Chỉnh ngày & giờ TV**.

## Đặt lịch và chọn ứng dụng

| Lịch theo ngày | Đồng hồ, đếm ngược và lời nhắc |
| --- | --- |
| [![Hạn mức theo từng ngày](docs/images/time.jpg)](docs/images/time.jpg) | [![Tự tắt sau 60 giây và lời nhắc ngẫu nhiên](docs/images/display.jpg)](docs/images/display.jpg) |

1. **Thời gian** — Đặt riêng từng ngày từ 15 phút đến 6 giờ, mỗi nấc 15 phút. Chọn **Tắt** để bỏ hạn mức phút của ngày đó. Ví dụ, đặt thứ Hai đến thứ Sáu 45 phút, thứ Bảy và Chủ nhật 1 giờ 30 phút.
2. **Ngày lễ** — Chọn hạn mức ngày lễ rồi bật **Chỉ hôm nay** hoặc **Bật dài ngày** để thay lịch thường. Dùng **Hệ thống → Thao tác nhanh · Ngày lễ** để bật cho hôm nay hoặc tắt.
3. **Khung giờ cấm** — Cuộn xuống trong **Thời gian** để bật **Giờ đi ngủ**, **Nghỉ trưa** hoặc **Giờ học tối**. Đặt giờ bắt đầu và kết thúc. Khung 21 giờ đến 7 giờ chạy qua nửa đêm. Hai mốc trùng nhau sẽ bỏ chặn. Có thể bỏ qua từng khung trong ngày lễ.
4. **Nghỉ mắt** — Chọn nghỉ sau mỗi 15, 30, 45 hoặc 60 phút và thời gian nghỉ từ 1 đến 10 phút. Chọn **Tắt** nếu không dùng.
5. **Ứng dụng** — Mặc định YouTube, YouTube Kids và YouTube Music dùng chung hạn mức nếu có trên máy. Nhấn **OK** để thêm hoặc bỏ từng ứng dụng. Ví dụ, xem YouTube 20 phút và một ứng dụng đã chọn khác 10 phút sẽ tính tổng 30 phút.

Thời gian chỉ tăng khi màn hình bật và ứng dụng đã chọn ở phía trước, kể cả lúc duyệt hoặc tạm dừng video. Về Home hoặc mở ứng dụng ngoài danh sách sẽ dừng tính. Tổng thời gian, giờ thưởng và lựa chọn xem tự do được tính theo ngày trên TV. Khi nhiều quy tắc cùng áp dụng, thứ tự ưu tiên là tạm khóa, khung giờ cấm, hạn mức ngày, rồi nghỉ mắt.

## Lời nhắc và màn hình khóa

- Trong **Thời gian**, chọn **Nhắc trước** 3, 5, 10 phút hoặc **Tắt**. Đặt **Tự ẩn lời nhắc** sau 3, 5, 8 hoặc 10 giây.
- Trong **Hiển thị & Chặn**, bật đồng hồ góc, chọn vị trí, cỡ chữ, độ mờ nền và tùy chọn chỉ hiện khi còn dưới 10 phút.
- Ở dòng **Lời nhắc**, dùng **◀ ▶** chọn một câu cố định hoặc **Ngẫu nhiên**. Chế độ ngẫu nhiên chọn trong 10 câu và tránh lặp lại câu vừa hiện ở cùng vị trí trên màn hình chính, thông báo hoặc màn khóa.
- **Khi hết giờ** có ba lựa chọn. **Màn hình khóa** dừng video và hiện chú công an. **Khóa rồi tự về Home sau 10 giây** hủy lượt về Home khi mở bàn phím. **Chỉ nhắc nhẹ** cho xem tiếp khi hết hạn mức ngày. Tạm khóa, giờ cấm và nghỉ mắt vẫn có hiệu lực.

### Tự tắt TV sau khi khóa

Trong **Hiển thị & Chặn → Tự tắt TV sau khi khóa**, chọn **Tắt**, **30 giây** hoặc **60 giây** (mặc định). Khi bật, bộ đếm này được ưu tiên hơn mốc về Home 10 giây. Muốn chỉ tự về Home sau 10 giây, hãy chọn **Tắt** ở dòng tự tắt TV.

- Màn khóa đưa ứng dụng đang phát xuống nền và gửi lệnh dừng tiếng. Nếu âm thanh vẫn phát, Nhắc Con có thể tạm tắt tiếng phương tiện và chỉ bật lại khi chính ứng dụng đã tắt tiếng.
- Nhấn **Về màn hình chính**, nhấn **Home**, nhập đúng mã hoặc tắt màn hình sẽ hủy lượt đếm. **Back** không thoát được màn khóa. Nếu mở lại ứng dụng vẫn bị chặn, thời gian đếm lại từ đầu.
- Khi về 0, nếu đã có quyền quản trị viên, Nhắc Con yêu cầu Android khóa màn hình bằng `lockNow()`. Tùy thiết bị, thao tác này có thể chỉ đưa đầu phát vào chế độ ngủ. Ứng dụng không thể bảo đảm tắt nguồn màn hình nối qua HDMI.
- Nếu thiếu quyền hoặc máy không hỗ trợ, ứng dụng đưa về Home và hiện thông báo. **Trên Xiaomi Mi Box 4 chạy Android TV 9 đã thử nghiệm**, máy không hỗ trợ quản trị viên. Sau cả hai mốc 30 và 60 giây, máy về Home, box vẫn thức và màn hình vẫn bật.

## Tạm khóa và đặt lại giờ xem

| Hệ thống | Xác nhận đặt lại |
| --- | --- |
| [![Dòng đặt lại giờ xem hôm nay trong Hệ thống](docs/images/system.jpg)](docs/images/system.jpg) | [![Hộp xác nhận chọn sẵn Hủy](docs/images/reset.jpg)](docs/images/reset.jpg) |

- Để chặn ngay các ứng dụng đã chọn, vào **Hệ thống → Thao tác nhanh · Tạm khóa hôm nay**. Có thể bỏ tạm khóa sau khi nhập mã hoặc chờ sang ngày mới.
- Để bắt đầu lại hạn mức hôm nay, chọn **Hệ thống → Đặt lại giờ xem hôm nay**. Kiểm tra số phút, nhấn **▼** chọn **Đặt lại về 0** rồi **OK**. Chọn **Hủy** hoặc **Back** để giữ nguyên.
- Thao tác này chỉ đưa tổng thời gian đã xem hôm nay về 0. Giờ thưởng, quyền xem tự do, lịch, giờ cấm, tạm khóa, nghỉ mắt và dữ liệu các ngày khác được giữ nguyên. Nếu chỉ muốn cho xem thêm ít phút, dùng nút gia hạn trên màn khóa.

## Xử lý sự cố và gỡ ứng dụng

| Hiện tượng | Cách kiểm tra |
| --- | --- |
| Không thấy thời gian tăng | Mở Nhắc Con, kiểm tra hai quyền đầu và dấu chọn ở **Ứng dụng**. Mở ứng dụng đã chọn ít nhất vài giây rồi trở lại Nhắc Con. |
| Không thấy màn khóa | Kiểm tra **Khi hết giờ**, ngày lễ, hạn mức **Tắt** và quyền xem tự do. Một số TV hạn chế hoạt động nền, hãy mở lại Nhắc Con sau khi khởi động TV. |
| Không thấy đồng hồ góc | Kiểm tra quyền hiển thị, tùy chọn dưới 10 phút và hạn mức hôm nay. Đồng hồ ẩn khi xem tự do. |
| Đếm xong vẫn thấy Home | Kiểm tra **Hệ thống → Quyền hệ thống**. Nếu không có mục quản trị viên, thiết bị chỉ hỗ trợ về Home. |

Để gỡ, vào **Cài đặt (Bố mẹ) → Hệ thống → Gỡ ứng dụng an toàn → Tiếp tục gỡ**. Nhắc Con sẽ bỏ quyền quản trị viên của mình nếu đang bật, sau đó mở màn hình xác nhận gỡ của Android.

## Biên dịch từ mã nguồn

Dùng JDK 17, Android SDK Platform 35 và Gradle Wrapper đi kèm. Đặt `ANDROID_HOME` trỏ đến SDK hoặc mở dự án bằng Android Studio. Lần biên dịch đầu cần mạng để tải công cụ.

```sh
git clone https://github.com/lekkmphi/nhac-con-youtube-guard.git
cd nhac-con-youtube-guard
./gradlew testDebugUnitTest lintDebug assembleDebug
```

APK thử nằm ở `app/build/outputs/apk/debug/app-debug.apk`. Bản thử dùng dữ liệu riêng. Để tạo bản phát hành, chạy `./gradlew assembleRelease` và ký APK bằng khóa riêng. Khóa ký của tác giả không được chia sẻ trong kho mã. Android yêu cầu cùng chữ ký để cập nhật tại chỗ.

## Quyền riêng tư và giấy phép

Nhắc Con dùng `UsageStatsManager` để nhận biết ứng dụng đang mở. Cấu hình và tổng thời gian từng ngày được lưu trong `SharedPreferences` trên TV. Ứng dụng không yêu cầu quyền Internet, không lưu tiêu đề video, lịch sử nội dung hay mã đã nhập.

Mã nguồn được phát hành theo [giấy phép MIT](LICENSE). Hãy giữ thông báo bản quyền và điều khoản giấy phép khi phân phối lại. Đây là dự án độc lập của Lê Kim Phi.
