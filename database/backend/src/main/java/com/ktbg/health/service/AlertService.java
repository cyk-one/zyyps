package com.ktbg.health.service;

import com.ktbg.health.exception.BusinessException;
import com.ktbg.health.model.entity.AlertRecord;
import com.ktbg.health.repository.AlertRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public AlertRecord markRead(Long userId, Long alertId) {
        AlertRecord record = alertRecordRepository.findByIdAndUserId(alertId, userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "提醒记录不存在"));
        record.setReadStatus(true);
        return alertRecordRepository.save(record);
    }

    @Transactional
    public int markAllRead(Long userId) {
        List<AlertRecord> unread = alertRecordRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(record -> !Boolean.TRUE.equals(record.getReadStatus()))
                .toList();
        unread.forEach(record -> record.setReadStatus(true));
        alertRecordRepository.saveAll(unread);
        return unread.size();
    }
}

