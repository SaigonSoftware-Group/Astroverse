<script setup>
import { ref, computed } from 'vue';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "../../components/ui/card";
import { Button } from "../../components/ui/button";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../../components/ui/tabs";
import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from "../../components/ui/table";
import { Line, Bar } from 'vue-chartjs';
import { Chart as ChartJS, Title, Tooltip, Legend, LineElement, PointElement, CategoryScale, LinearScale, BarElement } from 'chart.js';
import { ArrowUpIcon as ArrowUp, ArrowDownIcon as ArrowDown, UsersIcon as Users, BookOpenIcon as BookOpen, HeartIcon as Heart, DollarSignIcon as DollarSign } from 'lucide-vue-next';

// Import data from separate file
import { 
  readerData, 
  topNovels, 
  ageGroups, 
  genderGroups,
  summaryStats, 
  chartOptions as defaultChartOptions 
} from '../../data/authorStatisticsData';

// Register Chart.js components
ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, BarElement, Title, Tooltip, Legend);

// Active tab state
const activeTab = ref('age');

// Chart data computed properties
const lineChartData = computed(() => ({
  labels: readerData.map(item => item.date),
  datasets: [
    {
      label: 'Lượt xem',
      data: readerData.map(item => item.views),
      borderColor: '#8884d8',
      backgroundColor: 'rgba(136, 132, 216, 0.2)',
      tension: 0.4
    },
    {
      label: 'Độc giả',
      data: readerData.map(item => item.readers),
      borderColor: '#2196f3',
      backgroundColor: 'rgba(33, 150, 243, 0.2)',
      tension: 0.4
    },
    {
      label: 'Lượt thích',
      data: readerData.map(item => item.likes),
      borderColor: '#ff6b81',
      backgroundColor: 'rgba(255, 107, 129, 0.2)',
      tension: 0.4
    },
    {
      label: 'Bình luận',
      data: readerData.map(item => item.comments),
      borderColor: '#82ca9d',
      backgroundColor: 'rgba(130, 202, 157, 0.2)',
      tension: 0.4
    }
  ]
}));

const ageChartData = computed(() => ({
  labels: ageGroups.map(item => item.name),
  datasets: [
    {
      label: 'Phân bố độ tuổi (%)',
      data: ageGroups.map(item => item.value),
      backgroundColor: '#8884d8'
    }
  ]
}));

const genderChartData = computed(() => ({
  labels: genderGroups.map(item => item.name),
  datasets: [
    {
      label: 'Phân bố giới tính (%)',
      data: genderGroups.map(item => item.value),
      backgroundColor: '#ff6b81'
    }
  ]
}));

// Use chart options from data file with any local overrides
const chartOptions = defaultChartOptions;
</script>

