package aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Aspect      // Khai báo với Spring đây là một Aspect chuyên đi "giám sát" class khác
@Component   // Đăng ký class này thành một Bean để Spring quản lý
@Slf4j       // Kích hoạt tính năng ghi log của Lombok
public class PerformanceAspect {

    /**
     * @Around giúp cấu hình đoạn code này chạy "BAO BỌC" xung quanh các hàm nghiệp vụ.
     * Vùng "execution(* com.example.inventory.service.InventoryService.*(..))" có nghĩa là:
     * Quét TẤT CẢ các hàm (*), có BẤT KỲ tham số nào (..), nằm bên trong class InventoryService.
     */
    @Around("execution(* service.InventoryService.*(..))")
    public Object monitorPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        // Lấy ra tên của hàm đang được gọi (Ví dụ: importStock hoặc exportStock)
        String methodName = joinPoint.getSignature().getName();

        // 1. Ghi lại thời gian bắt đầu chạy hàm (tính bằng mili-giây)
        long startTime = System.currentTimeMillis();

        Object result;
        try {
            // 2. CHO PHÉP HÀM NGHIỆP VỤ GỐC TRONG SERVICE CHẠY
            result = joinPoint.proceed();

            // 3. Sau khi hàm gốc chạy xong, tính toán tổng thời gian thực thi
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;

            // KIỂM TRA BẪY HIỆU NĂNG: Nếu chạy quá 500ms thì bắn cảnh báo WARN
            if (executionTime > 500) {
                log.warn("[Performance Alert] Hàm {} quá chậm ({} ms)", methodName, executionTime);
            } else {
                // Nếu chạy nhanh dưới 500ms thì ghi log INFO bình thường
                log.info("Hàm {} chạy mất {} ms.", methodName, executionTime);
            }

            return result;

        } catch (IllegalArgumentException e) {
            // CẢNH BÁO (WARN): Bắt các lỗi nghiệp vụ như xuất quá tồn kho, sai mã SKU...
            log.warn("[Nghiệp vụ] Hàm {} gặp lỗi dữ liệu đầu vào: {}", methodName, e.getMessage());
            throw e; // Ném tiếp lỗi ra ngoài để Controller trả về lỗi 400 cho Client

        } catch (DataAccessException e) {
            // LỖI HỆ THỐNG (ERROR): Bắt toàn bộ các lỗi liên quan đến sập DB, nghẽn mạng DB
            log.error("[Hệ thống] LỖI DATABASE NGHIÊM TRỌNG tại hàm {}: ", methodName, e);
            throw e;

        } catch (Exception e) {
            // LỖI HỆ THỐNG (ERROR): Các lỗi không lường trước được hệ thống
            log.error("[Hệ thống] Lỗi hệ thống không xác định tại hàm {}: ", methodName, e);
            throw e;
        }
    }
}