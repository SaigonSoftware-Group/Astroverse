<script setup>
import { computed } from 'vue';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "../../components/ui/card";
import { Button } from "../../components/ui/button";
import { Badge } from "../../components/ui/badge";
import { Line, Bar, Pie } from 'vue-chartjs';
import { Chart as ChartJS, Title, Tooltip, Legend, LineElement, PointElement, LineController, CategoryScale, LinearScale, BarElement, BarController, PieController, ArcElement } from 'chart.js';
import { ArrowUpRightIcon as LucideArrowUpRight, BookOpenIcon as LucideBookOpen, DollarSignIcon as LucideDollarSign, EyeIcon as LucideEye, HeartIcon as LucideHeart, MessageCircleIcon as LucideMessageCircle, StarIcon as LucideStar, PenIcon as LucidePen } from 'lucide-vue-next';

// Import data from the separated data file
import { 
  COLORS, 
  revenueData, 
  readerActivityData,
  novelPerformanceData,
  recentComments,
  notifications,
  authorTasks,
  novelRatings,
  authorProfile
} from '../../data/authorDashboardData';

// Register Chart.js components
ChartJS.register(Title, Tooltip, Legend, LineElement, PointElement, LineController, CategoryScale, LinearScale, BarElement, BarController, PieController, ArcElement);

// Add computed properties for chart data to ensure data is loaded before rendering
const lineChartData = computed(() => {
  return {
    labels: revenueData.map(item => item.month),
    datasets: [{
      label: 'Doanh thu',
      data: revenueData.map(item => item.revenue),
      borderColor: '#8884d8',
      fill: false
    }]
  };
});

const pieChartData = computed(() => {
  return {
    labels: novelPerformanceData.map(item => item.name),
    datasets: [{
      data: novelPerformanceData.map(item => item.value),
      backgroundColor: COLORS
    }]
  };
});

const barChartData = computed(() => {
  return {
    labels: readerActivityData.map(item => item.day),
    datasets: [
      { label: 'Lượt xem', data: readerActivityData.map(item => item.views), backgroundColor: '#8884d8' },
      { label: 'Lượt thích', data: readerActivityData.map(item => item.likes), backgroundColor: '#ff6b81' },
      { label: 'Bình luận', data: readerActivityData.map(item => item.comments), backgroundColor: '#82ca9d' }
    ]
  };
});
</script>

