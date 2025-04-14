<script setup>
import { ref, computed } from 'vue';
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../../components/ui/tabs";
import { Button } from "../../components/ui/button";
import { Badge } from "../../components/ui/badge";
import { Card } from "../../components/ui/card";
import { 
  CheckCheckIcon as CheckCheck, 
  BellIcon as Bell, 
  StarIcon as Star, 
  MessageCircleIcon as MessageCircle, 
  HeartIcon as Heart, 
  DollarSignIcon as DollarSign, 
  FlagIcon as Flag, 
  AlertTriangleIcon as AlertTriangle, 
  MessageSquareIcon as MessageSquare, 
  SettingsIcon as Settings 
} from 'lucide-vue-next';

// Import data from separated data file
import { 
  notifications as notificationsData, 
  getNotificationIconComponent, 
  getNotificationIconColor 
} from '../../data/authorNotificationsData';

// Reactive state
const notifications = ref(notificationsData);
const unreadCount = computed(() => notifications.value.filter(n => !n.read).length);

// Component for dynamic icon rendering
const DynamicIcon = (props) => {
  const iconName = getNotificationIconComponent(props.type);
  const iconColor = getNotificationIconColor(props.type);
  
  // Map of icon components
  const iconComponents = {
    MessageCircle,
    Heart,
    Star,
    Bell,
    DollarSign,
    AlertTriangle,
    MessageSquare
  };
  
  // Get the component based on the icon name
  const IconComponent = iconComponents[iconName];
  
  return h(IconComponent, { class: `h-5 w-5 ${iconColor}` });
};

// Method to mark all notifications as read
const handleMarkAllRead = () => {
  notifications.value = notifications.value.map(notification => ({
    ...notification,
    read: true
  }));
};
</script>

