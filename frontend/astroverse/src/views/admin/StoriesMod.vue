<script>
import { defineAsyncComponent } from 'vue';
import { useRouter } from 'vue-router';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { Search, ChevronRight } from 'lucide-vue-next'; // Removed Plus
import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card';

import { getNovelsPaginated } from '../../services/contentService';
import { getNovels } from '../../services/contentService';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '../../components/ui/table';

import PaginationBeMixin from '../../mixins/PaginationBeMixin';
import PagePagination from "../../components/PagePagination.vue";
import AccountMixin from '../../mixins/UserAccount/AccountMixin';
import GenreMixin from '../../mixins/GenreMixin'; // If genre display is needed indirectly

import { mapGetters } from 'vuex';

// Removed StoryStatusBadge as 'Status' column is removed
const StoryApprovalBadge = defineAsyncComponent(() =>
  import('../../components/stories/StoryApprovalBadge.vue')
);

export default {
  name: 'StoriesMod',
  mixins: [PaginationBeMixin, AccountMixin, GenreMixin],
  components: {
    PagePagination,
    Button,
    Input,
    Search,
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
    StoryApprovalBadge,
  },
  data() {
    return {
      searchQuery: '',
      listTypeForThisPage: 'pendingNovels', // New list type for pending novels
    };
  },
  computed: {
    ...mapGetters(['authors']),
    startIndex() {
      const currentPage = this.pagination[this.listTypeForThisPage]?.currentPage || 1;
      const numberOfItems = this.pagination[this.listTypeForThisPage]?.numberOfItems || 10;
      return (currentPage - 1) * numberOfItems;
    },
    // Computed properties to access pagination data from the mixin
    processedPendingNovels() {
      console.log("this.masterNovelsList", this.masterNovelsList);
      const novels = this.masterNovelsList.filter(novel => novel.approved === false);
      // Adjust filter: (novel => novel.approved === false) if pendingApproval is not a field or not relevant.
      console.log(novels);
      if (this.searchQuery && this.searchQuery.trim() !== '') {
        const lowerSearchQuery = this.searchQuery.toLowerCase().trim();
        novels = novels.filter(novel =>
          novel.title?.toLowerCase().includes(lowerSearchQuery) ||
          (this.authors[novel.authorId] || '')?.toLowerCase().includes(lowerSearchQuery)
          // Add other fields to search if needed, e.g., novel.novelId
        );
      }
      return novels;
    },
    paginatedPendingNovels() { // This remains the same, points to items set by client-side pagination
        return this.pagination[this.listTypeForThisPage]?.items || [];
    },
    currentPage() {
        return this.pagination[this.listTypeForThisPage]?.currentPage || 1;
    },
    totalPages() {
        return this.pagination[this.listTypeForThisPage]?.totalPages || 0;
    },
    totalElements() {
        return this.pagination[this.listTypeForThisPage]?.totalElements || 0;
    },
    isLoading() {
        return this.pagination[this.listTypeForThisPage]?.isLoading ?? true;
    },
    fetchError() {
        return this.pagination[this.listTypeForThisPage]?.error ?? null;
    }
  },
  methods: {
    async fetchMasterList() { // Renamed from fetchPendingNovels
        this.pagination[this.listTypeForThisPage].isLoading = true;
        this.pagination[this.listTypeForThisPage].error = null;
        try {
            const response = await getNovels(); // Fetch ALL novels
            if (response && response.payload && Array.isArray(response.payload)) {
                this.masterNovelsList = response.payload;
            } else {
                this.masterNovelsList = [];
                console.warn("No novels found or unexpected response structure from getNovels:", response);
            }
            this.applyClientSidePagination(); // Apply filtering and pagination
        } catch (error) {
            console.error("Error fetching master list of novels:", error);
            this.pagination[this.listTypeForThisPage].error = "Không thể tải danh sách truyện.";
            this.masterNovelsList = [];
            this.applyClientSidePagination(); // Ensure UI updates to empty state
        } finally {
            this.pagination[this.listTypeForThisPage].isLoading = false;
        }
    },
    applyClientSidePagination() {
      const sourceNovels = this.processedPendingNovels;
      const { currentPage, numberOfItems } = this.pagination[this.listTypeForThisPage];

      this.pagination[this.listTypeForThisPage].totalElements = sourceNovels.length;
      this.pagination[this.listTypeForThisPage].totalPages = Math.ceil(sourceNovels.length / numberOfItems) || 0;
      
      // Ensure currentPage is within valid bounds
      if (this.pagination[this.listTypeForThisPage].currentPage > this.pagination[this.listTypeForThisPage].totalPages && this.pagination[this.listTypeForThisPage].totalPages > 0) {
          this.pagination[this.listTypeForThisPage].currentPage = this.pagination[this.listTypeForThisPage].totalPages;
      } else if (this.pagination[this.listTypeForThisPage].currentPage < 1 && sourceNovels.length > 0) {
          this.pagination[this.listTypeForThisPage].currentPage = 1;
      }


      const startIndex = (this.pagination[this.listTypeForThisPage].currentPage - 1) * numberOfItems;
      const endIndex = startIndex + numberOfItems;
      
      this.pagination[this.listTypeForThisPage].items = sourceNovels.slice(startIndex, endIndex);
      
      this.mapAuthorIdToNameForCurrentPage(); // map authors for the currently displayed items
    },
    async getAuthorName(authorId) {
      if (!this.authors[authorId]) {
        try {
          // Assuming fetchAccountById is available from AccountMixin
          const account = await this.fetchAccountById(authorId);
          if (account) {
            this.$store.dispatch('updateAuthors', { ...this.authors, [authorId]: account.alias });
          }
        } catch (error) {
          console.error("Error fetching author name for ID:", authorId, error);
          // Avoid continuous refetching on error by setting a placeholder
          this.$store.dispatch('updateAuthors', { ...this.authors, [authorId]: 'N/A' });
        }
      }
      return this.authors[authorId] || 'Đang tải...';
    },
    async mapAuthorIdToNameForCurrentPage() {
      const authorIds = this.paginatedPendingNovels.map(novel => novel.authorId).filter(id => id && !this.authors[id]);
      const uniqueAuthorIds = [...new Set(authorIds)];
      for (const authorId of uniqueAuthorIds) {
        await this.getAuthorName(authorId); // Ensure this populates vuex store or local cache
      }
    },
    triggerSearch() { // Renamed from searchPendingNovels, called by @keydown.enter
      // The watcher for searchQuery will handle the logic
      // This method can be kept if you want an explicit search trigger,
      // but the watcher on searchQuery is usually sufficient with v-model.
      // For now, let the watcher handle it. If specific logic is needed on enter, add here.
      // For example, if search is expensive and you don't want it on every keystroke:
      this.pagination[this.listTypeForThisPage].currentPage = 1;
      this.applyClientSidePagination();
    },
    handleStoryClick(id) {
      this.$router.push(`/admin/StoriesMod/${id}`); // Navigate to StoryModDetail
    },
    // Pagination event handlers
    handlePageChange(pageNumber) {
        this.goToPage(this.listTypeForThisPage, pageNumber);
    },
    handlePreviousPage() {
        this.previousPage(this.listTypeForThisPage);
    },
    handleNextPage() {
        this.nextPage(this.listTypeForThisPage);
    },
  },
  watch: {
    searchQuery() { // Handles changes from v-model on input
      this.pagination[this.listTypeForThisPage].currentPage = 1; // Reset to first page on new search
      this.applyClientSidePagination();
    },
    'pagination.pendingNovels.currentPage': function (newPage, oldPage) {
      if (newPage !== oldPage && this.isInitialized) {
        this.applyClientSidePagination();
      }
    }
  },
  mounted() {
    // Initialize pagination for this specific list type if not already done by mixin
    // if (!this.pagination[this.listTypeForThisPage]) {
    //     this.$set(this.pagination, this.listTypeForThisPage, {
    //         items: [],
    //         currentPage: 1,
    //         totalPages: 0,
    //         totalElements: 0,
    //         numberOfItems: 10, // Default items per page
    //         isLoading: true,
    //         error: null,
    //     });
    // }
    this.isInitialized = true; // From PaginationBeMixin
    this.fetchMasterList();
  },
};
</script>

