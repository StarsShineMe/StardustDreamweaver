package com.stardust.modules.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.stardust.common.api.Result;
import com.stardust.modules.system.entity.SysFriendRequest;
import com.stardust.modules.system.entity.SysPrivateMessage;
import com.stardust.modules.system.entity.SysUser;
import com.stardust.modules.system.entity.SysUserNotification;
import com.stardust.modules.system.service.SocialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "社交与消息")
@RestController
@RequestMapping("/sys/social")
@RequiredArgsConstructor
public class SocialController {

    private final SocialService socialService;

    @Operation(summary = "关注/取消关注用户")
    @PostMapping("/follow/{userId}")
    public Result<Boolean> toggleFollow(@PathVariable String userId, Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        return Result.ok(socialService.toggleFollow(me, userId));
    }

    @Operation(summary = "是否已关注")
    @GetMapping("/follow/check/{userId}")
    public Result<Boolean> checkFollow(@PathVariable String userId, Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        return Result.ok(socialService.isFollowing(me, userId));
    }

    @Operation(summary = "发送好友申请")
    @PostMapping("/friend/request")
    public Result<?> friendRequest(@RequestBody Map<String, String> body, Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        socialService.sendFriendRequest(me, body.get("toUserId"));
        return Result.ok("已发送");
    }

    @Operation(summary = "处理好友申请")
    @PostMapping("/friend/handle")
    public Result<?> handleFriend(@RequestBody Map<String, Object> body, Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        String requestId = (String) body.get("requestId");
        boolean accept = Boolean.TRUE.equals(body.get("accept"));
        socialService.handleFriendRequest(me, requestId, accept);
        return Result.ok(accept ? "已同意" : "已拒绝");
    }

    @Operation(summary = "待处理的好友申请")
    @GetMapping("/friend/pending")
    public Result<List<SysFriendRequest>> pendingFriend(Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        return Result.ok(socialService.pendingRequests(me));
    }

    @Operation(summary = "好友列表")
    @GetMapping("/friend/list")
    public Result<List<SysUser>> friends(Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        return Result.ok(socialService.listFriends(me));
    }

    @Operation(summary = "私信会话列表")
    @GetMapping("/message/conversations")
    public Result<List<Map<String, Object>>> conversations(Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        return Result.ok(socialService.listConversationPartners(me));
    }

    @Operation(summary = "与某用户的私信分页")
    @GetMapping("/message/thread/{otherUserId}")
    public Result<IPage<SysPrivateMessage>> thread(
            @PathVariable String otherUserId,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "20") int pageSize,
            Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        return Result.ok(socialService.pageMessagesWith(me, otherUserId, pageNo, pageSize));
    }

    @Operation(summary = "发送私信")
    @PostMapping("/message/send")
    public Result<?> sendMessage(@RequestBody Map<String, String> body, Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        socialService.sendMessage(me, body.get("toUserId"), body.get("content"));
        return Result.ok("已发送");
    }

    @Operation(summary = "标记与某用户的私信已读")
    @PutMapping("/message/read/{otherUserId}")
    public Result<?> readMessages(@PathVariable String otherUserId, Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        socialService.markMessagesRead(me, otherUserId);
        return Result.ok("ok");
    }

    @Operation(summary = "未读私信数")
    @GetMapping("/message/unreadCount")
    public Result<Long> unreadMsg(Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        return Result.ok(socialService.countUnreadMessages(me));
    }

    @Operation(summary = "通知分页")
    @GetMapping("/notification/list")
    public Result<IPage<SysUserNotification>> notifications(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "20") int pageSize,
            Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        return Result.ok(socialService.pageNotifications(me, pageNo, pageSize));
    }

    @Operation(summary = "未读通知数")
    @GetMapping("/notification/unreadCount")
    public Result<Long> unreadNotif(Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        return Result.ok(socialService.countUnreadNotifications(me));
    }

    @Operation(summary = "标记通知已读")
    @PutMapping("/notification/read/{id}")
    public Result<?> readNotif(@PathVariable String id, Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        socialService.markNotificationRead(me, id);
        return Result.ok("ok");
    }

    @Operation(summary = "全部通知已读")
    @PutMapping("/notification/readAll")
    public Result<?> readAllNotif(Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        socialService.markAllNotificationsRead(me);
        return Result.ok("ok");
    }

    @Operation(summary = "未读汇总（私信+通知）")
    @GetMapping("/unreadSummary")
    public Result<Map<String, Long>> unreadSummary(Authentication authentication) {
        String me = (String) authentication.getPrincipal();
        return Result.ok(Map.of(
                "messages", socialService.countUnreadMessages(me),
                "notifications", socialService.countUnreadNotifications(me)
        ));
    }
}
