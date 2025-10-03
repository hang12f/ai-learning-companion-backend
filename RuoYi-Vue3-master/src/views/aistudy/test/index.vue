<template>
  <div class="app-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>🧪 AI学习计划系统测试</span>
        </div>
      </template>

      <!-- 系统状态检查 -->
      <el-card shadow="never" style="margin-bottom: 20px;">
        <template #header>
          <span>📊 系统状态</span>
        </template>
        
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="后端服务" :value="backendStatus" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="数据库连接" :value="databaseStatus" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="AI服务" :value="aiStatus" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="邮件服务" :value="emailStatus" />
          </el-col>
        </el-row>
      </el-card>

      <!-- 快速测试 -->
      <el-card shadow="never" style="margin-bottom: 20px;">
        <template #header>
          <span>⚡ 快速测试</span>
        </template>

        <el-steps :active="currentStep" finish-status="success">
          <el-step title="创建用户档案" />
          <el-step title="生成学习计划" />
          <el-step title="发送邮件报告" />
          <el-step title="测试完成" />
        </el-steps>

        <div style="margin-top: 20px; text-align: center;">
          <el-button 
            type="primary" 
            @click="runQuickTest" 
            :loading="testing"
            size="large"
          >
            {{ testing ? '测试中...' : '开始快速测试' }}
          </el-button>
        </div>
      </el-card>

      <!-- 测试结果 -->
      <el-card shadow="never" v-if="testResults.length > 0">
        <template #header>
          <span>📋 测试结果</span>
        </template>

        <el-timeline>
          <el-timeline-item 
            v-for="(result, index) in testResults" 
            :key="index"
            :timestamp="result.time"
            :type="result.success ? 'success' : 'danger'"
          >
            <el-card shadow="hover">
              <div class="result-content">
                <div class="result-header">
                  <span class="result-title">{{ result.title }}</span>
                  <el-tag :type="result.success ? 'success' : 'danger'">
                    {{ result.success ? '成功' : '失败' }}
                  </el-tag>
                </div>
                <p class="result-message">{{ result.message }}</p>
                <div v-if="result.details" class="result-details">
                  <el-collapse>
                    <el-collapse-item title="查看详细信息">
                      <pre>{{ result.details }}</pre>
                    </el-collapse-item>
                  </el-collapse>
                </div>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </el-card>

      <!-- 手动测试区域 -->
      <el-card shadow="never" style="margin-top: 20px;">
        <template #header>
          <span>🔧 手动测试</span>
        </template>

        <el-row :gutter="20">
          <el-col :span="8">
            <h4>1. 创建测试用户</h4>
            <el-button @click="createTestUser" :loading="creating">创建测试用户</el-button>
          </el-col>
          
          <el-col :span="8">
            <h4>2. 生成学习计划</h4>
            <el-button @click="generateTestPlan" :loading="generating" :disabled="!testUserId">
              生成计划
            </el-button>
          </el-col>
          
          <el-col :span="8">
            <h4>3. 发送邮件</h4>
            <el-input v-model="testEmail" placeholder="输入邮箱" style="margin-bottom: 10px;" />
            <el-button @click="sendTestEmail" :loading="sending" :disabled="!testPlanId">
              发送邮件
            </el-button>
          </el-col>
        </el-row>
      </el-card>

      <!-- API测试 -->
      <el-card shadow="never" style="margin-top: 20px;">
        <template #header>
          <span>🔌 API接口测试</span>
        </template>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户档案API">
            <el-button size="small" @click="testUserProfileApi">测试</el-button>
          </el-descriptions-item>
          <el-descriptions-item label="AI计划生成API">
            <el-button size="small" @click="testAiPlanApi">测试</el-button>
          </el-descriptions-item>
          <el-descriptions-item label="邮件推送API">
            <el-button size="small" @click="testEmailApi">测试</el-button>
          </el-descriptions-item>
          <el-descriptions-item label="定时任务API">
            <el-button size="small" @click="testScheduleApi">测试</el-button>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>
    </el-card>
  </div>
</template>

<script setup name="AiStudyTest">
import { 
  listUserProfile, 
  addUserProfile, 
  generateStudyPlan, 
  sendStudyReport,
  executeScheduledEmail 
} from "@/api/aistudy";
import { getCurrentInstance, ref, reactive, onMounted } from 'vue';

const { proxy } = getCurrentInstance();

// 状态数据
const backendStatus = ref('检查中...');
const databaseStatus = ref('检查中...');
const aiStatus = ref('检查中...');
const emailStatus = ref('检查中...');

// 测试状态
const testing = ref(false);
const creating = ref(false);
const generating = ref(false);
const sending = ref(false);
const currentStep = ref(0);

// 测试数据
const testUserId = ref(null);
const testPlanId = ref(null);
const testEmail = ref('test@example.com');
const testResults = ref([]);

