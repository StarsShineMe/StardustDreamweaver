package com.stardust.modules.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.stardust.modules.learning.entity.LearnExamRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LearnExamRecordMapper extends BaseMapper<LearnExamRecord> {

    @Select("SELECT er.*, u.realname as student_name, e.exam_name " +
            "FROM learn_exam_record er " +
            "LEFT JOIN sys_user u ON er.student_id = u.id " +
            "LEFT JOIN learn_exam e ON er.exam_id = e.id " +
            "WHERE er.exam_id = #{examId} ORDER BY er.submit_time DESC")
    List<LearnExamRecord> selectRecordsWithStudent(@Param("examId") String examId);
}
