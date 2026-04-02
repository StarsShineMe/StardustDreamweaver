package com.stardust.modules.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.common.constant.CommonConstant;
import com.stardust.modules.learning.entity.*;
import com.stardust.modules.learning.mapper.*;
import com.stardust.modules.system.entity.SysGroup;
import com.stardust.modules.system.entity.SysGroupUser;
import com.stardust.modules.system.entity.SysUser;
import com.stardust.modules.system.service.SysGroupService;
import com.stardust.modules.system.service.SysGroupUserService;
import com.stardust.modules.system.service.SysUserService;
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
    private final QuestionChapterService chapterService;
    private final SysGroupService groupService;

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
        int totalScore = 0;
        for (LearnExamQuestion eq : questions) {
            // 多班级发布时同一 List 会被多次 insert，须清空主键让 ASSIGN_UUID 每次生成新 id
            eq.setId(null);
            eq.setExamId(exam.getId());
            eq.setSortNo(sortNo++);
            examQuestionMapper.insert(eq);
            totalScore += (eq.getScore() != null ? eq.getScore() : 0);
        }
        // 更新计算出的总分
        exam.setTotalScore(totalScore);
        this.updateById(exam);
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
            String chapterId = (String) rule.get("chapterId");
            String questionType = (String) rule.get("questionType");
            int count = ((Number) rule.get("count")).intValue();
            int score = rule.get("score") != null ? ((Number) rule.get("score")).intValue() : 5;

            List<LearnQuestion> selected;
            if (chapterId != null && !chapterId.isEmpty()) {
                selected = chapterService.randomSelectByChapter(chapterId, questionType, count, exam.getTeacherId());
            } else {
                selected = chapterService.randomSelectAll(questionType, count, exam.getTeacherId());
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
     * 查询教师的考试/练习列表（排除仅作模板的父考试 parentExamId!=null）
     */
    public IPage<LearnExam> pageByTeacher(int pageNo, int pageSize, String teacherId, String examType) {
        Page<LearnExam> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<LearnExam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnExam::getTeacherId, teacherId);
        wrapper.isNull(LearnExam::getParentExamId);
        if (examType != null) wrapper.eq(LearnExam::getExamType, examType);
        wrapper.orderByDesc(LearnExam::getCreateTime);
        IPage<LearnExam> result = this.page(page, wrapper);

        // 填充组名称：单班级直接查；多班级查所有子考试的 groupId 并拼接
        for (LearnExam exam : result.getRecords()) {
            if (exam.getGroupId() != null) {
                SysGroup g = groupService.getById(exam.getGroupId());
                exam.setGroupName(g != null ? g.getGroupName() : exam.getGroupId());
            } else {
                // 多班级发布：查所有子考试，拼接各班级的组名
                LambdaQueryWrapper<LearnExam> childWrapper = new LambdaQueryWrapper<>();
                childWrapper.eq(LearnExam::getParentExamId, exam.getId());
                List<LearnExam> children = this.list(childWrapper);
                String groupNames = children.stream()
                        .map(c -> {
                            SysGroup g = groupService.getById(c.getGroupId());
                            return g != null ? g.getGroupName() : c.getGroupId();
                        })
                        .collect(java.util.stream.Collectors.joining("、"));
                exam.setGroupName(groupNames);
            }
        }
        return result;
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
    public Map<String, Object> startExam(String examId, String studentId) {
        // 1. 先检查该学生对该考试是否已有记录（含各种状态）
        LambdaQueryWrapper<LearnExamRecord> existingWrapper = new LambdaQueryWrapper<>();
        existingWrapper.eq(LearnExamRecord::getExamId, examId)
                .eq(LearnExamRecord::getStudentId, studentId)
                .orderByDesc(LearnExamRecord::getCreateTime)
                .last("LIMIT 1");
        LearnExamRecord existingRecord = examRecordMapper.selectOne(existingWrapper);

        // 如果已有记录，检查状态
        if (existingRecord != null) {
            if (existingRecord.getStatus() != null && existingRecord.getStatus() >= 1) {
                // 已提交/已批改，禁止再次开始答题
                throw new RuntimeException("该考试已提交，无法再次开始答题");
            }
            // status == 0（答题中），复用该记录
            LearnExamRecord record = existingRecord;
            record.setStartTime(LocalDateTime.now());
            examRecordMapper.updateById(record);

            LambdaQueryWrapper<LearnExamQuestion> eqWrapper = new LambdaQueryWrapper<>();
            eqWrapper.eq(LearnExamQuestion::getExamId, examId).orderByAsc(LearnExamQuestion::getSortNo);
            List<LearnExamQuestion> eqs = examQuestionMapper.selectList(eqWrapper);
            for (LearnExamQuestion eq : eqs) {
                LearnQuestion q = questionMapper.selectById(eq.getQuestionId());
                if (q != null) {
                    q.setAnswer(null);
                    q.setAnalysis(null);
                    eq.setQuestion(q);
                }
            }
            Map<String, Object> result = new HashMap<>();
            result.put("recordId", record.getId());
            result.put("examRecordId", record.getId());
            result.put("questions", eqs);
            return result;
        }

        // 2. 无记录，创建新的答题记录
        LearnExamRecord record = new LearnExamRecord();
        record.setExamId(examId);
        record.setStudentId(studentId);
        record.setStartTime(LocalDateTime.now());
        record.setStatus(0);
        record.setTotalScore(0);
        examRecordMapper.insert(record);

        LambdaQueryWrapper<LearnExamQuestion> eqWrapper = new LambdaQueryWrapper<>();
        eqWrapper.eq(LearnExamQuestion::getExamId, examId).orderByAsc(LearnExamQuestion::getSortNo);
        List<LearnExamQuestion> eqs = examQuestionMapper.selectList(eqWrapper);
        for (LearnExamQuestion eq : eqs) {
            LearnQuestion q = questionMapper.selectById(eq.getQuestionId());
            if (q != null) {
                q.setAnswer(null);
                q.setAnalysis(null);
                eq.setQuestion(q);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("recordId", record.getId());
        result.put("examRecordId", record.getId());
        result.put("questions", eqs);
        return result;
    }

    /**
     * 学生提交答卷
     */
    @Transactional
    public void submitExam(String examRecordId, List<LearnAnswerRecord> answers) {
        LearnExamRecord record = examRecordMapper.selectById(examRecordId);
        if (record == null) {
            throw new RuntimeException("答题记录不存在，请刷新页面重试");
        }

        // 检查考试记录状态，防止重复提交
        if (record.getStatus() != null && record.getStatus() >= 1) {
            throw new RuntimeException("答卷已提交，无法重复提交");
        }

        int totalScore = 0;
        boolean hasEssay = false;

        for (LearnAnswerRecord answer : answers) {
            answer.setExamRecordId(examRecordId);
            LearnQuestion question = questionMapper.selectById(answer.getQuestionId());

            if (question != null) {
                if (!CommonConstant.QUESTION_TYPE_ESSAY.equals(question.getQuestionType())) {
                    boolean correct;
                    if (CommonConstant.QUESTION_TYPE_MULTI.equals(question.getQuestionType())) {
                        // 多选题：排序后比较
                        String correctSorted = sortAnswer(question.getAnswer());
                        String studentSorted = sortAnswer(answer.getStudentAnswer());
                        correct = correctSorted.equalsIgnoreCase(studentSorted);
                    } else if (CommonConstant.QUESTION_TYPE_JUDGE.equals(question.getQuestionType())) {
                        // 判断题：支持多种格式比较（true/false、正确/错误、1/0）
                        String stdAns = question.getAnswer() != null ? question.getAnswer().trim().toLowerCase() : "";
                        String stuAns = answer.getStudentAnswer() != null ? answer.getStudentAnswer().trim().toLowerCase() : "";
                        boolean stdIsTrue = stdAns.equals("true") || stdAns.equals("正确") || stdAns.equals("1");
                        boolean stuIsTrue = stuAns.equals("true") || stuAns.equals("正确") || stuAns.equals("1");
                        correct = stdIsTrue == stuIsTrue;
                    } else {
                        // 单选/填空：直接比较
                        correct = question.getAnswer() != null &&
                                question.getAnswer().trim().equalsIgnoreCase(
                                        answer.getStudentAnswer() != null ? answer.getStudentAnswer().trim() : "");
                    }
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

            // 检查是否已存在答题记录，存在则更新，否则插入
            LambdaQueryWrapper<LearnAnswerRecord> existingWrapper = new LambdaQueryWrapper<>();
            existingWrapper.eq(LearnAnswerRecord::getExamRecordId, examRecordId)
                    .eq(LearnAnswerRecord::getQuestionId, answer.getQuestionId());
            LearnAnswerRecord existing = answerRecordMapper.selectOne(existingWrapper);
            if (existing != null) {
                answer.setId(existing.getId());
                answerRecordMapper.updateById(answer);
            } else {
                answerRecordMapper.insert(answer);
            }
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
            // 填充考试名称
            LearnExam exam = this.getById(record.getExamId());
            if (exam != null) record.setExamName(exam.getExamName());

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
            if (exam != null) {
                r.setExamName(exam.getExamName());
                r.setExamType(exam.getExamType());
            }
        }
        return records;
    }

    /**
     * 多选题答案排序（用于比较）
     */
    private String sortAnswer(String answer) {
        if (answer == null || answer.isBlank()) return "";
        String[] parts = answer.split(",");
        java.util.Arrays.sort(parts);
        return String.join(",", parts).trim();
    }

    /**
     * 获取学生可参加的考试列表（按班级）
     * @param groupIds 所在班级ID列表
     * @param studentId 学生ID（用于查询答题状态，附加到返回对象的 _status 字段）
     */
    public List<LearnExam> getStudentAvailableExams(List<String> groupIds, String studentId) {
        if (groupIds == null || groupIds.isEmpty()) return List.of();
        LambdaQueryWrapper<LearnExam> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(LearnExam::getGroupId, groupIds);
        wrapper.eq(LearnExam::getStatus, 1); // 已发布
        // 排除当前用户自己发布的考试（教师在自己班级也不应看到自己发布的考试/练习）
        wrapper.ne(LearnExam::getTeacherId, studentId);
        wrapper.orderByDesc(LearnExam::getCreateTime);
        List<LearnExam> exams = this.list(wrapper);

        // 附上学生答题状态（最新记录）
        for (LearnExam exam : exams) {
            LambdaQueryWrapper<LearnExamRecord> recWrapper = new LambdaQueryWrapper<>();
            recWrapper.eq(LearnExamRecord::getExamId, exam.getId())
                    .eq(LearnExamRecord::getStudentId, studentId)
                    .orderByDesc(LearnExamRecord::getCreateTime)
                    .last("LIMIT 1");
            LearnExamRecord rec = examRecordMapper.selectOne(recWrapper);
            if (rec != null) {
                exam.setStatus(rec.getStatus()); // 复用 status 字段承载学生答题状态
            } else {
                exam.setStatus(null); // 未作答
            }
        }
        return exams;
    }

    /**
     * 按父考试ID查询所有子考试对应的班级的学生答题状态
     * 返回: [{ groupId, groupName, examId, examStatus,
     *         students: [{ userId, realname, recordId, status(0答题中/1待批改/2已批改/null未作答), totalScore, submitTime }],
     *         totalStudents, answeredCount, pendingGradingCount }]
     */
    public List<Map<String, Object>> getExamGroupStats(String parentExamId,
            SysGroupService groupService,
            SysGroupUserService groupUserService,
            SysUserService userService) {
        List<Map<String, Object>> result = new java.util.ArrayList<>();

        // 找到该父考试下的所有子考试（含 groupId）
        LambdaQueryWrapper<LearnExam> examWrapper = new LambdaQueryWrapper<>();
        examWrapper.eq(LearnExam::getParentExamId, parentExamId);
        List<LearnExam> childExams = this.list(examWrapper);

        for (LearnExam childExam : childExams) {
            String groupId = childExam.getGroupId();
            if (groupId == null) continue;

            Map<String, Object> groupData = new java.util.HashMap<>();
            SysGroup g = groupService.getById(groupId);
            groupData.put("groupId", groupId);
            groupData.put("groupName", g != null ? g.getGroupName() : groupId);
            groupData.put("examId", childExam.getId());
            groupData.put("examStatus", childExam.getStatus());

            // 查询该子考试的所有答题记录（以 studentId 为 key）
            LambdaQueryWrapper<LearnExamRecord> recWrapper = new LambdaQueryWrapper<>();
            recWrapper.eq(LearnExamRecord::getExamId, childExam.getId());
            List<LearnExamRecord> records = examRecordMapper.selectList(recWrapper);
            java.util.Map<String, LearnExamRecord> recordMap = new java.util.LinkedHashMap<>();
            for (LearnExamRecord rec : records) {
                recordMap.put(rec.getStudentId(), rec);
            }

            // 查询该班级所有学生（排除教师角色）
            LambdaQueryWrapper<SysGroupUser> guWrapper = new LambdaQueryWrapper<>();
            guWrapper.eq(SysGroupUser::getGroupId, groupId);
            List<SysGroupUser> members = groupUserService.list(guWrapper);

            // 批量查询用户信息，过滤掉教师
            List<String> memberIds = members.stream().map(SysGroupUser::getUserId).toList();
            if (memberIds.isEmpty()) {
                result.add(groupData);
                continue;
            }
            Map<String, SysUser> userMap = new java.util.HashMap<>();
            for (SysUser u : userService.listByIds(memberIds)) {
                userMap.put(u.getId(), u);
            }

            List<Map<String, Object>> students = new java.util.ArrayList<>();
            int answered = 0, pending = 0, totalStudents = 0;
            for (SysGroupUser member : members) {
                String uid = member.getUserId();
                SysUser user = userMap.get(uid);
                // 排除教师角色
                if (user != null && "teacher".equals(user.getRoleCode())) {
                    continue;
                }
                totalStudents++;
                String realname = (user != null && user.getRealname() != null) ? user.getRealname() : uid;

                Map<String, Object> stu = new java.util.HashMap<>();
                stu.put("userId", uid);
                stu.put("realname", realname);

                LearnExamRecord rec = recordMap.get(uid);
                if (rec != null) {
                    stu.put("recordId", rec.getId());
                    stu.put("status", rec.getStatus());
                    stu.put("totalScore", rec.getTotalScore());
                    stu.put("submitTime", rec.getSubmitTime());
                    if (rec.getStatus() != null && rec.getStatus() >= 1) answered++;
                    if (rec.getStatus() != null && rec.getStatus() == 1) pending++;
                } else {
                    stu.put("status", null);
                    stu.put("recordId", null);
                }
                students.add(stu);
            }

            groupData.put("students", students);
            groupData.put("totalStudents", totalStudents);
            groupData.put("answeredCount", answered);
            groupData.put("pendingGradingCount", pending);
            groupData.put("notAnsweredCount", totalStudents - answered);
            result.add(groupData);
        }

        return result;
    }
}
