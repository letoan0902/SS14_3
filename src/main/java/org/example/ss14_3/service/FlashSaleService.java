package org.example.ss14_3.service;

import jakarta.persistence.LockTimeoutException;
import jakarta.persistence.PessimisticLockException;
import lombok.RequiredArgsConstructor;
import org.example.ss14_3.dto.PurchaseResult;
import org.example.ss14_3.model.FlashSaleOrder;
import org.example.ss14_3.model.Product;
import org.example.ss14_3.repository.FlashSaleRepository;
import org.hibernate.exception.LockAcquisitionException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlashSaleService {
    private final FlashSaleRepository flashSaleRepository;

    @Transactional(readOnly = true)
    public Product getFlashSaleProduct() {
        return flashSaleRepository.findFlashSaleProduct();
    }

    @Transactional(readOnly = true)
    public List<FlashSaleOrder> getLatestOrders() {
        return flashSaleRepository.findLatestOrders();
    }

    @Transactional
    public void initSampleData() {
        flashSaleRepository.initSampleData();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PurchaseResult buyIphone15(Integer quantity) {
        try {
            Integer purchaseQuantity = quantity == null ? 1 : quantity;
            if (purchaseQuantity <= 0) {
                return new PurchaseResult(false, "S\u1ed1 l\u01b0\u1ee3ng mua kh\u00f4ng h\u1ee3p l\u1ec7", null);
            }

            Product product = flashSaleRepository.findFlashSaleProductForUpdate();
            if (product == null) {
                return new PurchaseResult(false, "Kh\u00f4ng t\u00ecm th\u1ea5y s\u1ea3n ph\u1ea9m Flash Sale", null);
            }

            if (product.getStock() < purchaseQuantity) {
                return new PurchaseResult(false, "H\u1ebft h\u00e0ng", null);
            }

            product.setStock(product.getStock() - purchaseQuantity);
            String orderCode = generateOrderCode();
            FlashSaleOrder order = new FlashSaleOrder(
                    null,
                    orderCode,
                    product,
                    purchaseQuantity,
                    product.getPrice() * purchaseQuantity,
                    LocalDateTime.now()
            );
            flashSaleRepository.saveOrder(order);
            return new PurchaseResult(true, "\u0110\u1eb7t h\u00e0ng th\u00e0nh c\u00f4ng", orderCode);
        } catch (PessimisticLockException | LockTimeoutException | LockAcquisitionException e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new PurchaseResult(false, "H\u1ec7 th\u1ed1ng \u0111ang b\u1eadn, vui l\u00f2ng th\u1eed l\u1ea1i sau", null);
        } catch (RuntimeException e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new PurchaseResult(false, "C\u00f3 l\u1ed7i x\u1ea3y ra, vui l\u00f2ng th\u1eed l\u1ea1i sau", null);
        }
    }

    private String generateOrderCode() {
        return "FS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }
}
