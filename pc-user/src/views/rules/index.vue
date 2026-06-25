<template>
  <div class="rules-page">
    <div class="container">
      <div class="back-btn" @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </div>
      
      <div class="rules-content">
        <h1 class="page-title">平台规则</h1>
        
        <el-tabs v-model="activeTab">
          <el-tab-pane label="用户协议" name="agreement">
            <div class="rule-section">
              <h2 class="rule-title">一、总则</h2>
              <p>1.1 欢迎您使用公益众筹与社会救助平台（以下简称"本平台"）。在使用本平台服务前，请您仔细阅读本用户协议。</p>
              <p>1.2 您在使用本平台服务过程中，如不同意本协议的任何内容，请立即停止使用本平台服务。</p>
              <p>1.3 本平台有权根据需要修改本协议，修改后的协议一经公布即代替原协议。</p>
              
              <h2 class="rule-title">二、用户注册</h2>
              <p>2.1 用户在使用本平台服务前，需要注册并登录账号。</p>
              <p>2.2 用户应提供真实、准确、完整的个人信息。</p>
              <p>2.3 用户账号的所有权归本平台所有，用户仅享有使用权。</p>
              <p>2.4 用户应妥善保管账号和密码，因保管不善造成的损失由用户自行承担。</p>
              
              <h2 class="rule-title">三、用户行为规范</h2>
              <p>3.1 用户在使用本平台服务时，应遵守相关法律法规。</p>
              <p>3.2 禁止发布虚假信息、违法信息或侵犯他人权益的信息。</p>
              <p>3.3 禁止利用本平台从事任何非法活动。</p>
              <p>3.4 禁止恶意攻击、诋毁其他用户或本平台。</p>
              
              <h2 class="rule-title">四、知识产权</h2>
              <p>4.1 本平台的所有内容（包括但不限于文字、图片、软件等）的知识产权归本平台所有。</p>
              <p>4.2 未经本平台书面许可，用户不得复制、传播、展示本平台内容。</p>
              
              <h2 class="rule-title">五、免责声明</h2>
              <p>5.1 本平台不对用户发布的信息的真实性、准确性承担保证责任。</p>
              <p>5.2 因不可抗力导致的服务中断，本平台不承担责任。</p>
              <p>5.3 用户使用本平台服务所产生的一切风险由用户自行承担。</p>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="众筹规则" name="crowdfunding">
            <div class="rule-section">
              <h2 class="rule-title">一、项目发起</h2>
              <p>1.1 发起人应确保所发起项目的真实性、合法性。</p>
              <p>1.2 发起人应提供完整、准确的项目信息。</p>
              <p>1.3 项目需经本平台审核通过后方可上线。</p>
              <p>1.4 发起人应按照项目描述使用筹集的资金。</p>
              
              <h2 class="rule-title">二、项目审核</h2>
              <p>2.1 本平台对所有发起的项目进行审核。</p>
              <p>2.2 审核内容包括但不限于：项目真实性、发起人资质、资金用途等。</p>
              <p>2.3 本平台有权拒绝不符合要求的项目。</p>
              <p>2.4 审核周期一般为1-3个工作日。</p>
              
              <h2 class="rule-title">三、捐款说明</h2>
              <p>3.1 捐款人应确保捐款资金来源合法。</p>
              <p>3.2 捐款一旦支付成功，原则上不予退还。</p>
              <p>3.3 捐款人可以选择匿名捐款。</p>
              <p>3.4 本平台将依法为捐款人提供捐赠凭证。</p>
              
              <h2 class="rule-title">四、资金管理</h2>
              <p>4.1 筹集的资金由本平台托管。</p>
              <p>4.2 项目成功后，资金按约定拨付给发起人。</p>
              <p>4.3 项目失败的，资金原路退回捐款人。</p>
              <p>4.4 本平台对资金使用情况进行监督。</p>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="旧物捐赠" name="donation">
            <div class="rule-section">
              <h2 class="rule-title">一、捐赠物品要求</h2>
              <p>1.1 捐赠物品应是干净、完好、可正常使用的。</p>
              <p>1.2 禁止捐赠易燃易爆、有毒有害等违禁物品。</p>
              <p>1.3 食品、药品等特殊物品需在保质期内。</p>
              <p>1.4 建议捐赠：衣物、书籍、文具、生活用品等。</p>
              
              <h2 class="rule-title">二、捐赠流程</h2>
              <p>2.1 在平台选择需要捐赠的项目。</p>
              <p>2.2 填写捐赠物品信息和联系方式。</p>
              <p>2.3 按照地址寄送物品或预约上门取件。</p>
              <p>2.4 确认物品送达后，完成捐赠。</p>
              
              <h2 class="rule-title">三、物流说明</h2>
              <p>3.1 捐赠物品的物流费用一般由捐赠人承担。</p>
              <p>3.2 部分项目可能提供物流补贴。</p>
              <p>3.3 建议保留物流单号以便查询。</p>
              <p>3.4 物品在运输过程中的风险由捐赠人承担。</p>
              
              <h2 class="rule-title">四、捐赠确认</h2>
              <p>4.1 受赠方收到物品后会进行确认。</p>
              <p>4.2 捐赠人可以在个人中心查看捐赠状态。</p>
              <p>4.3 捐赠完成后，平台会公示捐赠信息。</p>
              <p>4.4 捐赠人可以获得捐赠证书。</p>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="隐私政策" name="privacy">
            <div class="rule-section">
              <h2 class="rule-title">一、信息收集</h2>
              <p>1.1 我们收集您主动提供的个人信息，如姓名、手机号、邮箱等。</p>
              <p>1.2 我们会自动收集一些技术信息，如IP地址、浏览器类型等。</p>
              <p>1.3 我们仅收集提供服务所必需的信息。</p>
              
              <h2 class="rule-title">二、信息使用</h2>
              <p>2.1 我们使用收集的信息来提供、维护和改进我们的服务。</p>
              <p>2.2 我们使用信息来处理您的交易和请求。</p>
              <p>2.3 我们使用信息来向您发送服务相关的通知。</p>
              <p>2.4 未经您的同意，我们不会将您的个人信息用于其他目的。</p>
              
              <h2 class="rule-title">三、信息保护</h2>
              <p>3.1 我们采用业界标准的安全技术来保护您的信息。</p>
              <p>3.2 我们对敏感信息进行加密存储。</p>
              <p>3.3 我们限制员工对您个人信息的访问权限。</p>
              <p>3.4 尽管我们采取了安全措施，但不能保证100%的安全。</p>
              
              <h2 class="rule-title">四、信息共享</h2>
              <p>4.1 我们不会向第三方出售或出租您的个人信息。</p>
              <p>4.2 在法律法规要求的情况下，我们可能会披露您的信息。</p>
              <p>4.3 为完成交易，我们可能与合作方共享必要信息。</p>
              <p>4.4 共享信息前，我们会确保合作方有适当的保密措施。</p>
              
              <h2 class="rule-title">五、您的权利</h2>
              <p>5.1 您可以访问和更新您的个人信息。</p>
              <p>5.2 您可以删除您的账号和相关信息。</p>
              <p>5.3 您可以选择是否接收营销信息。</p>
              <p>5.4 如对隐私政策有疑问，请联系我们。</p>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

const router = useRouter()
const activeTab = ref('agreement')
</script>

<style scoped>
.rules-page {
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

.rules-content {
  background: white;
  padding: 50px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.page-title {
  font-size: 36px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.rule-section {
  padding: 20px 0;
}

.rule-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin: 30px 0 15px;
}

.rule-section p {
  font-size: 15px;
  line-height: 1.8;
  color: #666;
  margin-bottom: 10px;
  padding-left: 20px;
  position: relative;
}

.rule-section p::before {
  content: '';
  position: absolute;
  left: 5px;
  top: 8px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #667eea;
}
</style>
