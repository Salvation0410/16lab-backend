package com.lab16.module.interaction.service;

import com.lab16.module.interaction.vo.ToggleResultVO;

/**
 * Service contract for interaction operations.
 */
public interface InteractionService {

    ToggleResultVO togglePostLike(Long postId, Long userId);

    ToggleResultVO toggleCommentLike(Long commentId, Long userId);

    ToggleResultVO toggleFavorite(Long postId, Long userId);

    ToggleResultVO toggleFollow(Long targetUserId, Long userId);

    ToggleResultVO toggleCommunityFollow(Long communityId, Long userId);
}
