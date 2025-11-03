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

import GenreMixin from '../../mixins/GenreMixin';
import PaginationBeMixin from '../../mixins/PaginationBeMixin';

import PagePagination from "../../components/PagePagination.vue";
import AccountMixin from '../../mixins/UserAccount/AccountMixin';

import { mapGetters } from 'vuex';

const StoryStatusBadge = defineAsyncComponent(() =>
  import('../../components/stories/StoryStatusBadge.vue')
);
const StoryApprovalBadge = defineAsyncComponent(() =>
  import('../../components/stories/StoryApprovalBadge.vue')
);

export default {
  mixins: [GenreMixin, PaginationBeMixin, AccountMixin],
  components: {
    PagePagination,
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
      indexOfFirstNovel: 0,

      novels: [],

      isUserSearch: false,
      searchQuery: '',

      // authors: {},
      
    };
  },
  computed: {
    ...mapGetters(['authors']),
    // calculate the start index
    startIndex() {
      const currentPage = this.pagination.novelsManagement.currentPage;
      const numberOfItems = this.pagination.novelsManagement.numberOfItems;
      return (currentPage - 1) * numberOfItems;
    }
  },
  methods: {

    async getAuthorName(authorId) {
      console.log("Check boolean", !this.authors[authorId]);
      if (!this.authors[authorId]) {
        try {
          const response = await this.fetchAccountById(authorId);
          this.authors[authorId] = response.alias;

          // store in vuex
          this.$store.dispatch('updateAuthors', this.authors);
        } catch (error) {
          console.log("Error fetching author name:", error);
        }
      }
      return this.authors[authorId];
    },

    async searchByKeyword(keyword) {
      if (keyword !== '') {
        this.isUserSearch = true;
      } else {
        this.isUserSearch = false;
      }
      if (this.isUserSearch) {
        this.fetchNovelsByKeyWord(keyword);
        this.pagination.novelsManagement = this.pagination.searchNovels;
        this.pagination.novelsManagement.numberOfItems = 10;
      } else {
        await this.fetchNovelsPaginated('novelsManagement');
      }
    },

    handleAddNovel() {
      this.$router.push('/admin/StoriesManagement/add');
    },

    handleStoryClick(id) {
      this.$router.push(`/admin/StoriesManagement/${id}`);
    },

    getStatusLabel(status) {
      switch (status) {
        case 'completed':
          return 'Đã hoàn thành';
        case 'ongoing':
          return 'Đang tiến hành';
        case 'hidden':
          return 'Đã ẩn';
        default:
          return status.charAt(0).toUpperCase() + status.slice(1);
      }
    },

    mapAuthorIdtoName(){
      const authorIds = this.pagination.novelsManagement.items.map(novel => novel.authorId);
      console.log("Author IDs: ", authorIds)
      for (const authorId of authorIds) {
        this.getAuthorName(authorId);
      }
    },
  },

  watch: {
    searchQuery: function (newValue) {
      if (newValue === '') {
        console.log("Keyword is null!!!!")
        this.fetchNovelsPaginated('novelsManagement');
      }
    },
    'pagination.novelsManagement.currentPage': async function (newPage, oldPage) {
      console.log("Page changed from", oldPage, "to", newPage);
      await this.fetchNovelsPaginated('novelsManagement');
      console.log("Novel list is: ", this.pagination.novelsManagement.items);
      this.mapAuthorIdtoName();
    }
  },

  async mounted() {
    await this.fetchNovelsPaginated('novelsManagement');

    // Get author Alias
    this.mapAuthorIdtoName();
    // this.fetchGenreById(this.novel)
  },
};
</script>

<template>
  <div class="space-y-6 animate-fadeIn">
    <div class="flex justify-between items-center">
      <div>
        <h1 class="text-3xl font-bold tracking-tight">Quản lý Truyện</h1>
        <p class="text-muted-foreground">
          Tổng số truyện: {{ pagination.novelsManagement.totalElements }}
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
            <Input placeholder="Tìm kiếm truyện..." class="pl-8" v-model="searchQuery"
              @keydown.enter="searchByKeyword(searchQuery)" />
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <div class="rounded-md border overflow-hidden mb-4">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead class="w-12">STT</TableHead>
                <TableHead class="w-12">ID</TableHead>
                <TableHead>Tên truyện</TableHead>
                <TableHead>Tác giả</TableHead>
                <!-- <TableHead>Thể loại</TableHead> -->
                <!-- <TableHead>Lượt đọc</TableHead> -->
                <TableHead>Trạng thái</TableHead>
                <TableHead>Tình trạng</TableHead>
                <TableHead class="text-right pr-6">Chi tiết</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              <TableRow v-for="(novel, index) in pagination.novelsManagement.items" :key="novel.novelId"
                class="cursor-pointer hover:bg-muted/50" @click="handleStoryClick(novel.novelId)">
                <TableCell>{{ startIndex + index + 1 }}</TableCell>
                <TableCell>{{ novel.novelId }}</TableCell>
                <TableCell class="font-medium">{{ novel.title }}</TableCell>
                <TableCell>{{ authors[novel.authorId] || 'Đang tải'}}</TableCell>
                <!-- <TableCell>
                  <div class="flex flex-wrap gap-2">
                    <span v-for="genre in novel.genres" :key="genre" class="text-sm">
                      {{ genre }}
                    </span>
                  </div>
                </TableCell> -->
                <!-- <TableCell>{{ novel.totalViews }}</TableCell> -->
                <TableCell>
                  <StoryStatusBadge class="whitespace-nowrap" :status="novel.status"
                    :label="getStatusLabel(novel.status)" />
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

              <TableRow v-if="pagination.novelsManagement.items.length === 0">
                <TableCell :colspan="8" class="text-center py-10 text-gray-500">
                  Không tìm thấy truyện nào
                </TableCell>
              </TableRow>
            </TableBody>
          </Table>
        </div>

        <PagePagination :currentPage="pagination['novelsManagement'].currentPage"
          :totalPages="pagination['novelsManagement'].totalPages" @previousPage="previousPage('novelsManagement')"
          @nextPage="nextPage('novelsManagement')" @goToPage="goToPage('novelsManagement', $event)" />

      </CardContent>
    </Card>
  </div>
</template>