package com.stardust.modules.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.common.constant.CommonConstant;
import com.stardust.common.exception.StardustException;
import com.stardust.modules.learning.entity.*;
import com.stardust.modules.learning.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService extends ServiceImpl<LearnCourseMapper, LearnCourse> {

    private final LearnChapterMapper chapterMapper;
    private final LearnResourceMapper resourceMapper;
    private final LearnCourseFavoriteMapper favoriteMapper;
    private final LearnCourseGroupMapper courseGroupMapper;
    private final PublicCourseService publicCourseService;

    /**
     * 分页查询课程（支持关键词、状态、类型筛选）
     */
    public IPage<LearnCourse> pageList(int pageNo, int pageSize, String keyword, String status, String teacherId, String courseType) {
        Page<LearnCourse> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<LearnCourse> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(LearnCourse::getCourseName, keyword);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(LearnCourse::getStatus, status);
        }
        if (StringUtils.hasText(teacherId)) {
            wrapper.eq(LearnCourse::getTeacherId, teacherId);
        }
        if (StringUtils.hasText(courseType)) {
            wrapper.eq(LearnCourse::getCourseType, courseType);
        }
        wrapper.orderByDesc(LearnCourse::getCreateTime);
        return this.page(page, wrapper);
    }

    // 兼容旧调用
    public IPage<LearnCourse> pageList(int pageNo, int pageSize, String keyword, String status, String teacherId) {
        return pageList(pageNo, pageSize, keyword, status, teacherId, null);
    }

    /**
     * 获取课程详情
     */
    public LearnCourse getCourseDetail(String courseId) {
        LearnCourse course = this.getById(courseId);
        if (course != null) {
            // 填充关联的班级ID
            List<String> groupIds = courseGroupMapper.selectGroupIdsByCourseId(courseId);
            course.setGroupIds(groupIds);
        }
        return course;
    }

    /**
     * 保存/更新课程 (支持多班级)
     */
    @org.springframework.transaction.annotation.Transactional
    public void saveCourse(LearnCourse course) {
        this.saveOrUpdate(course);
        
        // 更新班级关联
        if (course.getGroupIds() != null) {
            // 删除旧关联
            LambdaQueryWrapper<LearnCourseGroup> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LearnCourseGroup::getCourseId, course.getId());
            courseGroupMapper.delete(wrapper);
            
            // 插入新关联
            for (String groupId : course.getGroupIds()) {
                LearnCourseGroup cg = new LearnCourseGroup();
                cg.setCourseId(course.getId());
                cg.setGroupId(groupId);
                courseGroupMapper.insert(cg);
            }
        }
    }

    /**
     * 获取班级课程（按组ID）
     */
    public IPage<LearnCourse> getGroupCourses(int pageNo, int pageSize, String groupId, String keyword) {
        Page<LearnCourse> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<LearnCourse> wrapper = new LambdaQueryWrapper<>();
        // wrapper.eq(LearnCourse::getGroupId, groupId); // 旧逻辑
        // 新逻辑：使用 exists 查询关联表
        wrapper.apply("EXISTS (SELECT 1 FROM learn_course_group cg WHERE cg.course_id = learn_course.id AND cg.group_id = {0})", groupId);
        wrapper.eq(LearnCourse::getCourseType, "group");
        if (StringUtils.hasText(keyword)) {
            wrapper.like(LearnCourse::getCourseName, keyword);
        }
        wrapper.orderByDesc(LearnCourse::getCreateTime);
        return this.page(page, wrapper);
    }

    /**
     * 提交审核（仅公共课程需要）
     */
    public void submitAudit(String courseId) {
        LearnCourse course = this.getById(courseId);
        if (course == null) throw new StardustException("课程不存在");
        course.setStatus(CommonConstant.COURSE_STATUS_PENDING);
        this.updateById(course);
    }

    /**
     * 发布为公共课程（教师将班级课程转为公共，自动提交审核）
     */
    public void publishToPublic(String courseId) {
        LearnCourse source = this.getById(courseId);
        if (source == null) throw new StardustException("课程不存在");

        // 创建公共课程副本
        LearnCourse publicCourse = new LearnCourse();
        publicCourse.setCourseName(source.getCourseName());
        publicCourse.setDescription(source.getDescription());
        publicCourse.setCoverImage(source.getCoverImage());
        publicCourse.setTeacherId(source.getTeacherId());
        publicCourse.setCategory(source.getCategory());
        publicCourse.setCourseType("public");
        publicCourse.setSourceCourseId(courseId);
        publicCourse.setStatus(CommonConstant.COURSE_STATUS_PENDING);
        publicCourse.setFavoriteCount(0);
        publicCourse.setStudyCount(0);
        this.save(publicCourse);

        // 复制章节和资源到公共课程
        copyChaptersAndResources(courseId, publicCourse.getId());
    }

    /**
     * 直接发布班级课程（无需审核）
     */
    public void publishGroupCourse(String courseId) {
        LearnCourse course = this.getById(courseId);
        if (course == null) throw new StardustException("课程不存在");
        if (!"group".equals(course.getCourseType())) throw new StardustException("仅班级课程可直接发布");
        course.setStatus(CommonConstant.COURSE_STATUS_PUBLISHED);
        this.updateById(course);
    }

    /**
     * 审核课程（管理员，仅限公共课程）
     */
    @org.springframework.transaction.annotation.Transactional
    public void auditCourse(String courseId, boolean approved, String remark) {
        LearnCourse course = this.getById(courseId);
        if (course == null) throw new StardustException("课程不存在");
        if (!"public".equals(course.getCourseType())) throw new StardustException("仅公共课程需要审核");
        course.setStatus(approved ? CommonConstant.COURSE_STATUS_PUBLISHED : CommonConstant.COURSE_STATUS_REJECTED);
        course.setAuditRemark(remark);
        this.updateById(course);

        if (approved) {
            // 审核通过：同步到公共课程表
            publicCourseService.syncFromCourse(course);
        } else {
            // 驳回：从公共课程表移除
            publicCourseService.removeByCourseId(courseId);
        }
    }

    /**
     * 获取章节树
     */
    public List<LearnChapter> getChapterTree(String courseId) {
        LambdaQueryWrapper<LearnChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnChapter::getCourseId, courseId).orderByAsc(LearnChapter::getSortNo);
        List<LearnChapter> chapters = chapterMapper.selectList(wrapper);

        for (LearnChapter chapter : chapters) {
            LambdaQueryWrapper<LearnResource> resWrapper = new LambdaQueryWrapper<>();
            resWrapper.eq(LearnResource::getChapterId, chapter.getId()).orderByAsc(LearnResource::getSortNo);
            chapter.setResources(resourceMapper.selectList(resWrapper));
        }

        return buildChapterTree(chapters, "0");
    }

    private List<LearnChapter> buildChapterTree(List<LearnChapter> chapters, String parentId) {
        List<LearnChapter> tree = new ArrayList<>();
        for (LearnChapter ch : chapters) {
            if (parentId.equals(ch.getParentId())) {
                ch.setChildren(buildChapterTree(chapters, ch.getId()));
                tree.add(ch);
            }
        }
        return tree;
    }

    /**
     * 复制章节和资源到新课程
     */
    private void copyChaptersAndResources(String sourceCourseId, String targetCourseId) {
        LambdaQueryWrapper<LearnChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnChapter::getCourseId, sourceCourseId).orderByAsc(LearnChapter::getSortNo);
        List<LearnChapter> sourceChapters = chapterMapper.selectList(wrapper);

        for (LearnChapter src : sourceChapters) {
            String oldId = src.getId();
            LearnChapter copy = new LearnChapter();
            copy.setCourseId(targetCourseId);
            copy.setParentId(src.getParentId());
            copy.setChapterName(src.getChapterName());
            copy.setSortNo(src.getSortNo());
            chapterMapper.insert(copy);

            // 复制资源
            LambdaQueryWrapper<LearnResource> resWrapper = new LambdaQueryWrapper<>();
            resWrapper.eq(LearnResource::getChapterId, oldId);
            List<LearnResource> resources = resourceMapper.selectList(resWrapper);
            for (LearnResource res : resources) {
                LearnResource resCopy = new LearnResource();
                resCopy.setChapterId(copy.getId());
                resCopy.setResourceType(res.getResourceType());
                resCopy.setResourceName(res.getResourceName());
                resCopy.setFilePath(res.getFilePath());
                resCopy.setFileSize(res.getFileSize());
                resCopy.setDuration(res.getDuration());
                resCopy.setContent(res.getContent());
                resCopy.setExamId(res.getExamId());
                resCopy.setSortNo(res.getSortNo());
                resourceMapper.insert(resCopy);
            }
        }
    }

    /**
     * 收藏/取消收藏
     */
    public boolean toggleFavorite(String userId, String courseId) {
        LambdaQueryWrapper<LearnCourseFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnCourseFavorite::getUserId, userId)
                .eq(LearnCourseFavorite::getCourseId, courseId);
        LearnCourseFavorite existing = favoriteMapper.selectOne(wrapper);
        boolean added;
        if (existing != null) {
            favoriteMapper.deleteById(existing.getId());
            added = false;
        } else {
            LearnCourseFavorite fav = new LearnCourseFavorite();
            fav.setUserId(userId);
            fav.setCourseId(courseId);
            fav.setCreateTime(java.time.LocalDateTime.now());
            favoriteMapper.insert(fav);
            added = true;
        }
        publicCourseService.adjustFavoriteCount(courseId, added ? 1 : -1);
        return added;
    }

    /**
     * 获取用户收藏列表
     */
    public List<LearnCourse> getFavorites(String userId) {
        LambdaQueryWrapper<LearnCourseFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnCourseFavorite::getUserId, userId);
        List<LearnCourseFavorite> favs = favoriteMapper.selectList(wrapper);
        if (favs.isEmpty()) return List.of();
        List<String> courseIds = favs.stream().map(LearnCourseFavorite::getCourseId).toList();
        return this.listByIds(courseIds);
    }

    /**
     * 已发布公共课程搜索（学生端）
     */
    public IPage<LearnCourse> searchPublished(int pageNo, int pageSize, String keyword, String category) {
        Page<LearnCourse> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<LearnCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnCourse::getStatus, CommonConstant.COURSE_STATUS_PUBLISHED);
        wrapper.eq(LearnCourse::getCourseType, "public");
        if (StringUtils.hasText(keyword)) {
            wrapper.like(LearnCourse::getCourseName, keyword);
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(LearnCourse::getCategory, category);
        }
        wrapper.orderByDesc(LearnCourse::getStudyCount);
        return this.page(page, wrapper);
    }

    /**
     * 获取学生可见的班级课程（学生所在组的已发布课程）
     */
    public List<LearnCourse> getStudentGroupCourses(List<String> groupIds) {
        if (groupIds.isEmpty()) return List.of();
        // 先从关联表查出课程ID
        LambdaQueryWrapper<LearnCourseGroup> cgWrapper = new LambdaQueryWrapper<>();
        cgWrapper.in(LearnCourseGroup::getGroupId, groupIds);
        List<LearnCourseGroup> courseGroups = courseGroupMapper.selectList(cgWrapper);
        List<String> courseIds = courseGroups.stream().map(LearnCourseGroup::getCourseId).distinct().toList();
        if (courseIds.isEmpty()) return List.of();

        LambdaQueryWrapper<LearnCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(LearnCourse::getId, courseIds);
        wrapper.eq(LearnCourse::getCourseType, "group");
        wrapper.eq(LearnCourse::getStatus, CommonConstant.COURSE_STATUS_PUBLISHED);
        wrapper.orderByDesc(LearnCourse::getCreateTime);
        return this.list(wrapper);
    }
}
