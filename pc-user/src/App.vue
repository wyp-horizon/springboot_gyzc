<template>
  <Layout />
  <AIChat />
</template>

<script setup>
import Layout from '@/views/layout/index.vue'
import AIChat from '@/components/AIChat.vue'
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  font-family: 'Microsoft YaHei', sans-serif;
}
</style>
