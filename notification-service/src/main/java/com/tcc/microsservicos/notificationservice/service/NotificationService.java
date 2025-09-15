package com.tcc.microsservicos.notificationservice.service;

import com.tcc.microsservicos.notificationservice.dto.NotificationRequestDTO;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    public void sendNotification(NotificationRequestDTO notificationRequest) {
        System.out.println("========================================================");
        System.out.println("== [NOTIFICATION-SERVICE] Simulação de Notificação Enviada ==");
        System.out.println("== Destinatário: " + notificationRequest.getRecipientEmail());
        System.out.println("== Mensagem: " + notificationRequest.getMessage());
        System.out.println("========================================================");
    }
}