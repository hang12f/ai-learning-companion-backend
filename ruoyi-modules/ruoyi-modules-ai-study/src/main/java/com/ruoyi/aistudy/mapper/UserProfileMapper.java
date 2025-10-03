package com.ruoyi.aistudy.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.ruoyi.aistudy.domain.UserProfile;

/**
 * 用户档案信息Mapper接口
 * 
 * @author ruoyi
 * @date 2024-01-01
 */
@Mapper
public interface UserProfileMapper 
{
    /**
     * 查询用户档案信息
     * 
     * @param userId 用户档案信息主键
     * @return 用户档案信息
     */
    public UserProfile selectUserProfileByUserId(Long userId);

    /**
     * 查询用户档案信息列表
     * 
     * @param userProfile 用户档案信息
     * @return 用户档案信息集合
     */
    public List<UserProfile> selectUserProfileList(UserProfile userProfile);

    /**
     * 新增用户档案信息
     * 
     * @param userProfile 用户档案信息
     * @return 结果
     */
    public int insertUserProfile(UserProfile userProfile);

    /**
     * 修改用户档案信息
     * 
     * @param userProfile 用户档案信息
     * @return 结果
     */
    public int updateUserProfile(UserProfile userProfile);

    /**
     * 删除用户档案信息
     * 
     * @param userId 用户档案信息主键
     * @return 结果
     */
    public int deleteUserProfileByUserId(Long userId);

    /**
     * 批量删除用户档案信息
     * 
     * @param userIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUserProfileByUserIds(Long[] userIds);
}