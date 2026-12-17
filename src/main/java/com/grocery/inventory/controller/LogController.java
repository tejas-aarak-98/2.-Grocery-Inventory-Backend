package com.grocery.inventory.controller;

import com.grocery.inventory.dto.LogResponse;
import com.grocery.inventory.service.LogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogController {

    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    /** Latest 50 activity entries, newest first. */
    @GetMapping
    public List<LogResponse> latest() {
        return logService.latest();
    }
}
