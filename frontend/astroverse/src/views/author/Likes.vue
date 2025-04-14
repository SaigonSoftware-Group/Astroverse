<script setup>
import { ref, computed, onMounted } from 'vue';
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "../../components/ui/card";
import { Button } from "../../components/ui/button";
import { Input } from "../../components/ui/input";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../../components/ui/tabs";
import { Avatar, AvatarImage } from "../../components/ui/avatar";
import { Separator } from "../../components/ui/separator";
import { 
  Search, Heart, Calendar, Clock, ChevronDown, Filter, 
  BookOpen, BarChart2, Zap, ArrowUpRight, ArrowUp, ArrowDown 
} from 'lucide-vue-next';
import Chart from 'chart.js/auto';

// Import data from data file
import { mockLikes, mockLikeStats, chartOptions } from '../../data/authorLikesData';

// State
const activeTab = ref("recent");
const searchTerm = ref('');

// Filter likes based on search term
const filteredLikes = computed(() => {
  return mockLikes.filter(like => {
    const matchesSearch = 
      like.user.name.toLowerCase().includes(searchTerm.value.toLowerCase()) ||
      like.work.toLowerCase().includes(searchTerm.value.toLowerCase()) ||
      like.chapter.toLowerCase().includes(searchTerm.value.toLowerCase());
    
    return matchesSearch;
  });
});