<template>
  <div class="space-y-6">
    <div>
      <h1 class="text-2xl font-semibold">Thống Kê Đọc Giả</h1>
      <p class="text-gray-500">Phân tích lượt đọc và tương tác của độc giả</p>
    </div>
    
    <!-- Reading Statistics Cards -->
    <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
      <Card>
        <CardHeader class="flex flex-row items-center justify-between pb-2">
          <CardTitle class="text-sm font-medium text-gray-500">Lượt Xem</CardTitle>
          <BookOpen class="h-4 w-4 text-gray-500" />
        </CardHeader>
        <CardContent>
          <div class="text-2xl font-bold">{{ summaryStats.views.total.toLocaleString() }}</div>
          <div class="flex items-center pt-1">
            <ArrowUp class="h-4 w-4 text-green-500 mr-1" />
            <span class="text-xs text-green-500 font-medium">{{ summaryStats.views.change }}%</span>
            <span class="text-xs text-gray-500 ml-1">so với tuần trước</span>
          </div>
        </CardContent>
      </Card>
      
      <Card>
        <CardHeader class="flex flex-row items-center justify-between pb-2">
          <CardTitle class="text-sm font-medium text-gray-500">Độc Giả</CardTitle>
          <Users class="h-4 w-4 text-gray-500" />
        </CardHeader>
        <CardContent>
          <div class="text-2xl font-bold">{{ summaryStats.readers.total.toLocaleString() }}</div>
          <div class="flex items-center pt-1">
            <ArrowUp class="h-4 w-4 text-green-500 mr-1" />
            <span class="text-xs text-green-500 font-medium">{{ summaryStats.readers.change }}%</span>
            <span class="text-xs text-gray-500 ml-1">so với tuần trước</span>
          </div>
        </CardContent>
      </Card>
      
      <Card>
        <CardHeader class="flex flex-row items-center justify-between pb-2">
          <CardTitle class="text-sm font-medium text-gray-500">Lượt Thích</CardTitle>
          <Heart class="h-4 w-4 text-gray-500" />
        </CardHeader>
        <CardContent>
          <div class="text-2xl font-bold">{{ summaryStats.likes.total.toLocaleString() }}</div>
          <div class="flex items-center pt-1">
            <ArrowUp class="h-4 w-4 text-green-500 mr-1" />
            <span class="text-xs text-green-500 font-medium">{{ summaryStats.likes.change }}%</span>
            <span class="text-xs text-gray-500 ml-1">so với tuần trước</span>
          </div>
        </CardContent>
      </Card>
      
      <Card>
        <CardHeader class="flex flex-row items-center justify-between pb-2">
          <CardTitle class="text-sm font-medium text-gray-500">Thu Nhập</CardTitle>
          <DollarSign class="h-4 w-4 text-gray-500" />
        </CardHeader>
        <CardContent>
          <div class="text-2xl font-bold">{{ summaryStats.income.formatted }}</div>
          <div class="flex items-center pt-1">
            <ArrowUp class="h-4 w-4 text-green-500 mr-1" />
            <span class="text-xs text-green-500 font-medium">{{ summaryStats.income.change }}%</span>
            <span class="text-xs text-gray-500 ml-1">so với tuần trước</span>
          </div>
        </CardContent>
      </Card>
    </div>
    
    <!-- Charts Section -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <Card class="col-span-1 lg:col-span-2">
        <CardHeader>
          <CardTitle>Số Liệu Trong 7 Ngày Qua</CardTitle>
        </CardHeader>
        <CardContent>
          <div class="h-[300px]">
            <Line
              :data="lineChartData"
              :options="chartOptions"
            />
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Phân Bố Độc Giả</CardTitle>
        </CardHeader>
        <CardContent>
          <Tabs v-model="activeTab" class="w-full">
            <TabsList class="mb-4">
              <TabsTrigger value="age">Độ Tuổi</TabsTrigger>
              <TabsTrigger value="gender">Giới Tính</TabsTrigger>
            </TabsList>
            <TabsContent value="age">
              <div class="h-[200px]">
                <Bar
                  :data="ageChartData"
                  :options="chartOptions"
                />
              </div>
            </TabsContent>
            <TabsContent value="gender">
              <div class="h-[200px]">
                <Bar
                  :data="genderChartData"
                  :options="chartOptions"
                />
              </div>
            </TabsContent>
          </Tabs>
        </CardContent>
      </Card>
    </div>
    
    <!-- Top Novels Table -->
    <Card>
      <CardHeader>
        <CardTitle>Tác Phẩm Nổi Bật</CardTitle>
      </CardHeader>
      <CardContent>
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>Tên Tác Phẩm</TableHead>
              <TableHead>Thể Loại</TableHead>
              <TableHead>Lượt Xem</TableHead>
              <TableHead>Lượt Thích</TableHead>
              <TableHead class="text-right">Thu Nhập</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            <TableRow v-for="novel in topNovels" :key="novel.id">
              <TableCell class="font-medium">{{ novel.title }}</TableCell>
              <TableCell>{{ novel.genre }}</TableCell>
              <TableCell>
                <div class="flex items-center">
                  <span class="mr-2">{{ novel.views.toLocaleString() }}</span>
                  <span :class="`text-xs ${novel.viewsChange >= 0 ? 'text-green-500' : 'text-red-500'}`">
                    <ArrowUp v-if="novel.viewsChange >= 0" class="inline h-3 w-3 mr-1" />
                    <ArrowDown v-else class="inline h-3 w-3 mr-1" />
                    {{ Math.abs(novel.viewsChange) }}%
                  </span>
                </div>
              </TableCell>
              <TableCell>
                <div class="flex items-center">
                  <span class="mr-2">{{ novel.likes.toLocaleString() }}</span>
                  <span :class="`text-xs ${novel.likesChange >= 0 ? 'text-green-500' : 'text-red-500'}`">
                    <ArrowUp v-if="novel.likesChange >= 0" class="inline h-3 w-3 mr-1" />
                    <ArrowDown v-else class="inline h-3 w-3 mr-1" />
                    {{ Math.abs(novel.likesChange) }}%
                  </span>
                </div>
              </TableCell>
              <TableCell class="text-right font-medium">{{ novel.income }}</TableCell>
            </TableRow>
          </TableBody>
        </Table>
      </CardContent>
    </Card>
  </div>
</template>