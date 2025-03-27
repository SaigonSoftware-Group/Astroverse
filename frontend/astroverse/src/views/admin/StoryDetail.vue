<script setup lang="ts">
import { ref, computed, defineAsyncComponent } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { Badge } from '../../components/ui/badge';
import { Button } from '../../components/ui/button';
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from '../../components/ui/card';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '../../components/ui/table';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../../components/ui/tabs';
import { 
  ArrowLeft, 
  BookOpen, 
  Calendar, 
  Clock, 
  Heart, 
  MessageSquare, 
  Eye, 
  User, 
  CheckCircle, 
  X,
  Check, 
  XCircle, 
  FileText 
} from 'lucide-vue-next';
import { 
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogFooter,
  DialogTitle,
  DialogClose,
} from '../../components/ui/dialog';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '../../components/ui/alert';
// Fix: Import only useToast, not both useToast and toast
import { useToast } from '../../components/ui/toast';
import { storiesData } from '../../data/storiesData';

const StoryStatusBadge = defineAsyncComponent(() => 
  import('../../components/stories/StoryStatusBadge.vue')
);

const route = useRoute();
const router = useRouter();
// Fix: Get toast function from useToast()
const { toast } = useToast();

// State management
const activeTab = ref('overview');
const selectedChapter = ref<number | null>(null);
const openDialog = ref(false);

const openApproveDialog = ref(false);
const openRejectDialog = ref(false);
const actionTarget = ref<'story' | 'chapter'>('story');
const selectedChapterId = ref<number | null>(null);

// Get story ID from route params and find the story
const id = computed(() => route.params.id as string);
const story = computed(() => storiesData.find(s => s.id === id.value));
const currentChapter = computed(() => 
  story.value?.chapters?.find(c => c.id === selectedChapter.value)
);

// Event handlers
const handleViewChapter = (chapterId: number) => {
  selectedChapter.value = chapterId;
  openDialog.value = true;
};

const handleApproveRequest = (target: 'story' | 'chapter', chapterId?: number) => {
  actionTarget.value = target;
  if (target === 'chapter' && chapterId) {
    selectedChapterId.value = chapterId;
  }
  openApproveDialog.value = true;
};

const handleRejectRequest = (target: 'story' | 'chapter', chapterId?: number) => {
  actionTarget.value = target;
  if (target === 'chapter' && chapterId) {
    selectedChapterId.value = chapterId;
  }
  openRejectDialog.value = true;
};

const handleApproveStory = () => {
  if (actionTarget.value === 'story') {
    toast({
      title: "Đã duyệt truyện",
      description: `Truyện "${story.value?.title}" đã được duyệt thành công.`,
    });
  } else {
    const chapter = story.value?.chapters?.find(c => c.id === selectedChapterId.value);
    if (chapter) {
      toast({
        title: "Đã duyệt chương",
        description: `Chương "${chapter.title}" đã được duyệt thành công.`,
      });
    }
  }
  
  openApproveDialog.value = false;
  if (openDialog.value && actionTarget.value === 'chapter') {
    openDialog.value = false;
  }
};

const handleRejectStory = () => {
  if (actionTarget.value === 'story') {
    toast({
      title: "Đã từ chối truyện",
      description: `Truyện "${story.value?.title}" đã bị từ chối.`,
      variant: "destructive",
    });
  } else {
    const chapter = story.value?.chapters?.find(c => c.id === selectedChapterId.value);
    if (chapter) {
      toast({
        title: "Đã từ chối chương",
        description: `Chương "${chapter.title}" đã bị từ chối.`,
        variant: "destructive",
      });
    }
  }
  
  openRejectDialog.value = false;
  if (openDialog.value && actionTarget.value === 'chapter') {
    openDialog.value = false;
  }
};

// Dialog control functions
const setOpenDialog = (value: boolean) => {
  openDialog.value = value;
};

const setOpenApproveDialog = (value: boolean) => {
  openApproveDialog.value = value;
};

const setOpenRejectDialog = (value: boolean) => {
  openRejectDialog.value = value;
};

// Fix: Add a test function for debugging toast
const testToast = () => {
  console.log("Testing toast");
  toast({
    title: "Test Toast",
    description: "This is a test toast notification",
    duration: 3000,
  });
};

// Tab handling
const setActiveTab = (tab: string) => {
  activeTab.value = tab;
};

const getStatusLabel = (status: string) => {
  switch (status) {
    case 'completed':
      return 'Đã hoàn tất';
    case 'in progress':
      return 'Đang hoàn thiện';
    case 'hidden':
      return 'Đã ẩn';
    default:
      // Nếu trạng thái khác, giữ nguyên trạng thái ban đầu (đầu chữ in hoa)
      return status.charAt(0).toUpperCase() + status.slice(1);
  }
}
</script>

