<template>
  <n-config-provider :theme-overrides="{
    Notification: {
      colorSuccess: '#f6ffed',
      colorError: '#fff1f0',
      colorPrimary: '#e6f7ff',
      colorInfo: '#e6f7ff',
      borderRadius: '12px',

      margin: '0',
    }
  }">
    <n-notification-provider placement="top-right">
      <router-view />
    </n-notification-provider>
  </n-config-provider>
</template>

<script setup>
import { NNotificationProvider } from 'naive-ui'
</script>

<style scoped>
</style>
