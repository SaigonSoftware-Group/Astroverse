<script setup lang="ts">
import { ref, computed, defineAsyncComponent } from 'vue';
import { useRouter } from 'vue-router';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { Search, Plus, ChevronRight } from 'lucide-vue-next';
import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card';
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
  PaginationPrevious 
} from '../../components/ui/pagination';
const StoryStatusBadge = defineAsyncComponent(() => 
  import('../../components/stories/StoryStatusBadge.vue')
);
const StoryApprovalBadge = defineAsyncComponent(() => 
  import('../../components/stories/StoryApprovalBadge.vue')
);
import { storiesData } from '../../data/storiesData';

const router = useRouter();
  
// State for pagination and search
const currentPage = ref(1);
const searchQuery = ref('');
const itemsPerPage = 8;

// Filter stories based on search query
const filteredStories = computed(() => storiesData.filter(story => 
  story.title.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
  story.author.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
  story.genre.toLowerCase().includes(searchQuery.value.toLowerCase())
));

// Get stories for current page
const indexOfLastStory = computed(() => currentPage.value * itemsPerPage);
const indexOfFirstStory = computed(() => indexOfLastStory.value - itemsPerPage);
const currentStories = computed(() => 
  filteredStories.value.slice(indexOfFirstStory.value, indexOfLastStory.value)
);
const totalPages = computed(() => Math.ceil(filteredStories.value.length / itemsPerPage));

// Handle page change
const handlePageChange = (pageNumber: number) => {
  currentPage.value = pageNumber;
};

// Handle click on story row
const handleStoryClick = (id: string) => {
  router.push(`/admin/StoriesManagement/${id}`);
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
  <div class="space-y-6 animate-fadeIn">
    <div class="flex justify-between items-center">
      <div>
        <h1 class="text-3xl font-bold tracking-tight">Quản lý Truyện</h1>
        <p class="text-muted-foreground">
          Tổng số truyện: {{ filteredStories.length }}
        </p>
      </div>
      <!-- <Button class="flex items-center gap-2">
        <Plus :size="16" />
        <span>Thêm truyện mới</span>
      </Button> -->
    </div>

    <Card>
      <CardHeader>
        <div class="flex flex-col sm:flex-row sm:items-center justify-between space-y-2 sm:space-y-0">
          <CardTitle>DANH SÁCH TRUYỆN</CardTitle>
          <div class="relative w-full sm:w-64">
            <Search class="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
            <Input
              placeholder="Tìm kiếm truyện..."
              class="pl-8"
              v-model="searchQuery"
            />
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
              <TableRow 
                v-for="(story, index) in currentStories" 
                :key="story.id"
                class="cursor-pointer hover:bg-muted/50"
                @click="handleStoryClick(story.id)"
              >
                <TableCell>{{ indexOfFirstStory + index + 1 }}</TableCell>
                <TableCell class="font-medium">{{ story.title }}</TableCell>
                <TableCell>{{ story.author }}</TableCell>
                <TableCell>{{ story.genre }}</TableCell>
                <TableCell>{{ story.views.toLocaleString() }}</TableCell>
                <TableCell>
                  <StoryStatusBadge 
                    :status="story.status" 
                    :label="getStatusLabel(story.status)" 
                  />
                </TableCell>
                <TableCell>
                  <StoryApprovalBadge 
                    :status="story.pendingApproval ? 'pending' : 'approved'" 
                    :label="story.pendingApproval ? 'Đang chờ duyệt' : 'Đã duyệt'" 
                  />
                </TableCell>
                <TableCell class="text-right">
                  <Button variant="ghost" size="icon">
                    <ChevronRight class="h-4 w-4" />
                  </Button>
                </TableCell>
              </TableRow>
              
              <TableRow v-if="currentStories.length === 0">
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
                <PaginationPrevious 
                  @click="handlePageChange(Math.max(1, currentPage - 1))"
                  :class="currentPage === 1 ? 'pointer-events-none opacity-50' : 'cursor-pointer'"
                />
              </PaginationItem>
              
              <PaginationItem v-for="i in totalPages" :key="i">
                <PaginationLink
                  @click="handlePageChange(i)"
                  :is-active="currentPage === i"
                >
                  {{ i }}
                </PaginationLink>
              </PaginationItem>
              
              <PaginationItem>
                <PaginationNext 
                  @click="handlePageChange(Math.min(totalPages, currentPage + 1))"
                  :class="currentPage === totalPages ? 'pointer-events-none opacity-50' : 'cursor-pointer'"
                />
              </PaginationItem>
            </PaginationContent>
          </Pagination>
        </div>
      </CardContent>
    </Card>
  </div>
</template>