1. Thiết kế CSDL (ERD)
   Bảng User
       id (PK)
       username
       email
   Bảng Voucher
      id (PK)
      code
      discountAmount
      remainingQuantity
      status
      expiredDate
      version
   Bảng User_Voucher (Lịch sử dùng mã)
      id (PK)
      user_id (FK)
      voucher_id (FK)
      usedTime
   Quan hệ
      User 1 --- n UserVoucher n --- 1 Voucher

Mỗi user dùng nhiều voucher khác nhau
Mỗi voucher được nhiều user dùng

2. Vì sao lỗi vượt quá số lượng xảy ra?

Ví dụ:
remainingQuantity = 1

Nhiều request cùng lúc:
Request A đọc =1
Request B đọc =1
Request C đọc =1
...

Tất cả đều thấy còn mã và cùng trừ xuống DB.

Kết quả:
Nhiều người dùng thành công dù chỉ còn 1 lượt
--> Race Condition

3. Chọn chiến lược Concurrency
   Chọn: PESSIMISTIC_WRITE
   Lý do:
   - Flash Sale là tranh chấp cực cao, hàng nghìn request cùng lúc.
   - Cần khóa record ngay khi đọc.
   - SELECT ... FOR UPDATE
   - Người đầu xử lý xong mới tới người sau.
   - An toàn hơn Optimistic Lock trong case traffic lớn.


