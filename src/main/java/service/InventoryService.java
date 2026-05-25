package service;

import model.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.ProductRepository;
import repository.WarehouseKeeperRepository;

import java.util.List;

@Service
public class InventoryService {

    @Autowired private ProductRepository productRepository;
    @Autowired private WarehouseKeeperRepository keeperRepository;

    @Transactional
    public void importStock(String sku, Long quantity, Long keeperId) {
        if (!keeperRepository.existsById(keeperId)) {
            throw new IllegalArgumentException("Mã nhân viên kho không tồn tại!");
        }
        productRepository.findBySku(sku)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mã SKU sản phẩm!"));

        productRepository.importProductDirectly(sku, quantity);
    }

    @Transactional
    public void exportStock(String sku, Long quantity, Long keeperId) {
        if (!keeperRepository.existsById(keeperId)) {
            throw new IllegalArgumentException("Mã nhân viên kho không tồn tại!");
        }
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mã SKU sản phẩm!"));

        // BẪY DỮ LIỆU: Chủ động kiểm tra lỗi logic tồn kho để Aspect bắt log WARN
        if (product.getQuantity() < quantity) {
            throw new IllegalArgumentException("Số lượng xuất hàng vượt quá tồn kho hiện tại!");
        }

        productRepository.exportProductDirectly(sku, quantity);
    }

    public List<Product> getLowStockProducts() {
        // Giả lập xử lý chậm nếu cần test cảnh báo > 500ms
        // try { Thread.sleep(600); } catch (InterruptedException e) {}
        return productRepository.findByQuantityLessThan(5L);
    }
}