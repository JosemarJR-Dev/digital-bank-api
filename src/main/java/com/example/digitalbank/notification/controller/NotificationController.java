package com.example.digitalbank.notification.controller;

import com.example.digitalbank.notification.dto.NotificationResponse;
import com.example.digitalbank.notification.service.NotificationQueryService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationQueryService notificationQueryService;

    public NotificationController(NotificationQueryService notificationQueryService) {
        this.notificationQueryService = notificationQueryService;
    }

    @Operation(summary = "Listar notificações enviadas")
    @GetMapping
    public List<NotificationResponse> findAll() {
        return notificationQueryService.findAll();
    }
}
