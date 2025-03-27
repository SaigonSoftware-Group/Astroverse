<script setup lang="ts">
import { ref, computed } from 'vue';
import { Search, Bell, CheckCircle, XCircle, Clock, Filter } from 'lucide-vue-next';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card';
import { Badge } from '../../components/ui/badge';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../../components/ui/tabs';
import { 
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue
} from '../../components/ui/select';

// Define the notification type
interface Notification {
  id: number;
  title: string;
  message: string;
  time: string;
  type: string;
  read: boolean;
  important: boolean;
}

// Mock data for notifications
const notifications: Notification[] = [
  {
    id: 1,
    title: "Truyện mới được tải lên",
    message: "Truyện 'Cuộc phiêu lưu kỳ diệu' vừa được tác giả Nguyễn Văn A tải lên và đang chờ phê duyệt.",
    time: "2 giờ trước",
    type: "approval",
    read: false,
    important: true,
  },
  {
    id: 2,
    title: "Báo cáo vi phạm mới",
    message: "Người dùng đã báo cáo nội dung không phù hợp trong truyện 'Hành trình về phương đông'.",
    time: "3 giờ trước",
    type: "report",
    read: false,
    important: true,
  },
  {
    id: 3,
    title: "Thống kê hệ thống",
    message: "Báo cáo thống kê tháng đã được tạo. Nhấp để xem chi tiết về hiệu suất nền tảng.",
    time: "5 giờ trước",
    type: "system",
    read: true,
    important: false,
  },
  {
    id: 4,
    title: "Bình luận mới",
    message: "Có 15 bình luận mới trên truyện 'Cuộc sống thường ngày' cần được kiểm duyệt.",
    time: "6 giờ trước",
    type: "comment",
    read: true,
    important: false,
  },
  {
    id: 5,
    title: "Thanh toán mới",
    message: "Giao dịch mới từ người dùng Trần Thị B đã được hoàn tất. Tổng giá trị: 250.000 VNĐ.",
    time: "1 ngày trước",
    type: "payment",
    read: true,
    important: false,
  },
  {
    id: 6,
    title: "Cập nhật hệ thống",
    message: "Hệ thống sẽ bảo trì vào lúc 23:00 ngày 15/08/2023. Dự kiến hoàn thành trong 2 giờ.",
    time: "1 ngày trước",
    type: "system",
    read: true,
    important: true,
  },
  {
    id: 7,
    title: "Voucher mới được tạo",
    message: "Quản trị viên Lê Văn C đã tạo mã giảm giá mới 'SUMMER2023' với giảm giá 20%.",
    time: "2 ngày trước",
    type: "voucher",
    read: true,
    important: false,
  },
];

// State management with Vue reactivity - add proper typing
const notificationList = ref<Notification[]>(notifications);
const searchTerm = ref('');
const activeTab = ref('all');
const selectedType = ref<string | undefined>(undefined);

// Event handlers - add proper typing
const handleMarkRead = (id: number) => {
  notificationList.value = notificationList.value.map((notif: Notification) => 
    notif.id === id ? { ...notif, read: true } : notif
  );
};

const handleMarkAllRead = () => {
  notificationList.value = notificationList.value.map((notif: Notification) => ({ ...notif, read: true }));
};

const handleDelete = (id: number) => {
  notificationList.value = notificationList.value.filter((notif: Notification) => notif.id !== id);
};

const handleToggleImportant = (id: number) => {
  notificationList.value = notificationList.value.map((notif: Notification) => 
    notif.id === id ? { ...notif, important: !notif.important } : notif
  );
};

// Computed properties - add proper typing
const filteredNotifications = computed(() => {
  return notificationList.value
    .filter((notif: Notification) => {
      if (searchTerm.value) {
        return notif.title.toLowerCase().includes(searchTerm.value.toLowerCase()) || 
               notif.message.toLowerCase().includes(searchTerm.value.toLowerCase());
      }
      return true;
    })
    .filter((notif: Notification) => {
      if (activeTab.value === "unread") return !notif.read;
      if (activeTab.value === "important") return notif.important;
      return true;
    })
    .filter((notif: Notification) => {
      if (selectedType.value) return notif.type === selectedType.value;
      return true;
    });
});

const unreadCount = computed(() => notificationList.value.filter((n: Notification) => !n.read).length);

// Helper functions
const getNotificationTypeColor = (type: string): string => {
  switch (type) {
    case "approval": return "bg-yellow-100 text-yellow-800";
    case "report": return "bg-red-100 text-red-800";
    case "system": return "bg-blue-100 text-blue-800";
    case "comment": return "bg-green-100 text-green-800";
    case "payment": return "bg-purple-100 text-purple-800";
    case "voucher": return "bg-indigo-100 text-indigo-800";
    default: return "bg-gray-100 text-gray-800";
  }
};

const getNotificationTypeName = (type: string): string => {
  switch (type) {
    case "approval": return "Phê duyệt";
    case "report": return "Báo cáo";
    case "system": return "Hệ thống";
    case "comment": return "Bình luận";
    case "payment": return "Thanh toán";
    case "voucher": return "Voucher";
    default: return "Khác";
  }
};

const handleSelectType = (value: string) => {
  selectedType.value = value === "all" ? undefined : value;
};

const handleTabChange = (value: string) => {
  activeTab.value = value;
};
</script>

