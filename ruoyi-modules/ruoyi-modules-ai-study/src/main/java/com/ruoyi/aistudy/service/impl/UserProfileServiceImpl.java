package com.ruoyi.aistudy.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.aistudy.mapper.UserProfileMapper;
import com.ruoyi.aistudy.domain.UserProfile;
import com.ruoyi.aistudy.service.IUserProfileService;

/**
 * 用户档案信息Service业务层处理
 * 
 * @author ruoyi
 * @date 2024-01-01
 */
@Service
public class UserProfileServiceImpl implements IUserProfileService 
{
    @Autowired
    private UserProfileMapper userProfileMapper;

    /**
     * 查询用户档案信息
     * 
     * @param userId 用户档案信息主键
     * @return 用户档案信息
     */
    @Override
    public UserProfile selectUserProfileByUserId(Long userId)
    {
        return userProfileMapper.selectUserProfileByUserId(userId);
    }

    /**
     * 查询用户档案信息列表
     * 
     * @param userProfile 用户档案信息
     * @return 用户档案信息
     */
    @Override
    public List<UserProfile> selectUserProfileList(UserProfile userProfile)
    {
        return userProfileMapper.selectUserProfileList(userProfile);
    }

    /**
     * 新增用户档案信息
     * 
     * @param userProfile 用户档案信息
     * @return 结果
     */
    @Override
    public int insertUserProfile(UserProfile userProfile)
    {
        userProfile.setCreateTime(DateUtils.getNowDate());
        return userProfileMapper.insertUserProfile(userProfile);
    }

    /**
     * 修改用户档案信息
     * 
     * @param userProfile 用户档案信息
     * @return 结果
     */
    @Override
    public int updateUserProfile(UserProfile userProfile)
    {
        userProfile.setUpdateTime(DateUtils.getNowDate());
        return userProfileMapper.updateUserProfile(userProfile);
    }

    /**
     * 批量删除用户档案信息
     * 
     * @param userIds 需要删除的用户档案信息主键
     * @return 结果
     */
    @Override
    public int deleteUserProfileByUserIds(Long[] userIds)
    {
        return userProfileMapper.deleteUserProfileByUserIds(userIds);
    }

    /**
     * 删除用户档案信息信息
     * 
     * @param userId 用户档案信息主键
     * @return 结果
     */
    @Override
    public int deleteUserProfileByUserId(Long userId)
    {
        return userProfileMapper.deleteUserProfileByUserId(userId);
    }
}