package com.ktbg.health.service;

import com.ktbg.health.model.entity.AlertRecord;
import com.ktbg.health.repository.AlertRecordRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {

    private final AlertRecordRepository alertRecordRepository;

    public AlertService(AlertRecordRepository alertRecordRepository) {
        this.alertRecordRepository = alertRecordRepository;
    }

    public List<AlertRecord> listByUser(Long userId) {
        return alertRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}

