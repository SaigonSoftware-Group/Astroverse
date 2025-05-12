<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRoute } from 'vue-router';
import { 
  UserCircle, 
  BarChart2, 
  BookOpen, 
  Ticket, 
  MessageSquare, 
  Bell, 
  Settings, 
  Shield, 
  Copyright, 
  HelpCircle, 
  Pen, 
  Wallet, 
  Star, 
  Heart,
  Menu, 
  PencilLine,
} from 'lucide-vue-next';
import { Toaster } from '../ui/toast';

interface SidebarItem {
  icon: any;
  label: string;
  path: string;
  category?: string;
}

const sidebarOpen = ref(false);
const isMobile = ref(false);

// Check if mobile on mount and window resize
const checkIsMobile = () => {
  isMobile.value = window.innerWidth < 768;
};

onMounted(() => {
  checkIsMobile();
  window.addEventListener('resize', checkIsMobile);
});

onUnmounted(() => {
  window.removeEventListener('resize', checkIsMobile);
});

const toggleSidebar = () => {
  sidebarOpen.value = !sidebarOpen.value;
};

const route = useRoute();

// Define sidebar items
const sidebarItems: SidebarItem[] = [
  // Author Dashboard
  { icon: UserCircle, label: 'Trang Tác Giả', path: '/author/Dashboard', category: 'dashboard' },
  { icon: Pen, label: 'Quản Lý Tác Phẩm', path: '/author/NovelsManagement', category: 'dashboard' },
  { icon: BarChart2, label: 'Thống Kê Đọc Giả', path: '/author/Statistics', category: 'dashboard' },
  { icon: Star, label: 'Đánh Giá', path: '/author/Ratings', category: 'dashboard' },
  { icon: Heart, label: 'Lượt Thích', path: '/author/Likes', category: 'dashboard' },
  { icon: PencilLine, label: 'Viết truyện', path: '/author/stories', category: 'dashboard' },
  
  // Financial
  { icon: Wallet, label: 'Thu Nhập & Thanh Toán', path: '/author/Earnings', category: 'financial' },
  { icon: Ticket, label: 'Mã Khuyến Mãi', path: '/author/Vouchers', category: 'financial' },
  
  // Communication
  { icon: MessageSquare, label: 'Tin Nhắn', path: '/author/Messages', category: 'communication' },
  { icon: Bell, label: 'Thông Báo', path: '/author/Notifications', category: 'communication' },
  
  // System & Support
  { icon: Settings, label: 'Cài Đặt Tài Khoản', path: '/author/Settings', category: 'system' },
  { icon: Shield, label: 'Điều Khoản Dịch Vụ', path: '/author/Terms', category: 'system' },
  { icon: Shield, label: 'Chính Sách Bảo Mật', path: '/author/Privacy', category: 'system' },
  { icon: Copyright, label: 'Bản Quyền', path: '/author/Copyright', category: 'system' },
  { icon: HelpCircle, label: 'Trợ Giúp', path: '/author/Help', category: 'system' },
];

// Group sidebar items by category
const categories = computed(() => ({
  dashboard: sidebarItems.filter(item => item.category === 'dashboard'),
  financial: sidebarItems.filter(item => item.category === 'financial'),
  communication: sidebarItems.filter(item => item.category === 'communication'),
  system: sidebarItems.filter(item => item.category === 'system')
}));

// Check if a route is active
const isActive = (path: string) => route.path === path || route.path.startsWith(path);
</script>

