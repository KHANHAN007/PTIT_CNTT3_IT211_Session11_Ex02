Trong phương thức updateStock, có 2 lỗi logic chính:

Lỗi 1: Loại exception chưa phù hợp khi tồn kho bị âm

Code hiện tại:

if (newStock < 0) {
    throw new IllegalStateException("Resulting stock would be negative");
}

Theo nghiệp vụ, việc trừ quá số lượng tồn kho là lỗi nghiệp vụ do dữ liệu đầu vào không hợp lệ, nên nên dùng:

IllegalArgumentException

Ví dụ:

Tồn kho hiện tại: 10
quantityChange: -15
newStock = -5

=> Không được phép cập nhật vì tồn kho không thể âm.

Lỗi 2: Quên gọi productRepository.save(product)

Code hiện tại:

product.setStockQuantity(newStock);
// productRepository.save(product);
return newStock;

Lỗi này rất nghiêm trọng vì object trong Java đã đổi, nhưng thay đổi có thể không được lưu vào database.

Theo yêu cầu:

Mọi thay đổi tồn kho phải được ghi nhận vào cơ sở dữ liệu.

Vì vậy bắt buộc phải gọi:

productRepository.save(product);