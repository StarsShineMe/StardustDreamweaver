package com.stardust.modules.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.stardust.modules.learning.entity.LearnStudyRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LearnStudyRecordMapper extends BaseMapper<LearnStudyRecord> {
    @org.apache.ibatis.annotations.Select("SELECT u.id as userId, u.realname, u.avatar, " +
            "COUNT(CASE WHEN lsr.progress >= 100 THEN 1 END) as completedCount, " +
            "SUM(COALESCE(lsr.study_duration, 0)) as totalDuration, " +
            "MAX(lsr.last_study_time) as lastTime " +
            "FROM sys_user u " +
            "JOIN sys_user_group ug ON u.id = ug.user_id " +
            "LEFT JOIN learn_study_record lsr ON u.id = lsr.user_id AND lsr.course_id = #{courseId} " +
            "WHERE ug.group_id = #{groupId} AND u.del_flag = 0 " +
            "GROUP BY u.id")
    java.util.List<java.util.Map<String, Object>> getGroupStats(String courseId, String groupId);
}
