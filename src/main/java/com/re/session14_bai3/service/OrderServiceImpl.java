package com.re.session14_bai3.service;

import com.re.session14_bai3.model.Order;
import com.re.session14_bai3.model.Product;
import jakarta.persistence.LockModeType;
import jakarta.persistence.OptimisticLockException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl implements OrderService{

    @Autowired
    private SessionFactory sessionFactory;

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void createOrder(int quantity, Long productId) {
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();

        try {
            Product product = session.find(Product.class, productId);
            if (product == null) {
                throw new Exception("Sản phẩm không tồn tại!");
            }

            if (product.getStock() < quantity) {
                throw new Exception("Số lượng sản phẩm không đủ");
            }

            Order order = new Order();
            order.setStatus("PENDING");
            order.setProductId(productId);
            order.setQuantity(quantity);

            product.setStock(product.getStock() - quantity);

            session.merge(product);
            session.persist(order);

            transaction.commit();
        } catch (OptimisticLockException e) {
        transaction.rollback();
        System.out.println("Hệ thống đang bận, vui lòng thử lại sau");
       } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
            transaction.rollback();
        } finally {
            session.close();
        }
    }
}
