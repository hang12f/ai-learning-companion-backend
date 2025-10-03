package com.ruoyi.aistudy.mapper;

import java.util.List;
import java.util.Date;
import org.apache.ibatis.annotations.Mapper;
import com.ruoyi.aistudy.domain.DailyTask;

/**
 * 每日学习任务Mapper接口
 * 
 * @author ruoyi
 * @date 2024-01-01
 */
@Mapper
public interface DailyTaskMapper 
{
    /**
     * 查询每日学习任务
     * 
     * @param taskId 每日学习任务主键
     * @return 每日学习任务
     */
    public DailyTask selectDailyTaskByTaskId(Long taskId);

    /**
     * 查询每日学习任务列表
     * 
     * @param dailyTask 每日学习任务
     * @return 每日学习任务集合
     */
    public List<DailyTask> selectDailyTaskList(DailyTask dailyTask);

    /**
     * 根据计划ID查询任务列表
     * 
     * @param planId 计划ID
     * @return 每日学习任务集合
     */
    public List<DailyTask> selectDailyTaskListByPlanId(Long planId);

    /**
     * 根据用户ID和日期查询任务列表
     * 
     * @param userId 用户ID
     * @param taskDate 任务日期
     * @return 每日学习任务集合
     */
    public List<DailyTask> selectDailyTaskListByUserIdAndDate(Long userId, Date taskDate);

    /**
     * 新增每日学习任务
     * 
     * @param dailyTask 每日学习任务
     * @return 结果
     */
    public int insertDailyTask(DailyTask dailyTask);

    /**
     * 批量新增每日学习任务
     * 
     * @param dailyTasks 每日学习任务列表
     * @return 结果
     */
    public int batchInsertDailyTask(List<DailyTask> dailyTasks);

    /**
     * 修改每日学习任务
     * 
     * @param dailyTask 每日学习任务
     * @return 结果
     */
    public int updateDailyTask(DailyTask dailyTask);

    /**
     * 删除每日学习任务
     * 
     * @param taskId 每日学习任务主键
     * @return 结果
     */
    public int deleteDailyTaskByTaskId(Long taskId);

    /**
     * 批量删除每日学习任务
     * 
     * @param taskIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDailyTaskByTaskIds(Long[] taskIds);

    /**
     * 根据计划ID删除任务
     * 
     * @param planId 计划ID
     * @return 结果
     */
    public int deleteDailyTaskByPlanId(Long planId);
}