<template>
  <div class="flex h-screen bg-gray-50">
    <!-- Sidebar - Persistent -->
    <div 
      :class="[
        'fixed left-0 top-0 h-screen bg-white border-r border-gray-200 transition-all duration-300 z-40',
        sidebarOpen || !isMobile ? 'w-64 translate-x-0' : 'w-64 -translate-x-full'
      ]"
    >
      <div class="p-4">
        <div class="flex items-center mb-6">
          <router-link to="/">
          <img src="https://i.pinimg.com/736x/af/d1/e6/afd1e65cacca8822d1f857d5182b3aed.jpg" alt="AstroVerse Logo"
            class="cursor-pointer" />
          </router-link>
        </div>
        
        <div class="space-y-6">
          <!-- Dashboard Section -->
          <div>
            <h3 class="text-xs uppercase text-gray-500 font-medium mb-2 px-2">Dashboard</h3>
            <div class="space-y-1">
              <router-link 
                v-for="(item, index) in categories.dashboard" 
                :key="index" 
                :to="item.path"
                :class="[
                  'flex items-center p-2 rounded-lg cursor-pointer hover:bg-gray-100 transition-colors',
                  isActive(item.path) ? 'bg-blue-50 text-blue-600' : ''
                ]"
              >
                <component :is="item.icon" class="h-5 w-5" />
                <span class="ml-3 text-sm font-medium">{{ item.label }}</span>
              </router-link>
            </div>
          </div>
          
          <!-- Financial Section -->
          <div>
            <h3 class="text-xs uppercase text-gray-500 font-medium mb-2 px-2">Tài Chính</h3>
            <div class="space-y-1">
              <router-link 
                v-for="(item, index) in categories.financial" 
                :key="index" 
                :to="item.path"
                :class="[
                  'flex items-center p-2 rounded-lg cursor-pointer hover:bg-gray-100 transition-colors',
                  isActive(item.path) ? 'bg-blue-50 text-blue-600' : ''
                ]"
              >
                <component :is="item.icon" class="h-5 w-5" />
                <span class="ml-3 text-sm font-medium">{{ item.label }}</span>
              </router-link>
            </div>
          </div>
          
          <!-- Communication Section -->
          <div>
            <h3 class="text-xs uppercase text-gray-500 font-medium mb-2 px-2">Liên Lạc</h3>
            <div class="space-y-1">
              <router-link 
                v-for="(item, index) in categories.communication" 
                :key="index" 
                :to="item.path"
                :class="[
                  'flex items-center p-2 rounded-lg cursor-pointer hover:bg-gray-100 transition-colors',
                  isActive(item.path) ? 'bg-blue-50 text-blue-600' : ''
                ]"
              >
                <component :is="item.icon" class="h-5 w-5" />
                <span class="ml-3 text-sm font-medium">{{ item.label }}</span>
              </router-link>
            </div>
          </div>
          
          <!-- System Section -->
          <div>
            <h3 class="text-xs uppercase text-gray-500 font-medium mb-2 px-2">Hệ Thống</h3>
            <div class="space-y-1">
              <router-link 
                v-for="(item, index) in categories.system" 
                :key="index" 
                :to="item.path"
                :class="[
                  'flex items-center p-2 rounded-lg cursor-pointer hover:bg-gray-100 transition-colors',
                  isActive(item.path) ? 'bg-blue-50 text-blue-600' : ''
                ]"
              >
                <component :is="item.icon" class="h-5 w-5" />
                <span class="ml-3 text-sm font-medium">{{ item.label }}</span>
              </router-link>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Main content -->
    <div class="flex-1 flex flex-col min-h-screen overflow-hidden">
      <!-- Header with hamburger menu -->
      <header class="bg-white border-b border-gray-200 p-4 flex justify-between items-center">
        <button 
          class="p-2 rounded-lg hover:bg-gray-100 focus:outline-none md:hidden"
          @click="toggleSidebar"
        >
          <Menu class="h-6 w-6 text-gray-600" />
        </button>
        
        <div class="flex items-center gap-4">
          <div class="relative cursor-pointer">
            <Bell class="h-6 w-6 text-gray-600" />
            <span class="absolute -top-1 -right-1 bg-red-500 text-white text-xs rounded-full h-4 w-4 flex items-center justify-center">3</span>
          </div>
          
          <div class="flex items-center gap-2">
            <img 
              src="" 
              alt="Profile" 
              class="h-8 w-8 rounded-full object-cover"
            />
            <span class="text-sm font-medium hidden md:block">Thiên Hà A Nguyễn</span>
          </div>
        </div>
      </header>

      <!-- Main content area -->
      <main class="flex-1 p-4 md:p-6 overflow-auto ml-0 md:ml-64">
        <slot></slot>
      </main>

      <!-- Toast notifications -->
      <Toaster />
    </div>

    <!-- Backdrop for mobile sidebar -->
    <div 
      v-if="sidebarOpen && isMobile" 
      class="fixed inset-0 bg-black bg-opacity-50 z-30"
      @click="toggleSidebar"
    ></div>
  </div>
</template>

<style scoped>
.sidebar-item {
  @apply flex items-center px-3 py-2 text-gray-700 rounded-lg hover:bg-gray-100 transition-colors;
}

.sidebar-item.active {
  @apply bg-blue-50 text-blue-600;
}

.notification-badge {
  @apply absolute -top-1 -right-1 bg-red-500 text-white text-xs rounded-full h-4 w-4 flex items-center justify-center;
}
</style>