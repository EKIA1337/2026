package com.pcstore.repository;

import com.pcstore.entity.OrderInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrderInfoRepository extends JpaRepository<OrderInfo, Long> {
    List<OrderInfo> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<OrderInfo> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, String status);
    Optional<OrderInfo> findByIdAndUserId(Long id, Long userId);
    Optional<OrderInfo> findByOrderNumber(String orderNumber);
}