/** 运行快速测试 */
async function runQuickTest() {
  testing.value = true;
  currentStep.value = 0;
  testResults.value = [];

  try {
    // 步骤1：创建用户档案
    currentStep.value = 1;
    await createTestUser();
    await sleep(1000);

    // 步骤2：生成学习计划
    currentStep.value = 2;
    await generateTestPlan();
    await sleep(1000);

    // 步骤3：发送邮件报告
    currentStep.value = 3;
    await sendTestEmail();
    await sleep(1000);

    // 完成
    currentStep.value = 4;
    addTestResult('快速测试完成', true, '所有功能测试通过！');
    proxy.$message.success('快速测试完成！');
  } catch (error) {
    addTestResult('快速测试失败', false, error.message);
    proxy.$message.error('测试过程中出现错误');
  } finally {
    testing.value = false;
  }
}

/** 创建测试用户 */
async function createTestUser() {
  creating.value = true;
  
  const testProfile = {
    userId: Date.now(),
    grade: '大三',
    major: '计算机科学与技术',
    school: '清华大学',
    location: '北京',
    learningGoals: '提高编程能力，准备考研',
    learningPreferences: '喜欢实践项目，偏好上午学习',
    dailyStudyHours: 4,
    studyIntensity: 4
  };

  try {
    const response = await addUserProfile(testProfile);
    testUserId.value = testProfile.userId;
    addTestResult('创建用户档案', true, `成功创建用户ID: ${testProfile.userId}`);
    return response;
  } catch (error) {
    addTestResult('创建用户档案', false, error.message || '创建失败');
    throw error;
  } finally {
    creating.value = false;
  }
}

/** 生成测试计划 */
async function generateTestPlan() {
  if (!testUserId.value) {
    throw new Error('请先创建测试用户');
  }

  generating.value = true;
  
  const planConfig = {
    planDays: 7,
    planType: 'daily'
  };

  try {
    const response = await generateStudyPlan(testUserId.value, planConfig);
    testPlanId.value = response.data.planId;
    addTestResult('生成学习计划', true, `成功生成计划ID: ${response.data.planId}`);
    return response;
  } catch (error) {
    addTestResult('生成学习计划', false, error.message || '生成失败');
    throw error;
  } finally {
    generating.value = false;
  }
}

/** 发送测试邮件 */
async function sendTestEmail() {
  if (!testUserId.value) {
    throw new Error('请先创建测试用户');
  }

  sending.value = true;
  
  const emailData = {
    userId: testUserId.value,
    targetEmail: testEmail.value
  };

  try {
    const response = await sendStudyReport(emailData);
    addTestResult('发送邮件报告', true, `成功发送邮件到: ${testEmail.value}`);
    return response;
  } catch (error) {
    addTestResult('发送邮件报告', false, error.message || '发送失败');
    throw error;
  } finally {
    sending.value = false;
  }
}

/** API测试方法 */
async function testUserProfileApi() {
  try {
    const response = await listUserProfile({ pageNum: 1, pageSize: 10 });
    proxy.$message.success('用户档案API测试成功');
    addTestResult('用户档案API测试', true, `返回${response.total || 0}条记录`);
  } catch (error) {
    proxy.$message.error('用户档案API测试失败');
    addTestResult('用户档案API测试', false, error.message);
  }
}

async function testAiPlanApi() {
  if (!testUserId.value) {
    proxy.$message.warning('请先创建测试用户');
    return;
  }
  
  try {
    await generateTestPlan();
    proxy.$message.success('AI计划生成API测试成功');
  } catch (error) {
    proxy.$message.error('AI计划生成API测试失败');
  }
}

async function testEmailApi() {
  if (!testUserId.value) {
    proxy.$message.warning('请先创建测试用户');
    return;
  }
  
  try {
    await sendTestEmail();
    proxy.$message.success('邮件推送API测试成功');
  } catch (error) {
    proxy.$message.error('邮件推送API测试失败');
  }
}

async function testScheduleApi() {
  try {
    await executeScheduledEmail();
    proxy.$message.success('定时任务API测试成功');
    addTestResult('定时任务API测试', true, '定时邮件推送执行成功');
  } catch (error) {
    proxy.$message.error('定时任务API测试失败');
    addTestResult('定时任务API测试', false, error.message);
  }
}

/** 添加测试结果 */
function addTestResult(title, success, message, details = null) {
  testResults.value.unshift({
    title,
    success,
    message,
    details,
    time: new Date().toLocaleString('zh-CN')
  });
}

/** 检查系统状态 */
async function checkSystemStatus() {
  // 检查后端服务
  try {
    await listUserProfile({ pageNum: 1, pageSize: 1 });
    backendStatus.value = '正常';
    databaseStatus.value = '正常';
  } catch (error) {
    backendStatus.value = '异常';
    databaseStatus.value = '异常';
  }

  // 模拟AI和邮件服务状态
  aiStatus.value = 'DeepSeek API';
  emailStatus.value = 'QQ邮箱SMTP';
}

/** 工具函数 */
function sleep(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

onMounted(() => {
  checkSystemStatus();
});
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
}

.result-content {
  padding: 10px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.result-title {
  font-weight: bold;
  color: #303133;
}

.result-message {
  margin: 0;
  color: #606266;
}

.result-details {
  margin-top: 10px;
}

.result-details pre {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  font-size: 12px;
  max-height: 200px;
  overflow-y: auto;
}
</style>