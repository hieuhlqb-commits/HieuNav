# HieuNav — kế hoạch tích hợp nhà cung cấp dữ liệu

## Mục tiêu
Một ứng dụng Android dùng chung cho điện thoại và màn hình ô tô. Không điều khiển ba bộ dẫn đường song song; HieuNav có một phiên dẫn đường duy nhất và các bộ chuyển đổi dữ liệu độc lập.

## Kiến trúc dự kiến
- Navigation Core: quản lý một hành trình, GPS, tiến độ, lệch tuyến và tái lập tuyến.
- Map Renderer: một lớp bản đồ chính; các lớp dữ liệu bổ sung chỉ vẽ khi có quyền sử dụng.
- Provider adapters:
  - Google: bản đồ/địa điểm/tuyến đường và Navigation SDK theo giấy phép phù hợp.
  - VIETMAP: tìm kiếm, địa chỉ, tuyến đường và/hoặc Navigation SDK theo gói API/SDK được cấp.
  - GOFA: HD Map, hình học làn đường, biển báo, camera và dữ liệu giao thông chỉ khi GOFA cấp API/SDK/điều khoản đối tác tương ứng.
- Safety: mỗi cảnh báo có nguồn, thời điểm cập nhật và mức tin cậy; không tự suy đoán giới hạn tốc độ hay luật rẽ.
- UI: điện thoại, màn hình Android head unit và Android Auto là các giao diện khác nhau dùng chung trạng thái hành trình.

## Tình trạng xác minh
- VIETMAP công bố Mobile Map SDK, Navigation SDK và API tìm kiếm/tuyến đường. Có tài liệu tích hợp API VIETMAP trên nền Google Maps.
- Google có Navigation SDK Android; SDK này thay thế Maps SDK trong cùng ứng dụng, không dùng đồng thời cả hai SDK.
- GOFA công khai mô tả HD Map và dữ liệu làn đường/cảnh báo, nhưng tài liệu API công khai tìm được hiện là GOFA Place Search. Quyền truy cập dữ liệu HD Map/làn đường cần được GOFA xác nhận bằng văn bản. Không trích xuất dữ liệu từ APK hoặc máy chủ riêng tư của ứng dụng GOFA.

## Khóa và quyền truy cập cần có
Không commit khóa vào Git:
- GOOGLE_MAPS_API_KEY (đã bật đúng Maps/Routes/Navigation API và billing).
- VIETMAP_API_KEY (đúng gói API/SDK).
- GOFA_HD_MAP_API credentials hoặc SDK package + tài liệu tích hợp + hợp đồng/quyền sử dụng dữ liệu.
- GOFA_PLACE_SEARCH credentials nếu muốn dùng dịch vụ tìm kiếm địa điểm GOFA.

Các khóa cần được lưu trong GitHub Actions Secrets hoặc backend proxy; không đưa vào mã nguồn công khai.

## Các giai đoạn
1. Hoàn tất xác nhận API/SDK, điều khoản hiển thị, lưu trữ, attribution và giá.
2. Chọn đúng một Navigation Core; đánh giá Google Navigation SDK và VIETMAP Navigation SDK trên cùng các tuyến thử nghiệm ở Việt Nam.
3. Tích hợp tìm kiếm/địa chỉ và các lớp cảnh báo từ nguồn được cấp phép.
4. Đồng bộ phiên hành trình lên Android head unit; hoàn thiện Android Auto theo yêu cầu host/template và chính sách.
5. Chạy kiểm thử thực địa: GPS, định tuyến, làn đường, biển báo, camera, mất mạng, sai dữ liệu và tiêu thụ pin.

## Điều kiện phát hành
Không quảng cáo “kết hợp đủ ba nguồn” cho đến khi quyền truy cập dữ liệu GOFA HD Map/làn đường được cấp và các luồng dữ liệu được kiểm thử thực tế. Cảnh báo giao thông là hỗ trợ tham khảo; tài xế phải tuân thủ biển báo và tổ chức giao thông thực tế.
