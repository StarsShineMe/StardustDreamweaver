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
     * 获取学生的学习记录
     */
    public List<LearnStudyRecord> getStudyRecords(String userId) {
        LambdaQueryWrapper<LearnStudyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnStudyRecord::getUserId, userId).orderByDesc(LearnStudyRecord::getLastStudyTime);
        return this.list(wrapper);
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
        // 简单平均进度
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
     * 获取班级学习统计
     */
    public List<Map<String, Object>> getGroupStats(String courseId, String groupId) {
        // 1. 获取课程总资源数
        // 需要联表查询 learn_resource -> learn_chapter -> learn_course
        // 简单起见，假设 mapper 支持 selectCountByCourseId 或者用 raw sql
        // 这里用 wrapper 联表比较麻烦，直接用 resourceMapper.selectCount
        // 但 resource 表只有 chapter_id。需要先查 chapters?
        // 可以在 LearnResourceMapper 加一个 countByCourseId
        // 或者直接在这里查: select count(*) from learn_resource r left join learn_chapter c on r.chapter_id = c.id where c.course_id = ?
        // 为简便，这里先查出 stats，再处理
        
        // 修正：在 Mapper 中添加 countByCourseId 方法比较好，或者直接在 Service 用 wrapper IN query (如果章节少)
        // 采用 XML/SQL 方式最好。但这里用 java logic
        
        // 先查所有章节ID
        LambdaQueryWrapper<com.stardust.modules.learning.entity.LearnChapter> chWrapper = new LambdaQueryWrapper<>();
        chWrapper.eq(com.stardust.modules.learning.entity.LearnChapter::getCourseId, courseId);
        // 需要 chapterMapper? 是的。
        // 为了省事，且避免循环依赖，我们假设资源总数可以从 stats 推断？不行。
        
        // 临时方案：注入 LearnChapterMapper
        // 或者直接 count(*) from learn_resource where chapter_id IN (select id from learn_chapter where course_id=...)
        // MP 支持 inSql
        Long totalResources = resourceMapper.selectCount(new LambdaQueryWrapper<LearnResource>()
                .inSql(LearnResource::getChapterId, "SELECT id FROM learn_chapter WHERE course_id = '" + courseId + "'"));
                
        List<Map<String, Object>> stats = this.baseMapper.getGroupStats(courseId, groupId);
        for (Map<String, Object> s : stats) {
            long completed = ((Number) s.get("completedCount")).longValue();
            s.put("progress", totalResources > 0 ? (int)((completed * 100) / totalResources) : 0);
            s.put("totalResources", totalResources);
        }
        return stats;
    }
}
