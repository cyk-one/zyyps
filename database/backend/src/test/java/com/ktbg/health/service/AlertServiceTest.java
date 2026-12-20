package com.ktbg.health.service;

import com.ktbg.health.exception.BusinessException;
import com.ktbg.health.model.entity.AlertRecord;
import com.ktbg.health.repository.AlertRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AlertServiceTest {

    private AlertRecordRepository repository;
    private AlertService service;

    @BeforeEach
    void setUp() {
        repository = mock(AlertRecordRepository.class);
        service = new AlertService(repository);
    }

    private AlertRecord alert(Long id, boolean read) {
        AlertRecord record = new AlertRecord();
        record.setId(id);
        record.setUserId(1L);
        record.setReadStatus(read);
        return record;
    }

    @Test
    void markReadSetsReadStatus() {
        AlertRecord record = alert(10L, false);
        when(repository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(record));
        when(repository.save(any(AlertRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AlertRecord saved = service.markRead(1L, 10L);

        assertTrue(saved.getReadStatus());
        verify(repository).save(record);
    }

    @Test
    void markReadRejectsOtherUsersRecord() {
        when(repository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> service.markRead(1L, 10L));
    }

    @Test
    void markAllReadOnlyUpdatesUnread() {
        AlertRecord unread = alert(10L, false);
        AlertRecord read = alert(11L, true);
        when(repository.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(unread, read));

        int count = service.markAllRead(1L);

        assertEquals(1, count);
        assertTrue(unread.getReadStatus());
        verify(repository).saveAll(List.of(unread));
    }
}
