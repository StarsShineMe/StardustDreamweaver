package com.stardust.modules.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.stardust.modules.learning.entity.LearnQuestion;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LearnQuestionMapper extends BaseMapper<LearnQuestion> {
}
