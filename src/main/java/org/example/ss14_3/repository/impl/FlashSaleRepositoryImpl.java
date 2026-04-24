package org.example.ss14_3.repository.impl;

import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.example.ss14_3.model.FlashSaleOrder;
import org.example.ss14_3.model.Product;
import org.example.ss14_3.repository.FlashSaleRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
@RequiredArgsConstructor
public class FlashSaleRepositoryImpl implements FlashSaleRepository {
    private static final String IPHONE_15_CODE = "IP15-FLASH-SALE";
    private final SessionFactory sessionFactory;

    @Override
    public Product findFlashSaleProduct() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Product p WHERE p.productCode = :productCode", Product.class)
                .setParameter("productCode", IPHONE_15_CODE)
                .uniqueResult();
    }

    @Override
    public Product findFlashSaleProductForUpdate() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Product p WHERE p.productCode = :productCode", Product.class)
                .setParameter("productCode", IPHONE_15_CODE)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .setHint("jakarta.persistence.lock.timeout", 3000)
                .uniqueResult();
    }

    @Override
    public void saveOrder(FlashSaleOrder order) {
        sessionFactory.getCurrentSession().persist(order);
    }

    @Override
    public List<FlashSaleOrder> findLatestOrders() {
        return sessionFactory.getCurrentSession()
                .createQuery("""
                        SELECT o FROM FlashSaleOrder o
                        JOIN FETCH o.product
                        ORDER BY o.id DESC
                        """, FlashSaleOrder.class)
                .setMaxResults(20)
                .list();
    }

    @Override
    public void initSampleData() {
        Session session = sessionFactory.getCurrentSession();
        Product product = findFlashSaleProduct();
        if (product == null) {
            session.persist(new Product(null, IPHONE_15_CODE, "iPhone 15", 5, 22990000D));
        }
    }
}
