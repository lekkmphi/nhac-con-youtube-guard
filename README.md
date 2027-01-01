# Nhắc Con • YouTube Guard

[![TV v1.5.3](https://img.shields.io/badge/TV-v1.5.3-1769aa)](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/tag/v1.5.3) [![Mobile v1.1.1](https://img.shields.io/badge/Mobile-v1.1.1-087f8c)](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/tag/mobile-v1.1.1) ![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-16805a) ![Ngoại tuyến](https://img.shields.io/badge/Ho%E1%BA%A1t%20%C4%91%E1%BB%99ng-ngo%E1%BA%A1i%20tuy%E1%BA%BFn-087f8c) [![Giấy phép MIT](https://img.shields.io/badge/License-MIT-555)](LICENSE)

Nhắc Con giúp bố mẹ đặt lịch và giới hạn thời gian xem YouTube cùng các ứng dụng khác. Hai bản ổn định dưới đây đều dùng tiếng Việt, hoạt động ngoại tuyến và lưu lịch riêng trên từng thiết bị.

| Thiết bị | Tải APK đã ký | Hướng dẫn |
| --- | --- | --- |
| Điện thoại và máy tính bảng Android 6.0+ | **[Mobile v1.1.1 · 154.904 byte](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/download/mobile-v1.1.1/Nhac-Con-Mobile-v1.1.1.apk)** | [Cài đặt và cấp quyền](mobile/README.md#cài-đặt) |
| Android TV và Google TV 6.0+ | **[TV v1.5.3 · 187.635 byte](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/download/v1.5.3/Nhac-Con-YouTube-Guard-v1.5.3.apk)** | [Video cài trên TV](#video-hướng-dẫn-cài-đặt-bằng-tệp-apk) |

[Tác giả Lê Kim Phi (@lekkmphi)](https://github.com/lekkmphi) · [Bản phát hành Mobile](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/tag/mobile-v1.1.1) · [Bản phát hành TV](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/tag/v1.5.3)

**Cập nhật từ bản cũ** — Chọn đúng APK cho thiết bị, mở tệp và chọn **Cập nhật** để giữ lịch và dữ liệu. Sau khi cài, mở Nhắc Con và kiểm tra trạng thái **Đang hoạt động**.

### Nhắc Con TV 2.0 Beta 4

| Chọn một APK để cài trên TV | Cách sử dụng |
| --- | --- |
| **[Connect · 233.536 byte](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/download/v2.0.0-beta4/Nhac-Con-Connect-v2.0.0-beta4.apk)** | Dùng remote hoặc quản lý từ trình duyệt trên iPhone và điện thoại Android trong cùng mạng gia đình. |
| **[Offline · 190.148 byte](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/download/v2.0.0-beta4/Nhac-Con-Offline-v2.0.0-beta4.apk)** | Dùng remote ngay trên TV. Ứng dụng không yêu cầu quyền Internet. |

[Ghi chú phát hành](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/tag/v2.0.0-beta4) · [Tải mã SHA-256 của hai APK](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/download/v2.0.0-beta4/SHA256SUMS-v2.0.0-beta4.txt)

> [!IMPORTANT]
> Connect, Offline và TV v1.5.3 dùng chung mã ứng dụng nên không thể cài song song. Sau khi lên Beta 4, Android có thể từ chối cài đè về v1.5.3. Hãy ghi lại lịch trước khi thử.

Trên **Connect**, vào **Cài đặt → Liên kết điện thoại** để bật tính năng này. Mặc định liên kết tắt. Bố mẹ có thể xem thời gian còn lại, cộng giờ, tạm khóa hoặc đặt lại hạn mức. Hai mục **Thời gian** và **Ứng dụng** cho phép chỉnh lịch và chọn ứng dụng ngay trên điện thoại.

[Hướng dẫn ghép điện thoại, đối chiếu chứng chỉ và thu hồi quyền](docs/CONNECT.md)

Vào [Kênh trên điện thoại](docs/CONNECT.md#quản-lý-kênh-youtube) để tra cứu link kênh hoặc `@tên_người_dùng`, kiểm tra tên hiển thị, chặn và bỏ chặn từng kênh. Chỉ khi bấm **Tra cứu**, TV mới gửi đường dẫn kênh đến YouTube. Có thể nhập trực tiếp tên hiển thị khi không có Internet.

Từ **Beta 4** trên cả hai bản TV, bấm **▲** từ nút **Về màn hình chính** để chọn bánh răng ở góc trên bên phải hoặc ổ khóa khi hết giờ. Nhấn **OK** để nhập mã. Bấm **▼** để quay lại nút chính.

| Mở cài đặt | Mở khóa khi hết giờ |
| --- | --- |
| ![Biểu tượng bánh răng được chọn](docs/images/tv-beta4-settings.jpg) | ![Ổ khóa cạnh dòng đếm ngược](docs/images/tv-beta4-lock.jpg) |

## Nhắc Con Mobile

Cài trực tiếp trên **điện thoại hoặc máy tính bảng của con**. Giao diện cảm ứng tự điều chỉnh khi xoay màn hình. Mỗi máy có bộ đếm riêng và không điều khiển TV từ xa.

| Điện thoại | Máy tính bảng |
| --- | --- |
| <img src="mobile/images/phone.jpg" alt="Thời gian xem còn lại trên điện thoại" width="165"> | <img src="mobile/images/tablet.jpg" alt="Giao diện ngang trên máy tính bảng" width="520"> |

- Đặt hạn mức từng ngày, lịch ngày lễ, giờ cấm và thời gian nghỉ mắt. Mặc định là 90 phút mỗi ngày.
- Chọn ứng dụng dùng chung hạn mức. Bộ đếm dừng khi con về màn hình chính hoặc tắt màn hình.
- Vào **Cài đặt bố mẹ → [Xin thêm giờ](mobile/README.md#xin-thêm-giờ)** để cộng thời gian ngay khi con vẫn còn giờ xem. Đặt lại theo lịch sẽ hủy cả giờ cộng thêm và quyền xem tự do hôm nay.

> [!NOTE]
> **Chặn Shorts và chặn kênh khi tạm dừng** là hai tính năng thử nghiệm của bản Mobile. Đã thử trên máy ảo Android 15 với trình phát mô phỏng. Chưa kiểm chứng với YouTube thật trên điện thoại hoặc máy tính bảng.

**[Tải Nhắc Con Mobile v1.1.1](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/download/mobile-v1.1.1/Nhac-Con-Mobile-v1.1.1.apk)** · [Hướng dẫn sử dụng](mobile/README.md) · [Quyền cần cấp và cách chặn kênh](mobile/README.md#shorts-và-kênh-youtube)

## Android TV và Google TV

Phần dưới đây dành cho bản TV dùng remote. [Mở trang tải bản TV](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/tag/v1.5.3).

**[▶ Video cài đặt (1:56)](#video-hướng-dẫn-cài-đặt-bằng-tệp-apk)** · [Tự cài bằng APK](#đưa-tệp-apk-lên-tv) · **[Nhờ AI cài trên TV](#nhờ-ai-cài-trên-tv)** · [Mở khóa](#dùng-remote-và-mở-khóa) · [Xin thêm giờ](#xin-thêm-giờ) · [Đặt lịch](#đặt-lịch-và-chọn-ứng-dụng) · [Chặn Shorts](#chặn-youtube-shorts) · [Chặn kênh](#chặn-kênh-youtube) · [Lời nhắc và khóa](#lời-nhắc-và-màn-hình-khóa) · [Đặt lại giờ xem](#tạm-khóa-và-đặt-lại-giờ-xem) · [Xử lý sự cố](#xử-lý-sự-cố-và-gỡ-ứng-dụng) · [Biên dịch](#biên-dịch-từ-mã-nguồn) · [SHA-256 và giấy phép](#quyền-riêng-tư-và-giấy-phép)

| Thời gian còn lại | Màn hình hết giờ |
| --- | --- |
| [![Màn hình chính với hạn mức 15 phút](docs/images/dashboard.jpg)](docs/images/dashboard.jpg) | [![Màn hình hết giờ với lời nhắc của chú công an](docs/images/lock-v1.3.2.jpg)](docs/images/lock-v1.3.2.jpg) |

Ảnh chụp trên Mi Box dùng lịch minh họa 15 phút. Nhấn vào ảnh để xem lớn. Khi cài mới, hạn mức mặc định là **90 phút mỗi ngày**.

### Điểm nổi bật

- TV v1.5.3 và bản Offline lưu dữ liệu trên TV, hoạt động ngoại tuyến và không yêu cầu quyền Internet.
- Mã mặc định `HHmm` đổi mỗi phút theo giờ TV. Bố mẹ có thể chọn `mmHH` hoặc cộng thêm một số phút cố định.
- Đặt lịch từ thứ Hai đến Chủ nhật, hạn mức Ngày lễ, ba khung giờ cấm và thời gian nghỉ mắt.
- Dùng phím mũi tên, **OK** và **Back** trên remote để điều chỉnh ngay trên TV.
- Ứng dụng gọn nhẹ, viết bằng Kotlin và XML Views. Bản phát hành được thu gọn mã và tài nguyên.

## Cài đặt và cập nhật

### Video hướng dẫn cài đặt bằng tệp APK

Video dùng ảnh chụp trực tiếp trên **Xiaomi Mi Box 4 chạy Android TV 9**. Khung vàng đánh dấu mục cần chọn bằng remote. Máy trong video đã có tệp APK ở **Download**, đã cài Nhắc Con và đã cấp hai quyền. Khi cài lần đầu, bạn có thể thấy câu hỏi khác và cần tự bật hai quyền này.

https://github.com/user-attachments/assets/974f4a89-5e81-45d1-add7-b9c182ea6b54

**00:17** Mở tệp bằng X-plore · **00:44** Nếu TV chặn cài đặt · **01:03** Cài và mở · **01:20** Cấp hai quyền · **01:44** Kiểm tra

### Đưa tệp APK lên TV

1. Mở [trang tải bản TV v1.5.3](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/tag/v1.5.3). Trong **Assets**, chọn tệp có đuôi `.apk`. Các tệp **Source code** dành cho người muốn tự biên dịch.
2. Chép tệp vào **USB** rồi cắm vào TV hoặc đầu phát. Bạn cũng có thể dùng **Send Files to TV** để chuyển tệp từ điện thoại, hoặc tải bằng trình duyệt trên TV hay **Downloader**. Ghi nhớ thư mục lưu tệp.
3. Trên TV, tìm **X-plore File Manager** của **Lonely Cat Games** trong Google Play. Cài nếu chưa có rồi chọn **Open**. Nếu thanh tên cột đang sáng xanh, nhấn **▼** để chọn dòng bên dưới.
4. Nếu dùng USB, chọn ổ USB. Nếu đã chuyển tệp vào TV như trong video, chọn **Internal shared storage → Download**. Nhấn **OK** để mở từng thư mục. Chọn tệp `Nhac-Con-YouTube-Guard-….apk` rồi nhấn **OK**.
5. **Chỉ khi TV chặn cài đặt**, vào **Settings → Device Preferences → Security & restrictions → Unknown sources** trên Mi Box 4. Chỉ bật cho **X-plore** nếu đó là ứng dụng bạn dùng để mở tệp. Trên TV khác, tìm **Cài đặt → Ứng dụng → Quyền truy cập đặc biệt → Cài ứng dụng không rõ nguồn gốc**. Quay lại và mở lại tệp nếu cần.
6. Kiểm tra đúng tên **Nhắc Con • YouTube Guard**. Trên Mi Box, nhấn **▼** rồi **▶** để chuyển từ **CANCEL** sang **INSTALL**, nhấn **OK**. Khi thấy **App installed**, chọn **OPEN**. Nếu vừa cấp quyền cài từ nguồn ngoài ở bước 5, hãy tắt lại quyền đó sau khi cài.

Khi cài đè, nút xác nhận có thể ghi **INSTALL** hoặc **Cập nhật**. Cài đè bản cùng chữ ký sẽ giữ lịch và thời gian đã xem. Nếu TV báo xung đột chữ ký, hãy kiểm tra nguồn APK và ghi lại lịch trước khi gỡ bản cũ.

### Cấp quyền lần đầu

Mở **Nhắc Con • YouTube Guard** trong danh sách ứng dụng. Chọn từng dòng bằng **OK**, bật quyền cho Nhắc Con rồi nhấn **Back** để quay lại.

**Trên Mi Box 4**, nếu bấm **OK** mà TV không mở trang cấp quyền, vào **Settings → Apps**, cuộn xuống chọn **Special app access**. Chọn **Display over other apps**, tìm **Nhắc Con • YouTube Guard** và bật nếu đang tắt. Nhấn **Back** một lần, chọn **Usage access** và làm tương tự. Nếu công tắc đã xanh và có chữ **Allowed**, hãy giữ nguyên. Mở lại Nhắc Con để kiểm tra hai dấu tích.

| Quyền | Công dụng |
| --- | --- |
| Hiện trên ứng dụng khác | Cần để hiển thị đồng hồ góc và thông báo khi đang xem. |
| Truy cập dữ liệu sử dụng | Cần để nhận biết ứng dụng nào đang ở phía trước. |
| Cho phép thông báo | Trên Android 13 trở lên, cho phép xem trạng thái dịch vụ theo dõi. |
| Quản trị viên thiết bị | Tùy chọn trên máy hỗ trợ. Cho phép yêu cầu khóa màn hình khi đếm về 0 và hạn chế gỡ ứng dụng. |
| Trợ năng cho Shorts và kênh | Tùy chọn cho [chặn Shorts](#chặn-youtube-shorts) và [chặn kênh](#chặn-kênh-youtube). |
| Truy cập thông báo | Chỉ cần cho tính năng chặn kênh. Android yêu cầu quyền này để lấy thông tin phiên phát trên TV. |

Sau khi cấp hai quyền đầu, chọn **Hoàn tất**. Kiểm tra dòng **Đang hoạt động** ở góc trên bên phải. Muốn xem lại quyền, vào **Cài đặt (Bố mẹ) → Hệ thống → Quyền hệ thống**.

<details>
<summary>Cài bằng ADB hoặc xử lý khi TV ẩn menu cấp quyền</summary>

Dùng máy tính có [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools). Trên TV, mở **Giới thiệu**, nhấn **OK** 7 lần ở **Số bản dựng** nếu cần để hiện **Tùy chọn nhà phát triển**. Bật gỡ lỗi và xác nhận cho phép máy tính của bạn. Với gỡ lỗi không dây, ghép nối và kết nối theo địa chỉ cùng cổng TV hiển thị.

Mở CMD, PowerShell hoặc Terminal trong thư mục chứa APK. Chạy `adb devices -l` để kiểm tra kết nối. Nếu chỉ có một TV ở trạng thái `device`, đổi tên tệp vừa tải thành `Nhac-Con.apk` hoặc thay `Nhac-Con.apk` trong lệnh sau bằng đúng tên tệp vừa tải.

```text
adb install -r "Nhac-Con.apk"
```

Nếu có nhiều thiết bị, thay `adb` ở đầu mỗi lệnh bằng `adb -s "MA_THIET_BI"`, trong đó `MA_THIET_BI` là mã của đúng TV trong danh sách. Nếu đã cài APK và TV ẩn các mục cấp quyền, chỉ cần chạy các lệnh sau.

```text
adb shell appops set com.ytguard.tv SYSTEM_ALERT_WINDOW allow
adb shell appops set com.ytguard.tv GET_USAGE_STATS allow
adb shell am start -n com.ytguard.tv/.MainActivity
```

Chọn **Hoàn tất**, sau đó tắt gỡ lỗi khi không dùng nữa. Quyền quản trị viên do bố mẹ bật trực tiếp trên TV nếu hệ thống có hỗ trợ.

</details>

### Nhờ AI cài trên TV

Trợ lý AI có quyền chạy lệnh trên máy tính, chẳng hạn như Codex, có thể tải và cài Nhắc Con qua ADB (công cụ kết nối máy tính với TV). Nếu AI chỉ hỗ trợ trò chuyện, hãy nhờ AI hướng dẫn từng bước [tự cài bằng APK](#đưa-tệp-apk-lên-tv).

1. Bật TV và dùng cùng mạng gia đình với máy tính. Trên TV, vào **Cài đặt → Giới thiệu** (có thể nằm trong **Tùy chọn thiết bị**), chọn **Số bản dựng** rồi nhấn **OK** 7 lần để hiện **Tùy chọn nhà phát triển**.
2. Trong **Tùy chọn nhà phát triển**, bật **Gỡ lỗi không dây** nếu có. Nếu không thấy mục này, cho AI biết mẫu TV và phiên bản Android để được hướng dẫn cách kết nối phù hợp.
3. Sao chép đoạn sau và gửi cho AI trên máy tính. Khi TV hỏi có cho phép gỡ lỗi không, chỉ xác nhận nếu bạn nhận ra máy tính của mình.

```text
Hãy cài hoặc cập nhật Nhắc Con • YouTube Guard trên Android TV của tôi.
Kiểm tra ADB trên máy tính. Nếu thiếu, hướng dẫn tôi cài Android SDK Platform Tools.
Chạy adb devices -l. Nếu chưa kết nối, hướng dẫn tôi ghép nối tại máy tính.
Nếu có nhiều thiết bị, hỏi tôi chọn đúng TV. Chỉ thao tác trên TV đó khi
trạng thái là device và dùng adb -s với đúng mã thiết bị cho từng lệnh.

Chỉ tải tệp Nhac-Con-YouTube-Guard-v1.5.3.apk cho TV tại
https://github.com/lekkmphi/nhac-con-youtube-guard/releases/tag/v1.5.3
Đối chiếu SHA-256 với mã GitHub công bố cho tệp đó. Chỉ cài khi trùng khớp.
Dùng adb -s <mã TV> install -r "<đường dẫn APK>" để giữ dữ liệu.
Nếu lỗi chữ ký, dừng và báo tôi.
Không gỡ ứng dụng, xóa dữ liệu, đổi lịch xem hoặc thay đổi ứng dụng khác.

Mở com.ytguard.tv/.MainActivity và hướng dẫn tôi bật hai quyền cho Nhắc Con
gồm “Hiện trên ứng dụng khác” và “Truy cập dữ liệu sử dụng”.
Nếu TV ẩn menu, hỏi tôi trước khi cấp quyền qua ADB cho riêng Nhắc Con.
Để tôi tự quyết định về quyền quản trị viên thiết bị.
Kiểm tra phiên bản đã cài và giúp tôi xác nhận trạng thái “Đang hoạt động”.
Nếu bạn không thể chạy lệnh trên máy tính, hãy hướng dẫn tôi từng bước bằng tiếng Việt.
```

> [!TIP]
> Nếu TV hiện mã ghép nối, hãy nhập trực tiếp trên máy tính khi ADB hỏi. Giữ mã này và địa chỉ TV ở chế độ riêng tư. Sau khi [cấp quyền](#cấp-quyền-lần-đầu) và thấy **Đang hoạt động**, tắt gỡ lỗi nếu không dùng nữa. Nhắc Con vẫn chạy ngoại tuyến khi bạn tắt máy tính.

## Dùng remote và mở khóa

- Ở màn hình chính, nút **Về màn hình chính** đưa về Home của TV. Trên v1.5.3, nhấn **▼** rồi **OK** để vào **Cài đặt (Bố mẹ)**. Trên Beta 4, nhấn **▲** rồi **OK** để chọn bánh răng.
- Với mã mặc định `HHmm`, nhập hai chữ số giờ theo dạng 24 giờ, sau đó nhập hai chữ số phút. Giữ cả số 0 ở đầu. Dùng phím số hoặc phím mũi tên để chọn từng chữ số. Chọn **Xóa** để sửa, chọn **OK** trên bàn phím để xác nhận.
- Trong Cài đặt, dùng **▲ ▼** chọn nhóm bên trái, **▶** hoặc **OK** sang cột phải. Nhấn **◀ ▶** đổi giá trị, **OK** bật hoặc tắt. Cuộn xuống để thấy các dòng còn lại. **Back** quay lại cột trái. Thay đổi được lưu ngay.
- Khi hết giờ, chọn **Mở khóa (Bố mẹ)** trên v1.5.3 hoặc **biểu tượng ổ khóa** trên Beta 4. Nhập đúng mã rồi chọn **+15 phút**, **+30 phút**, **+60 phút**, **Cho xem tự do hôm nay** hoặc **Vào Cài đặt**. Khi đang tạm khóa hoặc nghỉ mắt, ứng dụng hiện thao tác tương ứng.

| Nhập mã trên màn hình khóa | Cộng thời gian cho hôm nay |
| --- | --- |
| [![Bàn phím số dùng remote](docs/images/pin.jpg)](docs/images/pin.jpg) | [![Các lựa chọn gia hạn sau khi nhập đúng mã](docs/images/extend.jpg)](docs/images/extend.jpg) |

> [!WARNING]
> Bàn phím hiển thị giờ TV nên trẻ có thể đoán được mã mặc định `HHmm`. Trong **Bảo mật → Mã mở khóa**, bố mẹ có thể chọn **Đảo ngược (mmHH)** hoặc **Cộng thêm N phút**.

> [!TIP]
> Nếu TV sai giờ khiến mã theo điện thoại không khớp, hãy nhập mã theo đúng **giờ TV đang hiện trên màn hình bàn phím**. Nếu đã đổi quy luật, áp dụng quy luật đó theo giờ TV. Sau khi mở khóa, vào **Cài đặt (Bố mẹ) → Bảo mật → Chỉnh ngày & giờ TV** để sửa giờ.

Trong **Bảo mật**, chọn ân hạn chuyển phút **0, 10 hoặc 20 giây**. Trong khoảng này, mã của phút trước vẫn được chấp nhận. Bàn phím tạm khóa 30 giây sau 3 hoặc 5 lần sai liên tiếp, tùy thiết lập.

### Xin thêm giờ

Từ bản TV 1.5.3, bố mẹ có thể cộng giờ trước khi con xem hết hạn mức. Vào **Cài đặt (Bố mẹ)**, nhập mã và nhấn **▼** một lần từ **Thời gian** để chọn **Xin thêm giờ**.

Nhấn **▶** hoặc **OK** để sang cột phải. Chọn **+15 phút**, **+30 phút**, **+60 phút** hoặc **Cho xem tự do hôm nay** rồi nhấn **OK**. Số phút được cộng dồn. Dòng trên các nút cho biết thời gian còn lại và số phút đã cộng. Nhấn **◀** hoặc **Back** để về cột trái.

[![Menu Xin thêm giờ trong Cài đặt bố mẹ](docs/images/extra-time.jpg)](docs/images/extra-time.jpg)

Gia hạn chỉ áp dụng trong hôm nay. Lịch các ngày khác, giờ cấm, tạm khóa và nghỉ mắt vẫn giữ nguyên.

## Đặt lịch và chọn ứng dụng

| Lịch theo ngày | Đồng hồ, đếm ngược và lời nhắc |
| --- | --- |
| [![Hạn mức theo từng ngày](docs/images/time.jpg)](docs/images/time.jpg) | [![Bộ đếm 60 giây và lời nhắc ngẫu nhiên](docs/images/display.jpg)](docs/images/display.jpg) |

1. **Thời gian** — Đặt riêng từng ngày từ 15 phút đến 6 giờ, mỗi nấc 15 phút. Chọn **Tắt** để bỏ hạn mức phút của ngày đó. Ví dụ, đặt thứ Hai đến thứ Sáu 45 phút, thứ Bảy và Chủ nhật 1 giờ 30 phút.
2. **Ngày lễ** — Chọn hạn mức ngày lễ rồi bật **Chỉ hôm nay** hoặc **Bật dài ngày** để thay lịch thường. Dùng **Hệ thống → Thao tác nhanh · Ngày lễ** để bật cho hôm nay hoặc tắt.
3. **Khung giờ cấm** — Cuộn xuống trong **Thời gian** để bật **Giờ đi ngủ**, **Nghỉ trưa** hoặc **Giờ học tối**. Đặt giờ bắt đầu và kết thúc. Khung 21 giờ đến 7 giờ chạy qua nửa đêm. Hai mốc trùng nhau sẽ bỏ chặn. Có thể bỏ qua từng khung trong ngày lễ.
4. **Nghỉ mắt** — Chọn nghỉ sau mỗi 15, 30, 45 hoặc 60 phút. Mỗi lần nghỉ kéo dài 1, 3, 5 hoặc 10 phút. Chọn **Tắt** nếu không dùng.
5. **Ứng dụng** — Mặc định YouTube, YouTube Kids và YouTube Music dùng chung hạn mức nếu có trên máy. Nhấn **OK** để thêm hoặc bỏ từng ứng dụng. Ví dụ, xem YouTube 20 phút và một ứng dụng đã chọn khác 10 phút sẽ tính tổng 30 phút.

Thời gian chỉ tăng khi màn hình bật và ứng dụng đã chọn ở phía trước, kể cả lúc duyệt hoặc tạm dừng video. Về Home hoặc mở ứng dụng ngoài danh sách sẽ dừng tính. Tổng thời gian, giờ thưởng và lựa chọn xem tự do được tính theo ngày trên TV. Khi nhiều quy tắc cùng áp dụng, thứ tự ưu tiên là tạm khóa, khung giờ cấm, hạn mức ngày, rồi nghỉ mắt.

### Chặn YouTube Shorts

Bố mẹ có thể chặn Shorts riêng trong ứng dụng **YouTube chính thức trên TV**. Tùy chọn này mặc định tắt và hoạt động độc lập với hạn mức xem.

1. Vào **Cài đặt (Bố mẹ) → Ứng dụng**, chọn **Chặn YouTube Shorts** và nhấn **OK**.
2. Nếu thấy **Chờ bật Trợ năng**, chọn **Trợ năng cho Shorts và kênh**. Trong cài đặt TV, bật **Nhắc Con • Chặn Shorts và kênh YouTube** và xác nhận. Trên Mi Box 4, mục này nằm ở **Tùy chọn thiết bị → Trợ năng**. Ở bản 1.4.0, tên dịch vụ là **Nhắc Con • Chặn YouTube Shorts**.
3. Mở lại **Nhắc Con → Cài đặt (Bố mẹ) → Ứng dụng**. Kiểm tra hai dòng hiện **Bật** và **Đã kết nối**. Để cho xem Shorts trở lại, chuyển dòng đầu về **Tắt**.

![Hai dòng cài đặt chặn Shorts đã bật và kết nối với Trợ năng trên Mi Box 4](docs/images/shorts.jpg)

Bạn vẫn thấy mục Shorts trong YouTube. Khi nhận ra trình phát Shorts, Nhắc Con tự bấm **Quay lại** và hiện lời nhắc chọn video thường. Video có thể phát thoáng qua. Nếu YouTube thay đổi bố cục hoặc TV không báo âm thanh đang phát, ứng dụng có thể bỏ sót Shorts. Tính năng này không áp dụng cho trình duyệt, YouTube Kids hay YouTube Music.

Đã thử trên Mi Box 4 chạy Android TV 9 với YouTube 8.03.302. Shorts tự thoát khi bật chặn, phát được khi tắt chặn. Video thường dài 19 giây vẫn phát khi bật chặn.

### Chặn kênh YouTube

Tính năng thử nghiệm từ **1.5.0** dành cho ứng dụng YouTube chính thức trên TV. Từ 1.5.1, khi cấp quyền nhận diện kênh, Nhắc Con bật chặn kênh nếu bố mẹ chưa chọn tắt. Các ảnh dưới đây dùng tên kênh minh họa trên Mi Box 4.

1. **Thiết lập một lần** — Vào **Cài đặt (Bố mẹ) → Ứng dụng**. Mở **Trợ năng cho Shorts và kênh** và **Truy cập thông báo** để cho phép Nhắc Con nhận diện kênh. Kiểm tra hai dòng đều hiện **Đã kết nối** và **Chặn kênh YouTube** hiện **Bật**. Có thể để chặn Shorts ở trạng thái tắt.
2. **Chặn khi đang xem** — Từ 1.5.1, hãy **tạm dừng video**. Trên Mi Box 4, nếu thanh điều khiển đang ẩn, nhấn **OK** để hiện thanh, chờ nút tạm dừng được chọn rồi nhấn **OK** lần nữa. Khi nhận được tên kênh, Nhắc Con hiện hai nút **Xem tiếp** và **Chặn kênh** trong 8 giây. Nhấn **▶** rồi **OK** để mở bảng xác nhận. Kiểm tra tên kênh, nhấn **▶** rồi **OK** lần nữa để chặn. Bấm **Back** để đóng bảng.
3. **Khi phát lại** — Nhắc Con yêu cầu YouTube tạm dừng và hiện lời nhắc. Trên Beta 4, sau 3 giây hoặc khi bấm **Chọn video khác**, ứng dụng kiểm tra trình phát đã đóng rồi yêu cầu YouTube mở Trang chủ. Đã thử cả hai cách trên Mi Box 4 với YouTube TV 8.03.302. Chặn kênh áp dụng cả khi còn giờ xem hoặc được xem tự do hôm nay.
4. **Bỏ chặn** — Nhập mã vào **Cài đặt (Bố mẹ) → Ứng dụng → [Danh sách kênh đã chặn](docs/images/channel-list.jpg)**. Chọn kênh, nhấn **▼** chọn **Bỏ chặn** rồi **OK**. Tắt toàn bộ tính năng vẫn giữ danh sách.

Trên Mi Box 4 chạy Android TV 9 với YouTube 8.03.302, cách tạm dừng đã mở được bảng chặn. Giữ **OK** hoặc bấm **Menu** chưa mở được bảng trong lần thử trên máy này. Nên giữ tùy chọn **Hiện nút chặn khi tạm dừng** trong nhóm **Ứng dụng** ở trạng thái **Bật**.

| Bố mẹ kiểm tra tên trước khi chặn | Lời nhắc khi mở lại kênh |
| --- | --- |
| [![Bảng chặn kênh minh họa](docs/images/channel-block.jpg)](docs/images/channel-block.jpg) | [![Lời nhắc chọn video khác](docs/images/channel-notice.jpg)](docs/images/channel-notice.jpg) |

> [!IMPORTANT]
> Nhắc Con đối chiếu tên tác giả hoặc dòng phụ do YouTube gửi cho Android. Hai kênh trùng tên có thể bị chặn cùng lúc. Kênh đổi tên hoặc thiếu thông tin có thể lọt qua. Video có thể phát thoáng qua và vẫn xuất hiện trong đề xuất. Một số remote hoặc phiên bản YouTube có thể xử lý phím giữ OK khác nhau.

<details>
<summary>Nếu TV ẩn mục Truy cập thông báo</summary>

Đây là quyền rộng của Android, khác với quyền hiện thông báo. Chỉ cấp nếu bạn tin tưởng bản cài đặt. Trên TV hỗ trợ lệnh này, người quản lý TV có thể dùng ADB sau khi kiểm tra đúng thiết bị. Thay `MA_THIET_BI` bằng mã TV của bạn.

```text
adb -s "MA_THIET_BI" shell cmd notification allow_listener com.ytguard.tv/com.ytguard.tv.MediaAccess
```

Để thu hồi riêng quyền này, dùng lệnh sau. Chặn kênh sẽ dừng hoạt động.

```text
adb -s "MA_THIET_BI" shell cmd notification disallow_listener com.ytguard.tv/com.ytguard.tv.MediaAccess
```

</details>

## Lời nhắc và màn hình khóa

- Trong **Thời gian**, chọn **Nhắc trước** 3, 5, 10 phút hoặc **Tắt**. Đặt **Tự ẩn lời nhắc** sau 3, 5, 8 hoặc 10 giây.
- Trong **Hiển thị & Chặn**, bật đồng hồ góc, chọn vị trí, cỡ chữ, độ mờ nền và tùy chọn chỉ hiện khi còn dưới 10 phút.
- Ở dòng **Lời nhắc**, dùng **◀ ▶** chọn một câu cố định cho thông báo hoặc chọn **Ngẫu nhiên** để dùng 10 câu ngắn cho thông báo và màn hình chính.
- Khi hết hạn mức ngày, khung **Chú công an nhắc con** tự chọn một trong **7 lời nhắc riêng**. Mỗi lần mở lại ứng dụng bị chặn, con sẽ thấy một lời nhắc khác. Cả 7 lời nhắc đều xuất hiện trước khi lặp lại. Mở bàn phím rồi bấm **Back** vẫn giữ nguyên lời nhắc của lượt đó.

[![Màn hình hết giờ trên Mi Box với lời nhắc kể chuyện cho cả nhà và bộ đếm còn 57 giây trước khi về màn hình chính](docs/images/lock-v1.3.2.jpg)](docs/images/lock-v1.3.2.jpg)

Ở mục **Khi hết giờ**, chọn một trong ba cách xử lý.

- **Màn hình khóa** đưa ứng dụng xuống nền, yêu cầu dừng phát và hiện chú công an.
- **Khóa rồi tự về Home sau 10 giây** (mặc định **Tự tắt TV sau khi khóa** là **60 giây** và được ưu tiên hơn). Mở bàn phím sẽ hủy lượt về Home 10 giây.
- **Chỉ nhắc nhẹ** cho xem tiếp khi hết hạn mức ngày. Tạm khóa, giờ cấm và nghỉ mắt vẫn có hiệu lực.

### Tự tắt TV sau khi khóa

Trong **Hiển thị & Chặn → Tự tắt TV sau khi khóa**, chọn **Tắt**, **30 giây** hoặc **60 giây** (mặc định). Muốn tự về Home sau 10 giây, hãy chọn **Tắt** ở dòng này.

- Màn khóa đưa ứng dụng đang phát xuống nền và gửi lệnh dừng tiếng. Nếu âm thanh vẫn phát, Nhắc Con có thể tạm tắt tiếng phương tiện và chỉ bật lại khi chính ứng dụng đã tắt tiếng.
- Nhấn **Về màn hình chính**, nhấn **Home**, nhập đúng mã hoặc tắt màn hình sẽ hủy lượt đếm. **Back** không thoát được màn khóa. Nếu mở lại ứng dụng vẫn bị chặn, thời gian đếm lại từ đầu.
- Khi về 0, nếu đã có quyền quản trị viên, Nhắc Con yêu cầu Android khóa màn hình bằng `lockNow()`. Tùy thiết bị, thao tác này có thể chỉ đưa đầu phát vào chế độ ngủ. Ứng dụng không thể bảo đảm tắt nguồn màn hình nối qua HDMI.
- Nếu chưa bật quyền quản trị viên hoặc máy không hỗ trợ, màn khóa và bàn phím sẽ báo **“60 giây nữa sẽ chuyển về màn hình chính”** ở mức mặc định. Số giây giảm dần đến khi TV về Home. Nếu đã bật quyền, dòng đếm báo thời gian còn lại trước khi khóa màn hình.

### Thiết bị đã kiểm thử

| Thiết bị | Hệ điều hành | Quản trị viên thiết bị (Device Admin) | Kết quả sau 30 và 60 giây |
| --- | --- | --- | --- |
| Xiaomi Mi Box 4 | Android TV 9 | Không hỗ trợ | Cả hai lần đều về Home. Box vẫn thức và màn hình vẫn bật. |

## Tạm khóa và đặt lại giờ xem

| Hệ thống | Xác nhận đặt lại |
| --- | --- |
| [![Dòng đặt lại giờ xem hôm nay trong Hệ thống](docs/images/system.jpg)](docs/images/system.jpg) | [![Hộp xác nhận chọn sẵn Hủy](docs/images/reset.jpg)](docs/images/reset.jpg) |

- Để chặn ngay các ứng dụng đã chọn, vào **Hệ thống → Thao tác nhanh · Tạm khóa hôm nay**. Có thể bỏ tạm khóa sau khi nhập mã hoặc chờ sang ngày mới.
- Từ bản TV 1.5.2, chọn **Hệ thống → Đặt lại giờ xem hôm nay**. Kiểm tra hạn mức theo lịch, nhấn **▼** chọn **Đặt lại theo lịch** rồi **OK**. Chọn **Hủy** hoặc **Back** để giữ nguyên.
- Thao tác này đưa số đã xem về 0, xóa giờ cộng thêm và hủy quyền xem tự do hôm nay. Ví dụ, nếu lịch cho 90 phút và bố mẹ đã cộng 30 phút, sau khi đặt lại con còn đủ **90 phút**. Nếu đang bật Ngày lễ, ứng dụng áp dụng hạn mức ngày lễ. Lịch không giới hạn vẫn không giới hạn.
- Giờ cấm, tạm khóa, nghỉ mắt và dữ liệu các ngày khác được giữ nguyên.

## Xử lý sự cố và gỡ ứng dụng

| Hiện tượng | Cách kiểm tra |
| --- | --- |
| Không thấy thời gian tăng | Mở Nhắc Con, kiểm tra hai quyền đầu và dấu chọn ở **Ứng dụng**. Mở ứng dụng đã chọn ít nhất vài giây rồi trở lại Nhắc Con. |
| Không thấy màn khóa | Kiểm tra **Khi hết giờ**, ngày lễ, hạn mức **Tắt** và quyền xem tự do. |
| Không thấy đồng hồ góc | Kiểm tra quyền hiển thị, tùy chọn dưới 10 phút và hạn mức hôm nay. Đồng hồ ẩn khi xem tự do. |
| Đếm xong vẫn thấy Home | Kiểm tra **Hệ thống → Quyền hệ thống**. Nếu không có mục quản trị viên, thiết bị chỉ hỗ trợ về Home. |
| TV bị tắt tiếng phương tiện sau khi buộc dừng hoặc gỡ Nhắc Con lúc đang khóa | Nếu còn cài, mở lại Nhắc Con để ứng dụng thử bật lại tiếng. Nếu đã gỡ hoặc vẫn im tiếng, kiểm tra nút tắt tiếng trên remote và tăng dần âm lượng phương tiện từ mức thấp. |
| Xung đột chữ ký khi chuyển giữa bản tự biên dịch và bản phát hành | Ưu tiên bản có cùng chữ ký với bản đang cài. Nếu phải gỡ bản cũ, hãy **ghi lại lịch và các thiết lập trước khi gỡ** vì Android sẽ xóa dữ liệu ứng dụng. |
| Không tự chặn sau khi rút điện hoặc khởi động lại TV | Một số máy Android TV hoặc Google TV chạy Android 14 trở lên có thể thu hồi quyền hiển thị hoặc hạn chế chạy nền. Mở lại Nhắc Con, kiểm tra hai quyền đầu trong **Hệ thống → Quyền hệ thống** và cho phép chạy nền trong cài đặt TV nếu có. |

Để gỡ, vào **Cài đặt (Bố mẹ) → Hệ thống → Gỡ ứng dụng an toàn → Tiếp tục gỡ**. Nhắc Con sẽ bỏ quyền quản trị viên của mình nếu đang bật, sau đó mở màn hình xác nhận gỡ của Android.

## Biên dịch từ mã nguồn

Các lệnh bên dưới dành cho bản TV. Để tạo APK cho điện thoại hoặc máy tính bảng, xem [cách biên dịch bản Mobile](mobile/README.md#kiểm-thử-và-biên-dịch).

Dùng JDK 17, Android SDK Platform 35 và Gradle Wrapper đi kèm. Đặt `ANDROID_HOME` trỏ đến SDK hoặc mở dự án bằng Android Studio. Lần biên dịch đầu cần mạng để tải công cụ.

```sh
git clone https://github.com/lekkmphi/nhac-con-youtube-guard.git
cd nhac-con-youtube-guard
./gradlew :app:testOfflineDebugUnitTest :app:lintOfflineDebug :app:assembleOfflineDebug
./gradlew :app:testConnectDebugUnitTest :app:lintConnectDebug :app:assembleConnectDebug
```

APK thử nằm ở `app/build/outputs/apk/offline/debug/app-offline-debug.apk` và `app/build/outputs/apk/connect/debug/app-connect-debug.apk`. Để tạo bản phát hành, chạy `./gradlew :app:assembleOfflineRelease :app:assembleConnectRelease` và ký APK bằng khóa của bạn.

Offline và Connect đều dùng mã ứng dụng `com.ytguard.tv` cho cả `debug` và `release` nên **không thể cài song song**. Android chỉ cho cài đè khi chữ ký tương thích và mã phiên bản phù hợp. Bản tự biên dịch thường có chữ ký khác bản trên GitHub.

Hai bản lưu lịch và thời gian xem trong các tệp `SharedPreferences` riêng. Bản thử dùng `trial-<TRIAL_MINUTES>`, bản phát hành dùng `guard`. Khi cài đè, hai bản vẫn dùng chung trạng thái hoàn tất thiết lập và thông tin về việc ứng dụng đã tắt tiếng.

## Quyền riêng tư và giấy phép

Nhắc Con dùng `UsageStatsManager` để nhận biết ứng dụng đang mở. Cấu hình và tổng thời gian từng ngày được lưu trong `SharedPreferences` trên TV. Ứng dụng không lưu tiêu đề video, lịch sử nội dung hay mã đã nhập.

Mobile và TV Offline không yêu cầu quyền Internet. Riêng Connect khai báo quyền Internet và xem trạng thái mạng để nhận kết nối HTTPS trong mạng gia đình khi bố mẹ bật tính năng. TV tự phục vụ trang quản lý. Khi bố mẹ bấm **Tra cứu**, TV gửi đường dẫn kênh trực tiếp đến YouTube để lấy tên hiển thị. Xem [dữ liệu liên kết và cách ngắt quyền](docs/CONNECT.md#quyền-và-dữ-liệu).

Dịch vụ Trợ năng giới hạn sự kiện giao diện ở YouTube trên TV (`com.google.android.youtube.tv`). Tính năng chặn Shorts kiểm tra bố cục trình phát và trạng thái phát âm thanh. Dịch vụ không chụp ảnh màn hình hoặc ghi âm.

Khi chặn kênh, Nhắc Con dùng quyền Truy cập thông báo để tìm phiên phát YouTube. Ứng dụng không xử lý nội dung thông báo. Nhắc Con yêu cầu nhận phím tắt khi YouTube ở phía trước, không ghi lại phím bấm và chỉ lưu tên những kênh được chọn chặn trên TV.

Mã nguồn được phát hành theo [giấy phép MIT](LICENSE). Hãy giữ thông báo bản quyền và điều khoản giấy phép khi phân phối lại. Đây là dự án độc lập của Lê Kim Phi, không liên kết với Google hay YouTube.

**Xác minh APK v1.5.3** — Tệp `Nhac-Con-YouTube-Guard-v1.5.3.apk` trên [GitHub Releases v1.5.3](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/tag/v1.5.3) đã được đối chiếu với APK đã ký. Mã SHA-256 của hai tệp trùng khớp.

```text
80dd7ea640767f1325039b9ecb65ef20a3052c78a8e689c47bf268a632525c38
```

Nếu tải phiên bản khác, hãy đối chiếu với mã của chính phiên bản đó trên GitHub Releases.
