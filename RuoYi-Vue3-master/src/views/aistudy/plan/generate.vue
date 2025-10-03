<template>
  <div class="app-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>🤖 AI学习计划生成</span>
        </div>
      </template>

      <!-- 用户信息展示 -->
      <el-card v-if="userProfile" class="user-info-card" shadow="never">
        <template #header>
          <span>👤 用户档案信息</span>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="年级">{{ userProfile.grade }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ userProfile.major }}</el-descriptions-item>
          <el-descriptions-item label="学校">{{ userProfile.school }}</el-descriptions-item>
          <el-descriptions-item label="位置">{{ userProfile.location }}</el-descriptions-item>
          <el-descriptions-item label="每日学习时长">{{ userProfile.dailyStudyHours }}小时</el-descriptions-item>
          <el-descriptions-item label="学习强度">
            <el-rate v-model="userProfile.studyIntensity" disabled show-text />
          </el-descriptions-item>
          <el-descriptions-item label="学习目标" :span="2">{{ userProfile.learningGoals }}</el-descriptions-item>
          <el-descriptions-item label="学习偏好" :span="2">{{ userProfile.learningPreferences }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 计划生成配置 -->
      <el-card class="plan-config-card" shadow="never">
        <template #header>
          <span>⚙️ 计划配置</span>
        </template>
        <el-form :model="planConfig" :rules="rules" ref="planConfigRef" label-width="120px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="计划天数" prop="planDays">
                <el-input-number 
                  v-model="planConfig.planDays" 
                  :min="1" 
                  :max="365" 
                  controls-position="right"
                  style="width: 100%"
                />
                <div class="form-tip">建议7-30天</div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="计划类型" prop="planType">
                <el-select v-model="planConfig.planType" style="width: 100%">
                  <el-option label="每日计划" value="daily" />
                  <el-option label="周计划" value="weekly" />
                  <el-option label="月计划" value="monthly" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item>
            <el-button 
              type="primary" 
              @click="generatePlan" 
              :loading="generating"
              size="large"
              style="width: 200px"
            >
              <el-icon><Magic /></el-icon>
              {{ generating ? '生成中...' : '生成AI学习计划' }}
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 生成结果展示 -->
      <el-card v-if="generatedPlan" class="result-card" shadow="never">
        <template #header>
          <div class="result-header">
            <span>📋 生成的学习计划</span>
            <div>
              <el-button type="success" @click="regeneratePlan" :loading="regenerating">
                <el-icon><Refresh /></el-icon>
                重新生成
              </el-button>
              <el-button type="warning" @click="showAdjustDialog = true">
                <el-icon><Edit /></el-icon>
                调整计划
              </el-button>
            </div>
          </div>
        </template>

        <el-descriptions :column="2" border class="plan-info">
          <el-descriptions-item label="计划标题">{{ generatedPlan.planTitle }}</el-descriptions-item>
          <el-descriptions-item label="计划类型">{{ getPlanTypeText(generatedPlan.planType) }}</el-descriptions-item>
          <el-descriptions-item label="开始日期">{{ formatDate(generatedPlan.startDate) }}</el-descriptions-item>
          <el-descriptions-item label="结束日期">{{ formatDate(generatedPlan.endDate) }}</el-descriptions-item>
          <el-descriptions-item label="总学习时长">{{ generatedPlan.totalHours }}小时</el-descriptions-item>
          <el-descriptions-item label="完成进度">
            <el-progress :percentage="generatedPlan.progress" />
          </el-descriptions-item>
          <el-descriptions-item label="计划描述" :span="2">{{ generatedPlan.planDescription }}</el-descriptions-item>
        </el-descriptions>

        <!-- 每日任务展示 -->
        <div class="daily-tasks" v-if="dailyTasks.length > 0">
          <h3>📝 每日学习任务</h3>
          <el-timeline>
            <el-timeline-item 
              v-for="(dayTasks, date) in groupedTasks" 
              :key="date"
              :timestamp="date"
              placement="top"
            >
              <el-card shadow="hover">
                <div class="day-tasks">
                  <div v-for="task in dayTasks" :key="task.taskId" class="task-item">
                    <div class="task-header">
                      <span class="task-title">{{ task.taskTitle }}</span>
                      <el-tag :type="getPriorityType(task.priority)" size="small">
                        {{ getPriorityText(task.priority) }}
                      </el-tag>
                    </div>
                    <div class="task-content">
                      <p v-if="task.subject"><strong>科目：</strong>{{ task.subject }}</p>
                      <p v-if="task.taskDescription"><strong>描述：</strong>{{ task.taskDescription }}</p>
                      <p><strong>预计时长：</strong>{{ task.estimatedMinutes }}分钟</p>
                      <p v-if="task.taskContent"><strong>学习内容：</strong>{{ task.taskContent }}</p>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>
      </el-card>
    </el-card>

    <!-- 调整计划对话框 -->
    <el-dialog v-model="showAdjustDialog" title="调整学习计划" width="500px">
      <el-form :model="adjustForm" label-width="80px">
        <el-form-item label="反馈意见">
          <el-input 
            v-model="adjustForm.feedback" 
            type="textarea" 
            :rows="4"
            placeholder="请描述您希望如何调整学习计划，例如：增加编程实践时间，减少理论学习等"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showAdjustDialog = false">取消</el-button>
          <el-button type="primary" @click="adjustPlan" :loading="adjusting">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="GeneratePlan">
import { getUserProfile, generateStudyPlan, regenerateStudyPlan, adjustStudyPlan } from "@/api/aistudy";
import { getCurrentInstance, ref, reactive, computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';

const { proxy } = getCurrentInstance();
const route = useRoute();

const userProfile = ref(null);
const generatedPlan = ref(null);
const dailyTasks = ref([]);
const generating = ref(false);
const regenerating = ref(false);
const adjusting = ref(false);
const showAdjustDialog = ref(false);

const planConfig = reactive({
  planDays: 14,
  planType: 'daily'
});

const adjustForm = reactive({
  feedback: ''
});

const rules = {
  planDays: [
    { required: true, message: '请输入计划天数', trigger: 'blur' },
    { type: 'number', min: 1, max: 365, message: '计划天数必须在1-365之间', trigger: 'blur' }
  ],
  planType: [
    { required: true, message: '请选择计划类型', trigger: 'change' }
  ]
};

const groupedTasks = computed(() => {
  const grouped = {};
  dailyTasks.value.forEach(task => {
    const date = formatDate(task.taskDate);
    if (!grouped[date]) {
      grouped[date] = [];
    }
    grouped[date].push(task);
  });
  return grouped;
});

/** 获取用户档案 */
function loadUserProfile() {
  const userId = route.query.userId;
  if (userId) {
    getUserProfile(userId).then(response => {
      userProfile.value = response.data;
    }).catch(() => {
      proxy.$modal.msgError('获取用户档案失败');
    });
  }
}

/** 生成学习计划 */
function generatePlan() {
  if (!userProfile.value) {
    proxy.$modal.msgError('请先选择用户档案');
    return;
  }

  proxy.$refs.planConfigRef.validate(valid => {
    if (valid) {
      generating.value = true;
      generateStudyPlan(userProfile.value.userId, planConfig).then(response => {
        generatedPlan.value = response.data;
        loadDailyTasks();
        proxy.$modal.msgSuccess('学习计划生成成功！');
      }).catch(error => {
        proxy.$modal.msgError('学习计划生成失败：' + (error.msg || '未知错误'));
      }).finally(() => {
        generating.value = false;
      });
    }
  });
}

/** 重新生成计划 */
function regeneratePlan() {
  if (!generatedPlan.value) return;
  
  regenerating.value = true;
  regenerateStudyPlan(generatedPlan.value.planId).then(response => {
    generatedPlan.value = response.data;
    loadDailyTasks();
    proxy.$modal.msgSuccess('学习计划重新生成成功！');
  }).catch(error => {
    proxy.$modal.msgError('重新生成失败：' + (error.msg || '未知错误'));
  }).finally(() => {
    regenerating.value = false;
  });
}

/** 调整计划 */
function adjustPlan() {
  if (!adjustForm.feedback.trim()) {
    proxy.$modal.msgError('请输入调整意见');
    return;
  }

  adjusting.value = true;
  adjustStudyPlan(generatedPlan.value.planId, adjustForm).then(response => {
    generatedPlan.value = response.data;
    loadDailyTasks();
    showAdjustDialog.value = false;
    adjustForm.feedback = '';
    proxy.$modal.msgSuccess('学习计划调整成功！');
  }).catch(error => {
    proxy.$modal.msgError('计划调整失败：' + (error.msg || '未知错误'));
  }).finally(() => {
    adjusting.value = false;
  });
}

/** 加载每日任务 */
function loadDailyTasks() {
  if (generatedPlan.value && generatedPlan.value.planContent) {
    try {
      const planData = JSON.parse(generatedPlan.value.planContent);
      if (planData.dailyTasks) {
        dailyTasks.value = [];
        planData.dailyTasks.forEach(day => {
          if (day.tasks) {
            day.tasks.forEach(task => {
              dailyTasks.value.push({
                ...task,
                taskDate: day.date || day.day,
                taskId: Math.random().toString(36).substr(2, 9)
              });
            });
          }
        });
      }
    } catch (error) {
      console.error('解析计划内容失败:', error);
    }
  }
}

/** 格式化日期 */
function formatDate(date) {
  if (!date) return '';
  const d = new Date(date);
  return d.toLocaleDateString('zh-CN');
}

/** 获取计划类型文本 */
function getPlanTypeText(type) {
  const types = {
    'daily': '每日计划',
    'weekly': '周计划',
    'monthly': '月计划'
  };
  return types[type] || type;
}

/** 获取优先级类型 */
function getPriorityType(priority) {
  if (priority >= 3) return 'danger';
  if (priority >= 2) return 'warning';
  return 'success';
}

/** 获取优先级文本 */
function getPriorityText(priority) {
  const texts = ['', '低', '中', '高'];
  return texts[priority] || '中';
}

onMounted(() => {
  loadUserProfile();
});
</script>

<style scoped>
.box-card {
  margin-bottom: 20px;
}

.user-info-card, .plan-config-card, .result-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.plan-info {
  margin-bottom: 20px;
}

.daily-tasks h3 {
  margin: 20px 0 10px 0;
  color: #409EFF;
}

.day-tasks {
  padding: 10px;
}

.task-item {
  margin-bottom: 15px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 6px;
  border-left: 3px solid #409EFF;
}

.task-item:last-child {
  margin-bottom: 0;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.task-title {
  font-weight: bold;
  color: #303133;
}

.task-content p {
  margin: 4px 0;
  font-size: 14px;
  color: #606266;
}
</style>