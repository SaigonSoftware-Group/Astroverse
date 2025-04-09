<script lang="ts">
// Using standard Vue 3 component definition with explicit export
import { defineComponent, computed } from 'vue';
import { useRoute } from 'vue-router';
import { 
  Home, 
  BookOpen, 
  Users, 
  CheckSquare, 
  BarChart2, 
  Flag, 
  Ticket, 
  MessageSquare, 
  Bell, 
  Settings, 
  LogOut
} from 'lucide-vue-next';

export default defineComponent({
  name: 'DashboardLayout',
  components: {
    Home, 
    BookOpen, 
    Users, 
    CheckSquare, 
    BarChart2, 
    Flag, 
    Ticket, 
    MessageSquare, 
    Bell, 
    Settings, 
    LogOut
  },
  props: {
    // Define props if needed
  },
  setup() {
    const route = useRoute();

    const isActive = (path: string) => route.path === path || route.path.startsWith(path + '/');

    return {
      isActive
    };
  }
});
</script>

<template>
  <div class="flex h-screen bg-background">
    <!-- Sidebar - Persistent -->
    <div class="w-64 bg-white border-r border-gray-200 flex flex-col "> <!--animate-slideInFromLeft -->
      <div class="p-4 border-b border-gray-200 flex justify-center items-center">
        <div class="flex items-center gap-2">
          <img src="../../../public/vite.svg" alt="AstroVerse Logo" class="w-32" />
        </div>
      </div>
      <nav class="flex-1 overflow-y-auto p-4 space-y-1">
        <router-link to="/admin/Dashboard" class="sidebar-item" :class="{ 'active': isActive('/admin/Dashboard') }">
          <Home :size="20" />
          <span>Dashboard</span>
        </router-link>
        <router-link to="/admin/StoriesManagement" class="sidebar-item" :class="{ 'active': isActive('/admin/StoriesManagement') }">
          <BookOpen :size="20" />
          <span>Quản lý Truyện</span>
        </router-link>
        <router-link to="/admin/UserManagement" class="sidebar-item" :class="{ 'active': isActive('/admin/UserManagement') }">
          <Users :size="20" />
          <span>Quản lý Người dùng</span>
        </router-link>
        <router-link to="/admin/StoriesMod" class="sidebar-item" :class="{ 'active': isActive('/admin/StoriesMod') }">
          <CheckSquare :size="20" />
          <span>Duyệt Truyện</span>
        </router-link>
        <router-link to="/admin/TransactionManagement" class="sidebar-item" :class="{ 'active': isActive('/admin/TransactionManagement') }">
          <BarChart2 :size="20" />
          <span>Quản Lý Giao Dịch</span>
        </router-link>
        <router-link to="/admin/ReportsManagement" class="sidebar-item" :class="{ 'active': isActive('/admin/ReportsManagement') }">
          <Flag :size="20" />
          <span>Quản lý Báo Cáo</span>
        </router-link>
        <router-link to="/admin/VoucherManagement" class="sidebar-item" :class="{ 'active': isActive('/admin/VoucherManagement') }">
          <Ticket :size="20" />
          <span>Quản lý voucher</span>
        </router-link>
        <router-link to="/admin/Messages" class="sidebar-item" :class="{ 'active': isActive('/admin/Messages') }">
          <MessageSquare :size="20" />
          <span>Tin nhắn</span>
        </router-link>
        <router-link to="/admin/NotificationManagement" class="sidebar-item" :class="{ 'active': isActive('/admin/NotificationManagement') }">
          <Bell :size="20" />
          <span>Quản lý thông báo</span>
        </router-link>
        <router-link to="/admin/SystemSettings" class="sidebar-item" :class="{ 'active': isActive('/admin/SystemSettings') }">
          <Settings :size="20" />
          <span>Cài đặt hệ thống</span>
        </router-link>
      </nav>
      <div class="p-4 border-t border-gray-200">
        <router-link to="/dang-xuat" class="sidebar-item text-red-500 hover:bg-red-50 hover:text-red-700">
          <LogOut :size="20" />
          <span>Đăng xuất</span>
        </router-link>
      </div>
    </div>

    <!-- Main content -->
    <div class="flex-1 flex flex-col overflow-hidden">
      <!-- Header - Persistent -->
      <header class="bg-white border-b border-gray-200 p-4 flex justify-between items-center "> <!--animate-slideInFromTop -->
        <div></div>
        <div class="flex items-center gap-6">
          <div class="relative cursor-pointer">
            <Bell :size="24" class="text-gray-600" />
            <span class="notification-badge">21</span>
          </div>
          <div class="relative cursor-pointer">
            <MessageSquare :size="24" class="text-gray-600" />
            <span class="notification-badge">13</span>
          </div>
          <div class="relative cursor-pointer">
            <div class="bg-blue-100 rounded-full p-2">
              <Ticket :size="18" class="text-blue-600" />
            </div>
            <span class="notification-badge">16</span>
          </div>
          <div class="relative cursor-pointer">
            <div class="bg-red-100 rounded-full p-2">
              <Settings :size="18" class="text-red-600" />
            </div>
            <span class="notification-badge">8</span>
          </div>
          <div class="h-10 w-px bg-gray-200 mx-2"></div>
          <div class="flex items-center gap-2">
            <img 
              src="https://randomuser.me/api/portraits/men/32.jpg" 
              alt="Profile" 
              class="w-10 h-10 rounded-full object-cover border-2 border-astro-blue"
            />
          </div>
        </div>
      </header>

      <!-- Dynamic Page content - Only this area changes -->
      <main class="flex-1 overflow-auto p-6 animate-fadeIn">
        <slot></slot>
      </main>
    </div>
  </div>
</template>