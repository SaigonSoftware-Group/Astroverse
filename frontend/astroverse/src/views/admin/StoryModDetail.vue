<script setup lang="ts">
import { ref, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ArrowLeft } from 'lucide-vue-next';
import { useToast } from '../../components/ui/toast/use-toast';
import { storiesData } from '../../data/storiesData';
import { Button } from '../../components/ui/button';

const route = useRoute();
const router = useRouter();
const toast = useToast();

// Get story ID from route params
const id = computed(() => route.params.id as string);
const story = computed(() => storiesData.find(s => s.id === id.value) || storiesData[0]);

// Form state
const rejectionReason = ref('');
const showRejectionForm = ref(false);

// Event handlers
const handleApprove = () => {
  toast.toast({
    title: "Truyện đã được duyệt",
    description: "Truyện đã được chấp thuận và sẽ được đăng lên hệ thống."
  });
  
  setTimeout(() => {
    router.push('/admin/StoriesMod');
  }, 1500);
};

const handleReject = () => {
  if (!rejectionReason.value) {
    toast.toast({
      title: "Vui lòng nhập lý do từ chối",
      description: "Bạn cần nhập lý do từ chối để giúp tác giả hiểu và cải thiện.",
      variant: "destructive"
    });
    return;
  }
  
  toast.toast({
    title: "Truyện đã bị từ chối",
    description: "Lý do từ chối đã được gửi đến tác giả.",
    variant: "destructive"
  });
  
  setTimeout(() => {
    router.push('/admin/StoriesMod');
  }, 1500);
};
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center gap-2">
      <Button 
        variant="outline" 
        size="icon" 
        @click="router.push('/admin/StoriesMod')"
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
          <label class="block text-sm font-medium text-gray-700 mb-1">Hình đại diện</label>
          <div class="flex items-start space-x-4">
            <img :src="story.coverImage || '../../../public/user.jpg'" alt="Cover" class="w-32 h-44 object-cover rounded-md" /> 
          </div>
        </div>
        
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">Mô tả về truyện</label>
          <textarea 
            :value="story.description"
            disabled
            rows="6"
            class="w-full p-2 border border-gray-300 rounded-md bg-gray-50"
          ></textarea>
        </div>
        
        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Tác giả</label>
            <input 
              type="text" 
              :value="story.author"
              disabled
              class="w-full p-2 border border-gray-300 rounded-md bg-gray-50"
            />
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Tên khác</label>
            <input 
              type="text" 
              :value="story.alternateName || ''"
              disabled
              class="w-full p-2 border border-gray-300 rounded-md bg-gray-50"
            />
          </div>
        </div>
        
        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Thể loại</label>
            <input 
              type="text" 
              :value="story.genre"
              disabled
              class="w-full p-2 border border-gray-300 rounded-md bg-gray-50"
            />
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Tác giả đề xuất</label>
            <input 
              type="text" 
              :value="story.alternateAuthors || ''"
              disabled
              class="w-full p-2 border border-gray-300 rounded-md bg-gray-50"
            />
          </div>
        </div>
        
        <div v-if="showRejectionForm">
          <label class="block text-sm font-medium text-gray-700 mb-1">Lý do từ chối</label>
          <textarea 
            v-model="rejectionReason"
            rows="3"
            placeholder="Nhập lý do từ chối..."
            class="w-full p-2 border border-gray-300 rounded-md"
          ></textarea>
        </div>
        
        <div class="flex justify-end space-x-4">
          <template v-if="!showRejectionForm">
            <button 
              @click="handleApprove"
              class="bg-green-500 hover:bg-green-600 text-white px-6 py-2 rounded-md flex items-center space-x-2"
            >
              <span>Chấp thuận</span>
            </button>
            <button 
              @click="showRejectionForm = true"
              class="bg-red-500 hover:bg-red-600 text-white px-6 py-2 rounded-md flex items-center space-x-2"
            >
              <span>Từ chối</span>
            </button>
          </template>
          <template v-else>
            <button 
              @click="showRejectionForm = false"
              class="bg-gray-500 hover:bg-gray-600 text-white px-4 py-2 rounded-md"
            >
              Hủy
            </button>
            <button 
              @click="handleReject"
              class="bg-red-500 hover:bg-red-600 text-white px-4 py-2 rounded-md"
            >
              Xác nhận từ chối
            </button>
          </template>
        </div>
      </div>
      
      <div class="bg-white rounded-lg shadow p-6">
        <h2 class="text-lg font-semibold mb-4">Tổng số chương hiện có: {{ story.chapters?.length || 2 }} chương</h2>
        <div class="space-y-3 max-h-[500px] overflow-y-auto">
          <div 
            v-for="(chapter, index) in story.chapters" 
            :key="index" 
            class="text-sm hover:bg-gray-50 p-2 rounded"
          >
          <router-link 
              :to="`/admin/StoriesMod/${story.id}/${chapter.id}`" 
              class="flex items-start"
              @click="console.log('Story ID:', story.id, 'Chapter ID:', chapter.id, 'Chapter Title:', chapter.title)"
            >
              <span class="text-orange-500 font-medium whitespace-nowrap mr-2">Chương {{ chapter.id }}: </span>
              <span class="text-gray-800">{{ chapter.title }}</span>
            </router-link>
          </div>
          
          <div v-if="!story.chapters || story.chapters.length === 0" class="text-sm text-gray-500 italic">
            Không có dữ liệu chương
          </div>
        </div>
      </div>
    </div>
  </div>
</template>