package com.stardust.modules.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.modules.learning.entity.LearnStudyRecord;
import com.stardust.modules.learning.mapper.LearnStudyRecordMapper;
import com.stardust.modules.learning.entity.LearnResource;
import com.stardust.modules.learning.mapper.LearnResourceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudyRecordService extends ServiceImpl<LearnStudyRecordMapper, LearnStudyRecord> {

    private final LearnResourceMapper resourceMapper;

    /**
     * 视频心跳记录 (累积时长 + 最大进度)
     */
    public void recordHeartbeat(String userId, String courseId, String resourceId, int currentPosition, int durationInc, int totalDuration) {
        LambdaQueryWrapper<LearnStudyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnStudyRecord::getUserId, userId)
                .eq(LearnStudyRecord::getResourceId, resourceId);
        LearnStudyRecord existing = this.getOne(wrapper);

        if (existing == null) {
            existing = new LearnStudyRecord();
            existing.setUserId(userId);
            existing.setCourseId(courseId);
            existing.setResourceId(resourceId);
            existing.setProgress(0);
            existing.setStudyDuration(0);
            existing.setMaxWatchedPosition(0);
            existing.setCreateTime(LocalDateTime.now());
        }

        // 更新最大观看进度
        if (existing.getMaxWatchedPosition() == null) existing.setMaxWatchedPosition(0);
        existing.setMaxWatchedPosition(Math.max(existing.getMaxWatchedPosition(), currentPosition));

        // 累积学习时长
        if (existing.getStudyDuration() == null) existing.setStudyDuration(0);
        existing.setStudyDuration(existing.getStudyDuration() + durationInc);

        // 计算进度 (时长达到总时长80%视为完成)
        if (totalDuration > 0) {
            if (existing.getStudyDuration() >= totalDuration * 0.8) {
                existing.setProgress(100);
            } else {
                // 否则按比例计算，最高99%
                int p = (int) ((double) existing.getStudyDuration() / totalDuration * 100);
                existing.setProgress(Math.min(p, 99));
            }
        }
        
        existing.setLastStudyTime(LocalDateTime.now());
        this.saveOrUpdate(existing);
    }
    
    /**
     * 更新学习进度 (兼容旧接口/手动更新)
     */
    @org.springframework.transaction.annotation.Transactional
    public void updateProgress(String userId, String courseId, String resourceId, int progress, int duration) {
        LambdaQueryWrapper<LearnStudyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnStudyRecord::getUserId, userId).eq(LearnStudyRecord::getResourceId, resourceId);
        LearnStudyRecord existing = this.getOne(wrapper);
        if (existing == null) {
            existing = new LearnStudyRecord();
            existing.setUserId(userId);
            existing.setCourseId(courseId);
            existing.setResourceId(resourceId);
            existing.setCreateTime(LocalDateTime.now());
            existing.setStudyDuration(0);
            existing.setMaxWatchedPosition(0);
        }
        existing.setProgress(Math.max(existing.getProgress() != null ? existing.getProgress() : 0, progress));
        existing.setStudyDuration((existing.getStudyDuration() != null ? existing.getStudyDuration() : 0) + duration);
        existing.setLastStudyTime(LocalDateTime.now());
        this.saveOrUpdate(existing);
    }

    /**
     * 获取学生的学习记录（含课程名称和资源名称）
     */
    public List<Map<String, Object>> getStudyRecords(String userId) {
        return this.baseMapper.selectRecordsWithCourse(userId);
    }

    /**
     * 获取单条学习记录
     */
    public LearnStudyRecord getRecord(String userId, String resourceId) {
        LambdaQueryWrapper<LearnStudyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnStudyRecord::getUserId, userId)
                .eq(LearnStudyRecord::getResourceId, resourceId);
        return this.getOne(wrapper);
    }

    /**
     * 获取课程学习进度
     */
    public Map<String, Object> getCourseProgress(String userId, String courseId) {
        LambdaQueryWrapper<LearnStudyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnStudyRecord::getUserId, userId)
                .eq(LearnStudyRecord::getCourseId, courseId);
        List<LearnStudyRecord> records = this.list(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("totalDuration", records.stream().mapToInt(r -> r.getStudyDuration() != null ? r.getStudyDuration() : 0).sum());
        result.put("avgProgress", records.stream().mapToInt(r -> r.getProgress() != null ? r.getProgress() : 0).average().orElse(0));
        return result;
    }

    /**
     * 学习统计（平台级）
     */
    public Map<String, Object> getPlatformStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRecords", this.count());
        stats.put("totalDuration", this.list().stream()
                .mapToInt(r -> r.getStudyDuration() != null ? r.getStudyDuration() : 0).sum());
        return stats;
    }

    /**
     * 获取班级学习统计（含未学习人数）
     */
    public Map<String, Object> getGroupStats(String courseId, String groupId) {
        // 获取班级总人数
        int totalGroupStudents = this.baseMapper.countGroupStudents(groupId);

        // 获取课程总资源数
        Long totalResources = resourceMapper.selectCount(new LambdaQueryWrapper<LearnResource>()
                .inSql(LearnResource::getChapterId, "SELECT id FROM learn_chapter WHERE course_id = '" + courseId + "'"));

        // 获取学习统计数据
        List<Map<String, Object>> stats = this.baseMapper.getGroupStats(courseId, groupId);
        for (Map<String, Object> s : stats) {
            long completed = ((Number) s.get("completedCount")).longValue();
            s.put("progress", totalResources > 0 ? (int) ((completed * 100) / totalResources) : 0);
            s.put("totalResources", totalResources);
            // 判断是否已学习（有记录）
            Object hasRecordCount = s.get("hasRecordCount");
            s.put("studyStatus", hasRecordCount != null && ((Number) hasRecordCount).longValue() > 0 ? "已学习" : "未开始");
        }

        // 计算已学习人数和未学习人数
        long learnedCount = stats.stream()
                .filter(record -> {
                    Object hasRecordCount = record.get("hasRecordCount");
                    return hasRecordCount != null && ((Number) hasRecordCount).longValue() > 0;
                })
                .count();

        Map<String, Object> result = new HashMap<>();
        result.put("stats", stats);
        result.put("totalGroupStudents", totalGroupStudents);
        result.put("learnedCount", learnedCount);
        result.put("notLearnedCount", totalGroupStudents - learnedCount);
        return result;
    }
}
