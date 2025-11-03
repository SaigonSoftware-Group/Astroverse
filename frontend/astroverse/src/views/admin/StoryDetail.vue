<script>
import { reactive } from "vue";
import { List, MessageCircle, Pencil, Trash2 } from 'lucide-vue-next'

import { defineAsyncComponent } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Badge } from "../../components/ui/badge";
import { Input } from "../../components/ui/input";
import { Label } from "../../components/ui/label";
import { Textarea } from "../../components/ui/textarea";
import { Button } from "../../components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "../../components/ui/card";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "../../components/ui/table";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../../components/ui/tabs";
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
} from "lucide-vue-next";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogFooter,
  DialogTitle,
  DialogClose,
} from "../../components/ui/dialog";
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "../../components/ui/alert";
import { useToast } from "../../components/ui/toast";
import { storiesData } from "../../data/storiesData";
import {
  getNovelById,
  deleteNovelById,
  createChapter,
  updateNovelById,
  deleteChapterById,
  updateChapterById,
} from "../../services/contentService";
import GenreMixin from "../../mixins/GenreMixin";
import DateFormatMixin from "../../mixins/DateFormatMixin";
import ChapterMixin from "../../mixins/ChapterMixin";
import NovelMixin from "../../mixins/NovelMixin";
import AccountMixin from "../../mixins/UserAccount/AccountMixin";
import PagePagination from "../../components/PagePagination.vue";
import PaginationMixin from "../../mixins/PaginationMixin";

const StoryStatusBadge = defineAsyncComponent(() =>
  import("../../components/stories/StoryStatusBadge.vue")
);

