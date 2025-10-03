<template>
  <div class="app-container">
    <!-- 主标题区域 -->
    <div class="main-header">
      <h1 class="main-title">学生用户管理</h1>
      <p class="introduce">管理所有使用学习椅子App的学生用户，查看详情和学习状态</p>
    </div>

    <!-- 搜索栏 -->
    <div class="search-section">
      <div class="search-container">
        <div class="search-input-wrapper">
          <el-icon class="search-icon"><Search /></el-icon>
          <input
              v-model="searchText"
              type="text"
              placeholder="搜索学生姓名、学号或专业..."
              class="search-input"
              @keyup.enter="handleSearch"
          />
          <button
              v-if="searchText"
              @click="handleReset"
              class="clear-button"
           >
            <el-icon><Close /></el-icon>
          </button>
        </div>
       <el-button class="reset-button" @click="handleReset">
        重置
      </el-button>
    </div>
    </div>

    <!-- 数据统计卡片 -->
    <div class="data-show">
      <div class="data-show-item" v-for="(item, index) in statsData" :key="index">
        <div class="stat-icon">
          <el-icon :size="24"><component :is="item.icon" /></el-icon>
        </div>
        <div class="stat-content">
          <h3>{{ item.title }}</h3>
          <p class="stat-value">{{ item.value }}</p>
          <span class="stat-trend" :class="item.trend">{{ item.change }}</span>
        </div>
      </div>
    </div>

    <!-- 操作栏 -->
    <div class="action-bar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增学生
      </el-button>
      <el-button @click="handleExport">
        <el-icon><Download /></el-icon>
        导出数据
      </el-button>
      <el-button @click="handleBatchDelete" :disabled="selectedRows.length === 0">
        <el-icon><Delete /></el-icon>
        批量删除
      </el-button>
    </div>

    <!-- 学生表格 -->
    <div class="table-container">
      <el-table
          :data="filteredStudentData"
          style="width: 100%"
          class="student-table"
          @selection-change="handleSelectionChange"
          stripe
          border
      >
        <el-table-column type="selection" width="55" />

        <el-table-column prop="id" label="学号" width="120" sortable>
          <template #default="{ row }">
            <span class="student-id">{{ row.id }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="name" label="姓名" width="120">
          <template #default="{ row }">
            <div class="student-info">
              <el-avatar :size="32" :src="row.avatar" />
              <span class="student-name">{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="major" label="专业" width="180" />

        <el-table-column prop="class" label="班级" width="120" />

        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag
                :type="getStatusType(row.status)"
                size="small"
                class="status-tag"
            >
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="studyTime" label="学习时长" width="120" sortable>
          <template #default="{ row }">
            <span class="study-time">{{ row.studyTime }}h</span>
          </template>
        </el-table-column>

        <el-table-column prop="lastLogin" label="最后登录" width="180" sortable />

        <el-table-column prop="registerDate" label="注册日期" width="120" sortable />

        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
                type="primary"
                size="small"
                text
                @click="handleView(row)"
            >
              查看
            </el-button>
            <el-button
                type="primary"
                size="small"
                text
                @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
                type="danger"
                size="small"
                text
                @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="totalStudents"
            layout="total, sizes, prev, pager, next, jumper"
            class="pagination"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Plus,
  Download,
  Delete,
  User,
  UserFilled,
  Timer,
  Warning
} from '@element-plus/icons-vue'

// 响应式数据
const searchText = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const selectedRows = ref([])

// 统计数据
const statsData = ref([
  {
    title: '总用户数',
    value: '1,247',
    change: '+12%',
    trend: 'up',
    icon: User
  },
  {
    title: '活跃用户',
    value: '856',
    change: '+8.5%',
    trend: 'up',
    icon: UserFilled
  },
  {
    title: '本周学习时长',
    value: '2,340h',
    change: '+15.3%',
    trend: 'up',
    icon: Timer
  },
  {
    title: '待审核用户',
    value: '23',
    change: '-5',
    trend: 'down',
    icon: Warning
  }
])

// 学生数据
const studentData = ref([
  {
    id: 'ST001',
    name: '张三',
    major: '计算机科学与技术',
    class: '计科21-1',
    status: 'active',
    studyTime: 45.5,
    lastLogin: '2024-01-20 14:30',
    registerDate: '2023-09-01',
    avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
  },
  {
    id: 'ST002',
    name: '李四',
    major: '软件工程',
    class: '软工21-2',
    status: 'inactive',
    studyTime: 32.8,
    lastLogin: '2024-01-18 09:15',
    registerDate: '2023-09-01',
    avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
  },
  {
    id: 'ST003',
    name: '王五',
    major: '数据科学与大数据技术',
    class: '数科21-1',
    status: 'pending',
    studyTime: 67.2,
    lastLogin: '2024-01-19 16:45',
    registerDate: '2023-09-02',
    avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
  },
  {
    id: 'ST004',
    name: '赵六',
    major: '人工智能',
    class: 'AI21-1',
    status: 'active',
    studyTime: 58.9,
    lastLogin: '2024-01-20 11:20',
    registerDate: '2023-09-03',
    avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
  },
  {
    id: 'ST005',
    name: '钱七',
    major: '网络工程',
    class: '网工21-1',
    status: 'active',
    studyTime: 29.4,
    lastLogin: '2024-01-20 08:30',
    registerDate: '2023-09-04',
    avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
  }
])

// 计算属性
const filteredStudentData = computed(() => {
  if (!searchText.value) return studentData.value

  return studentData.value.filter(student =>
      student.name.includes(searchText.value) ||
      student.id.includes(searchText.value) ||
      student.major.includes(searchText.value)
  )
})

const totalStudents = computed(() => filteredStudentData.value.length)

// 方法
const getStatusType = (status) => {
  const statusMap = {
    'active': 'success',
    'inactive': 'info',
    'pending': 'warning'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    'active': '活跃',
    'inactive': '未活跃',
    'pending': '待审核'
  }
  return statusMap[status] || '未知'
}

const handleSearch = () => {
  ElMessage.success('搜索完成')
}

const handleReset = () => {
  searchText.value = ''
  ElMessage.info('已重置搜索条件')
}

const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

const handleAdd = () => {
  ElMessage.info('新增学生功能')
}

const handleExport = () => {
  ElMessage.success('数据导出中...')
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(
        `确定要删除选中的 ${selectedRows.value.length} 个学生吗？`,
        '批量删除确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        }
    )
    ElMessage.success('删除成功')
  } catch {
    ElMessage.info('已取消删除')
  }
}

