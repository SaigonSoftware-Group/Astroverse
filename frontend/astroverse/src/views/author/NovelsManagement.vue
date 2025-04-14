<script setup>
import { ref, computed } from 'vue';
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "../../components/ui/card";
import { Button } from "../../components/ui/button";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../../components/ui/tabs";
import { Input } from "../../components/ui/input";
import { Badge } from "../../components/ui/badge";
import { 
  BookOpen, 
  Edit, 
  MoreVertical, 
  Plus, 
  Search,
  ChevronLeft,
  ChevronRight,
  ArrowUpRight,
  FileText,
  Eye,
  Heart,
  MessageSquare,
  Clock,
  BookText
} from 'lucide-vue-next';
import { Bar } from 'vue-chartjs';
import { Chart as ChartJS, Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale } from 'chart.js';
import { 
  Pagination, 
  PaginationContent, 
  PaginationItem, 
  PaginationLink, 
  PaginationNext, 
  PaginationPrevious 
} from '../../components/ui/pagination';

// Import data from the data file
import { mockWorks, mockReadingStats, mockDrafts, chartOptions, statsSummary } from '../../data/authorNovelManagementData';

// Register Chart.js components
ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend);

// Component state
const activeTab = ref("works");
const searchTerm = ref('');
const currentPage = ref(1);
const worksPerPage = 3;

// Chart data configuration
const chartData = computed(() => ({
  labels: mockReadingStats.map(item => item.name),
  datasets: [
    {
      label: 'Lượt xem',
      backgroundColor: '#3B82F6',
      data: mockReadingStats.map(item => item.views)
    },
    {
      label: 'Lượt thích',
      backgroundColor: '#EC4899',
      data: mockReadingStats.map(item => item.likes)
    },
    {
      label: 'Bình luận',
      backgroundColor: '#10B981',
      data: mockReadingStats.map(item => item.comments)
    }
  ]
}));

// Filtered and paginated works
const filteredWorks = computed(() => 
  mockWorks.filter(work => 
    work.title.toLowerCase().includes(searchTerm.value.toLowerCase()) ||
    work.category.toLowerCase().includes(searchTerm.value.toLowerCase())
  )
);

const totalPages = computed(() => 
  Math.ceil(filteredWorks.value.length / worksPerPage)
);

const paginatedWorks = computed(() => {
  const startIndex = (currentPage.value - 1) * worksPerPage;
  const endIndex = startIndex + worksPerPage;
  return filteredWorks.value.slice(startIndex, endIndex);
});

// Pagination methods
const handlePageChange = (page) => {
  currentPage.value = page;
};

const nextPage = () => {
  if (currentPage.value < totalPages.value) {
    currentPage.value++;
  }
};

const prevPage = () => {
  if (currentPage.value > 1) {
    currentPage.value--;
  }
};
</script>

