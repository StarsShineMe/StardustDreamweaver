package com.stardust.common.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页查询参数
 */
@Data
public class QueryPageParam implements Serializable {

    private Integer pageNo = 1;
    private Integer pageSize = 10;
    /** 排序列 */
    private String column;
    /** asc/desc */
    private String order;

    public long offset() {
        return (long) (pageNo - 1) * pageSize;
    }
}
