<script>
// Import necessary components and services, similar to StoryDetail.vue
// but with specific services for approving/rejecting chapters and updating novel approval.
import { defineAsyncComponent } from "vue";
import { useRoute, useRouter } from "vue-router";
import DOMPurify from 'dompurify';
import { Badge } from "../../components/ui/badge";
import { Input } from "../../components/ui/input";
import { Label } from "../../components/ui/label";
import { Textarea } from "../../components/ui/textarea";
import { Button } from "../../components/ui/button";
import {
  Card,
  CardContent,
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
  User,
  CheckCircle,
  XCircle,
  FileText,
  List,
  Check, // For Approve button
  X,      // For Reject button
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
import {
  getNovelById,
  updateNovelById,
  approveChapterById, 
  disapproveChapterById,
  updateChapterById,
  getChapterById,
} from "../../services/contentService";
import GenreMixin from "../../mixins/GenreMixin";
import DateFormatMixin from "../../mixins/DateFormatMixin";
import NovelMixin from "../../mixins/NovelMixin"; // For fetchNovelById
import AccountMixin from "../../mixins/UserAccount/AccountMixin";
import PagePagination from "../../components/PagePagination.vue";
import PaginationMixin from "../../mixins/PaginationMixin"; // For chapter list pagination

const StoryApprovalBadge = defineAsyncComponent(() =>
  import('../../components/stories/StoryApprovalBadge.vue')
);


export default {
  name: 'StoryModDetail',
  mixins: [GenreMixin, DateFormatMixin, NovelMixin, AccountMixin, PaginationMixin],
  props: {
    id: { // Changed from novelId to 'id' to match typical route param naming with props:true
      type: String,
      required: true,
    },
  },
  components: {
    PagePagination,
    Input,
    Label,
    Textarea,
    Badge,
    Button,
    Card,
    CardContent,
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
    User,
    CheckCircle,
    XCircle,
    FileText,
    List,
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
    StoryApprovalBadge,
    Check,
    X,
  },
  data() {
    return {
      activeTab: "overview",
      story: null,
      chapters: [], // Full chapter objects
      currentChapterInDialog: null, // For the chapter action dialog
      openChapterActionDialog: false,
      openConfirmationDialog: false,
      confirmationDialogData: {
        title: '',
        description: '',
        action: null, // Function to call on confirm
        item: null, // Chapter being actioned upon
      },
      toast: useToast().toast,
      isLoadingNovel: true,
      isLoadingChapters: true,
      // Pagination for chapters
      chapterPagination: {
        currentPage: 1,
        itemsPerPage: 10, // Or your preferred number
        // totalPages will be calculated
      },
    };
  },
  computed: {
    novelId() {
      return this.id; // Use the 'id' prop from the route
    },
    paginatedChapters() {
      const start = (this.chapterPagination.currentPage - 1) * this.chapterPagination.itemsPerPage;
      const end = start + this.chapterPagination.itemsPerPage;
      return this.chapters.slice(start, end);
    },
    totalChapterPages() {
        if (!this.chapters || this.chapters.length === 0) return 0;
        return Math.ceil(this.chapters.length / this.chapterPagination.itemsPerPage);
    },
    getAuthorName() {
      // Assuming AccountMixin provides this.authors or a way to fetch
      return this.$store.getters.authors[this.story.authorId];
    },
    pendingChaptersCount() {
        return this.chapters.filter(ch => !ch.approved).length;
    },
    totalWordCountPending() {
        return this.chapters.filter(ch => !ch.approved).reduce((sum, ch) => sum + (ch.wordCount || 0), 0);
    },
    sanitizedChapterDialogContent() {
      if (this.currentChapterInDialog && this.currentChapterInDialog.content) {
        // Basic check for HTML tags.
        const isHtml = /<[a-z][\s\S]*>/i.test(this.currentChapterInDialog.content);
        if (isHtml) {
          return DOMPurify.sanitize(this.currentChapterInDialog.content, {
            USE_PROFILES: { html: true },
            ALLOWED_TAGS: [
                'p', 'br', 'b', 'strong', 'i', 'em', 'u', 's', 'strike',
                'a', 'ul', 'ol', 'li', 'blockquote', 'code', 'pre',
                'h1', 'h2', 'h3', 'h4', 'h5', 'h6',
                'img', 'span', 'div',
            ],
            ALLOWED_ATTR: [
                'href', 'target', 'alt', 'src', 'title', 
                'class', 
                'style', 
                'dir',   
            ],
          });
        }
        // If not HTML, return as is, wrapped in <p> for consistent display or handle as plain text
        // Forcing it into a <p> might be good for consistent styling if it's plain text.
        // However, if it's already pre-formatted plain text, this might add unwanted paragraph breaks.
        // Let's assume if it's not HTML, it's plain text that should be displayed as such.
        // To ensure it respects line breaks in plain text, we can wrap it in a <pre> or apply `whitespace-pre-wrap`.
        // For simplicity and consistency with HTML rendering, we'll just return it.
        // The outer div will have whitespace-pre-wrap.
        return this.currentChapterInDialog.content; 
      }
      return '';
    },
    isDialogContentHtml() {
        if (this.currentChapterInDialog && this.currentChapterInDialog.content) {
            return /<[a-z][\s\S]*>/i.test(this.currentChapterInDialog.content);
        }
        return false;
    },
  },
  methods: {
    async fetchNovelDetails() {
      if (!this.novelId) {
        this.toast({ title: "Lỗi", description: "ID truyện không hợp lệ.", variant: "destructive" });
        this.$router.push('/admin/StoriesMod');
        return;
      }
      this.isLoadingNovel = true;
      try {
        console.log("Fetching novel details for mod with ID:", this.novelId);
        const novelData = await this.fetchNovelById(this.novelId); // From NovelMixin
        console.log("Novel Data:", novelData);
        if (novelData) {
          this.story = novelData;
          console.log("Fetched Story:", this.story);
          await this.fetchChaptersForNovel();
        } else {
          this.toast({ title: "Lỗi", description: "Không tìm thấy truyện.", variant: "destructive" });
          this.$router.push('/admin/StoriesMod');
        }
      } catch (error) {
        console.error("Error fetching novel details for mod:", error);
        this.toast({ title: "Lỗi", description: "Không thể tải thông tin truyện.", variant: "destructive" });
      } finally {
        this.isLoadingNovel = false;
      }
    },
    async fetchChaptersForNovel() {
      this.isLoadingChapters = true;
      this.chapters = []; // Reset chapters before fetching

      if (!this.story || !this.story.chapterList || this.story.chapterList.length === 0) {
        console.log("No chapter list found in the story or chapter list is empty.");
        this.isLoadingChapters = false;
        return;
      }

      try {
        const chapterIdList = this.story.chapterList;
        console.log("Fetching details for chapter IDs:", chapterIdList);

        // Create an array of promises, each fetching a chapter by its ID
        const chapterPromises = chapterIdList.map(chapterId => 
          getChapterById(chapterId).catch(error => {
            console.error(`Failed to fetch chapter ${chapterId}:`, error);
            return null; // Return null or a specific error object for failed fetches
          })
        );

        // Wait for all chapter fetch promises to settle
        const responses = await Promise.all(chapterPromises);

        // Filter out null responses (failed fetches) and extract payload
        const fetchedChaptersDetails = responses
          .filter(response => response && response.payload)
          .map(response => response.payload);
        
        console.log("All fetched chapter details:", fetchedChaptersDetails);

        // Filter these detailed chapters for those where approved is false
        const pendingChapters = fetchedChaptersDetails.filter(chapter => chapter.approved === false);
        
        console.log("Filtered pending chapters:", pendingChapters);

        this.chapters = pendingChapters.map(chapter => ({
          ...chapter,
          // Ensure 'approved' field exists, defaulting to false if somehow missing after fetch
          approved: chapter.approved === true ? true : false, 
        })).sort((a, b) => a.chapterNumber - b.chapterNumber);

      } catch (error) {
        console.error("Error fetching chapters for mod:", error);
        this.toast({ title: "Lỗi", description: "Không thể tải danh sách chương.", variant: "destructive" });
        this.chapters = [];
      } finally {
        this.isLoadingChapters = false;
      }
    },
    openChapterDialog(chapter) {
      this.currentChapterInDialog = { ...chapter }; // Work with a copy
      this.openChapterActionDialog = true;
    },
    async handleApproveChapter(chapter) {
      this.confirmationDialogData = {
        title: 'Xác nhận duyệt chương',
        description: `Bạn có chắc chắn muốn duyệt chương "${chapter.title}"?`,
        action: async () => {
          try {
            await approveChapterById(chapter.chapterId);
            await updateChapterById(chapter.chapterId, { status: "approved" });

            const index = this.chapters.findIndex(c => c.chapterId === chapter.chapterId);
            if (index !== -1) {
              this.chapters[index].approved = true;
            }
            this.toast({ title: "Thành công", description: `Chương "${chapter.title}" đã được duyệt.`, variant: "success" });
            this.openChapterActionDialog = false;
            await this.checkAndApproveNovel();
          } catch (error) {
            console.error("Error approving chapter:", error);
            this.toast({ title: "Lỗi", description: "Không thể duyệt chương.", variant: "destructive" });
          }
        },
        item: chapter
      };
      this.openConfirmationDialog = true;
    },
    async handleDisapproveChapter(chapter) {
      this.confirmationDialogData = {
        title: 'Xác nhận từ chối chương',
        description: `Bạn có chắc chắn muốn từ chối chương "${chapter.title}"? (Chương sẽ không bị xóa)`,
        action: async () => {
          try {
            await disapproveChapterById(chapter.chapterId);
            await updateChapterById(chapter.chapterId, { status: "rejected" });

            const index = this.chapters.findIndex(c => c.chapterId === chapter.chapterId);
            if (index !== -1) {
              // In this mod view, rejecting might mean removing it from a "pending" list,
              // or simply marking it as 'rejected' (approved: false).
              // For now, we assume it's marked as approved: false.
              // If the list should only show pending, it might be filtered out.
              // Let's assume it stays in the list but status changes.
              this.chapters[index].approved = false; // Or a specific 'rejected' status if your model has it
                                                    // If it's just 'approved: false', it might disappear from a "pending only" view.
                                                    // For this detail page, we keep it to show its new status.
            }
            this.toast({ title: "Thông báo", description: `Chương "${chapter.title}" đã được đánh dấu là từ chối/chưa duyệt.`, variant: "info" });
            this.openChapterActionDialog = false;
            await this.checkAndApproveNovel(); // Check if novel can be approved
          } catch (error) {
            console.error("Error rejecting chapter:", error);
            this.toast({ title: "Lỗi", description: "Không thể từ chối chương.", variant: "destructive" });
          }
        },
        item: chapter
      };
      this.openConfirmationDialog = true;
    },
    async checkAndApproveNovel() {
      const allChaptersProcessed = this.chapters.every(ch => ch.approved === true || ch.approved === false); // All have a definitive status
      const allChaptersApproved = this.chapters.every(ch => ch.approved === true);

      if (this.chapters.length > 0 && allChaptersProcessed) {
        if (allChaptersApproved) {
            if (!this.story.approved) { // Only update if not already approved
                 try {
                    await updateNovelById(this.story.novelId, { approved: true });
                    // this.story.approved = true; // Update local state
                    this.toast({ title: "Hoàn tất", description: `Truyện "${this.story.title}" đã được duyệt tự động vì tất cả các chương đã được duyệt.`, variant: "success" });
                } catch (error) {
                    console.error("Error auto-approving novel:", error);
                    this.toast({ title: "Lỗi", description: "Không thể tự động duyệt truyện.", variant: "destructive" });
                }
            }
        } else {
            // If some chapters are rejected (approved: false), the novel remains pending or unapproved.
            // If the novel was previously approved and now has rejected chapters, it might need to revert to unapproved.
            // For simplicity, if not all are approved, we ensure it's not marked as approved.
            if (this.story.approved) {
                 try {
                    await updateNovelById(this.story.novelId, { approved: false });
                    this.story.approved = false; // Update local state
                    this.story.pendingApproval = true;
                    this.toast({ title: "Cập nhật", description: `Trạng thái duyệt của truyện "${this.story.title}" đã được cập nhật do có chương bị từ chối.`, variant: "info" });
                } catch (error) {
                    console.error("Error un-approving novel:", error);
                }
            }
        }
      } else if (this.chapters.length === 0 && !this.story.approved) {
        // If there are no chapters, and the novel is not yet approved, consider auto-approving it.
        // This depends on your business logic for novels without chapters.
        // For now, let's assume a novel needs at least one approved chapter to be approved.
      }
    },
    confirmAction() {
      if (this.confirmationDialogData.action) {
        this.confirmationDialogData.action();
      }
      this.openConfirmationDialog = false;
    },
    handleChapterPageChange(page) {
        this.chapterPagination.currentPage = page;
    },
    setActiveTab(tab) {
      this.activeTab = tab;
    },
  },
  mounted() {
    this.fetchNovelDetails();
  },
};
</script>

<template>
  <div v-if="isLoadingNovel || !story" class="flex flex-col items-center justify-center h-[70vh] text-center space-y-4">
    <h2 v-if="isLoadingNovel" class="text-2xl font-semibold">Đang tải thông tin truyện...</h2>
    <h2 v-else class="text-2xl font-semibold text-red-600">Truyện không tồn tại</h2>
    <p v-if="!isLoadingNovel" class="text-sm text-muted-foreground max-w-md">
      Truyện bạn đang tìm kiếm không tồn tại hoặc đã bị xóa.
    </p>
    <Button v-if="!isLoadingNovel" @click="this.$router.push('/admin/StoriesMod')" class="bg-blue-600 hover:bg-blue-700 text-white">
      Quay lại danh sách
    </Button>
  </div>

  <div v-else class="space-y-6 animate-fadeIn">
    <div class="flex items-center gap-4 flex-wrap">
      <Button variant="outline" size="icon" @click="this.$router.push('/admin/StoriesMod')">
        <ArrowLeft class="h-4 w-4" />
      </Button>
      <h1 class="text-2xl md:text-3xl font-bold">{{ story.title }}</h1>
      <StoryApprovalBadge :status="story.approved ? 'approved' : 'pending'"
                          :label="story.approved ? 'Đã duyệt' : 'Chờ duyệt'" />
      <!-- Removed Edit/Delete Novel buttons for Mod view -->
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <!-- Story Info Card (General Information) -->
      <Card class="md:col-span-1">
        <CardHeader>
          <CardTitle>Thông tin chung</CardTitle>
        </CardHeader>
        <CardContent class="space-y-4">
          <div class="flex justify-center">
            <img :src="story.coverArt" :alt="story.title"
              class="rounded-lg w-full max-w-xs aspect-[3/4] object-cover shadow-lg ring-1 ring-gray-200" />
          </div>
          <div class="space-y-2 pt-4">
            <div class="flex items-start gap-2">
              <User class="h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Tác giả</p>
                <p class="text-base font-normal">{{ getAuthorName || 'Đang tải' }}</p>
              </div>
            </div>
            <div class="flex items-start gap-2">
              <Calendar class="h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Ngày tạo</p>
                <p class="text-base font-normal">{{ formatedDate(story.created) }}</p>
              </div>
            </div>
            <div class="flex items-start gap-2">
              <Clock class="h-4 w-4 mt-1 text-muted-foreground font-bold" />
              <div>
                <p class="text-xl font-bold">Cập nhật lần cuối</p>
                <p class="text-base font-normal">{{ formatedDate(story.updated) }}</p>
              </div>
            </div>
            <div class="flex items-start gap-2">
              <BookOpen class="flex-shrink-0 h-4 w-4 mt-1 text-muted-foreground" />
              <div>
                <p class="text-xl font-bold">Thể loại</p>
                <div class="flex flex-wrap gap-2 mt-1">
                  <Badge v-for="(genreName, index) in genres" :key="index" variant="secondary"
                    class="bg-blue-100 text-blue-800 hover:bg-blue-200 text-base">
                    {{ genreName }}
                  </Badge>
                </div>
              </div>
            </div>
          </div>
        </CardContent>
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
              <!-- Removed Comments Tab -->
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
                      <CardTitle class="text-sm font-medium">Số chương chờ duyệt</CardTitle>
                    </CardHeader>
                    <CardContent>
                      <div class="text-2xl font-bold">{{ pendingChaptersCount }}</div>
                    </CardContent>
                  </Card>
                  <Card>
                    <CardHeader class="py-4">
                      <CardTitle class="text-sm font-medium">Tổng số từ (chờ duyệt)</CardTitle>
                    </CardHeader>
                    <CardContent>
                      <div class="text-2xl font-bold">{{ totalWordCountPending.toLocaleString() }}</div>
                    </CardContent>
                  </Card>
                </div>
              </div>
            </TabsContent>

            <TabsContent value="chapters" class="space-y-4">
              <div class="flex justify-between items-center">
                <h3 class="text-xl font-bold">
                  Danh sách chương ({{ chapters.length || 0 }})
                </h3>
                <!-- Removed Add Chapter button for Mod view -->
              </div>
              <div v-if="isLoadingChapters" class="text-center py-10">Đang tải danh sách chương...</div>
              <div v-else>
                <div class="rounded-md border">
                  <Table>
                    <TableHeader>
                      <TableRow>
                        <TableHead class="w-16">Số chương</TableHead>
                        <TableHead>Tên chương</TableHead>
                        <TableHead>Trả phí</TableHead>
                        <TableHead>Trạng thái duyệt</TableHead> <!-- New column -->
                        <TableHead class="text-right pr-6">Hành động</TableHead>
                      </TableRow>
                    </TableHeader>
                    <TableBody>
                      <TableRow v-for="chapter in paginatedChapters" :key="chapter.chapterId">
                        <TableCell>{{ chapter.chapterNumber }}</TableCell>
                        <TableCell class="font-medium">{{ chapter.title }}</TableCell>
                        <TableCell>
                          <Badge :variant="chapter.premium ? 'destructive' : 'secondary'">
                            {{ chapter.premium ? "Có" : "Không" }}
                          </Badge>
                        </TableCell>
                        <TableCell>
                           <StoryApprovalBadge :status="chapter.approved ? 'approved' : 'pending'"
                                               :label="chapter.approved ? 'Đã duyệt' : 'Chờ duyệt'" />
                        </TableCell>
                        <TableCell class="text-right">
                          <Button variant="outline" size="sm" @click="openChapterDialog(chapter)">
                            Xem & Duyệt
                          </Button>
                        </TableCell>
                      </TableRow>
                       <TableRow v-if="!chapters.length">
                        <TableCell :colspan="6" class="text-center py-10 text-gray-500">
                          Truyện này chưa có chương nào.
                        </TableCell>
                      </TableRow>
                    </TableBody>
                  </Table>
                </div>
                 <div v-if="totalChapterPages > 0" class="pt-4 mb-2">
                    <PagePagination
                        :currentPage="chapterPagination.currentPage"
                        :totalPages="totalChapterPages"
                        @goToPage="handleChapterPageChange"
                        @previousPage="handleChapterPageChange(chapterPagination.currentPage - 1)"
                        @nextPage="handleChapterPageChange(chapterPagination.currentPage + 1)"
                    />
                </div>
              </div>
            </TabsContent>
          </CardContent>
        </Tabs>
      </Card>
    </div>

    <!-- Chapter Action Dialog -->
    <Dialog :open="openChapterActionDialog" @update:open="openChapterActionDialog = $event">
      <DialogContent class="max-w-2xl max-h-[80vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle v-if="currentChapterInDialog">
            Chi tiết chương: {{ currentChapterInDialog.title }} (Số {{ currentChapterInDialog.chapterNumber }})
          </DialogTitle>
          <DialogDescription v-if="currentChapterInDialog">
            ID: {{ currentChapterInDialog.chapterId }} | Trạng thái duyệt: {{ currentChapterInDialog.approved ? 'Đã duyệt' : 'Chờ duyệt' }}
          </DialogDescription>
        </DialogHeader>
        <div v-if="currentChapterInDialog" class="mt-4 space-y-3">
          <div>
            <Label class="font-semibold">Nội dung chương:</Label>
            <div 
              class="w-full border rounded-md p-2 mt-1 bg-gray-50 overflow-y-auto whitespace-pre-wrap"
              style="max-height: 300px; min-height: 200px;" 
              v-if="isDialogContentHtml"
              v-html="sanitizedChapterDialogContent">
            </div>
            <div
              v-else
              class="w-full border rounded-md p-2 mt-1 bg-gray-50 overflow-y-auto whitespace-pre-wrap"
              style="max-height: 300px; min-height: 200px;"
            >
              {{ currentChapterInDialog.content }}
            </div>
          </div>
        </div>
        <DialogFooter class="mt-6 flex justify-end gap-2">
          <Button v-if="currentChapterInDialog && !currentChapterInDialog.approved" type="button" variant="outline"
            class="text-green-600 hover:text-white hover:bg-green-600 border-green-600"
            @click="handleApproveChapter(currentChapterInDialog)">
            <Check class="mr-2 h-4 w-4" />
            Duyệt chương
          </Button>
          <!-- <Button v-if="currentChapterInDialog && currentChapterInDialog.approved" type="button" variant="outline"
            class="text-yellow-600 hover:text-white hover:bg-yellow-600 border-yellow-600"
            @click="handleDisapproveChapter(currentChapterInDialog)"> Assuming reject means un-approve 
            <X class="mr-2 h-4 w-4" />
            Hủy duyệt (Từ chối)
          </Button> -->
           <Button v-if="currentChapterInDialog && !currentChapterInDialog.approved" type="button" variant="outline"
            class="text-red-600 hover:text-white hover:bg-red-600 border-red-600"
            @click="handleDisapproveChapter(currentChapterInDialog)">
            <X class="mr-2 h-4 w-4" />
            Từ chối chương
          </Button>
          <DialogClose as-child>
            <Button type="button" variant="outline">Đóng</Button>
          </DialogClose>
        </DialogFooter>
      </DialogContent>
    </Dialog>

    <!-- Confirmation Dialog -->
    <AlertDialog :open="openConfirmationDialog" @update:open="openConfirmationDialog = $event">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>{{ confirmationDialogData.title }}</AlertDialogTitle>
          <AlertDialogDescription>
            {{ confirmationDialogData.description }}
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel @click="openConfirmationDialog = false">Hủy</AlertDialogCancel>
          <AlertDialogAction @click="confirmAction"
            :class="confirmationDialogData.title && confirmationDialogData.title.toLowerCase().includes('duyệt') ? 'bg-green-600 hover:bg-green-700' : 'bg-red-600 hover:bg-red-700'">
            Xác nhận
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
  </div>
</template>