<template>
  <div class="space-y-6 animate-fadeIn">
    <div class="flex justify-between items-center">
      <div>
        <h1 class="text-3xl font-bold tracking-tight">Truyện Chờ Duyệt</h1>
        <p class="text-muted-foreground">
          Tổng số truyện chờ duyệt: {{ pagination[listTypeForThisPage]?.totalElements || 0 }}
        </p>
      </div>
    </div>

    <Card>
      <CardHeader>
        <div class="flex flex-col sm:flex-row sm:items-center justify-between space-y-2 sm:space-y-0">
          <CardTitle>DANH SÁCH TRUYỆN CHỜ DUYỆT</CardTitle>
          <div class="relative w-full sm:w-64">
            <Search class="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
            <Input placeholder="Tìm kiếm truyện..." class="pl-8" v-model="searchQuery"
              @keydown.enter="triggerSearch" />
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <div v-if="isLoading" class="text-center py-10">Đang tải danh sách truyện...</div>
        <div v-else-if="fetchError" class="text-center py-10 text-red-500">{{ fetchError }}</div>
        <div v-else>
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
                  <!-- Removed Status Column -->
                  <TableHead>Tình trạng</TableHead>
                  <TableHead class="text-right pr-6">Chi tiết</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                <TableRow v-for="(novel, index) in paginatedPendingNovels" :key="novel.novelId"
                  class="cursor-pointer hover:bg-muted/50" @click="handleStoryClick(novel.novelId)">
                  <TableCell>{{ startIndex + index + 1 }}</TableCell>
                  <TableCell>{{ novel.novelId }}</TableCell>
                  <TableCell class="font-medium">{{ novel.title }}</TableCell>
                  <TableCell>{{ authors[novel.authorId] || 'Đang tải...' }}</TableCell>
                  <TableCell>
                    <!-- Assuming novel.approved is false or novel.pendingApproval is true for these items -->
                    <StoryApprovalBadge class="whitespace-nowrap" status="pending"
                      label="Đang chờ duyệt" />
                  </TableCell>
                  <TableCell class="text-right">
                    <Button variant="ghost" size="icon">
                      <ChevronRight class="h-4 w-4" />
                    </Button>
                  </TableCell>
                </TableRow>
                <TableRow v-if="!paginatedPendingNovels.length">
                  <TableCell :colspan="6" class="text-center py-10 text-gray-500">
                    Không có truyện nào chờ duyệt.
                  </TableCell>
                </TableRow>
              </TableBody>
            </Table>
          </div>
          <PagePagination v-if="totalPages > 0"
            :currentPage="currentPage"
            :totalPages="totalPages"
            @previousPage="handlePreviousPage"
            @nextPage="handleNextPage"
            @goToPage="handlePageChange" />
        </div>
      </CardContent>
    </Card>
  </div>
</template>