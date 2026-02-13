package com.stardust.modules.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.modules.learning.entity.LearnQuestion;
import com.stardust.modules.learning.entity.LearnQuestionCategory;
import com.stardust.modules.learning.mapper.LearnQuestionCategoryMapper;
import com.stardust.modules.learning.mapper.LearnQuestionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionCategoryService extends ServiceImpl<LearnQuestionCategoryMapper, LearnQuestionCategory> {

    private final LearnQuestionMapper questionMapper;

    /**
     * 获取题库分类树
     */
    public List<LearnQuestionCategory> getCategoryTree(String teacherId) {
        LambdaQueryWrapper<LearnQuestionCategory> wrapper = new LambdaQueryWrapper<>();
        if (teacherId != null) {
            wrapper.eq(LearnQuestionCategory::getTeacherId, teacherId);
        }
        wrapper.orderByAsc(LearnQuestionCategory::getSortNo);
        List<LearnQuestionCategory> all = this.list(wrapper);
        return buildTree(all, "0");
    }

    /**
     * 获取分类树 + 每个分类下的题目数量（供抽题用）
     */
    public List<LearnQuestionCategory> getCategoryQuestionTree(String teacherId) {
        List<LearnQuestionCategory> tree = getCategoryTree(teacherId);
        // 获取所有题目，统计每个分类的数量
        LambdaQueryWrapper<LearnQuestion> qw = new LambdaQueryWrapper<>();
        if (teacherId != null) {
            qw.eq(LearnQuestion::getTeacherId, teacherId);
        }
        List<LearnQuestion> allQuestions = questionMapper.selectList(qw);
        Map<String, Long> countMap = allQuestions.stream()
                .filter(q -> q.getCategoryId() != null)
                .collect(Collectors.groupingBy(LearnQuestion::getCategoryId, Collectors.counting()));
        fillQuestionCount(tree, countMap);
        return tree;
    }

    private void fillQuestionCount(List<LearnQuestionCategory> categories, Map<String, Long> countMap) {
        for (LearnQuestionCategory cat : categories) {
            cat.setQuestionCount(countMap.getOrDefault(cat.getId(), 0L).intValue());
            if (cat.getChildren() != null && !cat.getChildren().isEmpty()) {
                fillQuestionCount(cat.getChildren(), countMap);
            }
        }
    }

    /**
     * 获取指定分类下所有题目ID（递归含子分类）
     */
    public List<String> getAllCategoryIds(String categoryId, String teacherId) {
        List<String> result = new ArrayList<>();
        result.add(categoryId);
        List<LearnQuestionCategory> all = getCategoryTree(teacherId);
        collectChildIds(all, categoryId, result);
        return result;
    }

    private void collectChildIds(List<LearnQuestionCategory> categories, String parentId, List<String> result) {
        for (LearnQuestionCategory cat : categories) {
            if (parentId.equals(cat.getParentId())) {
                result.add(cat.getId());
                if (cat.getChildren() != null) {
                    for (LearnQuestionCategory child : cat.getChildren()) {
                        result.add(child.getId());
                        collectChildIds(cat.getChildren(), child.getId(), result);
                    }
                }
            }
        }
    }

    /**
     * 按分类随机抽取题目
     */
    public List<LearnQuestion> randomSelectByCategory(String categoryId, String questionType, int count, String teacherId) {
        List<String> catIds = getAllCategoryIds(categoryId, teacherId);
        LambdaQueryWrapper<LearnQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(LearnQuestion::getCategoryId, catIds);
        if (questionType != null) {
            wrapper.eq(LearnQuestion::getQuestionType, questionType);
        }
        List<LearnQuestion> questions = questionMapper.selectList(wrapper);
        Collections.shuffle(questions);
        return questions.stream().limit(count).collect(Collectors.toList());
    }

    /**
     * 全部题目随机抽取
     */
    public List<LearnQuestion> randomSelectAll(String questionType, int count, String teacherId) {
        LambdaQueryWrapper<LearnQuestion> wrapper = new LambdaQueryWrapper<>();
        if (teacherId != null) wrapper.eq(LearnQuestion::getTeacherId, teacherId);
        if (questionType != null) wrapper.eq(LearnQuestion::getQuestionType, questionType);
        List<LearnQuestion> questions = questionMapper.selectList(wrapper);
        Collections.shuffle(questions);
        return questions.stream().limit(count).collect(Collectors.toList());
    }

    private List<LearnQuestionCategory> buildTree(List<LearnQuestionCategory> list, String parentId) {
        List<LearnQuestionCategory> tree = new ArrayList<>();
        for (LearnQuestionCategory cat : list) {
            if (parentId.equals(cat.getParentId())) {
                cat.setChildren(buildTree(list, cat.getId()));
                tree.add(cat);
            }
        }
        return tree;
    }
}