<template>
  <div v-if="!story" class="flex flex-col items-center justify-center h-[70vh]">
    <h2 class="text-2xl font-bold">Truyện không tồn tại</h2>
    <p class="text-muted-foreground mb-4">Truyện bạn đang tìm kiếm không tồn tại hoặc đã bị xóa</p>
    <Button @click="router.push('/admin/StoriesManagement')">
      Quay lại danh sách truyện
    </Button>
  </div>

  <div v-else class="space-y-6 animate-fadeIn">
    <div class="flex items-center gap-2">
      <Button 
        variant="outline" 
        size="icon" 
        @click="router.push('/admin/StoriesManagement')"
      >
        <ArrowLeft class="h-4 w-4" />
      </Button>
      <h1 class="text-3xl font-bold tracking-tight">{{ story.title }}</h1>
      <StoryStatusBadge 
        :status="story.status" 
        :label="getStatusLabel(story.status)"
      />
    </div>

    <!-- Added test button for debugging toast -->
    <!-- <Button @click="testToast" variant="outline" class="text-sm">Test Toast</Button> -->

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <!-- Story Info Card -->
      <Card class="md:col-span-1">
        <CardHeader>
          <CardTitle>Thông tin chung</CardTitle>
        </CardHeader>
        <CardContent class="space-y-4">
          <div class="flex justify-center">
            <img 
              :src="story.coverImage" 
              :alt="story.title" 
              class="rounded-md w-full max-w-xs object-cover shadow-md"
            />
          </div>
          
          <div class="space-y-2 pt-4">
            <div class="flex items-start gap-2">
              <User class="h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Tác giả</p>
                <p class="text-base font-normal">{{ story.author }}</p>
              </div>
            </div>
            
            <div class="flex items-start gap-2">
              <BookOpen class="h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Thể loại</p>
                <p class="text-base font-normal">{{ story.genre }}</p>
              </div>
            </div>
            
            <div class="flex items-start gap-2">
              <Calendar class="h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Ngày tạo</p>
                <p class="text-base font-normal">{{ story.createdAt }}</p>
              </div>
            </div>
            
            <div class="flex items-start gap-2">
              <Clock class="h-4 w-4 mt-1 text-muted-foreground font-bold" />
              <div>
                <p class="text-xl font-bold">Cập nhật lần cuối</p>
                <p class="text-base font-normal">{{ story.createdAt }}</p>
              </div>
            </div>
            
            <div class="flex items-start gap-2">
              <BookOpen class="h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Thể loại</p>
                <div class="flex flex-wrap gap-2 mt-1">
                  <Badge 
                    v-for="(tag, index) in story.genre.split(',')" 
                    :key="index" 
                    variant="secondary" 
                    class="bg-blue-100 text-blue-800 hover:bg-blue-200 text-base"
                  >
                    {{ tag.trim() }}
                  </Badge>
                </div>
              </div>
            </div>
          </div>
        </CardContent>
        <CardFooter class="flex justify-center gap-4">
          <div class="flex flex-col items-center">
            <Eye class="h-5 w-5 text-muted-foreground" />
            <p class="text-lg font-bold">{{ story.views.toLocaleString() }}</p>
            <p class="text-xs text-muted-foreground">Lượt xem</p>
          </div>
          
          <div class="flex flex-col items-center">
            <Heart class="h-5 w-5 text-muted-foreground" />
            <p class="text-lg font-bold">{{ story.likes ? story.likes.toLocaleString() : '0' }}</p>
            <p class="text-xs text-muted-foreground">Lượt thích</p>
          </div>
          
          <div class="flex flex-col items-center">
            <MessageSquare class="h-5 w-5 text-muted-foreground" />
            <p class="text-lg font-bold">{{ story.comments ? story.comments.toLocaleString() : '0' }}</p>
            <p class="text-xs text-muted-foreground">Bình luận</p>
          </div>
        </CardFooter>
      </Card>
      
      <!-- Tabs Card -->
      <Card class="md:col-span-2">
        <Tabs :default-value="activeTab" :value="activeTab" @update:value="setActiveTab">
          <CardHeader>
            <TabsList>
              <TabsTrigger value="overview">Tổng quan</TabsTrigger>
              <TabsTrigger value="chapters">Danh sách chương</TabsTrigger>
              <TabsTrigger value="comments">Bình luận</TabsTrigger>
            </TabsList>
          </CardHeader>
          <CardContent class="p-6">
            <TabsContent value="overview" class="space-y-6">
              <div>
                <h3 class="text-xl font-bold mb-2">Mô tả truyện</h3>
                <p class="text-muted-foreground whitespace-pre-wrap">{{ story.description }}</p>
              </div>
              
              <div>
                <h3 class="text-xl font-bold mb-4">Thống kê chi tiết</h3>
                <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <Card>
                    <CardHeader class="py-4">
                      <CardTitle class="text-base">Tổng số chương</CardTitle>
                    </CardHeader>
                    <CardContent>
                      <p class="text-3xl font-bold">{{ story.chapters?.length || 0 }}</p>
                    </CardContent>
                  </Card>
                  
                  <Card>
                    <CardHeader class="py-4">
                      <CardTitle class="text-base">Tỉ lệ hoàn thành</CardTitle>
                    </CardHeader>
                    <CardContent>
                      <p class="text-3xl font-bold">{{ story.status === 'completed' ? '100%' : '75%' }}</p>
                    </CardContent>
                  </Card>
                  
                  <Card>
                    <CardHeader class="py-4">
                      <CardTitle class="text-base">Đánh giá trung bình</CardTitle>
                    </CardHeader>
                    <CardContent>
                      <p class="text-3xl font-bold">4.7/5</p>
                    </CardContent>
                  </Card>
                  
                  <Card>
                    <CardHeader class="py-4">
                      <CardTitle class="text-base">Số lần đọc</CardTitle>
                    </CardHeader>
                    <CardContent>
                      <p class="text-3xl font-bold">{{ story.views.toLocaleString() }}</p>
                    </CardContent>
                  </Card>
                </div>
              </div>
            </TabsContent>
            
            <TabsContent value="chapters" class="space-y-4">
              <div class="flex justify-between items-center">
                <h3 class="text-xl font-bold">Danh sách chương ({{ story.chapters?.length || 0 }})</h3>
                <!-- <div class="flex gap-2">
                  <Button 
                    variant="outline" 
                    class="text-green-600 hover:text-green-700 hover:bg-green-50 border-green-600 hover:border-green-700" 
                    @click="handleApproveStory"
                  >
                    <Check class="mr-2 h-4 w-4" /> 
                    Duyệt truyện
                  </Button>
                  <Button 
                    variant="outline" 
                    class="text-red-500 hover:text-red-700 hover:bg-red-50 border-red-500 hover:border-red-700"
                    @click="handleRejectStory"
                  >
                    <XCircle class="mr-2 h-4 w-4" /> 
                    Từ chối
                  </Button>
                </div> -->
              </div>
              
              <div class="rounded-md border">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead class="w-16">STT</TableHead>
                      <TableHead>Tên chương</TableHead>
                      <TableHead>Ngày phát hành</TableHead>
                      <TableHead>Trạng thái</TableHead>
                      <TableHead class="text-right">Thao tác</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    <TableRow v-for="(chapter, index) in story.chapters" :key="chapter.id">
                      <TableCell>{{ index + 1 }}</TableCell>
                      <TableCell class="font-medium">{{ chapter.title }}</TableCell>
                      <TableCell>{{ chapter.createdAt || 'N/A' }}</TableCell>
                      <TableCell>
                        <Badge :variant="chapter.isLocked ? 'secondary' : 'default'">
                          {{ chapter.isLocked ? 'Đã khóa' : 'Công khai' }}
                        </Badge>
                      </TableCell>
                      <TableCell class="text-right">
                        <div class="flex justify-end gap-2">
                          <Button variant="outline" size="icon" @click="handleViewChapter(chapter.id)">
                            <FileText :size="16" />
                          </Button>
                          <!-- <Button 
                            variant="outline" 
                            size="icon"
                            class="text-green-600 hover:text-green-700 hover:bg-green-50" 
                            @click="handleApproveStory"
                          >
                            <Check :size="16" />
                          </Button>
                          <Button 
                            variant="outline" 
                            size="icon"
                            class="text-red-500 hover:text-red-700 hover:bg-red-50" 
                            @click="handleRejectStory"
                          >
                            <XCircle :size="16" />
                          </Button> -->
                        </div>
                      </TableCell>
                    </TableRow>
                    <TableRow v-if="!story.chapters || story.chapters.length === 0">
                      <TableCell :colspan="5" class="text-center py-6 text-gray-500">
                        Chưa có chương nào
                      </TableCell>
                    </TableRow>
                  </TableBody>
                </Table>
              </div>
            </TabsContent>
            
            <TabsContent value="comments" class="space-y-4">
              <h3 class="text-xl font-bold">Bình luận của độc giả</h3>
              <div class="space-y-4">
                <Card v-for="i in 3" :key="i">
                  <CardHeader class="py-3">
                    <div class="flex justify-between items-start">
                      <div class="flex items-center gap-2">
                        <div class="w-10 h-10 rounded-full bg-gray-200 flex items-center justify-center">
                          <User :size="20" class="text-gray-500" />
                        </div>
                        <div>
                          <p class="font-medium">Độc giả {{ i }}</p>
                          <p class="text-xs text-muted-foreground">2 ngày trước</p>
                        </div>
                      </div>
                      <!-- <div class="flex gap-1">
                        <Button variant="outline" size="icon" class="h-8 w-8">
                          <CheckCircle :size="16" class="text-green-500" />
                        </Button>
                        <Button variant="outline" size="icon" class="h-8 w-8">
                          <X :size="16" class="text-red-500" />
                        </Button>
                      </div> -->
                    </div>
                  </CardHeader>
                  <CardContent class="py-2">
                    <p>Truyện hay quá! Cảm ơn tác giả đã cho ra mắt một tác phẩm tuyệt vời như vậy.</p>
                  </CardContent>
                </Card>
              </div>
            </TabsContent>
          </CardContent>
        </Tabs>
      </Card>
    </div>

    <!-- <div class="flex justify-end gap-4">
      <Button 
        variant="outline" 
        class="text-green-600 hover:text-green-700 hover:bg-green-50 border-green-600 hover:border-green-700"
        @click="handleApproveStory"
      >
        <Check class="mr-2 h-4 w-4" /> 
        Duyệt truyện
      </Button>
      
      <Button 
        variant="outline" 
        class="text-red-500 hover:text-red-700 hover:bg-red-50 border-red-500 hover:border-red-700"
        @click="handleRejectStory"
      >
        <XCircle class="mr-2 h-4 w-4" /> 
        Từ chối
      </Button>
    </div> -->

    <!-- Chapter Content Dialog -->
    <Dialog 
      :open="openDialog"
      @update:open="setOpenDialog"
    >
      <DialogContent class="max-w-3xl max-h-[80vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>{{ currentChapter?.title }}</DialogTitle>
          <DialogDescription v-if="currentChapter?.createdAt">
            Ngày phát hành: {{ currentChapter.createdAt }}
          </DialogDescription>
        </DialogHeader>
        <div class="mt-4 whitespace-pre-wrap">
          {{ currentChapter?.content }}
        </div>
        <DialogFooter class="mt-6 flex justify-end gap-2">
          <Button 
            variant="outline" 
            class="text-green-600 hover:text-green-700 hover:bg-green-50 border-green-600"
            @click="handleApproveRequest('chapter', currentChapter?.id)"
          >
            <Check class="mr-2 h-4 w-4" /> 
            Duyệt truyện
          </Button>
          <Button 
            variant="outline" 
            class="text-red-500 hover:text-red-700 hover:bg-red-50 border-red-500"
            @click="handleRejectRequest('chapter', currentChapter?.id)"
          >
            <XCircle class="mr-2 h-4 w-4" /> 
            Từ chối truyện
          </Button>
                    
          <DialogClose as-child>
            <Button variant="outline">Đóng</Button>
          </DialogClose>
        </DialogFooter>
      </DialogContent>
    </Dialog>

    <!-- Approve Confirmation Dialog -->
    <AlertDialog :open="openApproveDialog" @update:open="setOpenApproveDialog">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Xác nhận duyệt</AlertDialogTitle>
          <AlertDialogDescription>
            {{ actionTarget === 'story' ?
               `Bạn có chắc chắn muốn duyệt truyện "${story.title}"?` :
               `Bạn có chắc chắn muốn duyệt chương "${currentChapter?.title}" này?` }}
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Hủy</AlertDialogCancel>
          <AlertDialogAction
            class="bg-green-600 hover:bg-green-700"
            @click="handleApproveStory"
          >
            <Check class="mr-2 h-4 w-4" />
            Xác nhận duyệt
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
    <!-- Reject Confirmation Dialog -->
    <AlertDialog :open="openRejectDialog" @update:open="setOpenRejectDialog">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Xác nhận từ chối</AlertDialogTitle>
          <AlertDialogDescription>
            {{ actionTarget === 'story' ?
               `Bạn có chắc chắn muốn từ chối truyện "${story.title}"?` :
               `Bạn có chắc chắn muốn từ chối chương "${currentChapter?.title}" này?` }}
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Hủy</AlertDialogCancel>
          <AlertDialogAction
            class="bg-red-600 hover:bg-red-700"
            @click="handleRejectStory"
          >
            <XCircle class="mr-2 h-4 w-4" />
            Xác nhận từ chối
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>

  </div>
</template>

<style>
.animate-fadeIn {
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
</style>