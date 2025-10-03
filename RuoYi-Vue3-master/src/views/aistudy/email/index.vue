<template>
  <div class="app-container">
    <el-row :gutter="20">
      <!-- 邮件发送测试 -->
      <el-col :span="12">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>📧 手动发送学习报告</span>
            </div>
          </template>
          
          <el-form :model="emailForm" :rules="emailRules" ref="emailFormRef" label-width="100px">
            <el-form-item label="用户ID" prop="userId">
              <el-input-number 
                v-model="emailForm.userId" 
                :min="1" 
                controls-position="right"
                style="width: 100%"
                placeholder="请输入用户ID"
              />
            </el-form-item>
            
            <el-form-item label="目标邮箱" prop="targetEmail">
              <el-input 
                v-model="emailForm.targetEmail" 
                placeholder="请输入接收邮件的邮箱地址"
                clearable
              />
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                @click="sendEmail" 
                :loading="sending"
                style="width: 100%"
              >
                <el-icon><Message /></el-icon>
                {{ sending ? '发送中...' : '发送学习报告' }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 定时任务控制 -->
      <el-col :span="12">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>⏰ 定时邮件推送</span>
            </div>
          </template>
          
          <div class="schedule-info">
            <el-alert
              title="定时任务说明"
              type="info"
              :closable="false"
              show-icon
            >
              <template #default>
                <p>系统每3分钟自动发送一次学习报告邮件</p>
                <p>发送对象：所有有学习计划的用户</p>
                <p>邮件内容：当天的学习任务和进度</p>
              </template>
            </el-alert>
          </div>

          <div class="schedule-controls">
            <el-button 
              type="success" 
              @click="executeScheduledTask" 
              :loading="executing"
              style="width: 100%; margin-top: 20px;"
            >
              <el-icon><Clock /></el-icon>
              {{ executing ? '执行中...' : '立即执行定时任务' }}
            </el-button>
          </div>

          <div class="schedule-status">
            <el-divider>任务状态</el-divider>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="任务状态">
                <el-tag type="success">运行中</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="执行频率">每3分钟</el-descriptions-item>
              <el-descriptions-item label="下次执行">{{ nextExecutionTime }}</el-descriptions-item>
              <el-descriptions-item label="最后执行">{{ lastExecutionTime }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 邮件发送记录 -->
    <el-card class="box-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>📋 邮件发送记录</span>
          <el-button type="primary" @click="refreshLogs" size="small">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-table :data="emailLogs" v-loading="logsLoading">
        <el-table-column prop="time" label="发送时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.time) }}
          </template>
        </el-table-column>
        <el-table-column prop="type" label="发送类型" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'manual' ? 'primary' : 'success'">
              {{ scope.row.type === 'manual' ? '手动发送' : '定时发送' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="email" label="目标邮箱" />
        <el-table-column prop="status" label="发送状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'success' ? 'success' : 'danger'">
              {{ scope.row.status === 'success' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="备注" />
      </el-table>

      <div v-if="emailLogs.length === 0" class="empty-logs">
        <el-empty description="暂无邮件发送记录" />
      </div>
    </el-card>

    <!-- 邮件预览 -->
    <el-card class="box-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>👀 邮件模板预览</span>
          <el-button type="primary" @click="showPreview = !showPreview" size="small">
            {{ showPreview ? '隐藏预览' : '显示预览' }}
          </el-button>
        </div>
      </template>

      <div v-show="showPreview" class="email-preview">
        <el-alert
          title="邮件模板说明"
          type="info"
          :closable="false"
          show-icon
        >
          <template #default>
            <p>邮件采用HTML格式，包含以下内容：</p>
            <ul>
              <li>用户基本信息（年级、专业、学校等）</li>
              <li>当前学习计划概览</li>
              <li>今日学习任务详情</li>
              <li>任务优先级和预计时长</li>
              <li>美观的样式和布局</li>
            </ul>
          </template>
        </el-alert>

        <div class="preview-sample">
          <h4>邮件样例：</h4>
          <div class="email-sample">
            <div class="email-header">
              <h2>📚 AI学习计划报告</h2>
              <p>2024年01月15日</p>
            </div>
            <div class="email-content">
              <div class="user-info">
                <h3>👤 学员信息</h3>
                <p><strong>年级：</strong>大三</p>
                <p><strong>专业：</strong>计算机科学与技术</p>
                <p><strong>学校：</strong>清华大学</p>
              </div>
              <div class="plan-info">
                <h3>📋 当前学习计划</h3>
                <p><strong>计划标题：</strong>AI学习计划</p>
                <p><strong>计划进度：</strong>65%</p>
              </div>
              <div class="tasks-info">
                <h3>📝 今日学习任务</h3>
                <div class="task-item">
                  <div class="task-title">数据结构复习</div>
                  <p><strong>科目：</strong>计算机基础</p>
                  <p><strong>预计时长：</strong>120分钟</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup name="EmailTest">
import { sendStudyReport, executeScheduledEmail } from "@/api/aistudy";
import { getCurrentInstance, ref, reactive, onMounted } from 'vue';

const { proxy } = getCurrentInstance();

const sending = ref(false);
const executing = ref(false);
const logsLoading = ref(false);
const showPreview = ref(false);

const emailForm = reactive({
  userId: null,
  targetEmail: ''
});

const emailRules = {
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' }
  ],
  targetEmail: [
    { required: true, message: '请输入目标邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
};

const emailLogs = ref([]);
const nextExecutionTime = ref('');
const lastExecutionTime = ref('');

/** 发送邮件 */
function sendEmail() {
  proxy.$refs.emailFormRef.validate(valid => {
    if (valid) {
      sending.value = true;
      sendStudyReport(emailForm).then(response => {
        proxy.$modal.msgSuccess('邮件发送成功！');
        addEmailLog('manual', emailForm.userId, emailForm.targetEmail, 'success', '手动发送成功');
        // 清空表单
        emailForm.userId = null;
        emailForm.targetEmail = '';
      }).catch(error => {
        proxy.$modal.msgError('邮件发送失败：' + (error.msg || '未知错误'));
        addEmailLog('manual', emailForm.userId, emailForm.targetEmail, 'failed', error.msg || '发送失败');
      }).finally(() => {
        sending.value = false;
      });
    }
  });
}

/** 执行定时任务 */
function executeScheduledTask() {
  executing.value = true;
  executeScheduledEmail().then(response => {
    proxy.$modal.msgSuccess('定时任务执行成功！');
    addEmailLog('scheduled', 'ALL', 'system', 'success', '定时任务执行成功');
    updateExecutionTime();
  }).catch(error => {
    proxy.$modal.msgError('定时任务执行失败：' + (error.msg || '未知错误'));
    addEmailLog('scheduled', 'ALL', 'system', 'failed', error.msg || '执行失败');
  }).finally(() => {
    executing.value = false;
  });
}

/** 添加邮件日志 */
function addEmailLog(type, userId, email, status, message) {
  emailLogs.value.unshift({
    time: new Date(),
    type: type,
    userId: userId,
    email: email,
    status: status,
    message: message
  });
  
  // 只保留最近50条记录
  if (emailLogs.value.length > 50) {
    emailLogs.value = emailLogs.value.slice(0, 50);
  }
}

/** 刷新日志 */
function refreshLogs() {
  logsLoading.value = true;
  // 模拟刷新延迟
  setTimeout(() => {
    logsLoading.value = false;
    proxy.$modal.msgSuccess('日志刷新成功');
  }, 1000);
}

/** 格式化时间 */
function formatTime(time) {
  return new Date(time).toLocaleString('zh-CN');
}

/** 更新执行时间 */
function updateExecutionTime() {
  const now = new Date();
  lastExecutionTime.value = now.toLocaleString('zh-CN');
  
  // 计算下次执行时间（3分钟后）
  const next = new Date(now.getTime() + 3 * 60 * 1000);
  nextExecutionTime.value = next.toLocaleString('zh-CN');
}

/** 初始化执行时间 */
function initExecutionTime() {
  const now = new Date();
  // 假设上次执行时间是1分钟前
  const last = new Date(now.getTime() - 1 * 60 * 1000);
  lastExecutionTime.value = last.toLocaleString('zh-CN');
  
  // 下次执行时间是2分钟后
  const next = new Date(now.getTime() + 2 * 60 * 1000);
  nextExecutionTime.value = next.toLocaleString('zh-CN');
}

onMounted(() => {
  initExecutionTime();
  
  // 添加一些示例日志
  addEmailLog('scheduled', 'ALL', 'system', 'success', '系统定时发送');
  addEmailLog('manual', 1, 'test@example.com', 'success', '手动测试发送');
});
</script>

<style scoped>
.box-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

.schedule-info {
  margin-bottom: 20px;
}

.schedule-controls {
  margin: 20px 0;
}

.schedule-status {
  margin-top: 20px;
}

.empty-logs {
  text-align: center;
  padding: 40px 0;
}

.email-preview {
  margin-top: 20px;
}

.preview-sample {
  margin-top: 20px;
}

.email-sample {
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  padding: 20px;
  background: #f8f9fa;
  margin-top: 10px;
}

.email-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  border-radius: 10px 10px 0 0;
  text-align: center;
  margin: -20px -20px 20px -20px;
}

.email-header h2 {
  margin: 0 0 10px 0;
}

.email-header p {
  margin: 0;
  opacity: 0.9;
}

.email-content {
  background: white;
  padding: 20px;
  border-radius: 0 0 10px 10px;
}

.user-info, .plan-info, .tasks-info {
  background: white;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 15px;
  border-left: 4px solid #667eea;
}

.user-info h3, .plan-info h3, .tasks-info h3 {
  margin: 0 0 10px 0;
  color: #409EFF;
}

.user-info p, .plan-info p {
  margin: 5px 0;
  color: #606266;
}

.task-item {
  background: #f8f9fa;
  padding: 12px;
  border-radius: 6px;
  border-left: 3px solid #ffc107;
}

.task-title {
  font-weight: bold;
  color: #495057;
  margin-bottom: 8px;
}

.task-item p {
  margin: 4px 0;
  color: #6c757d;
  font-size: 14px;
}
</style>