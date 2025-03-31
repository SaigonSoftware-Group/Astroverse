<script lang="ts">
import { defineComponent, ref } from 'vue';
import DashboardLayout from '../../components/layout/DashboardLayout.vue';
import { getNovels } from "../../services/contentService";
export default defineComponent({
  name: 'DashboardView',
  components: {
    DashboardLayout
  },
  setup() {
    const recentActivities = ref([1, 2, 3, 4, 5]);
    const recentReports = ref([1, 2, 3, 4, 5]);
    
    return {
      recentActivities,
      recentReports
    };
  },
  data() {
    return {
      novels: [],
    };
  },
  methods: {
    // Define any methods you need here
  },

  mounted() {
    // Fetch data or perform any setup when the component is mounted
    
  },
});
</script>

<template>
  <!-- <DashboardLayout> -->
    <div class="space-y-6 animate-fadeIn">
      <div class="flex flex-col space-y-1">
        <h1 class="text-3xl font-bold tracking-tight">Dashboard</h1>
        <div class="text-gray-500">Tổng quan hoạt động của hệ thống</div>
      </div>
      
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <div class="bg-white rounded-lg shadow p-6 flex flex-col">
          <div class="text-gray-500 mb-2">Tổng số truyện</div>
          <div class="text-2xl font-bold">{{ novels.length }}</div>
          <div class="mt-2 text-sm text-green-600">+2.5% so với tuần trước</div>
        </div>
        
        <div class="bg-white rounded-lg shadow p-6 flex flex-col">
          <div class="text-gray-500 mb-2">Người dùng hoạt động</div>
          <div class="text-2xl font-bold">12,342</div>
          <div class="mt-2 text-sm text-green-600">+5.2% so với tuần trước</div>
        </div>
        
        <div class="bg-white rounded-lg shadow p-6 flex flex-col">
          <div class="text-gray-500 mb-2">Báo cáo chưa xử lý</div>
          <div class="text-2xl font-bold">53</div>
          <div class="mt-2 text-sm text-red-600">+12.3% so với tuần trước</div>
        </div>
        
        <div class="bg-white rounded-lg shadow p-6 flex flex-col">
          <div class="text-gray-500 mb-2">Doanh thu tháng</div>
          <div class="text-2xl font-bold">$15,675</div>
          <div class="mt-2 text-sm text-green-600">+8.1% so với tháng trước</div>
        </div>
      </div>
      
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div class="bg-white rounded-lg shadow p-6">
          <h2 class="text-xl font-semibold mb-4">Hoạt động gần đây</h2>
          <div class="space-y-4">
            <div 
              v-for="(_, index) in recentActivities" 
              :key="index" 
              class="flex items-start space-x-4 border-b border-gray-100 pb-4"
            >
              <img 
                :src="`https://randomuser.me/api/portraits/${index % 2 === 0 ? 'men' : 'women'}/${index + 10}.jpg`" 
                alt="User" 
                class="w-10 h-10 rounded-full"
              />
              <div class="flex-1">
                <div class="flex justify-between">
                  <h3 class="font-medium">Người dùng {{ index + 1 }}</h3>
                  <span class="text-sm text-gray-500">1 giờ trước</span>
                </div>
                <p class="text-gray-600">Đã đăng truyện mới: "Tiêu đề truyện số {{ index + 1 }}"</p>
              </div>
            </div>
          </div>
        </div>
        
        <div class="bg-white rounded-lg shadow p-6">
          <h2 class="text-xl font-semibold mb-4">Báo cáo chưa xử lý mới nhất</h2>
          <div class="space-y-4">
            <div 
              v-for="(_, index) in recentReports" 
              :key="index" 
              class="flex items-start space-x-4 border-b border-gray-100 pb-4"
            >
              <div class="w-10 h-10 bg-red-100 rounded-full flex items-center justify-center">
                <span class="text-red-600 font-medium">{{ index + 1 }}</span>
              </div>
              <div class="flex-1">
                <div class="flex justify-between">
                  <h3 class="font-medium">Báo cáo #{{ index + 100 }}</h3>
                  <span class="text-sm text-gray-500">2 giờ trước</span>
                </div>
                <p class="text-gray-600">Truyện "Tên truyện" - Vi phạm bản quyền</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  <!-- </DashboardLayout> -->
</template>