<template>
  <div class="h-full flex flex-col animate-fadeIn">
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold">Quản lý thông báo</h1>
      <div class="flex space-x-2">
        <Button variant="outline" @click="handleMarkAllRead">
          <CheckCircle class="h-4 w-4 mr-2" />
          Đánh dấu tất cả đã đọc
        </Button>
        <Button>
          <Bell class="h-4 w-4 mr-2" />
          Tạo thông báo mới
        </Button>
      </div>
    </div>

    <Card class="flex-1">
      <CardHeader class="px-6 py-4 border-b flex flex-col md:flex-row md:items-center md:justify-between space-y-4 md:space-y-0">
        <div class="flex flex-col space-y-2">
          <CardTitle>Thông báo</CardTitle>
          <p class="text-sm text-muted-foreground">
            Tổng cộng: {{ notificationList.length }} | Chưa đọc: {{ unreadCount }}
          </p>
        </div>
        <div class="flex flex-col md:flex-row space-y-2 md:space-y-0 md:space-x-2 w-full md:w-auto">
          <div class="relative">
            <Search class="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
            <Input 
              placeholder="Tìm kiếm thông báo..." 
              class="pl-8 h-9 w-full"
              v-model="searchTerm"
            />
          </div>
          <div class="flex space-x-2">
            <Select @update:modelValue="handleSelectType">
              <SelectTrigger class="h-9 w-[180px]">
                <Filter class="h-4 w-4 mr-2" />
                <SelectValue placeholder="Lọc theo loại" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">Tất cả loại</SelectItem>
                <SelectItem value="approval">Phê duyệt</SelectItem>
                <SelectItem value="report">Báo cáo</SelectItem>
                <SelectItem value="system">Hệ thống</SelectItem>
                <SelectItem value="comment">Bình luận</SelectItem>
                <SelectItem value="payment">Thanh toán</SelectItem>
                <SelectItem value="voucher">Voucher</SelectItem>
              </SelectContent>
            </Select>
          </div>
        </div>
      </CardHeader>

      <div class="border-b px-6 py-2">
        <Tabs 
          v-model="activeTab" 
          class="w-full"
        >
          <TabsList>
            <TabsTrigger value="all">Tất cả</TabsTrigger>
            <TabsTrigger value="unread">Chưa đọc</TabsTrigger>
            <TabsTrigger value="important">Quan trọng</TabsTrigger>
          </TabsList>
        </Tabs>
      </div>

      <CardContent class="p-0">
        <div class="divide-y">
          <template v-if="filteredNotifications.length > 0">
            <div 
              v-for="notification in filteredNotifications" 
              :key="notification.id" 
              :class="`flex p-4 hover:bg-gray-50 ${!notification.read ? 'bg-blue-50 hover:bg-blue-50' : ''}`"
            >
              <div class="mr-4 flex-shrink-0 self-start pt-1">
                <span :class="`inline-flex items-center justify-center h-8 w-8 rounded-full ${notification.important ? 'bg-red-100' : 'bg-gray-100'}`">
                  <Bell :class="`h-4 w-4 ${notification.important ? 'text-red-600' : 'text-gray-600'}`" />
                </span>
              </div>
              <div class="flex-1 min-w-0">
                <div class="flex items-center justify-between">
                  <h4 class="text-sm font-medium">{{ notification.title }}</h4>
                  <span class="text-xs text-gray-500 ml-2 whitespace-nowrap">{{ notification.time }}</span>
                </div>
                <p class="text-sm text-gray-600 mt-1">{{ notification.message }}</p>
                <div class="mt-2 flex items-center">
                  <Badge :class="`text-xs mr-2 ${getNotificationTypeColor(notification.type)}`">
                    {{ getNotificationTypeName(notification.type) }}
                  </Badge>
                  <Badge v-if="!notification.read" variant="secondary" class="text-xs">Chưa đọc</Badge>
                </div>
              </div>
              <div class="ml-4 flex-shrink-0 flex flex-col space-y-2 self-start">
                <Button 
                  v-if="!notification.read"
                  variant="ghost" 
                  size="sm" 
                  class="h-8 px-2"
                  @click="handleMarkRead(notification.id)"
                >
                  <CheckCircle class="h-4 w-4 text-green-600" />
                </Button>
                <Button 
                  variant="ghost" 
                  size="sm" 
                  class="h-8 px-2"
                  @click="handleToggleImportant(notification.id)"
                >
                  <Clock :class="`h-4 w-4 ${notification.important ? 'text-yellow-600' : 'text-gray-600'}`" />
                </Button>
                <Button 
                  variant="ghost" 
                  size="sm" 
                  class="h-8 px-2"
                  @click="handleDelete(notification.id)"
                >
                  <XCircle class="h-4 w-4 text-red-600" />
                </Button>
              </div>
            </div>
          </template>
          <div v-else class="p-8 text-center">
            <Bell class="h-12 w-12 mx-auto text-gray-300 mb-3" />
            <h3 class="text-lg font-medium text-gray-900">Không có thông báo</h3>
            <p class="mt-1 text-sm text-gray-500">
              Không tìm thấy thông báo phù hợp với bộ lọc hiện tại.
            </p>
          </div>
        </div>
      </CardContent>
    </Card>
  </div>
</template>

<style scoped>
.animate-fadeIn {
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
</style>