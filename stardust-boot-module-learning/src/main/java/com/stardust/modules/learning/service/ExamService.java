package com.stardust.modules.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.common.constant.CommonConstant;
import com.stardust.modules.learning.entity.*;
import com.stardust.modules.learning.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ExamService extends ServiceImpl<LearnExamMapper, LearnExam> {

    private final LearnExamQuestionMapper examQuestionMapper;
    private final LearnExamRecordMapper examRecordMapper;
    private final LearnAnswerRecordMapper answerRecordMapper;
    private final LearnQuestionMapper questionMapper;
    private final QuestionCategoryService categoryService;

    /**
     * 创建考试并关联题目
     * 支持手动选题和随机抽题模式
     */
    @Transactional
    public void createExam(LearnExam exam, List<LearnExamQuestion> questions) {
        if (exam.getScoreMode() == null) exam.setScoreMode("per_question");
        if (exam.getExtractMode() == null) exam.setExtractMode("manual");
        this.save(exam);

        int sortNo = 1;
        for (LearnExamQuestion eq : questions) {
            eq.setExamId(exam.getId());
            eq.setSortNo(sortNo++);
            examQuestionMapper.insert(eq);
        }
    }

    /**
     * 按随机配置自动组卷
     * extractConfig格式: [{categoryId, questionType, count, score}]
     */
    @Transactional
    public void createExamWithRandomExtract(LearnExam exam, List<Map<String, Object>> extractRules) {
        exam.setExtractMode("random");
        this.save(exam);

        int sortNo = 1;
        int totalScore = 0;
        for (Map<String, Object> rule : extractRules) {
            String categoryId = (String) rule.get("categoryId");
            String questionType = (String) rule.get("questionType");
            int count = ((Number) rule.get("count")).intValue();
            int score = rule.get("score") != null ? ((Number) rule.get("score")).intValue() : 5;

            List<LearnQuestion> selected;
            if (categoryId != null && !categoryId.isEmpty()) {
                selected = categoryService.randomSelectByCategory(categoryId, questionType, count, exam.getTeacherId());
            } else {
                selected = categoryService.randomSelectAll(questionType, count, exam.getTeacherId());
            }

            for (LearnQuestion q : selected) {
                LearnExamQuestion eq = new LearnExamQuestion();
                eq.setExamId(exam.getId());
                eq.setQuestionId(q.getId());
                eq.setScore(score);
                eq.setSortNo(sortNo++);
                examQuestionMapper.insert(eq);
                totalScore += score;
            }
        }
        exam.setTotalScore(totalScore);
        this.updateById(exam);
    }

    /**
     * 按题型批量设置分数
     */
    @Transactional
    public void setScoreByType(String examId, Map<String, Integer> typeScoreMap) {
        LambdaQueryWrapper<LearnExamQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnExamQuestion::getExamId, examId);
        List<LearnExamQuestion> eqs = examQuestionMapper.selectList(wrapper);
        int totalScore = 0;
        for (LearnExamQuestion eq : eqs) {
            LearnQuestion q = questionMapper.selectById(eq.getQuestionId());
            if (q != null && typeScoreMap.containsKey(q.getQuestionType())) {
                eq.setScore(typeScoreMap.get(q.getQuestionType()));
            }
            examQuestionMapper.updateById(eq);
            totalScore += eq.getScore();
        }
        LearnExam exam = this.getById(examId);
        if (exam != null) {
            exam.setTotalScore(totalScore);
            this.updateById(exam);
        }
    }

    /**
     * 查询教师的考试/练习列表
     */
    public IPage<LearnExam> pageByTeacher(int pageNo, int pageSize, String teacherId, String examType) {
        Page<LearnExam> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<LearnExam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnExam::getTeacherId, teacherId);
        if (examType != null) wrapper.eq(LearnExam::getExamType, examType);
        wrapper.orderByDesc(LearnExam::getCreateTime);
        return this.page(page, wrapper);
    }

    /**
     * 获取考试详情（含题目）
     */
    public LearnExam getExamDetail(String examId) {
        LearnExam exam = this.getById(examId);
        if (exam != null) {
            LambdaQueryWrapper<LearnExamQuestion> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LearnExamQuestion::getExamId, examId).orderByAsc(LearnExamQuestion::getSortNo);
            List<LearnExamQuestion> eqs = examQuestionMapper.selectList(wrapper);
            for (LearnExamQuestion eq : eqs) {
                eq.setQuestion(questionMapper.selectById(eq.getQuestionId()));
            }
            exam.setQuestions(eqs);
        }
        return exam;
    }

    /**
     * 学生开始答题
     */
    @Transactional
    public LearnExamRecord startExam(String examId, String studentId) {
        LambdaQueryWrapper<LearnExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnExamRecord::getExamId, examId)
                .eq(LearnExamRecord::getStudentId, studentId)
                .eq(LearnExamRecord::getStatus, 0);
        LearnExamRecord existing = examRecordMapper.selectOne(wrapper);
        if (existing != null) return existing;

        LearnExamRecord record = new LearnExamRecord();
        record.setExamId(examId);
        record.setStudentId(studentId);
        record.setStartTime(LocalDateTime.now());
        record.setStatus(0);
        record.setTotalScore(0);
        examRecordMapper.insert(record);
        return record;
    }

    /**
     * 学生提交答卷
     */
    @Transactional
    public void submitExam(String examRecordId, List<LearnAnswerRecord> answers) {
        LearnExamRecord record = examRecordMapper.selectById(examRecordId);
        if (record == null) return;

        int totalScore = 0;
        boolean hasEssay = false;

        for (LearnAnswerRecord answer : answers) {
            answer.setExamRecordId(examRecordId);
            LearnQuestion question = questionMapper.selectById(answer.getQuestionId());

            if (question != null) {
                if (!CommonConstant.QUESTION_TYPE_ESSAY.equals(question.getQuestionType())) {
                    boolean correct = question.getAnswer() != null &&
                            question.getAnswer().equalsIgnoreCase(answer.getStudentAnswer());
                    answer.setIsCorrect(correct ? 1 : 0);
                    LambdaQueryWrapper<LearnExamQuestion> eqw = new LambdaQueryWrapper<>();
                    eqw.eq(LearnExamQuestion::getExamId, record.getExamId())
                            .eq(LearnExamQuestion::getQuestionId, answer.getQuestionId());
                    LearnExamQuestion eq = examQuestionMapper.selectOne(eqw);
                    int questionScore = eq != null ? eq.getScore() : question.getScore();
                    answer.setScore(correct ? questionScore : 0);
                    answer.setIsGraded(1);
                    totalScore += answer.getScore();
                } else {
                    answer.setIsCorrect(0);
                    answer.setScore(0);
                    answer.setIsGraded(0);
                    hasEssay = true;
                }
            }
            answerRecordMapper.insert(answer);
        }

        record.setSubmitTime(LocalDateTime.now());
        record.setTotalScore(totalScore);
        record.setStatus(hasEssay ? 1 : 2);
        examRecordMapper.updateById(record);
    }

    /**
     * 教师批改简答题
     */
    @Transactional
    public void gradeEssay(String answerRecordId, int score, String comment) {
        LearnAnswerRecord answer = answerRecordMapper.selectById(answerRecordId);
        if (answer == null) return;
        answer.setScore(score);
        answer.setTeacherComment(comment);
        answer.setIsGraded(1);
        answerRecordMapper.updateById(answer);

        String examRecordId = answer.getExamRecordId();
        LearnExamRecord record = examRecordMapper.selectById(examRecordId);
        if (record != null) {
            LambdaQueryWrapper<LearnAnswerRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LearnAnswerRecord::getExamRecordId, examRecordId);
            List<LearnAnswerRecord> allAnswers = answerRecordMapper.selectList(wrapper);
            int total = allAnswers.stream().mapToInt(a -> a.getScore() != null ? a.getScore() : 0).sum();
            boolean allGraded = allAnswers.stream().allMatch(a -> a.getIsGraded() != null && a.getIsGraded() == 1);
            record.setTotalScore(total);
            if (allGraded) record.setStatus(2);
            examRecordMapper.updateById(record);
        }
    }

    /**
     * 查看考试的所有答卷
     */
    public List<LearnExamRecord> getExamRecords(String examId) {
        return examRecordMapper.selectRecordsWithStudent(examId);
    }

    /**
     * 获取答卷详情
     */
    public LearnExamRecord getRecordDetail(String recordId) {
        LearnExamRecord record = examRecordMapper.selectById(recordId);
        if (record != null) {
            LambdaQueryWrapper<LearnAnswerRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LearnAnswerRecord::getExamRecordId, recordId);
            List<LearnAnswerRecord> answers = answerRecordMapper.selectList(wrapper);
            for (LearnAnswerRecord a : answers) {
                a.setQuestion(questionMapper.selectById(a.getQuestionId()));
            }
            record.setAnswers(answers);
        }
        return record;
    }

    /**
     * 考试统计
     */
    public Map<String, Object> getExamStatistics(String examId) {
        List<LearnExamRecord> records = examRecordMapper.selectRecordsWithStudent(examId);
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", records.size());
        if (!records.isEmpty()) {
            int submitted = (int) records.stream().filter(r -> r.getStatus() != null && r.getStatus() >= 1).count();
            double avgScore = records.stream().filter(r -> r.getTotalScore() != null)
                    .mapToInt(LearnExamRecord::getTotalScore).average().orElse(0);
            int maxScore = records.stream().filter(r -> r.getTotalScore() != null)
                    .mapToInt(LearnExamRecord::getTotalScore).max().orElse(0);
            int minScore = records.stream().filter(r -> r.getTotalScore() != null)
                    .mapToInt(LearnExamRecord::getTotalScore).min().orElse(0);
            stats.put("submittedCount", submitted);
            stats.put("avgScore", Math.round(avgScore * 100.0) / 100.0);
            stats.put("maxScore", maxScore);
            stats.put("minScore", minScore);
        }
        stats.put("records", records);
        return stats;
    }

    /**
     * 学生的考试记录
     */
    public List<LearnExamRecord> getStudentExamRecords(String studentId) {
        LambdaQueryWrapper<LearnExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnExamRecord::getStudentId, studentId);
        wrapper.orderByDesc(LearnExamRecord::getCreateTime);
        List<LearnExamRecord> records = examRecordMapper.selectList(wrapper);
        for (LearnExamRecord r : records) {
            LearnExam exam = this.getById(r.getExamId());
            if (exam != null) r.setExamName(exam.getExamName());
        }
        return records;
    }
}
