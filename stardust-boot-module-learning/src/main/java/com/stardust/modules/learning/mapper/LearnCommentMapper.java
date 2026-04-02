package com.stardust.modules.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.stardust.modules.learning.entity.LearnComment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LearnCommentMapper extends BaseMapper<LearnComment> {
}
