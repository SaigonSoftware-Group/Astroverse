<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue';
import { useMediaQuery } from '@vueuse/core';
import { Card, CardContent } from "../../components/ui/card";
import { Avatar, AvatarImage } from "../../components/ui/avatar";
import { Input } from "../../components/ui/input";
import { Button } from "../../components/ui/button";
import { Badge } from "../../components/ui/badge";
import { 
  SendIcon as LucideSend, 
  SearchIcon as LucideSearch, 
  PhoneIcon as LucidePhone, 
  VideoIcon as LucideVideo, 
  MoreVerticalIcon as LucideMoreVertical, 
  ImageIcon as LucideImage, 
  SmileIcon as LucideSmile, 
  PaperclipIcon as LucidePaperclip,
  ChevronLeftIcon as LucideChevronLeft,
  SettingsIcon as LucideSettings,
  StarIcon as LucideStar,
  MessageSquareIcon as LucideMessageSquare,
  FilterIcon as LucideFilter,
  PlusIcon as LucidePlus,
  UserPlusIcon as LucideUserPlus,
  BellIcon as LucideBell,
  BellOffIcon as LucideBellOff,
  ArchiveIcon as LucideArchive,
  FlagIcon as LucideFlag,
  Trash2Icon as LucideTrash2,
  MicIcon as LucideMic,
  PanelLeftIcon as LucidePanelLeft,
  PanelRightIcon as LucidePanelRight,
  FileTextIcon as LucideFileText,
  UsersIcon as LucideUsers,
  ArrowRightIcon as LucideArrowRight,
  InfoIcon as LucideInfo,
  XIcon as LucideX,
  UserIcon as LucideUser
} from 'lucide-vue-next';
import { 
  Tabs, 
  TabsContent, 
  TabsList, 
  TabsTrigger 
} from "../../components/ui/tabs";
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger
} from "../../components/ui/tooltip";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger
} from "../../components/ui/dropdownMenu";
import { Separator } from "../../components/ui/separator";

// Import data from the separated data file
import { 
  contactGroups, 
  messageData, 
  getStatusIcon, 
  getStatusClass, 
  getMessageStatus, 
  getMessageStatusClass 
} from '../../data/authorMessagesData';

// Reactive state
const selectedContact = ref(contactGroups.favorites[0]);
const messages = ref(messageData[1]);
const newMessage = ref('');
const searchTerm = ref('');
const showContactsPanel = ref(true);
const showInfoPanel = ref(false);
const activeContactsTab = ref("all");
const isMobile = useMediaQuery('(max-width: 768px)');
const messagesEndRef = ref(null);

// Computed property for the all contacts list tab
const allContactsList = computed(() => {
  if (searchTerm.value) {
    // If searching, return filtered contacts
    return filteredContacts.value.map(contact => ({ type: 'contact', data: contact }));
  } else {
    // If not searching, combine favorites and recent with section headers
    const list = [];
    if (contactGroups.favorites.length > 0) {
      list.push({ type: 'header', text: 'Yêu thích' });
      list.push(...contactGroups.favorites.map(contact => ({ type: 'contact', data: contact })));
    }
    if (contactGroups.recent.length > 0) {
      list.push({ type: 'header', text: 'Gần đây' });
      list.push(...contactGroups.recent.map(contact => ({ type: 'contact', data: contact })));
    }
    return list;
  }
});

// Computed properties
const filteredContacts = computed(() => {
  return [...contactGroups.favorites, ...contactGroups.recent].filter(contact => 
    contact.name.toLowerCase().includes(searchTerm.value.toLowerCase())
  );
});

// Methods
const toggleContactsPanel = () => {
  showContactsPanel.value = !showContactsPanel.value;
};

const toggleInfoPanel = () => {
  showInfoPanel.value = !showInfoPanel.value;
};

const handleSelectContact = (contact) => {
  selectedContact.value = contact;
  if (messageData[contact.id]) {
    messages.value = messageData[contact.id];
  } else {
    messages.value = [];
  }
  if (isMobile.value) {
    showContactsPanel.value = false;
  }
};

