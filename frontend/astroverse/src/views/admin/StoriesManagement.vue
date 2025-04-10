<script>
import { defineAsyncComponent } from 'vue';
import { useRouter } from 'vue-router';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { Search, Plus, ChevronRight } from 'lucide-vue-next';
import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card';

import { getGenreById, getNovels } from '../../services/contentService';

import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '../../components/ui/table';
import {
  Pagination,
  PaginationContent,
  PaginationEllipsis,
  PaginationItem,
  PaginationLink,
  PaginationNext,
  PaginationPrevious,
} from '../../components/ui/pagination';
import { storiesData } from '../../data/storiesData';
import GenreMixin from '../../mixins/GenreMixin';

const StoryStatusBadge = defineAsyncComponent(() =>
  import('../../components/stories/StoryStatusBadge.vue')
);
const StoryApprovalBadge = defineAsyncComponent(() =>
  import('../../components/stories/StoryApprovalBadge.vue')
);

export default {
  mixins: [GenreMixin],
  components: {
    Button,
    Input,
    Search,
    Plus,
    ChevronRight,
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
    Pagination,
    PaginationContent,
    PaginationEllipsis,
    PaginationItem,
    PaginationLink,
    PaginationNext,
    PaginationPrevious,
    StoryStatusBadge,
    StoryApprovalBadge,
  },
  data() {
    return {
      currentPage: 1,
      searchQuery: '',
      itemsPerPage: 8,
      novels: [], // Danh sách truyện
      storiesData, // Dữ liệu truyện mẫu
    };
  },
  computed: {
    filteredStories() {
      return this.storiesData.filter(
        (story) =>
          story.title.toLowerCase().includes(this.searchQuery.toLowerCase()) ||
          story.author.toLowerCase().includes(this.searchQuery.toLowerCase()) ||
          story.genre.toLowerCase().includes(this.searchQuery.toLowerCase())
      );
    },
    indexOfLastStory() {
      return this.currentPage * this.itemsPerPage;
    },
    indexOfFirstStory() {
      return this.indexOfLastStory - this.itemsPerPage;
    },
    currentStories() {
      return this.filteredStories.slice(this.indexOfFirstStory, this.indexOfLastStory);
    },
    totalPages() {
      return Math.ceil(this.filteredStories.length / this.itemsPerPage);
    },
  },
  methods: {

    async fetchNovels() {
      try {
        const response = await getNovels();
        console.log('Fetch all novels is successfully', response);

        this.novels = await Promise.all(
          response.payload.map(async (novel) => {
            await this.fetchGenreById(novel.genreList);
            const genres = this.genres;
            return {
              ...novel,
              genres
            };
          })
        )
        console.log('Novels:', this.novels);
      } catch (error) {
        console.error('Get list Novel failed:', error);
      }
    },

    handleAddNovel() {
      this.$router.push('/admin/StoriesManagement/add');
    },


    handlePageChange(pageNumber) {
      this.currentPage = pageNumber;
    },
    handleStoryClick(id) {
      this.$router.push(`/admin/StoriesManagement/${id}`);
    },
    
    getStatusLabel(status) {
      switch (status) {
        case 'Completed':
          return 'Đã hoàn tất';
        case 'in progress':
          return 'Đang hoàn thiện';
        case 'hidden':
          return 'Đã ẩn';
        default:
          return status.charAt(0).toUpperCase() + status.slice(1);
      }
    },
  },
  mounted() {
    this.fetchNovels();
    this.fetchGenreById(this.novel)
  },
};
</script>

<template>
  <div class="space-y-6 animate-fadeIn">
    <div class="flex justify-between items-center">
      <div>
        <h1 class="text-3xl font-bold tracking-tight">Quản lý Truyện</h1>
        <p class="text-muted-foreground">
          Tổng số truyện: {{ novels.length }}
        </p>
      </div>
      <Button @click="handleAddNovel" class="flex items-center gap-2">
        <Plus :size="16" />
        <span>Thêm truyện mới</span>
      </Button>
    </div>

    <Card>
      <CardHeader>
        <div class="flex flex-col sm:flex-row sm:items-center justify-between space-y-2 sm:space-y-0">
          <CardTitle>DANH SÁCH TRUYỆN</CardTitle>
          <div class="relative w-full sm:w-64">
            <Search class="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
            <Input placeholder="Tìm kiếm truyện..." class="pl-8" v-model="searchQuery" />
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <div class="rounded-md border overflow-hidden">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead class="w-12">STT</TableHead>
                <TableHead>Tên truyện</TableHead>
                <TableHead>Tác giả</TableHead>
                <TableHead>Thể loại</TableHead>
                <TableHead>Lượt đọc</TableHead>
                <TableHead>Trạng thái</TableHead>
                <TableHead>Tình trạng</TableHead>
                <TableHead class="text-right pr-6">Chi tiết</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              <TableRow v-for="(novel, index) in novels" :key="novel.novelId" class="cursor-pointer hover:bg-muted/50"
                @click="handleStoryClick(novel.novelId)">
                <TableCell>{{ indexOfFirstStory + index + 1 }}</TableCell>
                <TableCell class="font-medium">{{ novel.title }}</TableCell>
                <TableCell>Author</TableCell>
                <TableCell>
                  <div class="flex flex-wrap gap-2">
                    <span v-for="genre in novel.genres" :key="genre" class="text-sm">
                      {{ genre }}
                    </span>
                  </div>
                </TableCell>
                <TableCell>{{ novel.totalViews }}</TableCell>
                <TableCell>
                  <StoryStatusBadge class="whitespace-nowrap" :status="novel.status" :label="getStatusLabel(novel.status)" />
                </TableCell>
                <TableCell>
                  <StoryApprovalBadge class="whitespace-nowrap" :status="novel.pendingApproval ? 'pending' : 'approved'"
                    :label="novel.pendingApproval ? 'Đang chờ duyệt' : 'Đã duyệt'" />
                </TableCell>
                <TableCell class="text-right">
                  <Button variant="ghost" size="icon">
                    <ChevronRight class="h-4 w-4" />
                  </Button>
                </TableCell>
              </TableRow>

              <TableRow v-if="novels.length === 0">
                <TableCell :colspan="8" class="text-center py-10 text-gray-500">
                  Không tìm thấy truyện nào
                </TableCell>
              </TableRow>
            </TableBody>
          </Table>
        </div>

        <div v-if="totalPages > 1" class="mt-4 flex justify-end">
          <Pagination>
            <PaginationContent>
              <PaginationItem>
                <PaginationPrevious @click="handlePageChange(Math.max(1, currentPage - 1))"
                  :class="currentPage === 1 ? 'pointer-events-none opacity-50' : 'cursor-pointer'" />
              </PaginationItem>

              <PaginationItem v-for="i in totalPages" :key="i">
                <PaginationLink @click="handlePageChange(i)" :is-active="currentPage === i">
                  {{ i }}
                </PaginationLink>
              </PaginationItem>

              <PaginationItem>
                <PaginationNext @click="handlePageChange(Math.min(totalPages, currentPage + 1))"
                  :class="currentPage === totalPages ? 'pointer-events-none opacity-50' : 'cursor-pointer'" />
              </PaginationItem>
            </PaginationContent>
          </Pagination>
        </div>
      </CardContent>
    </Card>
  </div>
</template>