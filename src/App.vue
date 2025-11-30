<script setup lang="ts">
import { RouterView } from 'vue-router'
import { Toaster } from 'vue-sonner'
import Navbar from '@/components/layout/VNavbar.vue'
</script>

<template>
  <div class="app-container w-screen h-screen">
    <Toaster position="top-right" :duration="3000" richColors />
    <Navbar />
    <main class="content">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.content {
  flex: 1;
  padding-top: 60px;
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
}
</style>