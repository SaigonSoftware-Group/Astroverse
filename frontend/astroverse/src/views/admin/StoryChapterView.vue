<script setup lang="ts">
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ArrowLeft } from 'lucide-vue-next';
import { storiesData } from '../../data/storiesData';
import { Button } from '../../components/ui/button';

const route = useRoute();
const router = useRouter();

// Get parameters from route
const id = computed(() => route.params.id as string);
const chapterId = computed(() => route.params.chapterId as string);

// Find story and chapter
const story = computed(() => storiesData.find(s => s.id === id.value));
const chapterIdNum = computed(() => parseInt(chapterId.value || "1"));
const chapter = computed(() => story.value?.chapters?.find(c => c.id === chapterIdNum.value));

// Handle navigation
const goBack = () => {
  router.go(-1);
};
</script>

<template>
  <div v-if="!story || !chapter" class="space-y-6">
    <div class="flex items-center space-x-2">
      <button @click="goBack" class="text-gray-500 hover:text-gray-700">
        <ArrowLeft :size="20" />
      </button>
      <h1 class="text-3xl font-bold tracking-tight">Duyệt Truyện</h1>
    </div>
    <p class="text-red-500">Không tìm thấy chương truyện</p>
  </div>
  
  <div v-else class="space-y-6">
    <div class="flex items-center gap-2">
      <Button 
        variant="outline" 
        size="icon" 
        @click="router.push('/admin/StoriesMod/${story.id}')"
      >
        <ArrowLeft class="h-4 w-4" />
      </Button>
      <h1 class="text-3xl font-bold tracking-tight">Duyệt truyện</h1>
    </div>
    
    <p class="text-gray-500">Thông tin chi tiết của truyện cần duyệt</p>
    
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <div class="lg:col-span-2 bg-white rounded-lg shadow p-6 space-y-6">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">ID truyện</label>
            <input 
              type="text" 
              :value="`#${story.id}`"
              disabled
              class="w-full p-2 border border-gray-300 rounded-md bg-gray-50"
            />
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Tên truyện</label>
            <input 
              type="text" 
              :value="story.title"
              disabled
              class="w-full p-2 border border-gray-300 rounded-md bg-gray-50"
            />
          </div>
        </div>
        
        <div>
          <h3 class="text-xl font-semibold mb-2">Bạn đang đọc thử: Chương {{ chapter.id }}</h3>
          <div class="bg-gray-50 p-4 rounded-md text-gray-800">
            <h4 class="text-lg font-medium text-center mb-4">Chương {{ chapter.id }}: {{ chapter.title }}</h4>
            <div class="prose max-w-none">
              <p 
                v-for="(paragraph, idx) in chapter.content.split('\n\n')" 
                :key="idx" 
                class="mb-4"
              >{{ paragraph }}</p>
            </div>
          </div>
        </div>
        
        <div class="flex justify-end space-x-4">
          <router-link :to="`/admin/StoriesMod/${id}`" class="bg-gray-500 hover:bg-gray-600 text-white px-6 py-2 rounded-md">
            Quay lại
          </router-link>
        </div>
      </div>
      
      <div class="bg-white rounded-lg shadow p-6">
        <h2 class="text-lg font-semibold mb-4">Tổng số chương hiện có: {{ story.chapters?.length || 2 }} chương</h2>
        <div class="space-y-3 max-h-[500px] overflow-y-auto">
          <div 
            v-for="(ch, index) in story.chapters" 
            :key="index" 
            :class="[
              'text-sm p-2 rounded',
              ch.id === chapter.id 
                ? 'bg-blue-50 border-l-4 border-blue-500' 
                : 'hover:bg-gray-50'
            ]"
          >
            <router-link :to="`/admin/StoriesMod/${story.id}/${ch.id}`" class="flex items-start">
              <span :class="[
                'font-medium whitespace-nowrap mr-2',
                ch.id === chapter.id ? 'text-blue-500' : 'text-orange-500'
              ]">
                Chương {{ ch.id }}:
              </span>
              <span :class="ch.id === chapter.id ? 'text-blue-700 font-medium' : 'text-gray-800'">
                {{ ch.title }}
              </span>
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>