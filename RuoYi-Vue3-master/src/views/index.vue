<template>
  <div class="app-container home">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="hero-content">
        <h1 class="main-title">AI学伴</h1>
        <p class="subtitle">AI Companion Platform</p>
        <div class="version-tag">
          <span>Version {{ version }}</span>
        </div>
      </div>
    </div>

    <!-- 系统介绍（卡片区域） -->
    <div class="card-container">
      <el-row :gutter="30" class="content-row" justify="center">
        <el-col :xs="24" :lg="12">
          <div class="intro-card">
            <!-- 系统简介卡内容 -->
            <div class="card-header">
              <h2>系统简介</h2>
            </div>
            <div class="card-content">
              <p class="intro-text">
                AI学伴立志于陪伴每一位学习者的成长之路，通过智能监督和个性化服务，
                与用户共同进步。我们致力于打造一个温暖而高效的学习环境，让每个人都能找到属于自己的学习节奏。
              </p>
              <div class="features">
                <div class="feature-item">
                  <span>陪伴成长</span>
                </div>
                <div class="feature-item">
                  <span>智能监督</span>
                </div>
                <div class="feature-item">
                  <span>个性化服务</span>
                </div>
                <div class="feature-item">
                  <span>共同进步</span>
                </div>
              </div>
            </div>
          </div>
        </el-col>

        <el-col :xs="24" :lg="12">
          <div class="tech-card">
            <!-- 技术架构卡内容 -->
            <div class="card-header">
              <h2>技术架构</h2>
            </div>
            <div class="card-content">
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="tech-stack">
                    <h4>后端技术</h4>
                    <ul class="tech-list">
                      <li>Spring Boot</li>
                      <li>Spring Security</li>
                      <li>MyBatis Plus</li>
                      <li>JWT Token</li>
                      <li>Redis</li>
                      <li>MySQL</li>
                    </ul>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="tech-stack">
                    <h4>前端技术</h4>
                    <ul class="tech-list">
                      <li>Vue 3.x</li>
                      <li>Element Plus</li>
                      <li>Vue Router</li>
                      <li>Pinia</li>
                      <li>Axios</li>
                      <li>Vite</li>
                    </ul>
                  </div>
                </el-col>
              </el-row>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup name="Index">
import { ref } from 'vue'; // 补充导入ref（原代码遗漏）
const version = ref('1.0.0')
</script>

<style scoped lang="scss">
.home {
  min-height: 100vh;
  background: #f5f6fa;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;

  // 欢迎区域
  .welcome-section {
    background:#f5f6fa;
    padding: 60px 0;
    text-align: center;
    color: #000000;
    position: relative;
    // 增加欢迎区底部高度，确保被卡片覆盖的部分有足够高度
    min-height: 300px;
    display: flex;
    align-items: center;
    justify-content: center;

    .hero-content {
      position: relative;
      z-index: 1;
    }

    // 其他样式保持不变...
    .main-title {
      font-size: 2.8rem;
      font-weight: 300;
      margin: 0 0 12px 0;
      letter-spacing: -0.5px;
    }

    .subtitle {
      font-size: 1.1rem;
      opacity: 0.85;
      margin: 0 0 35px 0;
      font-weight: 300;
      color: #5b6a75;
    }

    .version-tag {
      display: inline-block;
      background: rgba(255, 255, 255, 0.1);
      padding: 6px 16px;
      border-radius: 20px;
      font-size: 13px;
      font-weight: 400;
      border: 1px solid rgba(255, 255, 255, 0.2);
    }
  }

  // 卡片容器（核心修改：控制悬浮效果）
  .card-container {
    // 向上悬浮30px，与欢迎区重叠
    margin-top: -30px;
    // 水平居中
    width: 100%;
    max-width: 1200px;
    margin-left: auto;
    margin-right: auto;
    // 左右留白，避免卡片贴边
    padding: 0 30px;
    // 确保卡片在欢迎区上方
    position: relative;
    z-index: 2;
  }

  // 卡片样式（增强悬浮视觉感）
  .intro-card,
  .tech-card {
    background: white;
    border-radius: 8px;
    // 增强阴影，强化悬浮感
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
    padding: 30px;
    height: 100%;
    // 增加悬浮过渡动画
    transition: transform 0.3s ease, box-shadow 0.3s ease;

    &:hover {
      // 鼠标悬停时轻微上浮，强化交互感
      transform: translateY(-5px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
    }

    // 其他样式保持不变...
    .card-header {
      margin-bottom: 24px;
      padding-bottom: 12px;
      border-bottom: 1px solid #ebeef5;

      h2 {
        font-size: 1.5rem;
        color: #304156;
        margin: 0;
        font-weight: 500;
      }
    }

    .card-content {
      .intro-text {
        font-size: 15px;
        line-height: 1.7;
        color: #606266;
        margin-bottom: 24px;
      }

      .features {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 12px;

        .feature-item {
          padding: 12px 16px;
          background: #f8f9fa;
          border-radius: 6px;
          text-align: center;
          transition: all 0.2s ease;

          &:hover {
            background: #e9ecef;
          }

          span {
            font-size: 14px;
            font-weight: 400;
            color: #304156;
          }
        }
      }
    }
  }

  // 技术栈样式保持不变...
  .tech-stack {
    h4 {
      font-size: 1rem;
      color: #304156;
      margin: 0 0 16px 0;
      font-weight: 500;
      padding-bottom: 8px;
      border-bottom: 1px solid #f0f0f0;
    }

    .tech-list {
      list-style: none;
      padding: 0;
      margin: 0;

      li {
        padding: 8px 0;
        font-size: 14px;
        color: #606266;
        transition: color 0.2s ease;

        &:hover {
          color: #304156;
        }

        &:not(:last-child) {
          border-bottom: 1px solid #f8f9fa;
        }
      }
    }
  }

  // 响应式调整（适配小屏幕）
  @media (max-width: 768px) {
    .welcome-section {
      padding: 50px 20px;
      min-height: 250px;

      .main-title {
        font-size: 2.2rem;
      }

      .subtitle {
        font-size: 1rem;
      }
    }

    .card-container {
      margin-top: -20px; // 小屏幕减少悬浮距离，避免卡片覆盖标题
      padding: 0 15px;
    }

    .intro-card,
    .tech-card {
      padding: 24px 20px;
      margin-bottom: 20px;
    }

    .features {
      grid-template-columns: 1fr !important;
    }
  }

  @media (max-width: 480px) {
    .welcome-section {
      padding: 40px 15px;
      min-height: 200px;

      .main-title {
        font-size: 1.8rem;
      }
    }

    .intro-card,
    .tech-card {
      padding: 20px 16px;
    }
  }
}
</style>
