package com.stardust.modules.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.common.exception.StardustException;
import com.stardust.modules.learning.entity.LearnChapter;
import com.stardust.modules.learning.entity.LearnResource;
import com.stardust.modules.learning.mapper.LearnChapterMapper;
import com.stardust.modules.learning.mapper.LearnResourceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChapterService extends ServiceImpl<LearnChapterMapper, LearnChapter> {

    private final LearnResourceMapper resourceMapper;

    /**
     * 获取课程章节树
     */
    public List<LearnChapter> getTree(String courseId) {
        LambdaQueryWrapper<LearnChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnChapter::getCourseId, courseId).orderByAsc(LearnChapter::getSortNo);
        List<LearnChapter> chapters = this.list(wrapper);

        // 加载资源
        for (LearnChapter chapter : chapters) {
            LambdaQueryWrapper<LearnResource> resWrapper = new LambdaQueryWrapper<>();
            resWrapper.eq(LearnResource::getChapterId, chapter.getId()).orderByAsc(LearnResource::getSortNo);
            chapter.setResources(resourceMapper.selectList(resWrapper));
        }

        return buildTree(chapters, "0");
    }

    private List<LearnChapter> buildTree(List<LearnChapter> chapters, String parentId) {
        List<LearnChapter> tree = new ArrayList<>();
        for (LearnChapter ch : chapters) {
            if (parentId.equals(ch.getParentId())) {
                ch.setChildren(buildTree(chapters, ch.getId()));
                tree.add(ch);
            }
        }
        return tree;
    }

    /**
     * 添加/修改章节
     */
    @Transactional
    public void saveChapter(LearnChapter chapter) {
        if (chapter.getParentId() == null) {
            chapter.setParentId("0");
        }
        this.saveOrUpdate(chapter);
    }

    /**
     * 删除章节 (级联删除子章节和资源)
     */
    @Transactional
    public void deleteChapter(String chapterId) {
        // 查找子章节
        LambdaQueryWrapper<LearnChapter> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(LearnChapter::getParentId, chapterId);
        List<LearnChapter> children = this.list(childWrapper);
        for (LearnChapter child : children) {
            deleteChapter(child.getId()); // 递归删除
        }

        // 删除本章节资源
        LambdaQueryWrapper<LearnResource> resWrapper = new LambdaQueryWrapper<>();
        resWrapper.eq(LearnResource::getChapterId, chapterId);
        resourceMapper.delete(resWrapper);

        // 删除本章节
        this.removeById(chapterId);
    }
}
