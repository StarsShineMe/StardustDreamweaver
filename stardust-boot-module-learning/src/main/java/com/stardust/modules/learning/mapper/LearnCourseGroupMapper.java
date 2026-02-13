package com.stardust.modules.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.stardust.modules.learning.entity.LearnCourseGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LearnCourseGroupMapper extends BaseMapper<LearnCourseGroup> {

    @Select("SELECT group_id FROM learn_course_group WHERE course_id = #{courseId}")
    List<String> selectGroupIdsByCourseId(String courseId);
}
