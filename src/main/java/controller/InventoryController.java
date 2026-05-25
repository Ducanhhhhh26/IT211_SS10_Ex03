package controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.InventoryService;

import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired private InventoryService inventoryService;

    @PostMapping("/import")
    public ResponseEntity<?> importStock(@RequestBody Map<String, Object> body) {
        String sku = body.get("sku").toString();
        Long quantity = Long.valueOf(body.get("quantity").toString());
        Long keeperId = Long.valueOf(body.get("keeperId").toString());

        inventoryService.importStock(sku, quantity, keeperId);
        return ResponseEntity.ok(Map.of("message", "Nhập kho thành công"));
    }

    @PostMapping("/export")
    public ResponseEntity<?> exportStock(@RequestBody Map<String, Object> body) {
        String sku = body.get("sku").toString();
        Long quantity = Long.valueOf(body.get("quantity").toString());
        Long keeperId = Long.valueOf(body.get("keeperId").toString());

        try {
            inventoryService.exportStock(sku, quantity, keeperId);
            return ResponseEntity.ok(Map.of("message", "Xuất kho thành công"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/low-stock")
    public ResponseEntity<?> getLowStock() {
        return ResponseEntity.ok(inventoryService.getLowStockProducts());
    }
}