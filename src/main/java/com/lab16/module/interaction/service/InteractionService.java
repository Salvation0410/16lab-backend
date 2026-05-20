package com.lab16.module.interaction.service;

import com.lab16.module.interaction.vo.ToggleResultVO;

/**
 * 定义互动相关业务能力的服务接口。
 */
public interface InteractionService {

    ToggleResultVO togglePostLike(Long postId, Long userId);

    ToggleResultVO toggleCommentLike(Long commentId, Long userId);

    ToggleResultVO toggleFavorite(Long postId, Long userId);

    ToggleResultVO toggleFollow(Long targetUserId, Long userId);

    ToggleResultVO toggleCommunityFollow(Long communityId, Long userId);
}