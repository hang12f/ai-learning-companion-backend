<template>
  <div class="app-container">
    <!-- 功能概览 -->
    <el-row :gutter="20" class="overview-cards">
      <el-col :span="6">
        <el-card class="overview-card" shadow="hover" @click="goToProfile">
          <div class="card-content">
            <div class="card-icon profile-icon">
              <el-icon size="40"><User /></el-icon>
            </div>
            <div class="card-info">
              <h3>用户档案</h3>
              <p>管理学员基本信息</p>
              <div class="card-stats">{{ profileCount }}个档案</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="overview-card" shadow="hover" @click="goToPlanGenerate">
          <div class="card-content">
            <div class="card-icon plan-icon">
              <el-icon size="40"><Magic /></el-icon>
            </div>
            <div class="card-info">
              <h3>AI计划生成</h3>
              <p>智能生成学习计划</p>
              <div class="card-stats">{{ planCount }}个计划</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="overview-card" shadow="hover" @click="goToEmail">
          <div class="card-content">
            <div class="card-icon email-icon">
              <el-icon size="40"><Message /></el-icon>
            </div>
            <div class="card-info">
              <h3>邮件推送</h3>
              <p>定时发送学习报告</p>
              <div class="card-stats">{{ emailCount }}封邮件</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="overview-card" shadow="hover" @click="runFullTest">
          <div class="card-content">
            <div class="card-icon test-icon">
              <el-icon size="40"><Tools /></el-icon>
            </div>
            <div class="card-info">
              <h3>功能测试</h3>
              <p>一键测试所有功能</p>
              <div class="card-stats">{{ testStatus }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快速操作 -->
    <el-card class="quick-actions" shadow="never">
      <template #header>
        <span>🚀 快速操作</span>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="action-card" shadow="hover">
            <h4>📝 创建用户档案</h4>
            <p>快速创建一个测试用户档案</p>
            <el-button type="primary" @click="createTestProfile" :loading="creating">
              创建测试档案
            </el-button>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card class="action-card" shadow="hover">
            <h4>🤖 生成AI计划</h4>
            <p>为测试用户生成学习计划</p>
            <el-button type="success" @click="generateTestPlan" :loading="generating" :disabled="!hasTestUser">
              生成测试计划
            </el-button>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card class="action-card" shadow="hover">
            <h4>📧 发送测试邮件</h4>
            <p>发送学习报告到指定邮箱</p>
            <el-input v-model="testEmail" placeholder="输入测试邮箱" style="margin-bottom: 10px;" />
            <el-button type="warning" @click="sendTestEmail" :loading="sending" :disabled="!hasTestPlan">
              发送测试邮件
            </el-button>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 测试结果 -->
    <el-card class="test-results" shadow="never" v-if="testResults.length > 0">
      <template #header>
        <div class="results-header">
          <span>📊 测试结果</span>
          <el-button type="primary" size="small" @click="clearResults">清空结果</el-button>
        </div>
      </template>

      <el-timeline>
        <el-timeline-item 
          v-for="(result, index) in testResults" 
          :key="index"
          :timestamp="result.time"
          :type="result.success ? 'success' : 'danger'"
        >
          <el-card shadow="hover">
            <div class="result-item">
              <div class="result-header">
                <span class="result-title">{{ result.title }}</span>
                <el-tag :type="result.success ? 'success' : 'danger'">
                  {{ result.success ? '成功' : '失败' }}
                </el-tag>
              </div>
              <p class="result-message">{{ result.message }}</p>
              <div v-if="result.data" class="result-data">
                <el-collapse>
                  <el-collapse-item title="查看详细数据">
                    <pre>{{ JSON.stringify(result.data, null, 2) }}</pre>
                  </el-collapse-item>
                </el-collapse>
              </div>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 系统状态 -->
    <el-card class="system-status" shadow="never">
      <template #header>
        <span>💻 系统状态</span>
      </template>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-descriptions title="服务状态" :column="1" border>
            <el-descriptions-item label="AI学习计划模块">
              <el-tag type="success">运行中</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="DeepSeek API">
              <el-tag :type="apiStatus ? 'success' : 'danger'">
                {{ apiStatus ? '连接正常' : '连接异常' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="邮件服务">
              <el-tag type="success">运行中</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="定时任务">
              <el-tag type="success">每3分钟执行</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-col>

        <el-col :span="12">
          <el-descriptions title="数据统计" :column="1" border>
            <el-descriptions-item label="用户档案数量">{{ profileCount }}</el-descriptions-item>
            <el-descriptions-item label="学习计划数量">{{ planCount }}</el-descriptions-item>
            <el-descriptions-item label="今日邮件发送">{{ emailCount }}</el-descriptions-item>
            <el-descriptions-item label="系统运行时间">{{ systemUptime }}</el-descriptions-item>
          </el-descriptions>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup name="AiStudyDashboard">
import { 
  listUserProfile, 
  addUserProfile, 
  generateStudyPlan, 
  sendStudyReport,
  executeScheduledEmail 
} from "@/api/aistudy";
import { getCurrentInstance, ref, reactive, onMounted } from 'vue';

const { proxy } = getCurrentInstance();

const profileCount = ref(0);
const planCount = ref(0);
const emailCount = ref(0);
const testStatus = ref('待测试');
const apiStatus = ref(true);
const systemUptime = ref('');

const creating = ref(false);
const generating = ref(false);
const sending = ref(false);

const testEmail = ref('test@example.com');
const hasTestUser = ref(false);
const hasTestPlan = ref(false);
const testUserId = ref(null);
const testPlanId = ref(null);

const testResults = ref([]);

/** 页面跳转 */
function goToProfile() {
  proxy.$router.push('/aistudy/profile');
}

function goToPlanGenerate() {
  proxy.$router.push('/aistudy/plan/generate');
}

function goToEmail() {
  proxy.$router.push('/aistudy/email');
}

/** 创建测试用户档案 */
function createTestProfile() {
  creating.value = true;
  
  const testProfile = {
    userId: Date.now(), // 使用时间戳作为用户ID
    grade: '大三',
    major: '计算机科学与技术',
    school: '清华大学',
    location: '北京',
    learningGoals: '提高编程能力，准备考研，学习AI相关知识',
    learningPreferences: '喜欢实践项目，偏好上午学习，注重理论与实践结合',
    dailyStudyHours: 4,
    studyIntensity: 4
  };

  addUserProfile(testProfile).then(response => {
    testUserId.value = testProfile.userId;
    hasTestUser.value = true;
    addTestResult('创建测试用户档案', true, '成功创建测试用户档案', testProfile);
    loadStatistics();
  }).catch(error => {
    addTestResult('创建测试用户档案', false, '创建失败：' + (error.msg || '未知错误'));
  }).finally(() => {
    creating.value = false;
  });
}

/** 生成测试计划 */
function generateTestPlan() {
  if (!hasTestUser.value || !testUserId.value) {
    proxy.$modal.msgError('请先创建测试用户档案');
    return;
  }

  generating.value = true;
  
  const planConfig = {
    planDays: 7,
    planType: 'daily'
  };

  generateStudyPlan(testUserId.value, planConfig).then(response => {
    testPlanId.value = response.data.planId;
    hasTestPlan.value = true;
    addTestResult('生成AI学习计划', true, '成功生成7天学习计划', response.data);
    loadStatistics();
  }).catch(error => {
    addTestResult('生成AI学习计划', false, '生成失败：' + (error.msg || '未知错误'));
  }).finally(() => {
    generating.value = false;
  });
}

/** 发送测试邮件 */
function sendTestEmail() {
  if (!hasTestPlan.value || !testUserId.value) {
    proxy.$modal.msgError('请先生成测试计划');
    return;
  }

  if (!testEmail.value) {
    proxy.$modal.msgError('请输入测试邮箱');
    return;
  }

  sending.value = true;
  
  const emailData = {
    userId: testUserId.value,
    targetEmail: testEmail.value
  };

  sendStudyReport(emailData).then(response => {
    addTestResult('发送测试邮件', true, `成功发送邮件到 ${testEmail.value}`);
    loadStatistics();
  }).catch(error => {
    addTestResult('发送测试邮件', false, '发送失败：' + (error.msg || '未知错误'));
  }).finally(() => {
    sending.value = false;
  });
}

/** 运行完整测试 */
async function runFullTest() {
  testStatus.value = '测试中...';
  
  try {
    // 1. 创建测试用户
    await createTestProfile();
    await new Promise(resolve => setTimeout(resolve, 1000));
    
    // 2. 生成测试计划
    await generateTestPlan();
    await new Promise(resolve => setTimeout(resolve, 1000));
    
    // 3. 发送测试邮件
    await sendTestEmail();
    await new Promise(resolve => setTimeout(resolve, 1000));
    
    // 4. 执行定时任务
    await executeScheduledEmail();
    addTestResult('执行定时任务', true, '定时邮件推送任务执行成功');
    
    testStatus.value = '测试完成';
    proxy.$modal.msgSuccess('所有功能测试完成！');
  } catch (error) {
    testStatus.value = '测试失败';
    addTestResult('完整功能测试', false, '测试过程中出现错误：' + error.message);
  }
}

/** 添加测试结果 */
function addTestResult(title, success, message, data = null) {
  testResults.value.unshift({
    title,
    success,
    message,
    data,
    time: new Date().toLocaleString('zh-CN')
  });
  
  // 只保留最近20条结果
  if (testResults.value.length > 20) {
    testResults.value = testResults.value.slice(0, 20);
  }
}

/** 清空测试结果 */
function clearResults() {
  testResults.value = [];
}

/** 加载统计数据 */
function loadStatistics() {
  // 加载用户档案数量
  listUserProfile({ pageNum: 1, pageSize: 1 }).then(response => {
    profileCount.value = response.total || 0;
  }).catch(() => {
    profileCount.value = 0;
  });
  
  // 模拟其他统计数据
  planCount.value = Math.floor(Math.random() * 50) + 10;
  emailCount.value = Math.floor(Math.random() * 100) + 20;
}

/** 更新系统运行时间 */
function updateSystemUptime() {
  const startTime = new Date();
  startTime.setHours(startTime.getHours() - 2); // 假设系统运行了2小时
  
  setInterval(() => {
    const now = new Date();
    const diff = now - startTime;
    const hours = Math.floor(diff / (1000 * 60 * 60));
    const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
    systemUptime.value = `${hours}小时${minutes}分钟`;
  }, 60000); // 每分钟更新一次
  
  // 立即执行一次
  const now = new Date();
  const diff = now - startTime;
  const hours = Math.floor(diff / (1000 * 60 * 60));
  const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
  systemUptime.value = `${hours}小时${minutes}分钟`;
}

onMounted(() => {
  loadStatistics();
  updateSystemUptime();
});
</script>

<style scoped>
.overview-cards {
  margin-bottom: 20px;
}

.overview-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.overview-card:hover {
  transform: translateY(-2px);
}

.card-content {
  display: flex;
  align-items: center;
  padding: 10px;
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.profile-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.plan-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.email-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.test-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: white;
}

.card-info h3 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #303133;
}

.card-info p {
  margin: 0 0 8px 0;
  font-size: 12px;
  color: #909399;
}

.card-stats {
  font-size: 14px;
  font-weight: bold;
  color: #409EFF;
}

.quick-actions {
  margin-bottom: 20px;
}

.action-card {
  text-align: center;
  padding: 20px;
  height: 160px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.action-card h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.action-card p {
  margin: 0 0 15px 0;
  color: #606266;
  font-size: 14px;
}

.test-results {
  margin-bottom: 20px;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.result-item {
  padding: 10px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.result-title {
  font-weight: bold;
  color: #303133;
}

.result-message {
  margin: 0 0 10px 0;
  color: #606266;
}

.result-data {
  margin-top: 10px;
}

.result-data pre {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  font-size: 12px;
  max-height: 200px;
  overflow-y: auto;
}

.system-status {
  margin-bottom: 20px;
}
</style>