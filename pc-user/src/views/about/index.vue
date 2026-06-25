<template>
  <div class="about-page">
    <div class="container">
      <div class="back-btn" @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </div>
      
      <div class="about-content">
        <h1 class="page-title">关于我们</h1>
        
        <div class="section">
          <h2 class="section-title">平台介绍</h2>
          <p class="section-text">
            公益众筹与社会救助平台是一个专注于连接爱心人士与需要帮助群体的公益平台。我们致力于通过互联网技术，让每一份善意都能精准传递，让每一个需要帮助的人都能感受到社会的温暖。
          </p>
          <p class="section-text">
            自平台成立以来，我们已成功帮助数以万计的困难群体，筹集善款超过数千万元，得到了社会各界的广泛认可和好评。
          </p>
        </div>
        
        <div class="section">
          <h2 class="section-title">我们的使命</h2>
          <p class="section-text">
            让公益更简单、更透明、更可信，构建一个人人可参与、处处有爱心的美好社会。
          </p>
        </div>
        
        <div class="section">
          <h2 class="section-title">我们的愿景</h2>
          <p class="section-text">
            成为中国最具公信力和影响力的公益平台，让每一份爱心都能创造价值。
          </p>
        </div>
        
        <div class="section">
          <h2 class="section-title">核心价值观</h2>
          <div class="values-grid">
            <div class="value-item">
              <div class="value-icon">💝</div>
              <h3>公益初心</h3>
              <p>始终坚持公益本质，不忘初心</p>
            </div>
            <div class="value-item">
              <div class="value-icon">🔍</div>
              <h3>透明公开</h3>
              <p>所有项目信息公开透明，接受监督</p>
            </div>
            <div class="value-item">
              <div class="value-icon">✅</div>
              <h3>专业可信</h3>
              <p>专业团队审核，确保项目真实可靠</p>
            </div>
            <div class="value-item">
              <div class="value-icon">⚡</div>
              <h3>高效便捷</h3>
              <p>简单操作，快速响应，及时救助</p>
            </div>
          </div>
        </div>
        
        <div class="section">
          <h2 class="section-title">发展历程</h2>
          <div class="timeline">
            <div class="timeline-item">
              <div class="timeline-date">2020年</div>
              <div class="timeline-content">
                <h3>平台成立</h3>
                <p>公益众筹平台正式上线，开始公益之旅</p>
              </div>
            </div>
            <div class="timeline-item">
              <div class="timeline-date">2021年</div>
              <div class="timeline-content">
                <h3>用户突破10万</h3>
                <p>平台注册用户突破10万，累计筹款超千万元</p>
              </div>
            </div>
            <div class="timeline-item">
              <div class="timeline-date">2022年</div>
              <div class="timeline-content">
                <h3>旧物捐赠上线</h3>
                <p>推出旧物捐赠功能，丰富公益形式</p>
              </div>
            </div>
            <div class="timeline-item">
              <div class="timeline-date">2023年</div>
              <div class="timeline-content">
                <h3>AI客服上线</h3>
                <p>引入AI智能客服，提升用户体验</p>
              </div>
            </div>
            <div class="timeline-item">
              <div class="timeline-date">2024年</div>
              <div class="timeline-content">
                <h3>全新升级</h3>
                <p>平台全面升级，推出更多公益功能</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

const router = useRouter()
</script>

<style scoped>
.about-page {
  padding: 40px 0;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #666;
  cursor: pointer;
  margin-bottom: 30px;
  transition: color 0.3s;
}

.back-btn:hover {
  color: #409eff;
}

.about-content {
  background: white;
  padding: 50px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.page-title {
  font-size: 36px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 50px;
  color: #333;
}

.section {
  margin-bottom: 50px;
}

.section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 20px;
  padding-left: 15px;
  border-left: 4px solid #667eea;
}

.section-text {
  font-size: 16px;
  line-height: 1.8;
  color: #666;
  margin-bottom: 15px;
}

.section-text:last-child {
  margin-bottom: 0;
}

.values-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
}

.value-item {
  text-align: center;
  padding: 30px 20px;
  background: #f8f9fa;
  border-radius: 12px;
  transition: all 0.3s;
}

.value-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.value-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.value-item h3 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.value-item p {
  font-size: 14px;
  color: #666;
}

.timeline {
  position: relative;
  padding-left: 30px;
}

.timeline::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 2px;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
}

.timeline-item {
  position: relative;
  margin-bottom: 40px;
}

.timeline-item:last-child {
  margin-bottom: 0;
}

.timeline-item::before {
  content: '';
  position: absolute;
  left: -36px;
  top: 5px;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #667eea;
  border: 3px solid white;
  box-shadow: 0 0 0 3px #667eea;
}

.timeline-date {
  font-size: 20px;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 10px;
}

.timeline-content h3 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
}

.timeline-content p {
  font-size: 14px;
  color: #666;
}
</style>
