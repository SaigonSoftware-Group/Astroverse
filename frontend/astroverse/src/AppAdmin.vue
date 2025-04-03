<script setup lang="ts">
import DashboardLayout from './components/layout/DashboardLayout.vue';
import Toaster from './components/ui/toast/Toaster.vue';
</script>

<template>
  <DashboardLayout>
    <router-view />
    <Toaster />
  </DashboardLayout>
</template>
