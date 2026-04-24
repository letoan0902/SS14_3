package org.example.ss14_3.repository;

import org.example.ss14_3.model.FlashSaleOrder;
import org.example.ss14_3.model.Product;

import java.util.List;

public interface FlashSaleRepository {
    Product findFlashSaleProduct();

    Product findFlashSaleProductForUpdate();

    void saveOrder(FlashSaleOrder order);

    List<FlashSaleOrder> findLatestOrders();

    void initSampleData();
}
