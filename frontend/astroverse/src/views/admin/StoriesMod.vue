<script setup lang="ts">
import { ref, computed } from 'vue';
import { Check, X, Eye } from 'lucide-vue-next';
import { useRouter } from 'vue-router';
import { storiesData } from '../../data/storiesData';
import { useToast } from '../../components/ui/toast';

import { 
  Card, 
  CardContent, 
  CardHeader, 
  CardTitle 
} from '../../components/ui/card';

import { 
  Table, 
  TableBody, 
  TableCell, 
  TableHead, 
  TableHeader, 
  TableRow 
} from '../../components/ui/table';

import { Button } from '../../components/ui/button';

import { 
  Pagination, 
  PaginationContent, 
  PaginationItem, 
  PaginationLink, 
  PaginationNext, 
  PaginationPrevious 
} from '../../components/ui/pagination';

import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogFooter,
  DialogClose,
} from '../../components/ui/dialog';

// Router and toast
const router = useRouter();
const { toast } = useToast();

// State management
const currentPage = ref(1);
const selectedStory = ref<typeof storiesData[0] | null>(null);
const openDialog = ref(false);
const storiesPerPage = 5;

// Computed properties
const pendingStories = computed(() => storiesData.filter(story => story.pendingApproval));
const totalPages = computed(() => Math.ceil(pendingStories.value.length / storiesPerPage));
const indexOfLastStory = computed(() => currentPage.value * storiesPerPage);
const indexOfFirstStory = computed(() => indexOfLastStory.value - storiesPerPage);
const currentStories = computed(() => 
  pendingStories.value.slice(indexOfFirstStory.value, indexOfLastStory.value)
);

// Event handlers
const handlePageChange = (page: number) => {
  currentPage.value = page;
};

const handleViewStory = (story: typeof storiesData[0]) => {
  selectedStory.value = story;
  openDialog.value = true;
};

const handleApprove = (id: string, e: Event) => {
  e.preventDefault();
  toast({
    title: "Truyện đã được duyệt",
    description: "Truyện đã được chấp thuận và sẽ được đăng lên hệ thống."
  });
};

const handleReject = (id: string, e: Event) => {
  e.preventDefault();
  toast({
    title: "Truyện đã bị từ chối",
    description: "Truyện đã bị từ chối và sẽ được thông báo cho tác giả.",
    variant: "destructive"
  });
};

const setOpenDialog = (value: boolean) => {
  openDialog.value = value;
};

const handleStoryClick = (id: string) => {
  router.push(`/admin/StoriesMod/${id}`);
};
</script>

<template>
  <div class="space-y-6 animate-fadeIn">
    <div>
      <h1 class="text-3xl font-bold tracking-tight">Trang Duyệt Truyện</h1>
      <p class="text-muted-foreground">
        Số lượng truyện yêu cầu duyệt: {{ pendingStories.length }}
      </p>
    </div>
    
    <Card>
      <CardHeader>
        <CardTitle>DANH SÁCH TRUYỆN YÊU CẦU DUYỆT</CardTitle>
      </CardHeader>
      <CardContent>
        <div class="rounded-md border overflow-hidden">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead class="w-px">STT</TableHead>
                <TableHead class="w-px">ID</TableHead>
                <TableHead class="w-1/8">Tên Truyện</TableHead>
                <TableHead>Tác Giả</TableHead>
                <TableHead>Thể Loại</TableHead>
                <TableHead>Ngày Gửi</TableHead>
                <TableHead class="w-px">Trạng thái</TableHead>
                <TableHead class="w-auto">Lý do từ chối</TableHead>
                <TableHead class="text-right">Thao Tác</TableHead>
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
                <TableCell class="font-medium">{{ story.id }}</TableCell>
                <TableCell>{{ story.title }}</TableCell>
                <TableCell>{{ story.author }}</TableCell>
                <TableCell>{{ story.genre }}</TableCell>
                <TableCell>{{ story.createdAt }}</TableCell>
                <TableCell class="whitespace-nowrap">
                  <span v-if="story.rejectionReason" class="inline-flex px-3 py-1 text-xs font-medium text-red-800 bg-red-100 rounded-full">
                    Từ chối
                  </span>
                  <span v-else class="inline-flex px-3 py-1 text-xs font-medium text-yellow-800 bg-yellow-100 rounded-full">
                    Đang chờ
                  </span>
                </TableCell>
                <TableCell>{{ story.rejectionReason || '-' }}</TableCell>
                <TableCell class="text-right">
                  <div class="flex justify-end gap-2">
                    <Button
                      size="icon"
                      variant="outline"
                      @click="handleViewStory(story)"
                      class="h-8 w-8"
                    >
                      <Eye :size="16" />
                    </Button>
                    <Button 
                      @click="(e) => handleApprove(story.id, e)"
                      size="icon"
                      variant="outline"
                      class="h-8 w-8 text-green-600 hover:text-green-700 hover:bg-green-50"
                    >
                      <Check :size="16" />
                    </Button>
                    <Button 
                      @click="(e) => handleReject(story.id, e)"
                      size="icon"
                      variant="outline"
                      class="h-8 w-8 text-red-500 hover:text-red-700 hover:bg-red-50"
                    >
                      <X :size="16" />
                      <!-- <X class="h-4 w-4" /> -->
                    </Button>
                  </div>
                </TableCell>
              </TableRow>
              
              <TableRow v-if="currentStories.length === 0">
                <TableCell :colspan="9" class="text-center py-10 text-gray-500">
                  Không tìm thấy truyện nào cần duyệt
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

    <!-- Dialog for story details -->
    <Dialog :open="openDialog" @update:open="setOpenDialog">
      <DialogContent class="max-w-3xl">
        <DialogHeader>
          <DialogTitle>Chi tiết truyện: {{ selectedStory?.title }}</DialogTitle>
          <DialogDescription>
            Được đăng vào: {{ selectedStory?.createdAt }}
          </DialogDescription>
        </DialogHeader>
        
        <div v-if="selectedStory" class="space-y-4 mt-2">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <p class="text-sm font-medium text-gray-500">ID Truyện</p>
              <p class="text-base">{{ selectedStory.id }}</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Tác giả</p>
              <p class="text-base">{{ selectedStory.author }}</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Thể loại</p>
              <p class="text-base">{{ selectedStory.genre }}</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Ngày gửi</p>
              <p class="text-base">{{ selectedStory.createdAt }}</p>
            </div>
          </div>
          
          <div>
            <p class="text-sm font-medium text-gray-500">Mô tả</p>
            <p class="text-base p-3 bg-gray-50 rounded-md mt-1">
              {{ selectedStory.description || "Không có mô tả." }}
            </p>
          </div>
        </div>
        
        <div class="mt-6 flex justify-end gap-2">
          <Button 
            variant="default" 
            class="bg-green-600 hover:bg-green-700"
            @click="(e) => {
              handleApprove(selectedStory?.id || '', e);
              openDialog = false;
            }"
          >
            <Check class="mr-2 h-4 w-4" />
            Duyệt truyện
          </Button>
          <Button 
            variant="destructive"
            @click="(e) => {
              handleReject(selectedStory?.id || '', e);
              openDialog = false;
            }"
          >
            <X class="mr-2 h-4 w-4" />
            Từ chối truyện
          </Button>
          <DialogClose as-child>
            <Button variant="outline">Đóng</Button>
          </DialogClose>
        </div>
      </DialogContent>
    </Dialog>
  </div>
</template>

<style scoped>
.animate-fadeIn {
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
</style>