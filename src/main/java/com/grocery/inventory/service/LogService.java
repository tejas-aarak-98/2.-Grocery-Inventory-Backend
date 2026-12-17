package com.grocery.inventory.service;

import com.grocery.inventory.dto.LogResponse;
import com.grocery.inventory.repository.StockLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LogService {

    private final StockLogRepository logRepository;

    public LogService(StockLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    @Transactional(readOnly = true)
    public List<LogResponse> latest() {
        return logRepository.findTop50ByOrderByCreatedAtDesc().stream()
                .map(LogResponse::from)
                .toList();
    }
}
