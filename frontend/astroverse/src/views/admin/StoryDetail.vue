<script>
import { reactive } from 'vue';
import { defineAsyncComponent } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { Badge } from '../../components/ui/badge';
import { Input } from '../../components/ui/input';
import { Label } from '../../components/ui/label';
import { Textarea } from '../../components/ui/textarea';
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
import { getNovelById, deleteNovelById, createChapter, updateNovelById, deleteChapterById, updateChapterById } from '../../services/contentService';
import GenreMixin from '../../mixins/GenreMixin';
import DateFormatMixin from '../../mixins/DateFormatMixin';
import ChapterMixin from '../../mixins/ChapterMixin';

const StoryStatusBadge = defineAsyncComponent(() =>
  import('../../components/stories/StoryStatusBadge.vue')
);

export default {
  mixins: [GenreMixin, DateFormatMixin, ChapterMixin],
  props: {
    novelID: {
      type: String,
      required: true,
    },
  },
  components: {
    Input,
    Label,
    Textarea,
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
      openUpdateDialog: false,
      openDeleteDialog: false,
      actionTarget: 'story',
      selectedChapterId: null,
      stories: storiesData,
      toast: useToast().toast,

      story: [],
      currentChapter: {},
      openAddChapterModal: false,
      chapterData: {
        novelId: this.novelID,
        title: '',
        content: '',
        chapterNumber: 0,
        isPremium: false,
      },
    };
  },
  computed: {
    id() {
      const route = useRoute();
      return route.params.id;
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
        this.story = res.payload;

        if (!this.story.chapterList) {
          this.story.chapterList = [];
        }

        this.fetchGenreById(this.story.genreList);
        this.fetchChapterById(this.story.chapterList);

        console.log('Fetch novel by ID: ', this.story);
      } catch (error) {
        console.log('Get novel failed: ', error);
      }
    },

    async handleDeleteStory() {
      try {
        // Gọi API để xóa truyện
        const response = await deleteNovelById(this.story.id);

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

    ///////////////////////////////////////////////////////////////////////////////
    // Handle for CHAPTERS
    async handleAddChapter() {

      console.log('Chapter data is:', this.chapterData);

      if (!this.chapterData.title.trim() || !this.chapterData.content.trim()) {
        this.toast({
          title: 'Lỗi',
          description: 'Vui lòng nhập đầy đủ thông tin chương.',
          variant: 'destructive',
        });
        return;
      }

      try {
        // Gọi API để thêm chương mới (giả sử bạn có API addChapter)
        const response = await createChapter(this.chapterData);

        console.log('Add chapter response:', response.payload);
        // Thêm chương mới vào danh sách chương
        this.story.chapterList.push(response.payload.id);

        await updateNovelById(this.novelID, {
          title: this.story.title,
          chapterList: this.story.chapterList,
        });


        // Hiển thị thông báo thành công
        this.toast({
          title: 'Thành công',
          description: `Chương "${this.chapterData.title}" đã được thêm.`,
          variant: 'success',
        });

        // Fetch lại danh sách chương
        this.fetchChapterById(this.story.chapterList);

        // Reset dữ liệu chương mới
        this.chapterData = {
          novelId: this.novelID,
          title: '',
          content: '',
          chapterNumber: 0,
          isPremium: false,
        };

        // Đóng modal và reset dữ liệu
        this.openAddChapterModal = false;
        // this.newChapter = { title: '', content: '', chapterNumber: 0, isPremium: false };
      } catch (error) {
        console.error('Error adding chapter:', error);
        this.toast({
          title: 'Lỗi',
          description: 'Không thể thêm chương. Vui lòng thử lại sau.',
          variant: 'destructive',
        });
      }
    },

    async handleUpdateChapter(chapterId) {
      try {

        const chapterUpdateData = {
          title: this.currentChapter.title,
          chapterNumber: this.currentChapter.chapterNumber,
          status: this.currentChapter.status,
          content: this.currentChapter.content,
          isPremium: this.currentChapter.premium,
        };


        // Gọi API để cập nhật chương
        const response = await updateChapterById(chapterId, chapterUpdateData);

        console.log('Update chapter response:', response);

        // Hiển thị thông báo thành công
        this.toast({
          title: 'Thành công',
          description: `Chương "${this.currentChapter.title}" đã được cập nhật.`,
          variant: 'success',
        });

        // Fetch lại danh sách chương
        this.fetchChapterById(this.story.chapterList);

        // Đóng modal và reset dữ liệu
        this.openUpdateDialog = false;
        this.openDialog = false;
      } catch (error) {
        console.error('Error updating chapter:', error);
        this.toast({
          title: 'Lỗi',
          description: 'Không thể cập nhật chương. Vui lòng thử lại sau.',
          variant: 'destructive',
        });
      }
    },

    async handleDeleteChapter(chapterId) {
      try {
        // Gọi API để xóa chương
        const response = await deleteChapterById(chapterId);

        console.log('Delete chapter response:', response);

        // Hiển thị thông báo thành công
        this.toast({
          title: 'Thành công',
          description: `Chương "${this.currentChapter.title}" đã được xóa.`,
          variant: 'success',
        });

        // Xóa chương khỏi danh sách chương
        this.story.chapterList = this.story.chapterList.filter((cId) => cId !== chapterId);

        // Fetch lại danh sách chương
        this.fetchChapterById(this.story.chapterList);

        // Đóng modal và reset dữ liệu
        this.openDeleteDialog = false;
        this.openDialog = false;
      } catch (error) {
        console.error('Error deleting chapter:', error);
        this.toast({
          title: 'Lỗi',
          description: 'Không thể xóa chương. Vui lòng thử lại sau.',
          variant: 'destructive',
        });
      }
    },

    handleViewChapter(chapterId) {
      this.selectedChapter = chapterId;

      const chapter = this.chapters?.find((c) => c.id === chapterId);
      // Copy
      this.currentChapter = chapter ? { ...chapter } : null;

      this.openDialog = true;
    },

    handleUpdateRequest(target, chapterId) {
      this.actionTarget = target;
      if (target === 'chapter' && chapterId) {
        this.selectedChapterId = chapterId;
      }
      this.openUpdateDialog = false;
      this.$nextTick(() => {
        this.openUpdateDialog = true;
      });
    },
    handleDeleteRequest(target, chapterId) {
      this.actionTarget = target;
      if (target === 'chapter' && chapterId) {
        this.selectedChapterId = chapterId;
      }
      this.openDeleteDialog = false;
      this.$nextTick(() => {
        this.openDeleteDialog = true;
      });
    },
    handleApproveStory() {
      if (this.actionTarget === 'story') {
        this.toast({
          title: 'Đã duyệt truyện',
          description: `Truyện "${this.story?.title}" đã được duyệt thành công.`,
        });
      } else {
        const chapter = this.story?.chapterList?.find((c) => c.id === this.selectedChapterId);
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
        const chapter = this.story?.chapterList?.find((c) => c.id === this.selectedChapterId);
        if (chapter) {
          this.toast({
            title: 'Đã từ chối chương',
            description: `Chương "${chapter.title}" đã bị từ chối.`,
            variant: 'destructive',
          });
        }
      }
      this.openDeleteDialog = false;
      if (this.openDialog && this.actionTarget === 'chapter') {
        this.openDialog = false;
      }
    },
    setOpenDialog(value) {
      this.openDialog = value;
    },
    setOpenUpdateDialog(value) {
      this.openApproveDialog = value;
    },
    setOpenDeleteDialog(value) {
      this.openDeleteDialog = value;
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

          <!-- CoverArt -->
          <div class="flex flex-shrink-0 h-96 justify-center">
            <img :src="story.coverArt" :alt="story.title" class="rounded-md w-full max-w-xs object-cover shadow-md" />
          </div>

          <div class="space-y-2 pt-4">

            <!-- Author -->
            <div class="flex items-start gap-2">
              <User class="h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Tác giả</p>
                <p class="text-base font-normal">{{ story.authors }}</p>
              </div>
            </div>


            <!-- Create at -->
            <div class="flex items-start gap-2">
              <Calendar class="h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Ngày tạo</p>
                <p class="text-base font-normal">{{ formatedDate(story.created) }}</p>
              </div>
            </div>

            <!-- Update at -->
            <div class="flex items-start gap-2">
              <Clock class="h-4 w-4 mt-1 text-muted-foreground font-bold" />
              <div>
                <p class="text-xl font-bold">Cập nhật lần cuối</p>
                <p class="text-base font-normal">{{ formatedDate(story.updated) }}</p>
              </div>
            </div>

            <!-- Genres -->
            <div class="flex items-start gap-2">
              <BookOpen class="flex-shrink-0 h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Thể loại</p>
                <div class="flex flex-wrap gap-2 mt-1">
                  <Badge v-for="(genre, index) in genres" :key="index" variant="secondary"
                    class="bg-blue-100 text-blue-800 hover:bg-blue-200 text-base">
                    {{ genre }}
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
                      <p class="text-3xl font-bold">{{ story.chapterList?.length || 0 }}</p>
                    </CardContent>
                  </Card>

                  <Card>
                    <CardHeader class="py-4">
                      <CardTitle class="text-base">Tỉ lệ hoàn thành</CardTitle>
                    </CardHeader>
                    <CardContent>
                      <p class="text-3xl font-bold">{{ story.chapterCount > 0 ? (story.chapterList.length / story.chapterCount * 100).toFixed(2) : 0}}%</p>
                    </CardContent>
                  </Card>

                  <Card>
                    <CardHeader class="py-4">
                      <CardTitle class="text-base">Đánh giá trung bình</CardTitle>
                    </CardHeader>
                    <CardContent>
                      <p class="text-3xl font-bold">{{ story.ratingAverage }}/5</p>
                    </CardContent>
                  </Card>

                  <Card>
                    <CardHeader class="py-4">
                      <CardTitle class="text-base">Số lượt đọc</CardTitle>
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
                <h3 class="text-xl font-bold">Danh sách chương ({{ story.chapterList?.length || 0 }})</h3>

                <div class="flex gap-1">
                  <!-- Nút Thêm chương -->
                  <Button variant="outline"
                    class="text-blue-600 hover:text-blue-700 hover:bg-blue-50 border-blue-600 hover:border-blue-700"
                    @click="openAddChapterModal = true">
                    <FileText class="mr-2 h-4 w-4" />
                    Thêm chương
                  </Button>
                </div>


                <!-- Modal Thêm chương -->
                <Dialog :open="openAddChapterModal" @update:open="openAddChapterModal = $event">
                  <DialogContent class="max-w-xl p-6 rounded-2xl shadow-lg">
                    <DialogHeader class="mb-4">
                      <DialogTitle class="text-2xl font-bold text-gray-800">✍️ Thêm chương mới</DialogTitle>
                      <DialogDescription class="text-sm text-gray-500">
                        Điền đầy đủ thông tin bên dưới để tạo chương mới cho truyện.
                      </DialogDescription>
                    </DialogHeader>

                    <!-- Form Fields -->
                    <div class="space-y-4">
                      <!-- Chương số -->
                      <div>
                        <Label for="chapterNumber" class="text-sm font-medium text-gray-700">Chương số</Label>
                        <Input id="chapterNumber" type="number" min="1" v-model.number="chapterData.chapterNumber"
                          placeholder="Ví dụ: 1"
                          class="w-full mt-1 p-2 border rounded-md focus:ring-2 focus:ring-blue-500" />
                      </div>

                      <!-- Tên chương -->
                      <div>
                        <Label for="chapterTitle" class="text-sm font-medium text-gray-700">Tên chương</Label>
                        <Input id="chapterTitle" v-model="chapterData.title" placeholder="Ví dụ: Hành trình bắt đầu"
                          class="w-full mt-1 p-2 border rounded-md focus:ring-2 focus:ring-blue-500" />
                      </div>

                      <!-- Nội dung chương -->
                      <div>
                        <Label for="chapterContent" class="text-sm font-medium text-gray-700">Nội dung chương</Label>
                        <Textarea id="chapterContent" v-model="chapterData.content" rows="8"
                          placeholder="Nhập nội dung chương ở đây..."
                          class="w-full mt-1 p-2 border rounded-md focus:ring-2 focus:ring-blue-500 resize-none" />
                      </div>

                      <!-- Checkbox Premium -->
                      <div class="flex items-center space-x-2 mt-2">
                        <input id="isPremium" type="checkbox" v-model="chapterData.isPremium"
                          class="accent-green-600 w-4 h-4" />
                        <Label for="isPremium" class="text-sm text-gray-700">Chương trả phí (Premium)</Label>
                      </div>
                    </div>

                    <!-- Footer -->
                    <DialogFooter class="mt-6 flex justify-end gap-3">
                      <Button variant="ghost" class="text-gray-600 hover:text-black"
                        @click="openAddChapterModal = false">
                        Hủy
                      </Button>

                      <Button class="bg-green-600 hover:bg-green-700 text-white" @click="handleAddChapter">
                        <Check class="mr-2 h-4 w-4" />
                        Thêm chương
                      </Button>
                    </DialogFooter>
                  </DialogContent>
                </Dialog>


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
                    <TableRow v-if="!story.chapterList || story.chapterList.length === 0">
                      <TableCell :colspan="5" class="text-center py-6 text-gray-500">
                        Chưa có chương nào
                      </TableCell>
                    </TableRow>
                    <TableRow v-else
                      v-for="(chapter, index) in chapters.sort((a, b) => a.chapterNumber - b.chapterNumber)"
                      :key="chapter.id">
                      <TableCell>{{ chapter.chapterNumber }}</TableCell>
                      <TableCell class="font-medium">{{ chapter.title }}</TableCell>
                      <TableCell>{{ formatedDate(chapter.created) || 'N/A' }}</TableCell>
                      <TableCell>
                        <Badge class="flex whitespace-nowrap w-fit" :variant="chapter.premium ? 'secondary' : 'default'">
                          {{ chapter.premium ? 'Premium' : 'Công khai' }}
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

          <DialogTitle>
            <div class="flex items-center gap-2">
              <FileText class="h-5 w-5 text-muted-foreground" />
              <span class="text-lg font-bold">Tên chương số:</span>
              <Input v-model="currentChapter.chapterNumber" type="number" min="1"
                class="w-16 text-center border rounded-md p-1" />
            </div>
            <Input v-model="currentChapter.title" placeholder="Nhập tiêu đề chương"
              class="w-full border rounded-md p-2 mt-1" />
          </DialogTitle>

          <DialogDescription v-if="currentChapter?.created">
            Ngày phát hành: {{ formatedDate(currentChapter.created) }}
          </DialogDescription>
        </DialogHeader>

        <!-- Nội dung chương -->
        <div class="mt-4">
          <Textarea v-model="currentChapter.content" rows="8" placeholder="Nhập nội dung chương"
            class="w-full border rounded-md p-2 resize-none" />
        </div>

        <!-- Nút bật/tắt isPremium -->
        <div class="flex items-center space-x-2 mt-4">
          <input id="isPremium" type="checkbox" v-model="currentChapter.premium" class="accent-green-600 w-4 h-4" />
          <label for="isPremium" class="text-sm text-gray-700">Chương trả phí (Premium)</label>
        </div>

        <DialogFooter class="mt-6 flex justify-end gap-2">
          <!-- Nút Lưu -->
          <Button variant="outline" class="text-green-600 hover:text-green-700 hover:bg-green-50 border-green-600"
            @click="handleUpdateRequest('chapter', currentChapter?.id)">
            <Check class="mr-2 h-4 w-4" />
            Lưu thay đổi
          </Button>

          <!-- Nút Xóa -->
          <Button variant="outline" class="text-red-500 hover:text-red-700 hover:bg-red-50 border-red-500"
            @click="handleDeleteRequest('chapter', currentChapter?.id)">
            <XCircle class="mr-2 h-4 w-4" />
            Xoá chương này
          </Button>

          <!-- Nút Đóng -->
          <DialogClose as-child>
            <Button variant="outline">Đóng</Button>
          </DialogClose>
        </DialogFooter>
      </DialogContent>
    </Dialog>
    <!-- Approve Confirmation Dialog -->
    <AlertDialog :open="openUpdateDialog" @update:open="setOpenUpdateDialog">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Xác nhận lưu thay đổi</AlertDialogTitle>
          <AlertDialogDescription>
            {{ actionTarget === 'story' ?
              `Bạn có chắc chắn muốn duyệt truyện "${story.title}"?` :
              `Bạn có chắc chắn muốn duyệt chương "${currentChapter?.title}" này?` }}
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Hủy</AlertDialogCancel>
          <AlertDialogAction class="bg-green-600 hover:bg-green-700" @click="handleUpdateChapter(currentChapter?.id)">
            <Check class="mr-2 h-4 w-4" />
            Xác nhận
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
    <!-- Reject Confirmation Dialog -->
    <AlertDialog :open="openDeleteDialog" @update:open="setOpenDeleteDialog">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Xác nhận xoá</AlertDialogTitle>
          <AlertDialogDescription>
            {{ actionTarget === 'story' ?
              `Bạn có chắc chắn muốn từ chối truyện "${story.title}"?` :
              `Bạn có chắc chắn muốn xoá chương "${currentChapter?.title}" này? Hành động này không thể hoàn tác.` }}
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Hủy</AlertDialogCancel>
          <AlertDialogAction class="bg-red-600 hover:bg-red-700" @click="handleDeleteChapter(currentChapter?.id)">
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