<template>
  <!-- Direct content without wrappers - will be rendered in AuthorLayout's slot -->
  <div class="p-4">
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-6">
      <div>
        <h1 class="text-2xl font-semibold">Trang Tác Giả</h1>
        <p class="text-gray-500">Chào mừng trở lại, {{ authorProfile.name }}</p>
      </div>

      <Button>
        <LucidePen class="h-4 w-4 mr-1" />
        Tạo tác phẩm mới
      </Button>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
      <!-- Stats Card 1 -->
      <Card>
        <CardContent class="p-6">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-500">Tổng Lượt Xem</p>
              <div class="text-2xl font-bold mt-2">{{ authorProfile.stats.views.total.toLocaleString() }}</div>

              <div class="flex items-center mt-2">
                <span class="flex items-center text-xs font-medium text-green-500">
                  <LucideArrowUpRight class="h-3 w-3 mr-1" />
                  {{ authorProfile.stats.views.growth }}%
                </span>
                <span class="text-xs text-gray-500 ml-1">so với tháng trước</span>
              </div>
            </div>

            <div class="h-12 w-12 rounded-lg bg-gray-100 flex items-center justify-center">
              <LucideEye class="h-6 w-6 text-blue-500" />
            </div>
          </div>
        </CardContent>
      </Card>

      <!-- Stats Card 2 -->
      <Card>
        <CardContent class="p-6">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-500">Lượt Thích</p>
              <div class="text-2xl font-bold mt-2">{{ authorProfile.stats.likes.total.toLocaleString() }}</div>

              <div class="flex items-center mt-2">
                <span class="flex items-center text-xs font-medium text-green-500">
                  <LucideArrowUpRight class="h-3 w-3 mr-1" />
                  {{ authorProfile.stats.likes.growth }}%
                </span>
                <span class="text-xs text-gray-500 ml-1">so với tháng trước</span>
              </div>
            </div>

            <div class="h-12 w-12 rounded-lg bg-gray-100 flex items-center justify-center">
              <LucideHeart class="h-6 w-6 text-red-500" />
            </div>
          </div>
        </CardContent>
      </Card>

      <!-- Stats Card 3 -->
      <Card>
        <CardContent class="p-6">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-500">Bình Luận</p>
              <div class="text-2xl font-bold mt-2">{{ authorProfile.stats.comments.total.toLocaleString() }}</div>

              <div class="flex items-center mt-2">
                <span class="flex items-center text-xs font-medium text-green-500">
                  <LucideArrowUpRight class="h-3 w-3 mr-1" />
                  {{ authorProfile.stats.comments.growth }}%
                </span>
                <span class="text-xs text-gray-500 ml-1">so với tháng trước</span>
              </div>
            </div>

            <div class="h-12 w-12 rounded-lg bg-gray-100 flex items-center justify-center">
              <LucideMessageCircle class="h-6 w-6 text-purple-500" />
            </div>
          </div>
        </CardContent>
      </Card>

      <!-- Stats Card 4 -->
      <Card>
        <CardContent class="p-6">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm font-medium text-gray-500">Doanh Thu Tháng Này</p>
              <div class="text-2xl font-bold mt-2">{{ authorProfile.stats.revenue.total.toLocaleString() }}đ</div>

              <div class="flex items-center mt-2">
                <span class="flex items-center text-xs font-medium text-green-500">
                  <LucideArrowUpRight class="h-3 w-3 mr-1" />
                  {{ authorProfile.stats.revenue.growth }}%
                </span>
                <span class="text-xs text-gray-500 ml-1">so với tháng trước</span>
              </div>
            </div>

            <div class="h-12 w-12 rounded-lg bg-gray-100 flex items-center justify-center">
              <LucideDollarSign class="h-6 w-6 text-green-500" />
            </div>
          </div>
        </CardContent>
      </Card>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-6">
      <Card class="col-span-1 lg:col-span-2">
        <CardHeader>
          <CardTitle>Doanh Thu Theo Tháng</CardTitle>
          <CardDescription>
            Tổng doanh thu: 58,920,000đ
          </CardDescription>
        </CardHeader>
        <CardContent>
          <div class="h-[300px]">
            <Line
              :data="lineChartData"
              :options="{
                responsive: true,
                maintainAspectRatio: false,
                scales: {
                  y: {
                    ticks: {
                      callback: function (value) {
                        return value.toLocaleString() + 'đ';
                      }
                    }
                  }
                }
              }"
            />
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Phân Bố Doanh Thu</CardTitle>
          <CardDescription>
            Theo tác phẩm
          </CardDescription>
        </CardHeader>
        <CardContent>
          <div class="h-[300px]">
            <Pie
              :data="pieChartData"
              :options="{
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                  legend: {
                    position: 'right'
                  },
                  tooltip: {
                    callbacks: {
                      label: function(context) {
                        let label = context.label || '';
                        if (label) {
                          label += ': ';
                        }
                        if (context.parsed !== null) {
                          label += context.parsed + '%';
                        }
                        return label;
                      }
                    }
                  }
                }
              }"
            />
          </div>
        </CardContent>
      </Card>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
      <Card>
        <CardHeader>
          <CardTitle>Hoạt Động Trong 7 Ngày Qua</CardTitle>
        </CardHeader>
        <CardContent>
          <div class="relative w-full" style="height: 350px;"> 
            <Bar
              :data="barChartData"
              :options="{
                responsive: true,
                maintainAspectRatio: false
              }"
            />
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader class="flex flex-row items-center justify-between">
          <CardTitle>Bình Luận Gần Đây</CardTitle>
          <Button variant="outline" size="sm">Xem tất cả</Button>
        </CardHeader>
        <CardContent>
          <div class="space-y-4">
            <div v-for="comment in recentComments" :key="comment.id" class="border-b pb-4 last:border-b-0 last:pb-0">
              <div class="flex justify-between">
                <div class="font-medium">{{ comment.user }}</div>
                <div class="text-xs text-gray-500">{{ comment.time }}</div>
              </div>
              <div class="text-sm text-gray-700 mt-1">{{ comment.comment }}</div>
              <div class="flex mt-2 text-xs text-gray-500">
                <Badge variant="outline" class="mr-2">
                  {{ comment.novel }}
                </Badge>
                <span>{{ comment.chapter }}</span>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <Card>
        <CardHeader>
          <CardTitle>Công Việc Cần Làm</CardTitle>
        </CardHeader>
        <CardContent>
          <div class="space-y-4">
            <div
              v-for="task in authorTasks"
              :key="task.id"
              :class="`flex items-start p-3 rounded-md ${
                task.completed ? 'bg-gray-50' : (
                  task.priority === 'high' ? 'bg-red-50' :
                  task.priority === 'medium' ? 'bg-yellow-50' : 'bg-blue-50'
                )
              }`"
            >
              <div class="flex-shrink-0 mt-0.5">
                <input
                  type="checkbox"
                  :checked="task.completed"
                  class="h-5 w-5 rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                />
              </div>
              <div class="ml-3 flex-1">
                <div :class="`text-sm font-medium ${task.completed ? 'line-through text-gray-500' : 'text-gray-900'}`">
                  {{ task.title }}
                </div>
                <div class="text-xs text-gray-500 mt-1">Hạn: {{ task.deadline }}</div>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Thông Báo</CardTitle>
        </CardHeader>
        <CardContent>
          <div class="space-y-4">
            <div v-for="notification in notifications" :key="notification.id" class="flex items-start">
              <div class="flex-shrink-0 mt-1">
                <LucideMessageCircle v-if="notification.type === 'comment'" class="h-5 w-5 text-blue-500" />
                <LucideBookOpen v-else-if="notification.type === 'publish'" class="h-5 w-5 text-purple-500" />
                <LucideDollarSign v-else class="h-5 w-5 text-green-500" />
              </div>
              <div class="ml-3 flex-1">
                <div class="text-sm">{{ notification.message }}</div>
                <div class="text-xs text-gray-500 mt-1">{{ notification.time }}</div>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Đánh Giá Tác Phẩm</CardTitle>
        </CardHeader>
        <CardContent>
          <div class="space-y-4">
            <div v-for="novel in novelRatings" :key="novel.title" class="flex items-center justify-between">
              <div class="text-sm font-medium">{{ novel.title }}</div>
              <div class="flex items-center">
                <LucideStar class="h-4 w-4 text-yellow-500 fill-yellow-500" />
                <span class="ml-1 text-sm font-medium">{{ novel.rating }}</span>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  </div>
</template>