<template>
  <!-- Only content - layout is handled by AuthorLayout -->
  <div class="space-y-6">
    <h1 class="text-2xl font-semibold">Quản Lý Tác Phẩm</h1>
    
    <Tabs v-model="activeTab" class="w-full">
      <TabsList class="grid grid-cols-3 mb-6">
        <TabsTrigger value="works" class="flex items-center gap-1">
          <BookOpen class="h-4 w-4" />
          <span>Tác Phẩm</span>
        </TabsTrigger>
        <TabsTrigger value="stats" class="flex items-center gap-1">
          <ArrowUpRight class="h-4 w-4" />
          <span>Thống Kê</span>
        </TabsTrigger>
        <TabsTrigger value="drafts" class="flex items-center gap-1">
          <FileText class="h-4 w-4" />
          <span>Bản Nháp</span>
        </TabsTrigger>
      </TabsList>
      
      <TabsContent value="works" class="space-y-4">
        <div class="flex flex-col md:flex-row justify-between gap-4 mb-6">
          <div class="relative w-full md:w-72">
            <Search class="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 h-4 w-4" />
            <Input 
              placeholder="Tìm kiếm tác phẩm..." 
              class="pl-9"
              v-model="searchTerm"
            />
          </div>
          <Button class="shrink-0">
            <Plus class="h-4 w-4 mr-1" />
            Tạo Tác Phẩm Mới
          </Button>
        </div>
        
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <Card 
            v-for="work in paginatedWorks" 
            :key="work.id" 
            class="overflow-hidden"
          >
            <div class="relative h-40 overflow-hidden">
              <img 
                :src="work.cover" 
                :alt="work.title"
                class="w-full h-full object-cover"
              />
              <div class="absolute bottom-0 left-0 right-0 bg-gradient-to-t from-black/70 to-transparent p-3">
                <div class="flex items-center justify-between">
                  <Badge :variant="work.status === 'Đang Đăng' ? 'default' : 'secondary'">
                    {{ work.status }}
                  </Badge>
                  <Badge variant="outline" class="bg-white/80 text-black">
                    {{ work.chapters }} Chương
                  </Badge>
                </div>
              </div>
            </div>
            
            <CardHeader class="pb-2">
              <div class="flex justify-between items-start">
                <CardTitle class="text-lg truncate">{{ work.title }}</CardTitle>
                <Button variant="ghost" size="icon" class="h-8 w-8">
                  <MoreVertical class="h-4 w-4" />
                </Button>
              </div>
              <CardDescription class="text-xs">{{ work.category }}</CardDescription>
            </CardHeader>
            
            <CardContent class="pb-2">
              <p class="text-sm text-gray-600 line-clamp-2">{{ work.description }}</p>
              
              <div class="flex justify-between items-center mt-3 text-sm text-gray-500">
                <div class="flex items-center">
                  <Eye class="h-4 w-4 mr-1" />
                  <span>{{ work.views.toLocaleString() }}</span>
                </div>
                
                <div class="flex items-center">
                  <Heart class="h-4 w-4 mr-1" />
                  <span>{{ work.likes.toLocaleString() }}</span>
                </div>
                
                <div class="flex items-center">
                  <MessageSquare class="h-4 w-4 mr-1" />
                  <span>{{ work.comments.toLocaleString() }}</span>
                </div>
                
                <div class="flex items-center">
                  <Clock class="h-4 w-4 mr-1" />
                  <span>{{ work.lastUpdated }}</span>
                </div>
              </div>
            </CardContent>
            
            <CardFooter class="pt-2">
              <Button variant="outline" class="w-full" size="sm">
                <Edit class="h-4 w-4 mr-1" />
                Chỉnh Sửa
              </Button>
            </CardFooter>
          </Card>
        </div>
        
        <div v-if="filteredWorks.length === 0" class="text-center py-12">
          <BookText class="h-12 w-12 text-gray-300 mx-auto mb-4" />
          <h3 class="text-lg font-medium text-gray-900">Không tìm thấy tác phẩm</h3>
          <p class="text-gray-500 mt-1">Thử tìm với từ khóa khác hoặc tạo tác phẩm mới</p>
        </div>
        
        <!-- Pagination using UI Components -->
        <div v-if="totalPages > 1" class="mt-6">
          <Pagination>
            <PaginationContent>
              <PaginationItem>
                <PaginationPrevious 
                  @click="prevPage"
                  :class="currentPage === 1 ? 'pointer-events-none opacity-50' : 'cursor-pointer'"
                />
              </PaginationItem>
              
              <PaginationItem v-for="page in totalPages" :key="page">
                <PaginationLink
                  @click="handlePageChange(page)"
                  :is-active="currentPage === page"
                >
                  {{ page }}
                </PaginationLink>
              </PaginationItem>
              
              <PaginationItem>
                <PaginationNext 
                  @click="nextPage"
                  :class="currentPage === totalPages ? 'pointer-events-none opacity-50' : 'cursor-pointer'"
                />
              </PaginationItem>
            </PaginationContent>
          </Pagination>
        </div>
      </TabsContent>
      
      <TabsContent value="stats">
        <Card>
          <CardHeader>
            <CardTitle>Thống Kê Lượt Đọc Trong Tuần</CardTitle>
            <CardDescription>
              Theo dõi lượt xem, thích và bình luận trên tất cả tác phẩm của bạn
            </CardDescription>
          </CardHeader>
          <CardContent>
            <div class="h-80">
              <Bar
                :data="chartData"
                :options="chartOptions"
              />
            </div>
            
            <div class="mt-6 grid grid-cols-1 md:grid-cols-3 gap-4">
              <Card v-for="(stat, index) in statsSummary" :key="index">
                <CardContent class="flex flex-col items-center justify-center p-6">
                  <div :class="`text-3xl font-bold text-${stat.color}-500`">{{ stat.value.toLocaleString() }}</div>
                  <div class="text-sm text-gray-500 mt-1">{{ stat.title }}</div>
                  <div :class="`text-xs ${stat.change >= 0 ? 'text-green-500' : 'text-red-500'} mt-2 flex items-center`">
                    <ArrowUpRight class="h-3 w-3 mr-1" />
                    {{ stat.change >= 0 ? '+' : '' }}{{ stat.change }}% so với tuần trước
                  </div>
                </CardContent>
              </Card>
            </div>
          </CardContent>
        </Card>
      </TabsContent>
      
      <TabsContent value="drafts">
        <Card>
          <CardHeader>
            <CardTitle>Bản Nháp</CardTitle>
            <CardDescription>
              Các bản nháp tác phẩm và chương bạn đang làm việc
            </CardDescription>
          </CardHeader>
          <CardContent>
            <div class="space-y-4">
              <Card v-for="draft in mockDrafts" :key="draft.id">
                <CardContent class="p-4">
                  <div class="flex items-start justify-between">
                    <div>
                      <h3 class="font-medium">{{ draft.title }}</h3>
                      <p class="text-sm text-gray-500">Chỉnh sửa lần cuối: {{ draft.lastEdited }}</p>
                    </div>
                    <Button variant="outline" size="sm">
                      <Edit class="h-4 w-4 mr-1" />
                      Tiếp tục
                    </Button>
                  </div>
                </CardContent>
              </Card>
            </div>
          </CardContent>
          <CardFooter>
            <Button variant="outline" class="w-full">
              <Plus class="h-4 w-4 mr-1" />
              Tạo Bản Nháp Mới
            </Button>
          </CardFooter>
        </Card>
      </TabsContent>
    </Tabs>
  </div>
</template>