const handleSendMessage = () => {
  if (newMessage.value.trim() === '') return;
  
  const newMsg = {
    id: messages.value.length + 1,
    senderId: 0, // current user
    text: newMessage.value,
    timestamp: new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'}),
    date: "Hôm nay",
    status: "sending"
  };
  
  messages.value = [...messages.value, newMsg];
  newMessage.value = '';

  // Simulate message status updates
  setTimeout(() => {
    messages.value = messages.value.map(msg => 
      msg.id === newMsg.id ? {...msg, status: "sent"} : msg
    );
    
    setTimeout(() => {
      messages.value = messages.value.map(msg => 
        msg.id === newMsg.id ? {...msg, status: "delivered"} : msg
      );
    }, 1000);
  }, 800);
};

const handleKeyPress = (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault();
    handleSendMessage();
  }
};

// Scroll to bottom when messages change
const scrollToBottom = async () => {
  await nextTick();
  if (messagesEndRef.value) {
    messagesEndRef.value.scrollIntoView({ behavior: "smooth" });
  }
};

// Watch for changes in messages and scroll to bottom
watch(messages, () => {
  scrollToBottom();
});

onMounted(() => {
  scrollToBottom();
});
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-2xl font-semibold">Tin nhắn</h1>
    
    <Card class="h-[calc(100vh-180px)] overflow-hidden">
      <CardContent class="p-0 h-full">
        <div class="flex h-full">
          <!-- Contacts panel -->
          <div v-if="showContactsPanel" class="border-r border-gray-200 w-full md:w-80 lg:w-96 h-full flex flex-col min-h-0">
            <div class="p-4 border-b border-gray-200">
              <div class="flex items-center justify-between mb-4">
                <h2 class="font-semibold">Cuộc trò chuyện</h2>
                <div class="flex items-center gap-1">
                  <TooltipProvider>
                    <Tooltip>
                      <TooltipTrigger as-child>
                        <Button variant="ghost" size="icon" class="h-8 w-8">
                          <LucideFilter class="h-4 w-4 text-gray-500" />
                        </Button>
                      </TooltipTrigger>
                      <TooltipContent>
                        <p>Lọc tin nhắn</p>
                      </TooltipContent>
                    </Tooltip>
                  </TooltipProvider>
                  
                  <TooltipProvider>
                    <Tooltip>
                      <TooltipTrigger as-child>
                        <Button variant="ghost" size="icon" class="h-8 w-8">
                          <LucideSettings class="h-4 w-4 text-gray-500" />
                        </Button>
                      </TooltipTrigger>
                      <TooltipContent>
                        <p>Cài đặt tin nhắn</p>
                      </TooltipContent>
                    </Tooltip>
                  </TooltipProvider>
                  
                  <DropdownMenu>
                    <DropdownMenuTrigger as-child>
                      <Button variant="ghost" size="icon" class="h-8 w-8">
                        <LucidePlus class="h-4 w-4 text-gray-500" />
                      </Button>
                    </DropdownMenuTrigger>
                    <DropdownMenuContent align="end">
                      <DropdownMenuItem class="flex items-center">
                        <LucideUserPlus class="h-4 w-4 mr-2" />
                        <span>Tin nhắn mới</span>
                      </DropdownMenuItem>
                      <DropdownMenuItem class="flex items-center">
                        <LucideUsers class="h-4 w-4 mr-2" />
                        <span>Tạo nhóm</span>
                      </DropdownMenuItem>
                      <DropdownMenuItem class="flex items-center">
                        <LucideArchive class="h-4 w-4 mr-2" />
                        <span>Lưu trữ</span>
                      </DropdownMenuItem>
                    </DropdownMenuContent>
                  </DropdownMenu>
                </div>
              </div>
              
              <div class="relative">
                <LucideSearch class="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 h-4 w-4" />
                <Input 
                  v-model="searchTerm"
                  placeholder="Tìm kiếm liên hệ..." 
                  class="pl-9 bg-gray-50"
                />
              </div>
            </div>
            
            <Tabs v-model="activeContactsTab" class="flex-1 flex flex-col min-h-0">
              <TabsList class="justify-start px-4 pt-2 bg-transparent border-b border-gray-200 rounded-none">
                <TabsTrigger value="all" class="flex-1 data-[state=active]:bg-transparent data-[state=active]:border-b-2 data-[state=active]:border-primary data-[state=active]:shadow-none rounded-none">Tất cả</TabsTrigger>
                <TabsTrigger value="favorites" class="flex-1 data-[state=active]:bg-transparent data-[state=active]:border-b-2 data-[state=active]:border-primary data-[state=active]:shadow-none rounded-none">Yêu thích</TabsTrigger>
                <TabsTrigger value="groups" class="flex-1 data-[state=active]:bg-transparent data-[state=active]:border-b-2 data-[state=active]:border-primary data-[state=active]:shadow-none rounded-none">Nhóm</TabsTrigger>
              </TabsList>
              
              <TabsContent value="all" class="flex-1 overflow-y-auto m-0 p-0 min-h-0">
                <div class="divide-y divide-gray-100">
                  <template v-for="(item, index) in allContactsList" :key="item.type === 'header' ? `header-${item.text}` : item.data.id">
                    <div v-if="item.type === 'header'" class="py-2 px-4 text-xs font-medium text-gray-500 bg-gray-50">
                      {{ item.text }}
                    </div>
                    <div
                      v-else-if="item.type === 'contact'"
                      :class="`flex items-center gap-3 p-3 cursor-pointer hover:bg-gray-50 transition-colors ${selectedContact.id === item.data.id ? 'bg-blue-50' : ''}`"
                      @click="handleSelectContact(item.data)"
                    >
                      <div class="relative">
                        <Avatar class="h-12 w-12 border">
                          <AvatarImage :src="item.data.avatar" :alt="item.data.name" />
                        </Avatar>
                        <div
                          v-if="getStatusIcon(item.data.status)"
                          :class="`absolute bottom-0 right-0 w-3 h-3 ${getStatusClass(item.data.status)} rounded-full border-2 border-white`"
                        ></div>
                      </div>
                      <div class="flex-1 min-w-0">
                        <div class="flex items-center justify-between">
                          <div class="flex items-center">
                            <h3 class="font-medium truncate">{{ item.data.name }}</h3>
                            <LucideStar v-if="item.data.favorite" class="h-3 w-3 text-yellow-400 fill-yellow-400 ml-1" />
                            <Badge v-if="item.data.isGroup" variant="outline" class="ml-1 h-4 text-[10px]">Nhóm</Badge>
                          </div>
                          <span class="text-xs text-gray-500">{{ item.data.lastSeen }}</span>
                        </div>
                        <p class="text-sm text-gray-500 truncate">
                          {{ item.data.isGroup ? `${item.data.members} thành viên` : item.data.status === "online" ? "Đang hoạt động" : item.data.lastSeen }}
                        </p>
                      </div>
                      <Badge v-if="item.data.unread > 0" class="h-5 w-5 p-0 flex items-center justify-center rounded-full">
                        {{ item.data.unread }}
                      </Badge>
                    </div>
                  </template>
                </div>
              </TabsContent>
              
              <TabsContent value="favorites" class="flex-1 overflow-y-auto m-0 p-0 min-h-0">
                <div class="divide-y divide-gray-100">
                  <template v-if="contactGroups.favorites.length === 0">
                    <div class="p-4 text-center text-gray-500">
                      <LucideStar class="h-12 w-12 mx-auto text-gray-300 mb-2" />
                      <p>Không có liên hệ yêu thích nào</p>
                    </div>
                  </template>
                  <template v-else>
                    <div 
                      v-for="contact in contactGroups.favorites" 
                      :key="contact.id"
                      :class="`flex items-center gap-3 p-3 cursor-pointer hover:bg-gray-50 transition-colors ${selectedContact.id === contact.id ? 'bg-blue-50' : ''}`"
                      @click="handleSelectContact(contact)"
                    >
                      <div class="relative">
                        <Avatar class="h-12 w-12 border">
                          <AvatarImage :src="contact.avatar" :alt="contact.name" />
                        </Avatar>
                        <div 
                          v-if="getStatusIcon(contact.status)" 
                          :class="`absolute bottom-0 right-0 w-3 h-3 ${getStatusClass(contact.status)} rounded-full border-2 border-white`"
                        ></div>
                      </div>
                      <div class="flex-1 min-w-0">
                        <div class="flex items-center justify-between">
                          <div class="flex items-center">
                            <h3 class="font-medium truncate">{{ contact.name }}</h3>
                            <LucideStar class="h-3 w-3 text-yellow-400 fill-yellow-400 ml-1" />
                          </div>
                          <span class="text-xs text-gray-500">{{ contact.lastSeen }}</span>
                        </div>
                        <p class="text-sm text-gray-500 truncate">
                          {{ contact.status === "online" ? "Đang hoạt động" : contact.lastSeen }}
                        </p>
                      </div>
                      <Badge v-if="contact.unread > 0" class="h-5 w-5 p-0 flex items-center justify-center rounded-full">
                        {{ contact.unread }}
                      </Badge>
                    </div>
                  </template>
                </div>
              </TabsContent>
              
              <TabsContent value="groups" class="flex-1 overflow-y-auto m-0 p-0 min-h-0">
                <div class="divide-y divide-gray-100">
                  <template v-if="contactGroups.recent.filter(c => c.isGroup).length === 0">
                    <div class="p-4 text-center text-gray-500">
                      <LucideUsers class="h-12 w-12 mx-auto text-gray-300 mb-2" />
                      <p>Không có nhóm nào</p>
                    </div>
                  </template>
                  <template v-else>
                    <div 
                      v-for="contact in contactGroups.recent.filter(c => c.isGroup)" 
                      :key="contact.id"
                      :class="`flex items-center gap-3 p-3 cursor-pointer hover:bg-gray-50 transition-colors ${selectedContact.id === contact.id ? 'bg-blue-50' : ''}`"
                      @click="handleSelectContact(contact)"
                    >
                      <Avatar class="h-12 w-12 border">
                        <AvatarImage :src="contact.avatar" :alt="contact.name" />
                      </Avatar>
                      <div class="flex-1 min-w-0">
                        <div class="flex items-center justify-between">
                          <div class="flex items-center">
                            <h3 class="font-medium truncate">{{ contact.name }}</h3>
                            <Badge variant="outline" class="ml-1 h-4 text-[10px]">Nhóm</Badge>
                          </div>
                          <span class="text-xs text-gray-500">{{ contact.lastSeen }}</span>
                        </div>
                        <p class="text-sm text-gray-500 truncate">
                          {{ contact.members }} thành viên
                        </p>
                      </div>
                      <Badge v-if="contact.unread > 0" class="h-5 w-5 p-0 flex items-center justify-center rounded-full">
                        {{ contact.unread }}
                      </Badge>
                    </div>
                  </template>
                </div>
              </TabsContent>
            </Tabs>
          </div>
          
          <!-- Chat area -->
          <div :class="`flex flex-col min-h-0 ${showContactsPanel && showInfoPanel ? 'hidden md:flex' : showContactsPanel ? 'hidden md:flex md:flex-1' : 'flex-1'}`">
            <!-- Chat header -->
            <div class="flex items-center justify-between p-3 border-b border-gray-200 flex-shrink-0">
              <!-- Header content -->
              <div class="flex items-center gap-3">
                <Button 
                  v-if="!showContactsPanel" 
                  variant="ghost" 
                  size="icon" 
                  @click="showContactsPanel = true"
                  class="md:hidden"
                >
                  <LucideChevronLeft class="h-5 w-5" />
                </Button>
                
                <Button 
                  v-if="isMobile" 
                  variant="ghost" 
                  size="icon" 
                  @click="toggleContactsPanel"
                  class="hidden md:flex"
                >
                  <component :is="showContactsPanel ? LucidePanelLeft : LucidePanelRight" class="h-5 w-5" />
                </Button>
                
                <div class="flex items-center gap-3 cursor-pointer" @click="toggleInfoPanel">
                  <div class="relative">
                    <Avatar class="h-10 w-10 border">
                      <AvatarImage :src="selectedContact.avatar" :alt="selectedContact.name" />
                    </Avatar>
                    <div 
                      v-if="getStatusIcon(selectedContact.status)" 
                      :class="`absolute bottom-0 right-0 w-3 h-3 ${getStatusClass(selectedContact.status)} rounded-full border-2 border-white`"
                    ></div>
                  </div>
                  <div>
                    <div class="flex items-center">
                      <h3 class="font-medium">{{ selectedContact.name }}</h3>
                      <LucideStar v-if="selectedContact.favorite" class="h-3 w-3 text-yellow-400 fill-yellow-400 ml-1" />
                      <Badge v-if="selectedContact.isGroup" variant="outline" class="ml-1 h-4 text-[10px]">Nhóm</Badge>
                    </div>
                    <p class="text-xs text-gray-500">
                      {{ selectedContact.isGroup ? `${selectedContact.members} thành viên` : 
                        selectedContact.status === "online" ? "Đang hoạt động" : selectedContact.lastSeen }}
                    </p>
                  </div>
                </div>
              </div>
              <div class="flex items-center gap-1">
                <TooltipProvider>
                  <Tooltip>
                    <TooltipTrigger as-child>
                      <Button variant="ghost" size="icon" class="h-9 w-9">
                        <LucidePhone class="h-5 w-5 text-gray-600" />
                      </Button>
                    </TooltipTrigger>
                    <TooltipContent>
                      <p>Gọi thoại</p>
                    </TooltipContent>
                  </Tooltip>
                </TooltipProvider>
                
                <TooltipProvider>
                  <Tooltip>
                    <TooltipTrigger as-child>
                      <Button variant="ghost" size="icon" class="h-9 w-9">
                        <LucideVideo class="h-5 w-5 text-gray-600" />
                      </Button>
                    </TooltipTrigger>
                    <TooltipContent>
                      <p>Gọi video</p>
                    </TooltipContent>
                  </Tooltip>
                </TooltipProvider>
                
                <Button 
                  variant="ghost" 
                  size="icon" 
                  :class="`h-9 w-9 ${showInfoPanel ? 'bg-gray-100' : ''}`"
                  @click="toggleInfoPanel"
                >
                  <LucideInfo class="h-5 w-5 text-gray-600" />
                </Button>
                
                <DropdownMenu>
                  <DropdownMenuTrigger as-child>
                    <Button variant="ghost" size="icon" class="h-9 w-9">
                      <LucideMoreVertical class="h-5 w-5 text-gray-600" />
                    </Button>
                  </DropdownMenuTrigger>
                  <DropdownMenuContent align="end">
                    <DropdownMenuItem class="flex items-center cursor-pointer">
                      <LucideSearch class="h-4 w-4 mr-2" />
                      <span>Tìm trong cuộc trò chuyện</span>
                    </DropdownMenuItem>
                    <DropdownMenuItem class="flex items-center cursor-pointer">
                      <LucideBell class="h-4 w-4 mr-2" />
                      <span>Thông báo</span>
                    </DropdownMenuItem>
                    <DropdownMenuItem class="flex items-center cursor-pointer">
                      <LucideFileText class="h-4 w-4 mr-2" />
                      <span>Tệp đã chia sẻ</span>
                    </DropdownMenuItem>
                    <DropdownMenuSeparator />
                    <DropdownMenuItem class="flex items-center cursor-pointer">
                      <LucideBellOff class="h-4 w-4 mr-2 text-orange-500" />
                      <span>Tắt thông báo</span>
                    </DropdownMenuItem>
                    <DropdownMenuItem class="flex items-center cursor-pointer">
                      <LucideArchive class="h-4 w-4 mr-2 text-blue-500" />
                      <span>Lưu trữ cuộc trò chuyện</span>
                    </DropdownMenuItem>
                    <DropdownMenuItem class="flex items-center cursor-pointer">
                      <LucideFlag class="h-4 w-4 mr-2 text-amber-500" />
                      <span>Báo cáo</span>
                    </DropdownMenuItem>
                    <DropdownMenuItem class="flex items-center cursor-pointer">
                      <LucideTrash2 class="h-4 w-4 mr-2 text-red-500" />
                      <span>Xóa cuộc trò chuyện</span>
                    </DropdownMenuItem>
                  </DropdownMenuContent>
                </DropdownMenu>
              </div>
            </div>
            
            <!-- Messages -->
            <div class="flex-1 overflow-y-auto p-4 space-y-4 bg-gray-50 min-h-0">
              <!-- Message content -->
              <template v-if="messages.length === 0">
                <div class="h-full flex flex-col items-center justify-center text-center p-4">
                  <LucideMessageSquare class="h-16 w-16 text-gray-300 mb-3" />
                  <h3 class="text-lg font-medium text-gray-900">Bắt đầu cuộc trò chuyện</h3>
                  <p class="text-gray-500 mt-1 max-w-md">
                    Gửi tin nhắn đầu tiên để bắt đầu cuộc trò chuyện với {{ selectedContact.name }}
                  </p>
                </div>
              </template>
              <template v-else>
                <template v-for="(message, index) in messages" :key="message.id">
                  <!-- Date separator -->
                  <div v-if="index === 0 || messages[index-1].date !== message.date" class="flex justify-center my-4">
                    <div class="px-3 py-1 bg-gray-200 rounded-full text-xs text-gray-700">
                      {{ message.date }}
                    </div>
                  </div>
                  
                  <!-- Message bubble -->
                  <div :class="`flex ${message.senderId === 0 ? 'justify-end' : 'justify-start'}`">
                    <Avatar v-if="message.senderId !== 0 && selectedContact.isGroup" class="h-8 w-8 mr-2 mt-1 flex-shrink-0">
                      <AvatarImage :src="selectedContact.avatar" :alt="message.senderName || selectedContact.name" />
                    </Avatar>

                    <div class="max-w-[75%] flex flex-col">
                      <span v-if="message.senderId !== 0 && selectedContact.isGroup" class="text-xs text-gray-500 ml-1 mb-1">
                        {{ message.senderName || selectedContact.name }}
                      </span>

                      <div
                        :class="`rounded-2xl p-3 ${
                          message.senderId === 0
                            ? 'bg-primary text-primary-foreground rounded-br-none'
                            : 'bg-white text-gray-800 border border-gray-200 rounded-bl-none'
                        }`"
                      >
                        <p class="whitespace-pre-wrap break-words">{{ message.text }}</p>
                      </div>

                      <div class="flex items-center mt-1 ml-1 space-x-1">
                        <span :class="`text-xs ${message.senderId === 0 ? 'text-gray-500' : 'text-gray-500'}`">
                          {{ message.timestamp }}
                        </span>
                        <div v-if="getMessageStatus(message)" :class="`text-[10px] ${getMessageStatusClass(message)}`">
                          {{ getMessageStatus(message) }}
                        </div>
                      </div>
                    </div>
                  </div>
                </template>
                <div ref="messagesEndRef"></div>
              </template>
            </div>
            
            <!-- Message input -->
            <div class="p-3 border-t border-gray-200 bg-white flex-shrink-0">
              <div class="flex items-center gap-2">
                <DropdownMenu>
                  <DropdownMenuTrigger as-child>
                    <Button variant="ghost" size="icon" class="h-9 w-9 rounded-full">
                      <LucidePlus class="h-5 w-5 text-gray-600" />
                    </Button>
                  </DropdownMenuTrigger>
                  <DropdownMenuContent align="start">
                    <DropdownMenuItem class="flex items-center cursor-pointer">
                      <LucideImage class="h-4 w-4 mr-2" />
                      <span>Hình ảnh</span>
                    </DropdownMenuItem>
                    <DropdownMenuItem class="flex items-center cursor-pointer">
                      <LucideFileText class="h-4 w-4 mr-2" />
                      <span>Tài liệu</span>
                    </DropdownMenuItem>
                    <DropdownMenuItem class="flex items-center cursor-pointer">
                      <LucidePaperclip class="h-4 w-4 mr-2" />
                      <span>Tệp đính kèm</span>
                    </DropdownMenuItem>
                  </DropdownMenuContent>
                </DropdownMenu>
                
                <div class="relative flex-1">
                  <textarea
                    placeholder="Nhập tin nhắn..."
                    class="w-full rounded-xl border-gray-200 pl-3 pr-10 py-2 h-10 max-h-32 resize-none focus:border-primary focus:ring-primary focus:ring-1 transition-all duration-200"
                    v-model="newMessage"
                    @keydown="handleKeyPress"
                    :style="{ minHeight: '40px', height: newMessage.length > 100 ? '80px' : '40px' }"
                    rows="1"
                  ></textarea>
                  <Button variant="ghost" size="icon" class="absolute right-1 top-1 h-8 w-8 rounded-full">
                    <LucideSmile class="h-5 w-5 text-gray-500" />
                  </Button>
                </div>
                
                <TooltipProvider>
                  <Tooltip>
                    <TooltipTrigger as-child>
                      <Button variant="ghost" size="icon" class="h-9 w-9 rounded-full">
                        <LucideMic class="h-5 w-5 text-gray-600" />
                      </Button>
                    </TooltipTrigger>
                    <TooltipContent>
                      <p>Ghi âm</p>
                    </TooltipContent>
                  </Tooltip>
                </TooltipProvider>
                
                <Button 
                  class="rounded-full h-9 w-9 p-0 flex items-center justify-center"
                  @click="handleSendMessage"
                  :disabled="newMessage.trim() === ''"
                >
                  <LucideSend class="h-4 w-4" />
                </Button>
              </div>
            </div>
          </div>
          
          <!-- Info panel -->
          <div v-if="showInfoPanel" class="border-l border-gray-200 w-full md:w-80 lg:w-96 h-full flex flex-col bg-white min-h-0">
            <div class="p-4 border-b border-gray-200 flex items-center justify-between">
              <h2 class="font-semibold">Thông tin</h2>
              <Button 
                variant="ghost" 
                size="icon" 
                @click="toggleInfoPanel"
                class="h-8 w-8"
              >
                <LucideX class="h-4 w-4" />
              </Button>
            </div>
            
            <!-- Info Content -->
            <div class="flex-1 overflow-y-auto min-h-0">
              <div class="p-6 flex flex-col items-center text-center border-b border-gray-200">
                <Avatar class="h-24 w-24 border mb-4">
                  <AvatarImage :src="selectedContact.avatar" :alt="selectedContact.name" />
                </Avatar>
                <h3 class="text-xl font-semibold">{{ selectedContact.name }}</h3>
                <p class="text-sm text-gray-500 mt-1">
                  {{ selectedContact.isGroup ? `${selectedContact.members} thành viên` : 
                    selectedContact.status === "online" ? "Đang hoạt động" : selectedContact.lastSeen }}
                </p>
                <div class="flex gap-2 mt-4">
                  <Button variant="outline" size="sm" class="rounded-full">
                    <LucidePhone class="h-4 w-4 mr-1" />
                    Gọi
                  </Button>
                  <Button variant="outline" size="sm" class="rounded-full">
                    <LucideVideo class="h-4 w-4 mr-1" />
                    Video
                  </Button>
                  <Button variant="outline" size="sm" class="rounded-full">
                    <LucideUser class="h-4 w-4 mr-1" />
                    Hồ sơ
                  </Button>
                </div>
              </div>
              
              <div class="p-4">
                <h4 class="font-medium mb-3">Tùy chọn</h4>
                <div class="space-y-3">
                  <div class="flex items-center justify-between p-2 hover:bg-gray-50 rounded-lg cursor-pointer">
                    <div class="flex items-center">
                      <div class="p-2 bg-blue-50 rounded-full mr-3">
                        <LucideBell class="h-5 w-5 text-blue-600" />
                      </div>
                      <span>Thông báo</span>
                    </div>
                    <LucideArrowRight class="h-4 w-4 text-gray-400" />
                  </div>
                  
                  <div class="flex items-center justify-between p-2 hover:bg-gray-50 rounded-lg cursor-pointer">
                    <div class="flex items-center">
                      <div class="p-2 bg-purple-50 rounded-full mr-3">
                        <LucideStar class="h-5 w-5 text-purple-600" />
                      </div>
                      <span>{{ selectedContact.favorite ? "Xóa khỏi yêu thích" : "Thêm vào yêu thích" }}</span>
                    </div>
                    <LucideArrowRight class="h-4 w-4 text-gray-400" />
                  </div>
                  
                  <div class="flex items-center justify-between p-2 hover:bg-gray-50 rounded-lg cursor-pointer">
                    <div class="flex items-center">
                      <div class="p-2 bg-amber-50 rounded-full mr-3">
                        <LucideArchive class="h-5 w-5 text-amber-600" />
                      </div>
                      <span>Lưu trữ cuộc trò chuyện</span>
                    </div>
                    <LucideArrowRight class="h-4 w-4 text-gray-400" />
                  </div>
                  
                  <div class="flex items-center justify-between p-2 hover:bg-red-50 rounded-lg cursor-pointer">
                    <div class="flex items-center">
                      <div class="p-2 bg-red-50 rounded-full mr-3">
                        <LucideTrash2 class="h-5 w-5 text-red-600" />
                      </div>
                      <span class="text-red-600">Xóa cuộc trò chuyện</span>
                    </div>
                    <LucideArrowRight class="h-4 w-4 text-gray-400" />
                  </div>
                </div>
              </div>
              
              <Separator />
              
              <div class="p-4">
                <h4 class="font-medium mb-3">Tệp đã chia sẻ</h4>
                <div class="grid grid-cols-3 gap-2">
                  <div class="aspect-square bg-gray-100 rounded-lg flex items-center justify-center overflow-hidden">
                    <LucideImage class="h-6 w-6 text-gray-400" />
                  </div>
                  <div class="aspect-square bg-gray-100 rounded-lg flex items-center justify-center overflow-hidden">
                    <LucideFileText class="h-6 w-6 text-gray-400" />
                  </div>
                  <div class="aspect-square bg-gray-100 rounded-lg flex items-center justify-center overflow-hidden">
                    <LucideImage class="h-6 w-6 text-gray-400" />
                  </div>
                </div>
                <Button variant="ghost" class="w-full mt-3 text-primary">
                  Xem tất cả
                </Button>
              </div>
              
              <template v-if="selectedContact.isGroup">
                <Separator />
                <div class="p-4">
                  <div class="flex items-center justify-between mb-3">
                    <h4 class="font-medium">Thành viên nhóm ({{ selectedContact.members }})</h4>
                    <Button variant="ghost" size="sm" class="h-8">
                      <LucidePlus class="h-4 w-4 mr-1" />
                      Thêm
                    </Button>
                  </div>
                  <div class="space-y-3">
                    <div class="flex items-center justify-between">
                      <div class="flex items-center">
                        <Avatar class="h-8 w-8 mr-2">
                          <AvatarImage src="/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png" alt="Member" />
                        </Avatar>
                        <div>
                          <div class="font-medium text-sm">Trưởng nhóm biên tập</div>
                          <div class="text-xs text-gray-500">Quản trị viên</div>
                        </div>
                      </div>
                      <LucideMoreVertical class="h-4 w-4 text-gray-400" />
                    </div>
                    
                    <div class="flex items-center justify-between">
                      <div class="flex items-center">
                        <Avatar class="h-8 w-8 mr-2">
                          <AvatarImage src="/lovable-uploads/59a866ba-9168-4790-8693-3dd5da57d255.png" alt="Member" />
                        </Avatar>
                        <div>
                          <div class="font-medium text-sm">Thành viên biên tập</div>
                          <div class="text-xs text-gray-500">Thành viên</div>
                        </div>
                      </div>
                      <LucideMoreVertical class="h-4 w-4 text-gray-400" />
                    </div>
                  </div>
                  <Button variant="ghost" class="w-full mt-3 text-primary">
                    Xem tất cả thành viên
                  </Button>
                </div>
              </template>
            </div>
          </div>
        </div>
      </CardContent>
    </Card>
  </div>
</template>