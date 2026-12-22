# HieuNav — kiến trúc tích hợp Google Maps, VIETMAP S2 và Waze

## Mục tiêu
Một ứng dụng Android dùng chung cho điện thoại và màn hình ô tô, có giao diện dẫn đường riêng. Chỉ có một Navigation Core điều khiển mỗi hành trình; không chạy ba bộ định tuyến song song.

## Phân vai nhà cung cấp
- Google Maps Platform: ứng viên lõi bản đồ/định tuyến/dẫn đường nhúng trong ứng dụng. Đánh giá Google Navigation SDK cho Android; Google Maps Platform Places/Routes dùng theo điều khoản và gói phù hợp.
- VIETMAP S2: nguồn dữ liệu Việt Nam bổ trợ (địa chỉ, hình học đường, giới hạn tốc độ, biển báo, camera/cảnh báo) chỉ khi API/SDK và hợp đồng cụ thể cho phép truy cập, hiển thị và lưu đệm.
- Waze: lựa chọn dẫn đường ngoài ứng dụng qua Waze Deep Links; có thể mở điểm đến/tuyến trong ứng dụng Waze. Không giả định có API công khai để lấy toàn bộ dữ liệu sự cố, tốc độ hoặc bản đồ Waze vào giao diện HieuNav.

## Phân biệt các sản phẩm Waze
- Waze Deep Links: phương án tích hợp nhẹ, mở ứng dụng Waze để tìm kiếm/đi đến điểm đến; không cung cấp luồng dữ liệu giao thông thô cho HieuNav.
- Waze Transport SDK: đã ngừng hỗ trợ từ 01-11-2026; không dùng cho dự án mới.
- Navigation Connect API: đang ở giai đoạn Preview. Đây là dịch vụ backend liên kết chuyến đi với ứng dụng Google Maps hoặc Waze, có thể trả vị trí/ETA/trạng thái chuyến đi và một số thông tin tuyến/giao thông theo nền tảng, phiên bản, vùng phủ và cấu hình. Nó KHÔNG nhúng bản đồ hoặc giao diện chỉ đường Waze vào HieuNav, không thay thế Navigation SDK cho trải nghiệm dẫn đường tùy biến. Cần Google Cloud project, bật API, xác minh ứng dụng, OAuth/service account và sự đồng ý chia sẻ dữ liệu của tài xế. Tính năng và vùng phủ phải được kiểm tra trước khi cam kết.
- Waze for Cities: chương trình chia sẻ dữ liệu chủ yếu dành cho cơ quan quản lý giao thông, chính quyền, đơn vị vận hành hạ tầng và đối tác đủ điều kiện; không mặc định một ứng dụng cá nhân được cấp feed dữ liệu.

## Kiến trúc ứng dụng
1. Navigation Core duy nhất: quản lý phiên đi, GPS, tiến độ, lệch tuyến và tái định tuyến.
2. Map UI: một bản đồ chính trong HieuNav; không ghép ảnh/chụp màn hình hoặc trích xuất trái phép từ Waze.
3. Provider adapters: Google, VIETMAP và Waze được tách lớp. Mỗi thuộc tính dữ liệu lưu kèm provider, timestamp, độ tin cậy và điều khoản sử dụng.
4. Waze launcher: nút “Mở bằng Waze” để chuyển sang Waze khi tài xế chọn; quay lại HieuNav không đồng nghĩa HieuNav được quyền lấy dữ liệu Waze.
5. Optional Navigation Connect backend: chỉ triển khai sau khi Google duyệt/xác minh ứng dụng và cấu hình bảo mật. Không gọi Navigation Connect trực tiếp từ WebView/browser; dùng backend.
6. Android Auto/head unit: giao diện lái xe riêng, nút lớn và thao tác tối giản; xác minh tương thích SDK, host và chính sách Android Auto. Điện thoại và màn hình ô tô dùng chung trạng thái hành trình khi nền tảng cho phép.

## Quyết định kỹ thuật hiện tại
Vì yêu cầu là dẫn đường hoàn chỉnh ngay bên trong HieuNav, ưu tiên thử nghiệm Google Navigation SDK làm lõi nhúng; VIETMAP là lớp dữ liệu Việt Nam bổ trợ theo giấy phép. Waze là tùy chọn mở điều hướng ngoài app, không coi Waze là nguồn dữ liệu nhúng cho tới khi có quyền/API chính thức phù hợp. Nếu sau này Navigation Connect được duyệt, tích hợp backend để nhận telemetry chuyến đi; không quảng cáo nó là Waze SDK nhúng.

## Khóa, tài khoản và quyền truy cập
Không commit khóa vào Git:
- GOOGLE_MAPS_API_KEY: giới hạn theo ứng dụng/API; bật billing và đúng API/SDK.
- VIETMAP_API_KEY: đúng gói API/SDK; xác nhận rõ quyền dùng dữ liệu trên bản đồ Google và lưu đệm.
- Navigation Connect: Google Cloud project đã bật navigationconnect.googleapis.com, xác minh ứng dụng, OAuth 2.0/service account và backend an toàn; không dùng API key thông thường thay OAuth.
- Waze Deep Links không cần Waze Transport SDK key; thiết bị cần cài ứng dụng Waze tương thích.

Lưu bí mật trong GitHub Actions Secrets hoặc backend secret manager; không đưa khóa vào mã nguồn hay chat.

## Các giai đoạn
1. Xác nhận quyền và chi phí Google Maps Platform/Navigation SDK, VIETMAP API/SDK; kiểm tra điều khoản hiển thị, attribution, lưu trữ và cache.
2. Xây lõi dẫn đường Google trong app và kiểm thử trên điện thoại.
3. Tích hợp các trường dữ liệu VIETMAP được cấp phép; không tự suy đoán biển báo/tốc độ khi thiếu dữ liệu.
4. Thêm Waze Deep Link “Mở bằng Waze” và quay lại HieuNav.
5. Đánh giá điều kiện và vùng phủ Navigation Connect; chỉ triển khai sau khi Google xác minh app.
6. Hoàn thiện Android Auto/head unit và kiểm thử thực địa: GPS, làn đường, biển báo, cảnh báo, mất mạng, sai dữ liệu, pin và nhiệt độ.

## Điều kiện phát hành
Không tuyên bố HieuNav đã hợp nhất dữ liệu giao thông trực tiếp của Waze nếu chưa có quyền/API tương ứng và kiểm thử. Hiển thị nguồn và thời điểm cập nhật của cảnh báo. Cảnh báo là hỗ trợ tham khảo; tài xế phải tuân thủ biển báo và tổ chức giao thông thực tế.
