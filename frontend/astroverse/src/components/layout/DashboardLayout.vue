<script>
import { defineComponent } from 'vue';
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
  data() {
    return {
      route: useRoute(),

      avatarDefault:
        "https://i.pinimg.com/736x/64/86/4a/64864aa02c87b309d484171413a5b3bd.jpg",
    };
  },
  methods: {
    isActive(path) {
      return this.route.path === path || this.route.path.startsWith(path + '/');
    }
  }
});
</script>


<template>
  <div class="flex h-screen bg-background">
    <!-- Sidebar - Persistent -->
    <div class="w-64 bg-white border-r border-gray-200 flex flex-col "> <!--animate-slideInFromLeft -->
      <div class="p-4 border-b border-gray-200 flex justify-center items-center">
        <div class="flex items-center gap-2">
            <router-link to="/">
            <img src="https://i.pinimg.com/736x/af/d1/e6/afd1e65cacca8822d1f857d5182b3aed.jpg" alt="AstroVerse Logo"
              class="cursor-pointer" />
            </router-link>
        </div>
      </div>
      <nav class="flex-1 overflow-y-auto p-4 space-y-1">
        <router-link to="/admin/Dashboard" class="sidebar-item" :class="{ 'active': isActive('/admin/Dashboard') }">
          <Home :size="20" />
          <span>Dashboard</span>
        </router-link>
        <router-link to="/admin/StoriesManagement" class="sidebar-item"
          :class="{ 'active': isActive('/admin/StoriesManagement') }">
          <BookOpen :size="20" />
          <span>Quản lý Truyện</span>
        </router-link>
        <router-link to="/admin/UserManagement" class="sidebar-item"
          :class="{ 'active': isActive('/admin/UserManagement') }">
          <Users :size="20" />
          <span>Quản lý Người dùng</span>
        </router-link>
        <router-link to="/admin/StoriesMod" class="sidebar-item" :class="{ 'active': isActive('/admin/StoriesMod') }">
          <CheckSquare :size="20" />
          <span>Duyệt Truyện</span>
        </router-link>
        <router-link to="/admin/TransactionManagement" class="sidebar-item"
          :class="{ 'active': isActive('/admin/TransactionManagement') }">
          <BarChart2 :size="20" />
          <span>Quản Lý Giao Dịch</span>
        </router-link>
        <router-link to="/admin/ReportsManagement" class="sidebar-item"
          :class="{ 'active': isActive('/admin/ReportsManagement') }">
          <Flag :size="20" />
          <span>Quản lý Báo Cáo</span>
        </router-link>
        <router-link to="/admin/VoucherManagement" class="sidebar-item"
          :class="{ 'active': isActive('/admin/VoucherManagement') }">
          <Ticket :size="20" />
          <span>Quản lý voucher</span>
        </router-link>
        <router-link to="/admin/Messages" class="sidebar-item" :class="{ 'active': isActive('/admin/Messages') }">
          <MessageSquare :size="20" />
          <span>Tin nhắn</span>
        </router-link>
        <router-link to="/admin/NotificationManagement" class="sidebar-item"
          :class="{ 'active': isActive('/admin/NotificationManagement') }">
          <Bell :size="20" />
          <span>Quản lý thông báo</span>
        </router-link>
        <router-link to="/admin/SystemSettings" class="sidebar-item"
          :class="{ 'active': isActive('/admin/SystemSettings') }">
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
      <header class="bg-white border-b border-gray-200 p-4 flex justify-between items-center shadow-sm">
        <!-- Left placeholder (logo hoặc menu toggle) -->
        <div></div>

        <!-- Right section: user info -->
        <div class="flex items-center gap-6">
          <!-- Bạn có thể thêm nút chuông hoặc thông báo ở đây nếu cần -->

          <!-- Divider -->
          <div class="h-8 w-px bg-gray-200 mx-2"></div>

          <!-- Admin Info -->
          <div class="flex items-center gap-3">
            <!-- Thông tin admin: tên và vai trò -->
            <div class="text-right">
              <p class="text-sm font-medium text-gray-800">
                {{ $store.getters.user?.alias || 'Admin' }}
              </p>
              <p class="text-xs text-gray-500">Quản trị viên</p>
            </div>

            <!-- Avatar -->
            <img :src="$store.getters.user.basicInfo?.avatarPath || avatarDefault" alt="Profile"
              class="w-10 h-10 rounded-full object-cover border-2 border-astro-blue" />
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