package com.ktbg.health.service;

import com.ktbg.health.exception.BusinessException;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.entity.ExerciseRecord;
import com.ktbg.health.model.enums.DataSource;
import com.ktbg.health.model.enums.UserRole;
import com.ktbg.health.repository.ExerciseRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExerciseRecordService {

    private final ExerciseRecordRepository recordRepository;

    public ExerciseRecordService(ExerciseRecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    public List<ExerciseRecord> list(AppUser user) {
        return recordRepository.findByUserIdOrderByRecordDateDesc(user.getId());
    }

    public ExerciseRecord create(AppUser user, ExerciseRecord input) {
        input.setId(null);
        input.setUserId(user.getId());
        if (input.getSource() == null) {
            input.setSource(DataSource.USER);
        }
        return recordRepository.save(input);
    }

    public ExerciseRecord update(AppUser user, Long id, ExerciseRecord input) {
        ExerciseRecord existing = findVisibleRecord(user, id);
        existing.setRecordDate(input.getRecordDate());
        existing.setExerciseType(input.getExerciseType());
        existing.setSteps(input.getSteps());
        existing.setDurationMinutes(input.getDurationMinutes());
        existing.setCalories(input.getCalories());
        existing.setRemark(input.getRemark());
        // 来源表示数据最初入口，编辑内容时不改写
        return recordRepository.save(existing);
    }

    public void delete(AppUser user, Long id) {
        ExerciseRecord existing = findVisibleRecord(user, id);
        recordRepository.delete(existing);
    }

    private ExerciseRecord findVisibleRecord(AppUser user, Long id) {
        ExerciseRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "运动记录不存在"));
        if (!record.getUserId().equals(user.getId()) && user.getRole() != UserRole.ADMIN) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "无权访问该运动记录");
        }
        return record;
    }
}

