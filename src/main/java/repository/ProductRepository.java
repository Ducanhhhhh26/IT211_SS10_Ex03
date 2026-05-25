package repository;


import model.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    // API Kiểm kê: Lấy các sản phẩm có số lượng < 5
    List<Product> findByQuantityLessThan(Long minQuantity);

    // TỐI ƯU HÓA: Cập nhật giảm trực tiếp dưới Database bằng JPQL
    @Modifying
    @Query("UPDATE Product p SET p.quantity = p.quantity - :qty WHERE p.sku = :sku AND p.quantity >= :qty")
    int exportProductDirectly(@Param("sku") String sku, @Param("qty") Long qty);

    // Cập nhật tăng trực tiếp dưới Database khi nhập kho
    @Modifying
    @Query("UPDATE Product p SET p.quantity = p.quantity + :qty WHERE p.sku = :sku")
    int importProductDirectly(@Param("sku") String sku, @Param("qty") Long qty);
}