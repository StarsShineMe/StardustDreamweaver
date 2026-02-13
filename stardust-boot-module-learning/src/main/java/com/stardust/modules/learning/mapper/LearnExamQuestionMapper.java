package com.stardust.modules.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.stardust.modules.learning.entity.LearnExamQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LearnExamQuestionMapper extends BaseMapper<LearnExamQuestion> {

    @Select("SELECT eq.*, q.question_type, q.question_content, q.options, q.answer, q.analysis, q.score as q_score " +
            "FROM learn_exam_question eq " +
            "LEFT JOIN learn_question q ON eq.question_id = q.id " +
            "WHERE eq.exam_id = #{examId} ORDER BY eq.sort_no")
    List<LearnExamQuestion> selectQuestionsWithDetail(@Param("examId") String examId);
}
