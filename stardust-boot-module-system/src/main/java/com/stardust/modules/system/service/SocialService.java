package com.stardust.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.common.exception.StardustException;
import com.stardust.modules.system.entity.*;
import com.stardust.modules.system.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SocialService extends ServiceImpl<SysUserFollowMapper, SysUserFollow> {

    private final SysFriendRequestMapper friendRequestMapper;
    private final SysPrivateMessageMapper messageMapper;
    private final SysUserNotificationMapper notificationMapper;
    private final SysUserService userService;

    public boolean isFollowing(String followerId, String followeeId) {
        if (followerId == null || followeeId == null || followerId.equals(followeeId)) return false;
        LambdaQueryWrapper<SysUserFollow> w = new LambdaQueryWrapper<>();
        w.eq(SysUserFollow::getFollowerId, followerId).eq(SysUserFollow::getFolloweeId, followeeId);
        return baseMapper.selectCount(w) > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean toggleFollow(String followerId, String followeeId) {
        if (followerId.equals(followeeId)) {
            throw new StardustException("不能关注自己");
        }
        SysUser u = userService.getById(followeeId);
        if (u == null) {
            throw new StardustException("用户不存在");
        }
        LambdaQueryWrapper<SysUserFollow> w = new LambdaQueryWrapper<>();
        w.eq(SysUserFollow::getFollowerId, followerId).eq(SysUserFollow::getFolloweeId, followeeId);
        SysUserFollow exist = baseMapper.selectOne(w);
        if (exist != null) {
            baseMapper.deleteById(exist.getId());
            return false;
        }
        SysUserFollow f = new SysUserFollow();
        f.setFollowerId(followerId);
        f.setFolloweeId(followeeId);
        f.setCreateTime(LocalDateTime.now());
        baseMapper.insert(f);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public void sendFriendRequest(String fromUserId, String toUserId) {
        if (fromUserId.equals(toUserId)) {
            throw new StardustException("不能添加自己为好友");
        }
        LambdaQueryWrapper<SysFriendRequest> w = new LambdaQueryWrapper<>();
        w.eq(SysFriendRequest::getFromUserId, fromUserId).eq(SysFriendRequest::getToUserId, toUserId)
                .eq(SysFriendRequest::getStatus, 0);
        if (friendRequestMapper.selectCount(w) > 0) {
            throw new StardustException("已发送过申请");
        }
        SysFriendRequest r = new SysFriendRequest();
        r.setFromUserId(fromUserId);
        r.setToUserId(toUserId);
        r.setStatus(0);
        r.setCreateTime(LocalDateTime.now());
        friendRequestMapper.insert(r);

        SysUser from = userService.getById(fromUserId);
        String name = from != null && StringUtils.hasText(from.getRealname()) ? from.getRealname() : "用户";
        addNotification(toUserId, "好友申请", name + " 申请添加您为好友", "friend", null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void handleFriendRequest(String userId, String requestId, boolean accept) {
        SysFriendRequest r = friendRequestMapper.selectById(requestId);
        if (r == null || !userId.equals(r.getToUserId()) || r.getStatus() != 0) {
            throw new StardustException("申请无效");
        }
        r.setStatus(accept ? 1 : 2);
        r.setUpdateTime(LocalDateTime.now());
        friendRequestMapper.updateById(r);
        if (accept) {
            SysUser a = userService.getById(r.getFromUserId());
            SysUser b = userService.getById(r.getToUserId());
            String an = a != null ? a.getRealname() : "";
            String bn = b != null ? b.getRealname() : "";
            addNotification(r.getFromUserId(), "好友已通过", bn + " 已同意您的好友申请", "friend", null);
            addNotification(r.getToUserId(), "新好友", "您与 " + an + " 已成为好友", "friend", null);
        }
    }

    public List<SysFriendRequest> pendingRequests(String userId) {
        LambdaQueryWrapper<SysFriendRequest> w = new LambdaQueryWrapper<>();
        w.eq(SysFriendRequest::getToUserId, userId).eq(SysFriendRequest::getStatus, 0);
        w.orderByDesc(SysFriendRequest::getCreateTime);
        return friendRequestMapper.selectList(w);
    }

    public List<SysUser> listFriends(String userId) {
        LambdaQueryWrapper<SysFriendRequest> w = new LambdaQueryWrapper<>();
        w.eq(SysFriendRequest::getStatus, 1)
                .and(q -> q.eq(SysFriendRequest::getFromUserId, userId)
                        .or()
                        .eq(SysFriendRequest::getToUserId, userId));
        List<SysFriendRequest> list = friendRequestMapper.selectList(w);
        Set<String> ids = new HashSet<>();
        for (SysFriendRequest r : list) {
            if (userId.equals(r.getFromUserId())) {
                ids.add(r.getToUserId());
            } else {
                ids.add(r.getFromUserId());
            }
        }
        if (ids.isEmpty()) return List.of();
        return userService.listByIds(ids).stream().map(u -> {
            u.setPassword(null);
            return u;
        }).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void sendMessage(String fromUserId, String toUserId, String content) {
        if (!StringUtils.hasText(content) || content.length() > 2000) {
            throw new StardustException("消息内容无效");
        }
        SysPrivateMessage m = new SysPrivateMessage();
        m.setFromUserId(fromUserId);
        m.setToUserId(toUserId);
        m.setContent(content.trim());
        m.setReadFlag(0);
        m.setCreateTime(LocalDateTime.now());
        messageMapper.insert(m);

        SysUser from = userService.getById(fromUserId);
        String name = from != null && StringUtils.hasText(from.getRealname()) ? from.getRealname() : "新消息";
        addNotification(toUserId, "私信", name + ": " + (content.length() > 80 ? content.substring(0, 80) + "…" : content), "message", m.getId());
    }

    public IPage<SysPrivateMessage> pageMessagesWith(String userId, String otherUserId, int pageNo, int pageSize) {
        Page<SysPrivateMessage> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysPrivateMessage> w = new LambdaQueryWrapper<>();
        w.and(q -> q.and(a -> a.eq(SysPrivateMessage::getFromUserId, userId).eq(SysPrivateMessage::getToUserId, otherUserId))
                .or(b -> b.eq(SysPrivateMessage::getFromUserId, otherUserId).eq(SysPrivateMessage::getToUserId, userId)));
        w.orderByDesc(SysPrivateMessage::getCreateTime);
        return messageMapper.selectPage(page, w);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markMessagesRead(String userId, String otherUserId) {
        LambdaQueryWrapper<SysPrivateMessage> w = new LambdaQueryWrapper<>();
        w.eq(SysPrivateMessage::getToUserId, userId).eq(SysPrivateMessage::getFromUserId, otherUserId).eq(SysPrivateMessage::getReadFlag, 0);
        List<SysPrivateMessage> list = messageMapper.selectList(w);
        for (SysPrivateMessage m : list) {
            m.setReadFlag(1);
            messageMapper.updateById(m);
        }
    }

    public long countUnreadMessages(String userId) {
        LambdaQueryWrapper<SysPrivateMessage> w = new LambdaQueryWrapper<>();
        w.eq(SysPrivateMessage::getToUserId, userId).eq(SysPrivateMessage::getReadFlag, 0);
        return messageMapper.selectCount(w);
    }

    public List<Map<String, Object>> listConversationPartners(String userId) {
        LambdaQueryWrapper<SysPrivateMessage> w = new LambdaQueryWrapper<>();
        w.and(q -> q.eq(SysPrivateMessage::getFromUserId, userId).or().eq(SysPrivateMessage::getToUserId, userId));
        w.orderByDesc(SysPrivateMessage::getCreateTime);
        List<SysPrivateMessage> all = messageMapper.selectList(w);
        Map<String, SysPrivateMessage> lastByPeer = new LinkedHashMap<>();
        for (SysPrivateMessage m : all) {
            String peer = userId.equals(m.getFromUserId()) ? m.getToUserId() : m.getFromUserId();
            lastByPeer.putIfAbsent(peer, m);
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map.Entry<String, SysPrivateMessage> e : lastByPeer.entrySet()) {
            SysUser u = userService.getById(e.getKey());
            Map<String, Object> row = new HashMap<>();
            row.put("userId", e.getKey());
            row.put("realname", u != null ? u.getRealname() : "");
            row.put("lastMessage", e.getValue().getContent());
            row.put("lastTime", e.getValue().getCreateTime());
            out.add(row);
        }
        return out;
    }

    public IPage<SysUserNotification> pageNotifications(String userId, int pageNo, int pageSize) {
        Page<SysUserNotification> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysUserNotification> w = new LambdaQueryWrapper<>();
        w.eq(SysUserNotification::getUserId, userId).orderByDesc(SysUserNotification::getCreateTime);
        return notificationMapper.selectPage(page, w);
    }

    public long countUnreadNotifications(String userId) {
        LambdaQueryWrapper<SysUserNotification> w = new LambdaQueryWrapper<>();
        w.eq(SysUserNotification::getUserId, userId).eq(SysUserNotification::getReadFlag, 0);
        return notificationMapper.selectCount(w);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markNotificationRead(String userId, String id) {
        SysUserNotification n = notificationMapper.selectById(id);
        if (n != null && userId.equals(n.getUserId())) {
            n.setReadFlag(1);
            notificationMapper.updateById(n);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void markAllNotificationsRead(String userId) {
        LambdaQueryWrapper<SysUserNotification> w = new LambdaQueryWrapper<>();
        w.eq(SysUserNotification::getUserId, userId).eq(SysUserNotification::getReadFlag, 0);
        List<SysUserNotification> list = notificationMapper.selectList(w);
        for (SysUserNotification n : list) {
            n.setReadFlag(1);
            notificationMapper.updateById(n);
        }
    }

    public void addNotification(String userId, String title, String content, String type, String relatedId) {
        SysUserNotification n = new SysUserNotification();
        n.setUserId(userId);
        n.setTitle(title);
        n.setContent(content);
        n.setType(type != null ? type : "system");
        n.setReadFlag(0);
        n.setCreateTime(LocalDateTime.now());
        notificationMapper.insert(n);
    }
}
