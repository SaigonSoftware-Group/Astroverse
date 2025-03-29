<script>
import { defineAsyncComponent } from 'vue';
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
  FileText,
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
import { useToast } from '../../components/ui/toast';
import { storiesData } from '../../data/storiesData';
import { getNovelById, deleteNovelById } from '../../services/contentService';

const StoryStatusBadge = defineAsyncComponent(() =>
  import('../../components/stories/StoryStatusBadge.vue')
);

export default {
  props: {
    novelID: {
      type: String,
      required: true,
    },
  },
  components: {
    Badge,
    Button,
    Card,
    CardContent,
    CardDescription,
    CardFooter,
    CardHeader,
    CardTitle,
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableHeader,
    TableRow,
    Tabs,
    TabsContent,
    TabsList,
    TabsTrigger,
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
    FileText,
    Dialog,
    DialogContent,
    DialogDescription,
    DialogHeader,
    DialogFooter,
    DialogTitle,
    DialogClose,
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
    StoryStatusBadge,
  },
  data() {
    return {
      activeTab: 'overview',
      selectedChapter: null,
      openDialog: false,
      openApproveDialog: false,
      openRejectDialog: false,
      actionTarget: 'story',
      selectedChapterId: null,
      stories: storiesData,
      toast: useToast().toast,

      story: [],

      openDeleteDialog: false,
    };
  },
  computed: {
    id() {
      const route = useRoute();
      return route.params.id;
    },
    // story() {
    //   return this.stories.find((s) => s.id === this.id);
    // },
    currentChapter() {
      return this.story?.chapters?.find((c) => c.id === this.selectedChapter);
    },
  },
  methods: {
    async fetchNovelById() {
      try {
        if (!this.novelID) {
          console.log('No novel found');
          return;
        }

        console.log('Fetch novel by ID: ', this.novelID);
        const res = await getNovelById(this.novelID);
        console.log('Fetch novel by ID: ', res.payload);
        this.story = res.payload;
      } catch (error) {
        console.log('Get novel failed: ', error);
      }
    },


    async handleDeleteStory() {
      try {
        // Gọi API để xóa truyện
        const response = await deleteNovelById(this.story.id); // Giả sử bạn có API `deleteNovelById`
        
        console.log('Delete story response:', response);


        // Hiển thị thông báo thành công
        this.toast({
          title: 'Thành công',
          description: `Truyện "${this.story.title}" đã được xóa.`,
          variant: 'success',
        });

        // Đóng pop-up và chuyển hướng về danh sách truyện
        this.openDeleteDialog = false;
        this.$router.push('/admin/StoriesManagement');
        
      } catch (error) {
        console.error('Error deleting story:', error);

        // Hiển thị thông báo lỗi
        this.toast({
          title: 'Lỗi',
          description: 'Không thể xóa truyện. Vui lòng thử lại sau.',
          variant: 'destructive',
        });
      }
    },



    handleViewChapter(chapterId) {
      this.selectedChapter = chapterId;
      this.openDialog = true;
    },
    handleApproveRequest(target, chapterId) {
      this.actionTarget = target;
      if (target === 'chapter' && chapterId) {
        this.selectedChapterId = chapterId;
      }
      this.openApproveDialog = true;
    },
    handleRejectRequest(target, chapterId) {
      this.actionTarget = target;
      if (target === 'chapter' && chapterId) {
        this.selectedChapterId = chapterId;
      }
      this.openRejectDialog = true;
    },
    handleApproveStory() {
      if (this.actionTarget === 'story') {
        this.toast({
          title: 'Đã duyệt truyện',
          description: `Truyện "${this.story?.title}" đã được duyệt thành công.`,
        });
      } else {
        const chapter = this.story?.chapters?.find((c) => c.id === this.selectedChapterId);
        if (chapter) {
          this.toast({
            title: 'Đã duyệt chương',
            description: `Chương "${chapter.title}" đã được duyệt thành công.`,
          });
        }
      }
      this.openApproveDialog = false;
      if (this.openDialog && this.actionTarget === 'chapter') {
        this.openDialog = false;
      }
    },
    handleRejectStory() {
      if (this.actionTarget === 'story') {
        this.toast({
          title: 'Đã từ chối truyện',
          description: `Truyện "${this.story?.title}" đã bị từ chối.`,
          variant: 'destructive',
        });
      } else {
        const chapter = this.story?.chapters?.find((c) => c.id === this.selectedChapterId);
        if (chapter) {
          this.toast({
            title: 'Đã từ chối chương',
            description: `Chương "${chapter.title}" đã bị từ chối.`,
            variant: 'destructive',
          });
        }
      }
      this.openRejectDialog = false;
      if (this.openDialog && this.actionTarget === 'chapter') {
        this.openDialog = false;
      }
    },
    setOpenDialog(value) {
      this.openDialog = value;
    },
    setOpenApproveDialog(value) {
      this.openApproveDialog = value;
    },
    setOpenRejectDialog(value) {
      this.openRejectDialog = value;
    },
    setActiveTab(tab) {
      this.activeTab = tab;
    },
    getStatusLabel(status) {
      switch (status) {
        case 'Completed':
          return 'Đã hoàn tất';
        case 'Ongoing':
          return 'Đang hoàn thiện';
        case 'Hidden':
          return 'Đã ẩn';
        // default:
        //   return status.charAt(0).toUpperCase() + status.slice(1);
      }
    },
  },
  mounted() {
    this.fetchNovelById();
  },
};
</script>
<template>
  <div v-if="!story" class="flex flex-col items-center justify-center h-[70vh]">
    <h2 class="text-2xl font-bold">Truyện không tồn tại</h2>
    <p class="text-muted-foreground mb-4">Truyện bạn đang tìm kiếm không tồn tại hoặc đã bị xóa</p>
    <Button @click="this.$router.push('/admin/StoriesManagement')">
      Quay lại danh sách truyện
    </Button>
  </div>

  <div v-else class="space-y-6 animate-fadeIn">
    <div class="flex items-center gap-2">
      <Button variant="outline" size="icon" @click="this.$router.push('/admin/StoriesManagement')">
        <ArrowLeft class="h-4 w-4" />
      </Button>
      <h1 class="text-3xl font-bold tracking-tight">{{ story.title }}</h1>
      <StoryStatusBadge :status="story.status" :label="getStatusLabel(story.status)" />

      <!-- Delete button -->
      <Button variant="outline"
        class="text-red-500 hover:text-red-700 hover:bg-red-50 border-red-500 hover:border-red-700 ml-auto"
        @click="openDeleteDialog = true">
        Xóa truyện
      </Button>
    </div>


    <!-- Pop-up xác nhận xóa -->
    <AlertDialog :open="openDeleteDialog" @update:open="openDeleteDialog = $event">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Xác nhận xóa truyện</AlertDialogTitle>
          <AlertDialogDescription>
            Bạn có chắc chắn muốn xóa truyện "{{ story.title }}"? 
            <br />
            Hành động này không thể hoàn tác.
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Hủy</AlertDialogCancel>
          <AlertDialogAction class="bg-red-600 hover:bg-red-700" @click="handleDeleteStory">
            <XCircle class="mr-2 h-4 w-4" />
            Xác nhận xóa
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>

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
            <img :src="story.coverArt" :alt="story.title" class="rounded-md w-full max-w-xs object-cover shadow-md" />
          </div>

          <div class="space-y-2 pt-4">
            <div class="flex items-start gap-2">
              <User class="h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Tác giả</p>
                <p class="text-base font-normal">{{ story.authors }}</p>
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
                  <Badge v-for="(tag, index) in story.genres" :key="index" variant="secondary"
                    class="bg-blue-100 text-blue-800 hover:bg-blue-200 text-base">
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
            <p class="text-lg font-bold">{{ story.totalViews }}</p>
            <p class="text-xs text-muted-foreground">Lượt xem</p>
          </div>

          <div class="flex flex-col items-center">
            <Heart class="h-5 w-5 text-muted-foreground" />
            <p class="text-lg font-bold">{{ story.totalLikes }}</p>
            <p class="text-xs text-muted-foreground">Lượt thích</p>
          </div>

          <div class="flex flex-col items-center">
            <MessageSquare class="h-5 w-5 text-muted-foreground" />
            <p class="text-lg font-bold">{{ story.totalComments }}</p>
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
                      <p class="text-3xl font-bold">{{ story.totalViews }}</p>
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
    <Dialog :open="openDialog" @update:open="setOpenDialog">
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
          <Button variant="outline" class="text-green-600 hover:text-green-700 hover:bg-green-50 border-green-600"
            @click="handleApproveRequest('chapter', currentChapter?.id)">
            <Check class="mr-2 h-4 w-4" />
            Duyệt truyện
          </Button>
          <Button variant="outline" class="text-red-500 hover:text-red-700 hover:bg-red-50 border-red-500"
            @click="handleRejectRequest('chapter', currentChapter?.id)">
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
          <AlertDialogAction class="bg-green-600 hover:bg-green-700" @click="handleApproveStory">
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
          <AlertDialogAction class="bg-red-600 hover:bg-red-700" @click="handleRejectStory">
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
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}
</style>