// Initialize charts
onMounted(() => {
  // Pie chart initialization
  const pieCtx = document.getElementById('worksPieChart');
  if (pieCtx instanceof HTMLCanvasElement) {
    new Chart(pieCtx, {
      type: 'doughnut',
      data: {
        labels: mockLikeStats.byWorks.map(work => work.name),
        datasets: [{
          data: mockLikeStats.byWorks.map(work => work.value),
          backgroundColor: mockLikeStats.byWorks.map(work => work.color),
          borderWidth: 1
        }]
      },
      options: chartOptions.pie
    });
  }

  // Line chart initialization
  const lineCtx = document.getElementById('trendLineChart');
  if (lineCtx instanceof HTMLCanvasElement) {
    new Chart(lineCtx, {
      type: 'line',
      data: {
        labels: mockLikeStats.trend.map(item => item.date),
        datasets: [{
          label: 'Lượt thích',
          data: mockLikeStats.trend.map(item => item.likes),
          borderColor: '#3B82F6',
          backgroundColor: 'rgba(59, 130, 246, 0.1)',
          tension: 0.3,
          fill: true
        }]
      },
      options: {
        ...chartOptions.line, // Giữ lại các options gốc từ file data
        responsive: true,     // Đảm bảo biểu đồ co giãn theo container
        maintainAspectRatio: false // Cho phép biểu đồ thay đổi tỷ lệ để lấp đầy container
      }
    });
  }
});
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-2xl font-semibold">Lượt Thích</h1>
    
    <Tabs v-model="activeTab" class="w-full">
      <TabsList class="grid grid-cols-2 mb-6">
        <TabsTrigger value="recent" class="flex items-center gap-1">
          <Heart class="h-4 w-4" />
          <span>Lượt Thích Gần Đây</span>
        </TabsTrigger>
        <TabsTrigger value="stats" class="flex items-center gap-1">
          <BarChart2 class="h-4 w-4" />
          <span>Thống Kê</span>
        </TabsTrigger>
      </TabsList>
      
      <TabsContent value="recent">
        <Card>
          <CardHeader class="pb-2">
            <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
              <div>
                <CardTitle>Lượt Thích Gần Đây</CardTitle>
                <CardDescription>
                  Theo dõi những độc giả đã thích tác phẩm của bạn
                </CardDescription>
              </div>
              
              <div class="flex flex-col sm:flex-row gap-2">
                <div class="relative">
                  <Search class="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 h-4 w-4" />
                  <Input 
                    placeholder="Tìm kiếm..." 
                    class="pl-9"
                    v-model="searchTerm"
                  />
                </div>
                
                <Button variant="outline" class="flex gap-1">
                  <Filter class="h-4 w-4" />
                  <span>Lọc</span>
                </Button>
              </div>
            </div>
          </CardHeader>
          
          <CardContent class="pb-2">
            <div class="space-y-4">
              <template v-if="filteredLikes.length > 0">
                <div 
                  v-for="like in filteredLikes" 
                  :key="like.id" 
                  class="flex items-center justify-between p-4 border rounded-lg hover:bg-gray-50 transition-colors"
                >
                  <div class="flex items-center gap-3">
                    <Avatar class="h-10 w-10 border">
                      <AvatarImage :src="like.user.avatar" :alt="like.user.name" />
                    </Avatar>
                    <div>
                      <h3 class="font-medium">{{ like.user.name }}</h3>
                      <div class="flex items-center gap-1 text-xs text-gray-500">
                        <BookOpen class="h-3 w-3" />
                        <span>{{ like.work }}</span>
                      </div>
                    </div>
                  </div>
                  
                  <div class="hidden md:block text-sm">
                    {{ like.chapter }}
                  </div>
                  
                  <div class="text-right">
                    <div class="flex items-center gap-1 text-pink-500">
                      <Heart class="h-4 w-4 fill-pink-500" />
                      <span class="font-medium">Đã thích</span>
                    </div>
                    <div class="flex items-center justify-end gap-1 text-xs text-gray-500 mt-1">
                      <Calendar class="h-3 w-3" />
                      <span>{{ like.date }}</span>
                      <span>•</span>
                      <Clock class="h-3 w-3" />
                      <span>{{ like.time }}</span>
                    </div>
                  </div>
                </div>
              </template>
              <div v-else class="text-center py-12">
                <Heart class="h-12 w-12 text-gray-300 mx-auto mb-4" />
                <h3 class="text-lg font-medium text-gray-900">Không tìm thấy kết quả</h3>
                <p class="text-gray-500 mt-1">Thử tìm với từ khóa khác</p>
              </div>
            </div>
          </CardContent>
          
          <CardFooter class="pt-2">
            <Button variant="outline" class="w-full gap-1">
              <ChevronDown class="h-4 w-4" />
              <span>Xem thêm</span>
            </Button>
          </CardFooter>
        </Card>
      </TabsContent>
      
      <TabsContent value="stats">
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <Card>
            <CardHeader>
              <CardTitle>Tổng Quan</CardTitle>
            </CardHeader>
            <CardContent class="space-y-4">
              <div class="flex items-center justify-between">
                <div>
                  <div class="text-3xl font-bold text-primary">{{ mockLikeStats.thisWeek.toLocaleString() }}</div>
                  <div class="text-sm text-gray-500">Lượt thích tuần này</div>
                </div>
                <div 
                  :class="`flex items-center py-1 px-2 rounded text-sm ${
                    mockLikeStats.growth > 0 ? 'bg-green-50 text-green-600' : 'bg-red-50 text-red-600'
                  }`"
                >
                  <ArrowUp v-if="mockLikeStats.growth > 0" class="h-4 w-4 mr-1" />
                  <ArrowDown v-else class="h-4 w-4 mr-1" />
                  {{ Math.abs(mockLikeStats.growth) }}%
                </div>
              </div>
              
              <Separator />
              
              <div>
                <div class="text-lg font-semibold text-gray-900">{{ mockLikeStats.total.toLocaleString() }}</div>
                <div class="text-sm text-gray-500">Tổng số lượt thích</div>
              </div>
              
              <Separator />
              
              <div>
                <h3 class="text-sm font-medium mb-2">Phân bố theo tác phẩm</h3>
                <div class="h-60 flex justify-center items-center">
                  <canvas id="worksPieChart"></canvas>
                </div>
              </div>
            </CardContent>
          </Card>
          
          <Card>
            <CardHeader>
              <CardTitle>Xu Hướng</CardTitle>
            </CardHeader>
            <CardContent class="p-4 md:p-4">
              <div class="relative w-full" style="height: 450px;"> 
                <canvas id="trendLineChart"></canvas>
              </div>
            </CardContent>
          </Card>
          
          <Card>
            <CardHeader>
              <CardTitle>Chương Được Yêu Thích</CardTitle>
            </CardHeader>
            <CardContent>
              <div class="space-y-4">
                <div 
                  v-for="(chapter, index) in mockLikeStats.topChapters" 
                  :key="index" 
                  class="flex items-center justify-between p-3 border rounded-lg"
                >
                  <div>
                    <div class="flex items-center gap-2">
                      <div 
                        :class="`w-6 h-6 rounded-full flex items-center justify-center text-white font-medium text-xs ${
                          index < 3 ? 'bg-primary' : 'bg-gray-400'
                        }`"
                      >
                        {{ index + 1 }}
                      </div>
                      <span class="font-medium text-sm">{{ chapter.chapter }}</span>
                    </div>
                    <div class="text-xs text-gray-500 ml-8 mt-1">
                      {{ chapter.likes.toLocaleString() }} lượt thích
                    </div>
                  </div>
                  
                  <div>
                    <div v-if="chapter.prevRank > index + 1" class="flex items-center text-xs text-green-600">
                      <ArrowUp class="h-3 w-3 mr-1" />
                      <span>{{ chapter.prevRank - (index + 1) }}</span>
                    </div>
                    <div v-else-if="chapter.prevRank < index + 1" class="flex items-center text-xs text-red-600">
                      <ArrowDown class="h-3 w-3 mr-1" />
                      <span>{{ (index + 1) - chapter.prevRank }}</span>
                    </div>
                    <div v-else class="text-xs text-gray-500">—</div>
                  </div>
                </div>
              </div>
            </CardContent>
            <CardFooter>
              <Button variant="outline" class="w-full flex gap-1">
                <ArrowUpRight class="h-4 w-4" />
                <span>Xem thêm</span>
              </Button>
            </CardFooter>
          </Card>
          
          <Card class="lg:col-span-3">
            <CardHeader>
              <CardTitle>Hoạt Động Tương Tác</CardTitle>
              <CardDescription>
                Hiển thị lượt thích theo thời gian thực
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div class="space-y-4">
                <div 
                  v-for="like in mockLikes.slice(0, 5)" 
                  :key="like.id" 
                  class="flex items-center gap-3 p-3 rounded-lg border"
                >
                  <div class="relative">
                    <Avatar class="h-10 w-10 border">
                      <AvatarImage :src="like.user.avatar" :alt="like.user.name" />
                    </Avatar>
                    <div class="absolute -bottom-1 -right-1 w-5 h-5 bg-pink-500 text-white rounded-full flex items-center justify-center">
                      <Heart class="h-3 w-3 fill-white" />
                    </div>
                  </div>
                  
                  <div class="flex-1 min-w-0">
                    <div class="flex items-baseline">
                      <h3 class="font-medium text-sm truncate mr-1">{{ like.user.name }}</h3>
                      <span class="text-xs text-gray-500 shrink-0">đã thích</span>
                    </div>
                    <p class="text-xs text-gray-700 truncate">{{ like.work }} - {{ like.chapter.split(":")[0] }}</p>
                  </div>
                  
                  <div class="flex flex-col items-end">
                    <div class="flex items-center text-xs text-gray-500">
                      <Clock class="h-3 w-3 mr-1" />
                      <span>{{ like.time }}</span>
                    </div>
                    <div class="text-xs text-gray-500">{{ like.date }}</div>
                  </div>
                </div>
              </div>
            </CardContent>
            <CardFooter>
              <div class="w-full text-center text-sm">
                <span class="text-gray-500">Được cập nhật cách đây <span class="font-medium">2 phút</span></span>
              </div>
            </CardFooter>
          </Card>
        </div>
      </TabsContent>
    </Tabs>
  </div>
</template>