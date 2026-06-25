<template>
  <div class="config-page">
    <el-card>
      <template #header>
        <span>系统配置</span>
      </template>
      <el-form :model="configForm" label-width="150px">
        <el-divider content-position="left">基础配置</el-divider>
        <el-form-item label="平台名称">
          <el-input v-model="configForm.platformName" placeholder="请输入平台名称" />
        </el-form-item>
        <el-form-item label="备案号">
          <el-input v-model="configForm.icp" placeholder="请输入备案号" />
        </el-form-item>
        <el-form-item label="客服电话">
          <el-input v-model="configForm.servicePhone" placeholder="请输入客服电话" />
        </el-form-item>
        <el-divider content-position="left">财务配置</el-divider>
        <el-form-item label="提现手续费率">
          <el-input-number v-model="configForm.withdrawFeeRate" :min="0" :max="1" :step="0.01" />
          <span style="margin-left: 10px; color: #999;">（例如：0.01 表示 1%）</span>
        </el-form-item>
        <el-form-item label="最低提现金额">
          <el-input-number v-model="configForm.minWithdrawAmount" :min="0" />
          <span style="margin-left: 10px; color: #999;">元</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存配置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'

const configForm = reactive({
  platformName: '公益众筹与社会救助平台',
  icp: '',
  servicePhone: '400-123-4567',
  withdrawFeeRate: 0.01,
  minWithdrawAmount: 100
})

const handleSave = () => {
  ElMessage.success('配置保存成功')
}
</script>
