package com.ktbg.health.service;

import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.entity.ExerciseRecord;
import com.ktbg.health.model.enums.DataSource;
import com.ktbg.health.repository.ExerciseRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExerciseRecordServiceTest {

    private ExerciseRecordRepository recordRepository;
    private ExerciseRecordService service;
    private AppUser user;

    @BeforeEach
    void setUp() {
        recordRepository = mock(ExerciseRecordRepository.class);
        service = new ExerciseRecordService(recordRepository);
        user = new AppUser();
        user.setId(1L);
        when(recordRepository.save(any(ExerciseRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void defaultsSourceToUserWhenCreatingRecord() {
        ExerciseRecord saved = service.create(user, new ExerciseRecord());
        assertEquals(DataSource.USER, saved.getSource());
    }

    @Test
    void keepsExistingSourceWhenUpdateOmitsIt() {
        ExerciseRecord existing = new ExerciseRecord();
        existing.setId(5L);
        existing.setUserId(1L);
        existing.setSource(DataSource.CHECKUP);
        when(recordRepository.findById(5L)).thenReturn(Optional.of(existing));

        ExerciseRecord updated = service.update(user, 5L, new ExerciseRecord());

        assertEquals(DataSource.CHECKUP, updated.getSource());
    }
}
