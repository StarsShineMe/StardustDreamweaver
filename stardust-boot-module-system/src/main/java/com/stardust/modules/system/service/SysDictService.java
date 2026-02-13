package com.stardust.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.modules.system.entity.SysDict;
import com.stardust.modules.system.entity.SysDictItem;
import com.stardust.modules.system.mapper.SysDictItemMapper;
import com.stardust.modules.system.mapper.SysDictMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysDictService extends ServiceImpl<SysDictMapper, SysDict> {

    private final SysDictItemMapper dictItemMapper;

    /**
     * 根据字典编码获取字典项
     */
    public List<SysDictItem> getItemsByDictCode(String dictCode) {
        SysDict dict = this.lambdaQuery().eq(SysDict::getDictCode, dictCode).one();
        if (dict == null) {
            return List.of();
        }
        LambdaQueryWrapper<SysDictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDictItem::getDictId, dict.getId())
                .eq(SysDictItem::getStatus, 0)
                .orderByAsc(SysDictItem::getSortOrder);
        return dictItemMapper.selectList(wrapper);
    }

    /**
     * 获取字典详情（含所有字典项）
     */
    public SysDict getDictDetail(String dictId) {
        SysDict dict = this.getById(dictId);
        if (dict != null) {
            LambdaQueryWrapper<SysDictItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysDictItem::getDictId, dictId)
                    .orderByAsc(SysDictItem::getSortOrder);
            dict.setDictItems(dictItemMapper.selectList(wrapper));
        }
        return dict;
    }

    /**
     * 保存字典项
     */
    public void saveDictItem(SysDictItem item) {
        dictItemMapper.insert(item);
    }

    /**
     * 更新字典项
     */
    public void updateDictItem(SysDictItem item) {
        dictItemMapper.updateById(item);
    }

    /**
     * 删除字典项
     */
    public void deleteDictItem(String itemId) {
        dictItemMapper.deleteById(itemId);
    }
}