export default {
  mixins: [GenreMixin, DateFormatMixin, NovelMixin, ChapterMixin, AccountMixin, PaginationMixin],
  props: {
    novelId: {
      type: String,
      required: true,
    },
  },
  components: {
    PagePagination,
    Trash2,
    Pencil,
    List,
    MessageCircle,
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
      activeTab: "overview",
      selectedChapter: null,
      openDialog: false,
      openUpdateDialog: false,
      openDeleteDialog: false,
      actionTarget: "story",
      selectedChapterId: null,
      stories: storiesData,
      toast: useToast().toast,

      story: [],
      currentChapter: {},
      openAddChapterModal: false,
      chapterData: {
        chapterId: "",
        novelId: this.novelId,
        title: "",
        content: "",
        chapterNumber: 0,
        isPremium: false,
      },
      deleteTarget: "",
      errorMessage: "",
    };
  },
  computed: {
    id() {
      const route = useRoute();
      return route.params.id;
    },
    getAuthorName() {
      return this.$store.getters.authors[this.story.authorId];
    }
  },

  methods: {

    async fetchNovel() {
      this.story = await this.fetchNovelById(this.novelId)

      if (!this.story.chapterList) {
        this.story.chapterList = [];
      }
      this.fetchGenreById(this.story.genreList);
      this.fetchChapterById(this.story.chapterList);
      console.log("Fetch novel by ID: ", this.story);
      console.log("Author is ", this.story.authorId);
    },

    handleEditNovel() {
      this.$router.push(`/admin/StoriesManagement/${this.novelId}/edit`);
    },

    async handleDeleteStory() {
      try {
        console.log("Deleting novel with ID:", this.novelId);
        const response = await deleteNovelById(this.novelId);
        console.log("Delete story response:", response);
        this.toast({
          title: "Thành công",
          description: `Truyện "${this.story.title}" đã được xóa.`,
          variant: "success",
        });
        // Close modal
        this.openDeleteDialog = false;
        this.$router.push("/admin/StoriesManagement");
      } catch (error) {
        console.error("Error deleting story:", error);
        this.toast({
          title: "Lỗi",
          description: "Không thể xóa truyện. Vui lòng thử lại sau.",
          variant: "destructive",
        });
      }
    },

    ///////////////////////////////////////////////////////////////////////////////
    // Handle for CHAPTERS
    isDuplicateChapterNumber(chapterNumber) {
      return this.chapters.some(
        (chapter) => chapter.chapterNumber === chapterNumber
      );
    },

    validateChapterNumber() {
      if (this.chapterData.chapterNumber <= 0) {
        this.errorMessage = "Số chương phải lớn hơn 0.";
        return true;
      }
      if (this.isDuplicateChapterNumber(this.chapterData.chapterNumber)) {
        this.errorMessage = `Chương số ${this.chapterData.chapterNumber} đã tồn tại.`;
        return true;
      }
      // If no error, reset error message
      this.errorMessage = "";
      return false;
    },

    async handleAddChapter() {
      console.log("Chapter data is:", this.chapterData);

      if (!this.chapterData.title.trim() || !this.chapterData.content.trim()) {
        this.toast({
          title: "Lỗi",
          description: "Vui lòng nhập đầy đủ thông tin chương.",
          variant: "destructive",
        });
        return;
      }

      if (this.validateChapterNumber()) return;

      try {
        const response = await createChapter(this.chapterData);
        console.log("Add chapter response:", response.payload);
        this.story.chapterList.push(response.payload.chapterId);

        await updateNovelById(this.novelId, {
          title: this.story.title,
          chapterList: this.story.chapterList,
        });

        this.toast({
          title: "Thành công",
          description: `Chương "${this.chapterData.title}" đã được thêm.`,
          variant: "success",
        });

        // Fetch chapter list again
        this.fetchChapterById(this.story.chapterList);

        // Reset data to default
        this.chapterData = {

          novelId: this.novelId,
          title: "",
          content: "",
          chapterNumber: 0,
          isPremium: false,
        };

        // close modal
        this.openAddChapterModal = false;
      } catch (error) {
        console.error("Error adding chapter:", error);
        this.toast({
          title: "Lỗi",
          description: "Không thể thêm chương. Vui lòng thử lại sau.",
          variant: "destructive",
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

        console.log("Update chapter response:", response);

        // Hiển thị thông báo thành công
        this.toast({
          title: "Thành công",
          description: `Chương "${this.currentChapter.title}" đã được cập nhật.`,
          variant: "success",
        });

        // Fetch lại danh sách chương
        this.fetchChapterById(this.story.chapterList);

        // close modal
        this.openUpdateDialog = false;
        this.openDialog = false;
      } catch (error) {
        console.error("Error updating chapter:", error);
        this.toast({
          title: "Lỗi",
          description: "Không thể cập nhật chương. Vui lòng thử lại sau.",
          variant: "destructive",
        });
      }
    },

    async handleDeleteChapter(chapterId) {
      try {
        const response = await deleteChapterById(chapterId);
        console.log("Delete chapter response:", response);
        this.toast({
          title: "Thành công",
          description: `Chương "${this.currentChapter.title}" đã được xóa.`,
          variant: "success",
        });
        // delete chapter from list
        this.story.chapterList = this.story.chapterList.filter(
          (cId) => cId !== chapterId
        );

        // console.log("Updated chapter list:", this.story.chapterList);

        // update story with new chapter list
        await updateNovelById(this.novelId, {
          title: this.story.title,
          chapterList: this.story.chapterList,
        });

        // fetch chapterlist again
        this.fetchChapterById(this.story.chapterList);
        // close modal
        this.openDeleteDialog = false;
        this.openDialog = false;
      } catch (error) {
        console.error("Error deleting chapter:", error);
        this.toast({
          title: "Lỗi",
          description: "Không thể xóa chương. Vui lòng thử lại sau.",
          variant: "destructive",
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

    // UPDATE
    handleUpdateRequest(target, chapterId) {
      this.actionTarget = target;
      if (target === "chapter" && chapterId) {
        this.selectedChapterId = chapterId;
        this.handleUpdateChapter(this.selectedChapterId);
      }
      this.openUpdateDialog = false;
      this.$nextTick(() => {
        this.openUpdateDialog = true;
      });
    },

    // DELETE
    handleDelete() {
      if (this.deleteTarget === 'novel') {
        this.handleDeleteStory();
      } else if (this.deleteTarget === 'chapter') {
        this.handleDeleteChapter(this.selectedChapterId);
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
        case "completed":
          return "Đã hoàn thành";
        case "ongoing":
          return "Đang tiến hành";
        case "hidden":
          return "Đã ẩn";
      }
    },
  },
  mounted() {
    this.fetchNovel();
  },
};
</script>
<template>
  <div v-if="!story" class="flex flex-col items-center justify-center h-[70vh] text-center space-y-4">
    <h2 class="text-2xl font-semibold text-red-600">Truyện không tồn tại</h2>
    <p class="text-sm text-muted-foreground max-w-md">
      Truyện bạn đang tìm kiếm không tồn tại hoặc đã bị xóa. Vui lòng kiểm tra lại đường
      dẫn hoặc quay lại danh sách.
    </p>
    <Button @click="this.$router.push('/admin/StoriesManagement')" class="bg-blue-600 hover:bg-blue-700 text-white">
      Quay lại danh sách truyện
    </Button>
  </div>

  <div v-else class="space-y-6 animate-fadeIn">
    <div class="flex items-center gap-4 flex-wrap">
      <Button variant="outline" size="icon" @click="this.$router.push('/admin/StoriesManagement')">
        <ArrowLeft class="h-4 w-4" />
      </Button>
      <h1 class="text-2xl md:text-3xl font-bold">{{ story.title }}</h1>
      <StoryStatusBadge :status="story.status" :label="getStatusLabel(story.status)" />
      <div class="ml-auto flex gap-2">
        <!-- Nút chỉnh sửa truyện -->
        <Button variant="outline"
          class="text-blue-600 border-blue-600 hover:text-white hover:bg-blue-600 hover:border-blue-600 transition"
          @click="handleEditNovel">
          <Pencil class="mr-2 h-4 w-4" />
          Chỉnh sửa truyện
        </Button>

        <!-- Nút xóa truyện -->
        <Button variant="outline"
          class="text-red-500 border-red-500 hover:text-white hover:bg-red-600 hover:border-red-600 transition"
          @click="() => { deleteTarget = 'novel', openDeleteDialog = true }">
          <Trash2 class="mr-2 h-4 w-4" />
          Xóa truyện
        </Button>
      </div>

    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <!-- Story Info Card -->
      <Card class="md:col-span-1">
        <CardHeader>
          <CardTitle>Thông tin chung</CardTitle>
        </CardHeader>
        <CardContent class="space-y-4">
          <!-- CoverArt -->
          <div class="flex justify-center">
            <img :src="story.coverArt" :alt="story.title"
              class="rounded-lg w-full max-w-xs aspect-[3/4] object-cover shadow-lg ring-1 ring-gray-200" />
          </div>

          <div class="space-y-2 pt-4">
            <!-- Author -->
            <div class="flex items-start gap-2">
              <User class="h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Tác giả</p>
                <p class="text-base font-normal">{{ getAuthorName || 'Đang tải' }}</p>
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
        <CardFooter class="flex justify-around pt-6 border-t text-center">
          <div class="flex flex-col items-center">
            <Eye class="h-5 w-5 text-muted-foreground" />
            <p class="text-lg font-semibold">{{ story.totalViews }}</p>
            <p class="text-xs text-muted-foreground">Lượt xem</p>
          </div>
          <div class="flex flex-col items-center">
            <Heart class="h-5 w-5 text-muted-foreground" />
            <p class="text-lg font-semibold">{{ story.totalLikes }}</p>
            <p class="text-xs text-muted-foreground">Lượt thích</p>
          </div>
          <div class="flex flex-col items-center">
            <MessageSquare class="h-5 w-5 text-muted-foreground" />
            <p class="text-lg font-semibold">{{ story.totalComments }}</p>
            <p class="text-xs text-muted-foreground">Bình luận</p>
          </div>
        </CardFooter>
      </Card>

      <!-- Tabs Card -->
      <Card class="md:col-span-2">
        <Tabs :default-value="activeTab" :value="activeTab" @update:value="setActiveTab">
          <CardHeader>
            <TabsList>
              <TabsTrigger value="overview">
                <FileText class="mr-1 h-4 w-4" /> Tổng quan
              </TabsTrigger>
              <TabsTrigger value="chapters">
                <List class="mr-1 h-4 w-4" /> Danh sách chương
              </TabsTrigger>
              <TabsTrigger value="comments">
                <MessageCircle class="mr-1 h-4 w-4" /> Bình luận
              </TabsTrigger>
            </TabsList>
          </CardHeader>
          <CardContent class="p-6">
            <TabsContent value="overview" class="space-y-6">
              <div>
                <h3 class="text-xl font-bold mb-2">Mô tả truyện</h3>
                <p class="text-muted-foreground whitespace-pre-wrap">
                  {{ story.description }}
                </p>
              </div>

              <div>
                <h3 class="text-xl font-bold mb-4">Thống kê chi tiết</h3>
                <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <Card>
                    <CardHeader class="py-4">
                      <CardTitle class="text-base">Tổng số chương</CardTitle>
                    </CardHeader>
                    <CardContent>
                      <p class="text-3xl font-bold">
                        {{ story.chapterList?.length || 0 }}
                      </p>
                    </CardContent>
                  </Card>

                  <Card>
                    <CardHeader class="py-4">
                      <CardTitle class="text-base">Tỉ lệ hoàn thành</CardTitle>
                    </CardHeader>
                    <CardContent>
                      <p class="text-3xl font-bold">
                        {{
                        story.chapterCount > 0
                        ? (
                        (story.chapterList.length / story.chapterCount) *
                        100
                        ).toFixed(2)
                        : 0
                        }}%
                      </p>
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
                <h3 class="text-xl font-bold">
                  Danh sách chương ({{ story.chapterList?.length || 0 }})
                </h3>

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

                    <!-- Hiển thị thông báo lỗi -->
                    <div v-if="errorMessage" class="text-red-500 text-sm mb-4 border border-red-500 rounded-md p-2">
                      <XCircle class="inline-block mr-1" /> {{ errorMessage }}
                    </div>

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
                      <Button type="button" variant="ghost" class="text-gray-600 hover:text-black"
                        @click="openAddChapterModal = false">
                        Hủy
                      </Button>

                      <Button type="button" class="bg-green-600 hover:bg-green-700 text-white"
                        @click="handleAddChapter">
                        <Check class="mr-2 h-4 w-4" />
                        Thêm chương
                      </Button>
                    </DialogFooter>
                  </DialogContent>
                </Dialog>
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
                    <TableRow v-else v-for="(chapter, index) in paginatedList('chapterList')" :key="chapter.id"
                      class="hover:bg-gray-50 even:bg-gray-50/50 transition">
                      <TableCell>{{ chapter.chapterNumber }}</TableCell>
                      <TableCell class="font-medium">{{ chapter.title }}</TableCell>
                      <TableCell>{{ formatedDate(chapter.created) || "N/A" }}</TableCell>
                      <TableCell>
                        <Badge class="flex items-center justify-center whitespace-nowrap w-max-fit"
                          :class="chapter.premium ? 'bg-yellow-500' : 'default'">
                          {{ chapter.premium ? "Premium" : "Public" }}
                        </Badge>
                      </TableCell>
                      <TableCell class="text-right">
                        <div class="flex justify-end gap-2">
                          <Button type="button" variant="outline" size="icon" @click="handleViewChapter(chapter.id)">
                            <FileText :size="16" />
                          </Button>
                        </div>
                      </TableCell>
                    </TableRow>
                  </TableBody>
                </Table>

                <div class="pt-4 mb-2">
                  <PagePagination :currentPage="this.pagination.chapterList.currentPage"
                    :totalPages="calculateTotalPages('chapterList')" @previousPage="previousPage('chapterList')"
                    @nextPage="nextPage('chapterList')" @goToPage="goToPage('chapterList', $event)" />
                </div>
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
                    <p>
                      Truyện hay quá! Cảm ơn tác giả đã cho ra mắt một tác phẩm tuyệt vời
                      như vậy.
                    </p>
                  </CardContent>
                </Card>
              </div>
            </TabsContent>

          </CardContent>
        </Tabs>
      </Card>
    </div>


    <!-- Chapter Content Dialog -->
    <Dialog :open="openDialog" @update:open="setOpenDialog">
      <DialogContent class="max-w-3xl max-h-[80vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>
            <div class="flex items-center gap-2">
              <FileText class="h-5 w-5 text-muted-foreground" />
              <span class="text-lg font-bold">Chương số:</span>
              <Input v-model="currentChapter.chapterNumber" type="number" min="1"
                class="w-16 text-center border rounded-md p-1" />
            </div>
            <!-- ID -->
            <div>
              <Label for="chapterId" class="text-sm font-bold text-gray-700">ID Chương</Label>
              <Input id="chapterTitle" v-model="currentChapter.chapterId" disabled
                class="w-full mt-1 p-2 border rounded-md focus:ring-2 focus:ring-blue-500" />
            </div>
            <div class="mt-2">
              <Label for="chapterId" class="text-sm font-bold text-gray-700">Tên chương:</Label>
              <Input v-model="currentChapter.title" placeholder="Nhập tiêu đề chương"
                class="w-full border rounded-md p-2 mt-1" />
            </div>
          </DialogTitle>

          <DialogDescription v-if="currentChapter?.created">
            Ngày phát hành: {{ formatedDate(currentChapter.created) }}
          </DialogDescription>
        </DialogHeader>

        <!-- Nội dung chương -->
        <div class="mt-4">
          <Textarea v-model="currentChapter.content" rows="10" placeholder="Nhập nội dung chương"
            class="w-full border rounded-md p-2" />
        </div>

        <!-- Nút bật/tắt isPremium -->
        <div class="flex items-center space-x-2 mt-4">
          <input id="isPremium" type="checkbox" v-model="currentChapter.premium" class="accent-green-600 w-4 h-4" />
          <label for="isPremium" class="text-sm text-gray-700">Chương trả phí (Premium)</label>
        </div>

        <DialogFooter class="mt-6 flex justify-end gap-2 z-0">
          <!-- Nút Lưu -->
          <Button type="button" variant="outline"
            class="text-green-600 hover:text-green-700 hover:bg-green-50 border-green-600"
            @click="handleUpdateRequest('chapter', currentChapter?.chapterId)">
            <Check class="mr-2 h-4 w-4" />
            Lưu thay đổi
          </Button>

          <!-- Nút Xóa -->
          <Button type="button" variant="outline" class="text-red-500 hover:text-red-700 hover:bg-red-50 border-red-500"
            @click="() => { deleteTarget = 'chapter', selectedChapterId = currentChapter.chapterId; openDeleteDialog = true; }">
            <XCircle class="mr-2 h-4 w-4" />
            Xoá chương này
          </Button>

          <!-- Nút Đóng -->
          <DialogClose as-child>
            <Button type="button" variant="outline">Đóng</Button>
          </DialogClose>
        </DialogFooter>
      </DialogContent>
    </Dialog>

    <!-- Pop-up verify DELETE -->
    <AlertDialog :open="openDeleteDialog" @update:open="openDeleteDialog = $event" class="alert-dialog">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Xác nhận xóa</AlertDialogTitle>
          <AlertDialogDescription>
            <template v-if="deleteTarget === 'novel'">
              Bạn có chắc chắn muốn xóa truyện "{{ story.title }}"?
            </template>
            <template v-else-if="deleteTarget === 'chapter'">
              Bạn có chắc chắn muốn xoá chương "{{ currentChapter.title }}"?
            </template>
            <br />
            Hành động này không thể hoàn tác.
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Hủy</AlertDialogCancel>
          <AlertDialogAction class="bg-red-600 hover:bg-red-700" @click="handleDelete">
            <XCircle class="mr-2 h-4 w-4" />
            Xác nhận xóa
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

.alert-dialog {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 1050;
}

.zdialog {
  z-index: 1040;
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
