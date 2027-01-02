# Nhắc Con Connect 2.0 Beta 4

Connect chạy trên Android TV. Bố mẹ dùng trình duyệt điện thoại để quản lý thời gian trên TV trong cùng mạng gia đình. Không cần cài ứng dụng lên iPhone, bật chế độ nhà phát triển hay đăng ký tài khoản. [Nhắc Con Mobile](../mobile/README.md) dùng để giới hạn thời gian ngay trên thiết bị Android của con.

**[Tải APK Connect 2.0 Beta 4 cho TV](https://github.com/lekkmphi/nhac-con-youtube-guard/releases/download/v2.0.0-beta4/Nhac-Con-Connect-v2.0.0-beta4.apk)** · [Cài trên TV](../README.md#đưa-tệp-apk-lên-tv) · [Đặt lịch](#đặt-lịch-và-chọn-ứng-dụng-từ-điện-thoại) · [Chặn kênh](#quản-lý-kênh-youtube) · [Ngắt liên kết](#quyền-và-dữ-liệu)

## Ghép điện thoại lần đầu

| Cài đặt trên TV | Nhập mã trong trình duyệt |
| :---: | :---: |
| [<img src="images/tv-beta4-link.jpg" width="550" alt="Mục Liên kết điện thoại trên TV đang tắt">](images/tv-beta4-link.jpg) | [<img src="images/connect-pair.png" width="165" alt="Trang liên kết với TV trên điện thoại">](images/connect-pair.png) |

1. Dùng APK **Connect** trên TV và kiểm tra Nhắc Con đang hoạt động. Kết nối điện thoại và TV với cùng mạng gia đình. TV có thể dùng dây mạng.
2. Từ **Về màn hình chính**, nhấn **▲** chọn bánh răng ở góc trên bên phải, nhấn **OK** và nhập mã. Chọn **Liên kết điện thoại → Bật → Thêm điện thoại mới**. Có thể chọn tên TV để phân biệt các phòng.
3. Quét mã QR bằng điện thoại hoặc nhập nguyên địa chỉ HTTPS hiện trên TV, kể cả cổng `8743`. Mã QR chỉ chứa địa chỉ. Kiểm tra chứng chỉ trước khi nhập mã.
4. Nhập **6 chữ số** hiện trên TV. Mã có hiệu lực trong **120 giây**, tính cả lúc chờ xác nhận. Nhập sai 5 lần sẽ phải chờ 30 giây rồi tạo mã mới.
5. Đối chiếu **4 chữ số** trên hai màn hình. Nếu trùng và chính bạn vừa yêu cầu liên kết, dùng remote chọn **Cho phép**. Nếu khác, chọn **Từ chối**. Không dùng mã giờ của bố mẹ trên trang web.
6. Lưu địa chỉ vào dấu trang trong trình duyệt đã ghép. Mở lại khi cần và giữ điện thoại trong mạng gia đình.

> [!WARNING]
> TV tự tạo chứng chỉ HTTPS nên trình duyệt có thể cảnh báo. Trong thông tin chứng chỉ của trình duyệt, đối chiếu toàn bộ dấu vân tay SHA-256 với màn hình ghép nối hoặc **Liên kết điện thoại → Kiểm tra chứng chỉ HTTPS**. Nếu khác, không xem được dấu vân tay hoặc trình duyệt chặn truy cập, hãy dừng và dùng remote. Không tắt bảo vệ của trình duyệt hay cài chứng chỉ gốc lạ. Bản thử `debug` và bản phát hành có chứng chỉ và danh sách liên kết riêng.

## Quản lý hôm nay

[<img src="images/connect-parent.png" width="280" alt="Trang Hôm nay với thời gian còn lại, nút cấp thêm giờ và tạm khóa">](images/connect-parent.png)

| Thao tác trên điện thoại | Kết quả trên TV |
| --- | --- |
| Xem bảng thời gian | Hiện hạn mức, thời gian đã xem, số phút cộng thêm, thời gian còn lại và lý do khóa nếu có. Trang cập nhật khoảng 5 giây một lần khi đang mở. |
| +15, +30 hoặc +60 phút | Cộng vào hạn mức hôm nay. Có thể bấm nhiều lần. |
| Cho xem tự do hôm nay | Bỏ hạn mức ngày sau khi xác nhận. Khung cấm, tạm khóa và nghỉ mắt vẫn áp dụng. |
| Tạm khóa ngay | Chặn các ứng dụng trong danh sách quản lý. Các ứng dụng khác và màn hình chính vẫn dùng được. |
| Bỏ tạm khóa | Hủy lệnh tạm khóa. Nếu đang trong khung cấm, nghỉ mắt hoặc đã hết giờ, TV vẫn chặn theo lịch. |
| Đặt lại giờ xem theo lịch | Sau khi xác nhận, xóa thời gian đã xem, phần cộng thêm và quyền xem tự do hôm nay. TV dùng lại hạn mức của ngày đó, kể cả Ngày lễ. |

Thời gian và ngày tính theo TV. Khi TV ngủ hoặc mất mạng, trang không điều khiển được TV. Các quy tắc trên TV vẫn hoạt động khi mất mạng.

## Đặt lịch và chọn ứng dụng từ điện thoại

Sau khi nâng cấp TV, hãy tải lại trang trong trình duyệt đã liên kết. Chọn **Thời gian** hoặc **Ứng dụng**. Ảnh dưới đây dùng dữ liệu minh họa.

| Lịch tuần và Ngày lễ | Ứng dụng và quy tắc YouTube |
| :---: | :---: |
| [<img src="images/connect-time.png" width="280" alt="Đổi hạn mức thứ Bảy và lưu trên TV">](images/connect-time.png) | [<img src="images/connect-apps.png" width="280" alt="Chọn ứng dụng và bật chặn Shorts, chặn kênh">](images/connect-apps.png) |

- **Thời gian** cho phép chỉnh hạn mức từ thứ Hai đến Chủ nhật và Ngày lễ theo bước 15 phút, tối đa 6 giờ. Chọn **Không giới hạn** để bỏ hạn mức của ngày đó. Chế độ Ngày lễ có thể áp dụng riêng hôm nay hoặc dài ngày.
- Trong **Khung giờ cấm**, chọn giờ bắt đầu, kết thúc và có bỏ qua ngày lễ hay không cho từng khung. Ví dụ, từ 21 giờ đến 7 giờ sẽ kéo dài qua nửa đêm. Hai mốc trùng nhau sẽ không chặn.
- Trong **Nghỉ mắt và lời nhắc**, chọn độ dài phiên xem, thời gian nghỉ, mốc nhắc trước và số giây hiện lời nhắc.
- **Ứng dụng** hiển thị danh sách ứng dụng đủ điều kiện trên TV. Gạt công tắc để thêm hoặc bỏ từng ứng dụng khỏi hạn mức chung. Trang này cũng cho phép bật hoặc tắt chặn Shorts, chặn kênh, đổi thời gian giữ OK và hiện nút chặn khi tạm dừng. Cấp quyền hệ thống trên TV.

Nhấn **Lưu trên TV** sau khi chỉnh từng mục. **Tải lại** bỏ bản nháp và lấy cài đặt hiện tại. Nếu có người khác vừa chỉnh cùng mục hoặc TV đã sang ngày mới, hãy tải lại và kiểm tra trước khi lưu. Chỉnh lịch không xóa số phút đã xem hoặc giờ cộng thêm.

## Quản lý kênh YouTube

Để áp dụng danh sách, bật **Ứng dụng → Chặn kênh YouTube** rồi nhấn **Lưu trên TV**. Trên TV, kiểm tra quyền **Trợ năng** và **Truy cập thông báo** của Nhắc Con. Trên điện thoại, chọn **Kênh**.

1. Dán link trang kênh hoặc nhập tên người dùng có hoặc không có dấu `@`. Hỗ trợ link dạng `youtube.com/@tenkenh`, `/channel/UC…`, `/user/…` và `/c/…`. Nếu đang xem video, hãy mở trang của tác giả rồi sao chép link kênh.
2. Bấm **Tra cứu**. TV cần Internet cho bước này. Kiểm tra tên trả về và sửa lại nếu tên trên TV khác. Nếu tra cứu thất bại hoặc muốn giữ mọi thao tác trong mạng gia đình, chọn **Nhập tên kênh** rồi gõ đúng tên hiển thị.
3. Chọn **Chặn kênh** và xác nhận. Danh sách được lưu ngay trên TV. Muốn gỡ, bấm **Bỏ chặn** bên cạnh tên rồi xác nhận. Nếu người khác vừa sửa danh sách, bấm **Tải lại**.

| Kiểm tra tên kênh | Xem danh sách và bỏ chặn |
| :---: | :---: |
| [<img src="images/connect-channel.png" width="280" alt="Tra cứu tên kênh trước khi xác nhận trên điện thoại">](images/connect-channel.png) | [<img src="images/connect-list.png" width="280" alt="Danh sách có nút Bỏ chặn bên cạnh mỗi kênh">](images/connect-list.png) |

Khi con mở video của một kênh đã chặn, Beta 4 yêu cầu dừng phát. Sau **3 giây** hoặc khi con bấm **Chọn video khác**, ứng dụng yêu cầu YouTube về Trang chủ. Bố mẹ cũng có thể [chặn nhanh bằng remote khi tạm dừng](../README.md#chặn-nhanh-bằng-remote).

> [!IMPORTANT]
> Mi Box nhận tên hiển thị từ phiên phát YouTube. Nhắc Con đối chiếu toàn bộ tên, bao gồm dấu và chữ hoa. Các kênh trùng tên có thể bị chặn cùng lúc. Nếu kênh đổi tên, hãy thêm tên mới và bỏ tên cũ. Khi YouTube thiếu thông tin tác giả, Nhắc Con có thể không nhận ra kênh.

## Quyền và dữ liệu

- Chỉ bản Connect khai báo quyền Internet và xem trạng thái mạng để mở trang HTTPS nội bộ. Liên kết mặc định **tắt**. TV chỉ nhận kết nối qua địa chỉ IPv4 riêng của Wi-Fi hoặc Ethernet, từ cùng mạng con. Không cần mở cổng trên bộ định tuyến.
- Khi mở hoặc lưu mục **Ứng dụng**, trình duyệt đã ghép nhận tên, mã gói và trạng thái lựa chọn của ứng dụng đủ điều kiện. Trang không tải danh sách này trong các lượt cập nhật bộ đếm.
- Chỉ khi bấm **Tra cứu**, TV kết nối HTTPS trực tiếp đến YouTube bằng đường dẫn kênh đã bỏ tham số chia sẻ. YouTube có thể thấy địa chỉ IP và kênh được tra cứu. Nhắc Con chỉ lưu tên hiển thị đã xác nhận trên TV, không gửi danh sách chặn hoặc lịch sử xem sang YouTube.
- Tối đa **3 trình duyệt** được duyệt. Mỗi liên kết có hiệu lực tối đa **90 ngày**. Trình duyệt giữ khóa phiên trong cookie bảo mật. TV lưu giá trị băm của khóa, loại trình duyệt và hạn dùng.
- Nếu mất điện thoại, vào **Liên kết điện thoại → Thiết bị đã liên kết**, chọn thiết bị rồi xác nhận **Ngắt liên kết**. Có thể chọn **Ngắt tất cả liên kết** hoặc dùng nút **Ngắt liên kết điện thoại này** trên trình duyệt.
- Tắt công tắc liên kết sẽ dừng nhận lệnh và giữ danh sách đã duyệt. Muốn xóa quyền vĩnh viễn, hãy ngắt liên kết trước khi tắt.
- Offline và Connect dùng cùng mã ứng dụng. Khi chuyển bản bằng APK có chữ ký và mã phiên bản tương thích, lịch và bộ đếm của bản phát hành được giữ lại. Nên ngắt liên kết và tắt tính năng trước khi chuyển sang Offline nếu không muốn dùng lại các liên kết cũ khi trở về Connect.

## Khi không kết nối được

- Kiểm tra TV đang thức, Nhắc Con đang hoạt động và địa chỉ trên điện thoại còn khớp với TV. Mạng khách, VPN hoặc chế độ cách ly thiết bị có thể chặn kết nối.
- Nếu địa chỉ TV thay đổi, mở địa chỉ mới trên TV và ghép lại nếu cần. Đổi trình duyệt, xóa cookie hoặc dùng tab riêng tư có thể khiến bạn phải ghép lại. Có thể thu hồi liên kết cũ để trống chỗ cho thiết bị mới.
- Đã thử giao diện qua Chrome trên máy tính với kích thước điện thoại và máy tính bảng, kết nối đến Xiaomi Mi Box 4 chạy Android TV 9. Chưa xác minh đầy đủ quy trình trên Safari iPhone và Chrome Android thật.
