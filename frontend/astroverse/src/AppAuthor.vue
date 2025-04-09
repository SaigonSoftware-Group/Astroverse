<script setup>
import AuthorLayout from './components/layout/AuthorLayout.vue';
import { Toaster } from './components/ui/toast';
</script>

<template>
  <div>
    <AuthorLayout>
      <router-view />
    </AuthorLayout>
    <Toaster />
  </div>
</template>

<!-- <template>
  <router-view />
</template>

<style scoped>
</style> -->
