package com.stardust.modules.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.modules.learning.entity.LearnCourse;
import com.stardust.modules.learning.entity.LearnCourseFavorite;
import com.stardust.modules.learning.entity.LearnPublicCourse;
import com.stardust.modules.learning.entity.LearnPublicCourseLike;
import com.stardust.modules.learning.mapper.LearnCourseFavoriteMapper;
import com.stardust.modules.learning.mapper.LearnPublicCourseLikeMapper;
import com.stardust.modules.learning.mapper.LearnPublicCourseMapper;
import com.stardust.modules.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PublicCourseService extends ServiceImpl<LearnPublicCourseMapper, LearnPublicCourse> {

    private final SysUserService userService;
    private final LearnPublicCourseLikeMapper publicCourseLikeMapper;
    private final LearnCourseFavoriteMapper courseFavoriteMapper;

    /**
     * 从原始课程同步到公共课程表（管理员审核通过后调用）
     */
    public void syncFromCourse(LearnCourse course) {
        LearnPublicCourse pub = new LearnPublicCourse();
        pub.setCourseId(course.getId());
        pub.setCourseName(course.getCourseName());
        pub.setDescription(course.getDescription());
        pub.setCoverImage(course.getCoverImage());
        pub.setTeacherId(course.getTeacherId());
        if (StringUtils.hasText(course.getTeacherId())) {
            try {
                var user = userService.getById(course.getTeacherId());
                if (user != null) pub.setTeacherName(user.getRealname());
            } catch (Exception ignored) {}
        }
        pub.setCategory(course.getCategory());
        pub.setFavoriteCount(0);
        pub.setLikeCount(0);
        pub.setStudyCount(0);
        pub.setCommentCount(0);
        this.save(pub);
    }

    /**
     * 从公共课程表中移除（驳回时调用，或原始课程删除时调用）
     */
    public void removeByCourseId(String courseId) {
        LambdaQueryWrapper<LearnPublicCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnPublicCourse::getCourseId, courseId);
        this.remove(wrapper);
    }

    /**
     * 公共课程分页列表（支持关键词和分类筛选）
     */
    public IPage<LearnPublicCourse> pageList(int pageNo, int pageSize, String keyword, String category) {
        Page<LearnPublicCourse> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<LearnPublicCourse> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(LearnPublicCourse::getCourseName, keyword);
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(LearnPublicCourse::getCategory, category);
        }
        wrapper.orderByDesc(LearnPublicCourse::getCreateTime);
        return this.page(page, wrapper);
    }

    /**
     * 获取公共课程详情（包含基本信息）
     */
    public LearnPublicCourse getByCourseId(String courseId) {
        LambdaQueryWrapper<LearnPublicCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnPublicCourse::getCourseId, courseId);
        return this.getOne(wrapper);
    }

    /**
     * 增加/减少评论数
     */
    public void incrCommentCount(String courseId, int delta) {
        LearnPublicCourse pub = getByCourseId(courseId);
        if (pub != null) {
            pub.setCommentCount(Math.max(0, (pub.getCommentCount() == null ? 0 : pub.getCommentCount()) + delta));
            this.updateById(pub);
        }
    }

    /**
     * 收藏数与 learn_course_favorite 同步（公共课程展示用）
     */
    public void adjustFavoriteCount(String courseId, int delta) {
        LearnPublicCourse pub = getByCourseId(courseId);
        if (pub == null) {
            return;
        }
        int n = (pub.getFavoriteCount() == null ? 0 : pub.getFavoriteCount()) + delta;
        pub.setFavoriteCount(Math.max(0, n));
        this.updateById(pub);
    }

    /**
     * 点赞/取消点赞
     *
     * @return true 表示当前为已点赞
     */
    public boolean toggleLike(String userId, String courseId) {
        LearnPublicCourse pub = getByCourseId(courseId);
        if (pub == null) {
            return false;
        }
        LambdaQueryWrapper<LearnPublicCourseLike> w = new LambdaQueryWrapper<>();
        w.eq(LearnPublicCourseLike::getUserId, userId).eq(LearnPublicCourseLike::getCourseId, courseId);
        LearnPublicCourseLike exist = publicCourseLikeMapper.selectOne(w);
        if (exist != null) {
            publicCourseLikeMapper.deleteById(exist.getId());
            pub.setLikeCount(Math.max(0, (pub.getLikeCount() == null ? 0 : pub.getLikeCount()) - 1));
            this.updateById(pub);
            return false;
        }
        LearnPublicCourseLike like = new LearnPublicCourseLike();
        like.setUserId(userId);
        like.setCourseId(courseId);
        like.setCreateTime(LocalDateTime.now());
        publicCourseLikeMapper.insert(like);
        pub.setLikeCount((pub.getLikeCount() == null ? 0 : pub.getLikeCount()) + 1);
        this.updateById(pub);
        return true;
    }

    /**
     * 公共课程互动状态（需配合关注：调用方传入 isFollowingTeacher）
     */
    public Map<String, Object> buildInteractionState(String userId, String courseId, boolean followingTeacher) {
        Map<String, Object> m = new HashMap<>();
        LearnPublicCourse pub = getByCourseId(courseId);
        if (pub == null) {
            return m;
        }
        m.put("likeCount", pub.getLikeCount() == null ? 0 : pub.getLikeCount());
        m.put("favoriteCount", pub.getFavoriteCount() == null ? 0 : pub.getFavoriteCount());

        LambdaQueryWrapper<LearnPublicCourseLike> lw = new LambdaQueryWrapper<>();
        lw.eq(LearnPublicCourseLike::getUserId, userId).eq(LearnPublicCourseLike::getCourseId, courseId);
        m.put("liked", publicCourseLikeMapper.selectCount(lw) > 0);

        LambdaQueryWrapper<LearnCourseFavorite> fw = new LambdaQueryWrapper<>();
        fw.eq(LearnCourseFavorite::getUserId, userId).eq(LearnCourseFavorite::getCourseId, courseId);
        m.put("favorited", courseFavoriteMapper.selectCount(fw) > 0);
        m.put("followingTeacher", followingTeacher);
        return m;
    }
}
