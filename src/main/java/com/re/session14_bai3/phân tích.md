Input: thông tin đơn hàng (orderId, productId, số lượng), trạng thái hiện tại của đơn, dữ liệu tồn kho (số lượng còn lại), thông tin thanh toán (số tiền, tài khoản).

Output: trạng thái đơn hàng sau xử lý (SUCCESS, FAILED, CANCELLED), số lượng tồn kho được cập nhật đúng (trừ hoặc hoàn), kết quả thanh toán (thành công hoặc thất bại), đảm bảo dữ liệu nhất quán giữa đơn hàng và kho.


Giải pháp ngăn chặn bán lố:

Dùng Optimistic Lock với @Version: mỗi lần update kiểm tra version, nếu có người khác đã sửa thì reject và xử lý lại.
Dùng Pessimistic Lock (PESSIMISTIC_WRITE): khóa dòng dữ liệu sản phẩm khi đang xử lý, không cho transaction khác truy cập.
Luôn kiểm tra tồn kho trước khi trừ và thực hiện trong cùng transaction.

Các bước xử lý (flow):

Begin Transaction
Lấy thông tin sản phẩm (có lock nếu dùng pessimistic)
Kiểm tra tồn kho
Nếu không đủ → rollback → kết thúc
Trừ tồn kho
Tạo đơn hàng
Thanh toán
Nếu lỗi → rollback toàn bộ
Commit Transaction
Kết thúc

Kết quả: đảm bảo không bị overselling và dữ liệu luôn nhất quán.