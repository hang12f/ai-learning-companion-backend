package com.ruoyi.aistudy.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.ruoyi.aistudy.domain.StudyPlan;

/**
 * 学习计划Mapper接口
 * 
 * @author ruoyi
 * @date 2024-01-01
 */
@Mapper
public interface StudyPlanMapper 
{
    /**
     * 查询学习计划
     * 
     * @param planId 学习计划主键
     * @return 学习计划
     */
    public StudyPlan selectStudyPlanByPlanId(Long planId);

    /**
     * 查询学习计划列表
     * 
     * @param studyPlan 学习计划
     * @return 学习计划集合
     */
    public List<StudyPlan> selectStudyPlanList(StudyPlan studyPlan);

    /**
     * 根据用户ID查询学习计划列表
     * 
     * @param userId 用户ID
     * @return 学习计划集合
     */
    public List<StudyPlan> selectStudyPlanListByUserId(Long userId);

    /**
     * 新增学习计划
     * 
     * @param studyPlan 学习计划
     * @return 结果
     */
    public int insertStudyPlan(StudyPlan studyPlan);

    /**
     * 修改学习计划
     * 
     * @param studyPlan 学习计划
     * @return 结果
     */
    public int updateStudyPlan(StudyPlan studyPlan);

    /**
     * 删除学习计划
     * 
     * @param planId 学习计划主键
     * @return 结果
     */
    public int deleteStudyPlanByPlanId(Long planId);

    /**
     * 批量删除学习计划
     * 
     * @param planIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteStudyPlanByPlanIds(Long[] planIds);
}