const handleView = (row) => {
  ElMessage.info(`查看学生: ${row.name}`)
}

const handleEdit = (row) => {
  ElMessage.info(`编辑学生: ${row.name}`)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除学生 "${row.name}" 吗？`,
        '删除确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        }
    )
    ElMessage.success('删除成功')
  } catch {
    ElMessage.info('已取消删除')
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (page) => {
  currentPage.value = page
}

onMounted(() => {
  // 组件挂载时的初始化操作
  console.log('学生用户管理系统已加载')
})
</script>

<style scoped>
.app-container {
  padding: 24px;
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  min-height: 100vh;
}

.main-header {
  margin-bottom: 32px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.main-title {
  font-size: 28px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 8px 0;
  letter-spacing: -0.02em;
}

.introduce {
  font-size: 16px;
  color: #666666;
  margin: 0;
  line-height: 1.5;
}

.search-section {
  margin-bottom: 32px;
}

.search-container {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #fafafa 0%, #ffffff 100%);
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02);
}

.search-input-wrapper {
  position: relative;
  flex: 1;
  max-width: 600px;
}

.search-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #999999;
  font-size: 18px;
  z-index: 1;
}

.search-input {
  width: 100%;
  height: 48px;
  padding: 0 48px 0 48px;
  border: 2px solid #e8e8e8;
  border-radius: 24px;
  font-size: 16px;
  color: #333333;
  background-color: #ffffff;
  transition: all 0.3s ease;
  outline: none;
}

.search-input::placeholder {
  color: #999999;
  font-size: 15px;
}

.search-input:focus {
  border-color: #1a1a1a;
  box-shadow: 0 0 0 4px rgba(26, 26, 26, 0.08);
  background-color: #ffffff;
}

.clear-button {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: #999999;
  cursor: pointer;
  padding: 4px;
  border-radius: 50%;
  transition: all 0.2s ease;
}

.clear-button:hover {
  background-color: #f5f5f5;
  color: #666666;
}

.reset-button {
  border: 1px solid #d0d0d0;
  border-radius: 6px;
  padding: 8px 20px;
  color: #666666;
}

.reset-button:hover {
  border-color: #1a1a1a;
  color: #1a1a1a;
}

.data-show {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.data-show-item {
  display: flex;
  align-items: center;
  padding: 24px;
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.data-show-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(180deg, #dad8d8 0%, #666666 100%);
}

.data-show-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
  border-color: #e0e0e0;
}

.stat-icon {
  margin-right: 16px;
  padding: 12px;
  background-color: #f5f5f5;
  border-radius: 10px;
  color: #1a1a1a;
}

.stat-content h3 {
  font-size: 14px;
  font-weight: 500;
  color: #666666;
  margin: 0 0 8px 0;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 4px 0;
  line-height: 1;
}

.stat-trend {
  font-size: 12px;
  font-weight: 500;
  padding: 2px 6px;
  border-radius: 4px;
}

.stat-trend.up {
  color: #27ae60;
  background-color: rgba(39, 174, 96, 0.1);
}

.stat-trend.down {
  color: #e74c3c;
  background-color: rgba(231, 76, 60, 0.1);
}

.action-bar {
  display: flex;
  justify-content: flex-start;
  gap: 12px;
  margin-bottom: 20px;
}

.action-bar .el-button {
  border-radius: 6px;
  font-weight: 500;
  padding: 8px 16px;
}

.action-bar .el-button--primary {
  background-color: #1a1a1a;
  border-color: #1a1a1a;
}

.action-bar .el-button--primary:hover {
  background-color: #333333;
  border-color: #333333;
}

.table-container {
  background-color: #ffffff;
  border-radius: 8px;
  overflow: hidden;
}

:deep(.student-table) {
  border: 1px solid #f0f0f0;
}

:deep(.student-table .el-table__header) {
  background-color: #fafafa;
}

:deep(.student-table .el-table__header th) {
  background-color: #fafafa;
  color: #1a1a1a;
  font-weight: 600;
  border-bottom: 2px solid #f0f0f0;
  padding: 16px 0;
}

:deep(.student-table .el-table__body tr:hover) {
  background-color: #fafafa;
}

:deep(.student-table .el-table__body td) {
  padding: 16px 0;
  border-bottom: 1px solid #f5f5f5;
}

.student-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.student-name {
  font-weight: 500;
  color: #1a1a1a;
}

.student-id {
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  color: #666666;
  font-size: 13px;
}

.status-tag {
  border: none;
  font-weight: 500;
  border-radius: 4px;
}

.study-time {
  font-weight: 600;
  color: #1a1a1a;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 32px;
  padding: 20px 0;
}

:deep(.pagination .el-pagination__total),
:deep(.pagination .el-pagination__jump) {
  color: #666666;
}

:deep(.pagination .el-pager li) {
  border-radius: 6px;
  margin: 0 2px;
  color: #666666;
}

:deep(.pagination .el-pager li.is-active) {
  background-color: #1a1a1a;
  color: #ffffff;
}

:deep(.pagination .el-pagination__prev),
:deep(.pagination .el-pagination__next) {
  border-radius: 6px;
  color: #666666;
}

:deep(.pagination .el-pagination__prev:hover),
:deep(.pagination .el-pagination__next:hover) {
  color: #1a1a1a;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .data-show {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .app-container {
    padding: 16px;
  }

  .main-title {
    font-size: 24px;
  }

  .search-box {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .search-input {
    width: 100%;
  }

  .data-show {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .data-show-item {
    padding: 20px;
  }

  .action-bar {
    flex-wrap: wrap;
  }
}

@media (max-width: 480px) {
  .stat-value {
    font-size: 24px;
  }

  .stat-content h3 {
    font-size: 12px;
  }
}
</style>