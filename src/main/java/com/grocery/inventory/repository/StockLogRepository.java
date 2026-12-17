package com.grocery.inventory.repository;

import com.grocery.inventory.model.StockLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockLogRepository extends JpaRepository<StockLog, Long> {
    List<StockLog> findTop50ByOrderByCreatedAtDesc();
}
