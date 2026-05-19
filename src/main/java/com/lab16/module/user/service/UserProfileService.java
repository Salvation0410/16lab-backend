package com.lab16.module.user.service;

import com.lab16.common.result.PageResult;
import com.lab16.module.post.vo.PostCardVO;
import com.lab16.module.user.dto.UpdateMbtiDTO;
import com.lab16.module.user.dto.UpdateProfileDTO;
import com.lab16.module.user.vo.MbtiHistoryVO;
import com.lab16.module.user.vo.UserHomeVO;
import java.util.List;

/**
 * Service contract for user profile operations.
 */
public interface UserProfileService {

    UserHomeVO getUserHome(Long targetUserId, Long currentUserId);

    void updateProfile(UpdateProfileDTO dto, Long userId);

    void updateMbti(UpdateMbtiDTO dto, Long userId);

    List<MbtiHistoryVO> getMbtiHistory(Long targetUserId, Long currentUserId);

    PageResult<PostCardVO> getUserPosts(Long targetUserId, Integer page, Integer size);

    PageResult<PostCardVO> getUserFavorites(Long targetUserId, Long currentUserId, Integer page, Integer size);
}