<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-semibold">Thông Báo</h1>
        <p class="text-gray-500">Quản lý tất cả thông báo của bạn</p>
      </div>

      <div class="flex gap-2">
        <Button variant="outline" class="flex items-center" @click="handleMarkAllRead">
          <CheckCheck class="h-4 w-4 mr-1" />
          Đánh dấu đã đọc tất cả
        </Button>
        <Button variant="ghost">
          <Settings class="h-4 w-4" />
        </Button>
      </div>
    </div>

    <Tabs default-value="all" class="bg-white rounded-lg border shadow-sm">
      <div class="flex border-b p-2">
        <TabsList class="justify-start bg-transparent">
          <TabsTrigger value="all" class="relative">
            Tất cả
            <Badge v-if="unreadCount > 0" class="ml-1 h-5 w-5 p-0 flex items-center justify-center bg-blue-500">
              {{ unreadCount }}
            </Badge>
          </TabsTrigger>
          <TabsTrigger value="unread">Chưa đọc</TabsTrigger>
          <TabsTrigger value="comments">Bình luận</TabsTrigger>
          <TabsTrigger value="ratings">Đánh giá</TabsTrigger>
          <TabsTrigger value="system">Hệ thống</TabsTrigger>
          <TabsTrigger value="settings">Cài đặt</TabsTrigger>
        </TabsList>
      </div>

      <TabsContent value="all" class="m-0">
        <div class="max-h-[70vh] overflow-y-auto">
          <!-- All notifications -->
          <div 
            v-for="notification in notifications" 
            :key="notification.id" 
            :class="`p-4 border-b ${notification.read ? 'bg-white' : 'bg-blue-50'}`"
          >
            <div class="flex">
              <div class="mr-3 mt-1">
                <component 
                  :is="getNotificationIconComponent(notification.type)" 
                  :class="`h-5 w-5 ${getNotificationIconColor(notification.type)}`" 
                />
              </div>
              <div class="flex-1">
                <div class="flex justify-between items-start">
                  <h3 class="font-medium text-gray-900">{{ notification.title }}</h3>
                  <span class="text-xs text-gray-500">{{ notification.time }}</span>
                </div>
                <p class="text-sm text-gray-600 mt-1">{{ notification.content }}</p>
                
                <div v-if="notification.relatedWork" class="mt-1">
                  <Badge variant="outline" class="text-xs bg-gray-100">
                    {{ notification.relatedWork }}
                  </Badge>
                </div>
                
                <div v-if="notification.actionText" class="mt-2">
                  <Button variant="outline" size="sm" class="h-7 text-xs">
                    {{ notification.actionText }}
                  </Button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="unread" class="m-0">
        <div class="max-h-[70vh] overflow-y-auto">
          <!-- Unread notifications -->
          <div 
            v-for="notification in notifications.filter(n => !n.read)" 
            :key="notification.id" 
            class="p-4 border-b bg-blue-50"
          >
            <div class="flex">
              <div class="mr-3 mt-1">
                <component 
                  :is="getNotificationIconComponent(notification.type)" 
                  :class="`h-5 w-5 ${getNotificationIconColor(notification.type)}`" 
                />
              </div>
              <div class="flex-1">
                <div class="flex justify-between items-start">
                  <h3 class="font-medium text-gray-900">{{ notification.title }}</h3>
                  <span class="text-xs text-gray-500">{{ notification.time }}</span>
                </div>
                <p class="text-sm text-gray-600 mt-1">{{ notification.content }}</p>
                
                <div v-if="notification.relatedWork" class="mt-1">
                  <Badge variant="outline" class="text-xs bg-gray-100">
                    {{ notification.relatedWork }}
                  </Badge>
                </div>
                
                <div v-if="notification.actionText" class="mt-2">
                  <Button variant="outline" size="sm" class="h-7 text-xs">
                    {{ notification.actionText }}
                  </Button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="comments" class="m-0">
        <div class="max-h-[70vh] overflow-y-auto">
          <!-- Comment notifications -->
          <div 
            v-for="notification in notifications.filter(n => n.type === 'comment')" 
            :key="notification.id" 
            :class="`p-4 border-b ${notification.read ? 'bg-white' : 'bg-blue-50'}`"
          >
            <div class="flex">
              <div class="mr-3 mt-1">
                <MessageCircle class="h-5 w-5 text-blue-500" />
              </div>
              <div class="flex-1">
                <div class="flex justify-between items-start">
                  <h3 class="font-medium text-gray-900">{{ notification.title }}</h3>
                  <span class="text-xs text-gray-500">{{ notification.time }}</span>
                </div>
                <p class="text-sm text-gray-600 mt-1">{{ notification.content }}</p>
                
                <div v-if="notification.relatedWork" class="mt-1">
                  <Badge variant="outline" class="text-xs bg-gray-100">
                    {{ notification.relatedWork }}
                  </Badge>
                </div>
                
                <div v-if="notification.actionText" class="mt-2">
                  <Button variant="outline" size="sm" class="h-7 text-xs">
                    {{ notification.actionText }}
                  </Button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="ratings" class="m-0">
        <div class="max-h-[70vh] overflow-y-auto">
          <!-- Rating notifications -->
          <div 
            v-for="notification in notifications.filter(n => n.type === 'rating')" 
            :key="notification.id" 
            :class="`p-4 border-b ${notification.read ? 'bg-white' : 'bg-blue-50'}`"
          >
            <div class="flex">
              <div class="mr-3 mt-1">
                <Star class="h-5 w-5 text-yellow-500" />
              </div>
              <div class="flex-1">
                <div class="flex justify-between items-start">
                  <h3 class="font-medium text-gray-900">{{ notification.title }}</h3>
                  <span class="text-xs text-gray-500">{{ notification.time }}</span>
                </div>
                <p class="text-sm text-gray-600 mt-1">{{ notification.content }}</p>
                
                <div v-if="notification.relatedWork" class="mt-1">
                  <Badge variant="outline" class="text-xs bg-gray-100">
                    {{ notification.relatedWork }}
                  </Badge>
                </div>
                
                <div v-if="notification.actionText" class="mt-2">
                  <Button variant="outline" size="sm" class="h-7 text-xs">
                    {{ notification.actionText }}
                  </Button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="system" class="m-0">
        <div class="max-h-[70vh] overflow-y-auto">
          <!-- System notifications -->
          <div 
            v-for="notification in notifications.filter(n => n.type === 'system')" 
            :key="notification.id" 
            :class="`p-4 border-b ${notification.read ? 'bg-white' : 'bg-blue-50'}`"
          >
            <div class="flex">
              <div class="mr-3 mt-1">
                <Bell class="h-5 w-5 text-purple-500" />
              </div>
              <div class="flex-1">
                <div class="flex justify-between items-start">
                  <h3 class="font-medium text-gray-900">{{ notification.title }}</h3>
                  <span class="text-xs text-gray-500">{{ notification.time }}</span>
                </div>
                <p class="text-sm text-gray-600 mt-1">{{ notification.content }}</p>
                
                <div v-if="notification.relatedWork" class="mt-1">
                  <Badge variant="outline" class="text-xs bg-gray-100">
                    {{ notification.relatedWork }}
                  </Badge>
                </div>
                
                <div v-if="notification.actionText" class="mt-2">
                  <Button variant="outline" size="sm" class="h-7 text-xs">
                    {{ notification.actionText }}
                  </Button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" class="m-0">
        <div class="p-4">
          <h2 class="text-lg font-semibold mb-4">Cài Đặt Thông Báo</h2>

          <div class="space-y-4">
            <Card class="p-4">
              <div class="flex items-center justify-between">
                <div class="flex items-center">
                  <MessageCircle class="h-5 w-5 text-blue-500 mr-3" />
                  <div>
                    <h3 class="font-medium">Bình luận</h3>
                    <p class="text-sm text-gray-500">Thông báo khi có người bình luận về tác phẩm của bạn</p>
                  </div>
                </div>
                <div class="flex items-center">
                  <Button variant="outline" size="sm">Cài đặt</Button>
                </div>
              </div>
            </Card>

            <Card class="p-4">
              <div class="flex items-center justify-between">
                <div class="flex items-center">
                  <Heart class="h-5 w-5 text-red-500 mr-3" />
                  <div>
                    <h3 class="font-medium">Lượt Thích</h3>
                    <p class="text-sm text-gray-500">Thông báo khi có người thích tác phẩm của bạn</p>
                  </div>
                </div>
                <div class="flex items-center">
                  <Button variant="outline" size="sm">Cài đặt</Button>
                </div>
              </div>
            </Card>

            <Card class="p-4">
              <div class="flex items-center justify-between">
                <div class="flex items-center">
                  <Star class="h-5 w-5 text-yellow-500 mr-3" />
                  <div>
                    <h3 class="font-medium">Đánh Giá</h3>
                    <p class="text-sm text-gray-500">Thông báo khi có người đánh giá tác phẩm của bạn</p>
                  </div>
                </div>
                <div class="flex items-center">
                  <Button variant="outline" size="sm">Cài đặt</Button>
                </div>
              </div>
            </Card>

            <Card class="p-4">
              <div class="flex items-center justify-between">
                <div class="flex items-center">
                  <DollarSign class="h-5 w-5 text-green-500 mr-3" />
                  <div>
                    <h3 class="font-medium">Thanh Toán</h3>
                    <p class="text-sm text-gray-500">Thông báo khi có giao dịch tài chính</p>
                  </div>
                </div>
                <div class="flex items-center">
                  <Button variant="outline" size="sm">Cài đặt</Button>
                </div>
              </div>
            </Card>

            <Card class="p-4">
              <div class="flex items-center justify-between">
                <div class="flex items-center">
                  <MessageSquare class="h-5 w-5 text-cyan-500 mr-3" />
                  <div>
                    <h3 class="font-medium">Tin Nhắn</h3>
                    <p class="text-sm text-gray-500">Thông báo khi có tin nhắn mới</p>
                  </div>
                </div>
                <div class="flex items-center">
                  <Button variant="outline" size="sm">Cài đặt</Button>
                </div>
              </div>
            </Card>
          </div>
        </div>
      </TabsContent>
    </Tabs>
  </div>
</template>