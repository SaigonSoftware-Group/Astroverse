<script setup>
import { ref, computed } from 'vue';
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "../../components/ui/card";
import { Button } from "../../components/ui/button";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../../components/ui/tabs";
import { Input } from "../../components/ui/input";
import { Avatar, AvatarImage } from "../../components/ui/avatar";
import { Badge } from "../../components/ui/badge";
import { Progress } from "../../components/ui/progress";
import { Separator } from "../../components/ui/separator";
import { 
  Search, 
  Star, 
  MessageSquare, 
  Check, 
  ChevronDown, 
  Filter, 
  BookOpen, 
  Calendar, 
  ArrowUpRight, 
  Trash2 
} from 'lucide-vue-next';

// Import data from separate file
import { mockRatings as ratingsData, mockRatingStats as statsData, topRatedWorks } from '../../data/authorRatingsData';

// Component state
const activeTab = ref("all");
const searchTerm = ref('');
const sortOrder = ref('newest');

// Create reactive references to imported data
const mockRatings = ref(ratingsData);
const mockRatingStats = ref(statsData);

// Filter ratings based on search term and active tab
const filteredRatings = computed(() => {
  return mockRatings.value.filter(rating => {
    const matchesSearch =
      rating.user.name.toLowerCase().includes(searchTerm.value.toLowerCase()) ||
      rating.work.toLowerCase().includes(searchTerm.value.toLowerCase()) ||
      rating.comment.toLowerCase().includes(searchTerm.value.toLowerCase());

    if (activeTab.value === "all") return matchesSearch;
    if (activeTab.value === "unreplied") return matchesSearch && !rating.replied;
    if (activeTab.value === "5stars") return matchesSearch && rating.rating === 5;
    if (activeTab.value === "low") return matchesSearch && rating.rating <= 3;

    return matchesSearch;
  });
});

// Sort ratings based on sort order
const sortedRatings = computed(() => {
  return [...filteredRatings.value].sort((a, b) => {
    const dateA = new Date(a.date.split('/').reverse().join('-'));
    const dateB = new Date(b.date.split('/').reverse().join('-'));

    if (sortOrder.value === 'newest') {
      return dateB.getTime() - dateA.getTime();
    } else if (sortOrder.value === 'oldest') {
      return dateA.getTime() - dateB.getTime();
    } else if (sortOrder.value === 'highest') {
      return b.rating - a.rating;
    } else if (sortOrder.value === 'lowest') {
      return a.rating - b.rating;
    }

    return 0;
  });
});
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-2xl font-semibold">Đánh Giá</h1>

    <div class="grid grid-cols-1 lg:grid-cols-4 gap-6">
      <div class="lg:col-span-3">
        <Card>
          <CardHeader class="pb-2">
            <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
              <div>
                <CardTitle>Đánh Giá Từ Độc Giả</CardTitle>
                <CardDescription>
                  Xem và quản lý các đánh giá từ độc giả cho tác phẩm của bạn
                </CardDescription>
              </div>

              <div class="flex flex-col sm:flex-row gap-2">
                <div class="relative">
                  <Search class="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 h-4 w-4" />
                  <Input
                    placeholder="Tìm kiếm đánh giá..."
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
            <Tabs v-model="activeTab" class="w-full">
              <TabsList class="grid grid-cols-4 mb-4">
                <TabsTrigger value="all">Tất cả</TabsTrigger>
                <TabsTrigger value="unreplied">Chưa trả lời</TabsTrigger>
                <TabsTrigger value="5stars">5 sao</TabsTrigger>
                <TabsTrigger value="low">Đánh giá thấp</TabsTrigger>
              </TabsList>

              <div class="flex justify-between items-center mb-4">
                <span class="text-sm text-gray-500">Hiển thị {{ sortedRatings.length }} đánh giá</span>
                <div class="flex items-center gap-2">
                  <span class="text-sm">Sắp xếp:</span>
                  <select
                    class="text-sm border rounded-md px-2 py-1 bg-white"
                    v-model="sortOrder"
                  >
                    <option value="newest">Mới nhất</option>
                    <option value="oldest">Cũ nhất</option>
                    <option value="highest">Cao nhất</option>
                    <option value="lowest">Thấp nhất</option>
                  </select>
                </div>
              </div>

              <TabsContent :value="activeTab" class="mt-0">
                <div class="space-y-4">
                  <template v-if="sortedRatings.length > 0">
                    <Card v-for="rating in sortedRatings" :key="rating.id">
                      <CardContent class="p-4">
                        <div class="flex flex-col gap-3">
                          <div class="flex justify-between">
                            <div class="flex items-center gap-2">
                              <Avatar class="h-10 w-10 border">
                                <AvatarImage :src="rating.user.avatar" :alt="rating.user.name" />
                              </Avatar>
                              <div>
                                <div class="flex items-center gap-1">
                                  <span class="font-medium">{{ rating.user.name }}</span>
                                  <Badge v-if="rating.user.verified" variant="outline" class="h-5 text-xs bg-blue-50 text-blue-600 border-blue-200">
                                    <Check class="h-3 w-3 mr-1" />
                                    Đã xác thực
                                  </Badge>
                                </div>
                                <div class="text-xs text-gray-500 flex items-center gap-2">
                                  <div class="flex items-center">
                                    <BookOpen class="h-3 w-3 mr-1" />
                                    <span>{{ rating.work }}</span>
                                  </div>
                                  <span>•</span>
                                  <div class="flex items-center">
                                    <Calendar class="h-3 w-3 mr-1" />
                                    <span>{{ rating.date }}</span>
                                  </div>
                                </div>
                              </div>
                            </div>
                            <div class="flex flex-col items-end gap-1">
                              <div class="flex">
                                <Star
                                  v-for="(star, index) in 5"
                                  :key="index"
                                  class="h-4 w-4"
                                  :class="{
                                      'fill-yellow-400 text-yellow-400': index < rating.rating,
                                      'text-gray-300': index >= rating.rating,
                                  }"
                                />
                              </div>
                              <span class="text-xs text-gray-500">{{ rating.chapter }}</span>
                            </div>
                          </div>

                          <p class="text-sm text-gray-700">{{ rating.comment }}</p>

                          <div class="flex justify-between items-center mt-2">
                            <div class="flex gap-2">
                              <Button variant="outline" size="sm">
                                <MessageSquare class="h-4 w-4 mr-1" />
                                {{ rating.replied ? "Xem trả lời" : "Trả lời" }}
                              </Button>
                              <Button variant="outline" size="sm" class="text-destructive border-destructive/30 hover:bg-destructive/10">
                                <Trash2 class="h-4 w-4" />
                              </Button>
                            </div>

                            <Badge v-if="rating.replied" variant="outline" class="bg-green-50 text-green-600 border-green-200">
                              <Check class="h-3 w-3 mr-1" />
                              Đã trả lời
                            </Badge>
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  </template>
                  <template v-else>
                    <div class="text-center py-12">
                      <Star class="h-12 w-12 text-gray-300 mx-auto mb-4" />
                      <h3 class="text-lg font-medium text-gray-900">Không tìm thấy đánh giá</h3>
                      <p class="text-gray-500 mt-1">Thử tìm với từ khóa khác hoặc chọn bộ lọc khác</p>
                    </div>
                  </template>
                </div>
              </TabsContent>
            </Tabs>
          </CardContent>

          <CardFooter class="pt-2">
            <Button variant="outline" class="w-full gap-1">
              <ChevronDown class="h-4 w-4" />
              <span>Tải thêm đánh giá</span>
            </Button>
          </CardFooter>
        </Card>
      </div>

      <div class="lg:col-span-1">
        <div class="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Thống Kê Đánh Giá</CardTitle>
            </CardHeader>
            <CardContent class="space-y-4">
              <div class="text-center">
                <div class="text-5xl font-bold text-primary">{{ mockRatingStats.avgRating }}</div>
                <div class="flex justify-center my-2">
                  <Star
                    v-for="(star, index) in 5"
                    :key="index"
                    class="h-4 w-4"
                    :class="{
                        'fill-yellow-400 text-yellow-400': index < Math.round(mockRatingStats.avgRating),
                        'text-gray-300': index >= Math.round(mockRatingStats.avgRating),
                    }"
                  />
                </div>
                <div class="text-sm text-gray-500">
                  Dựa trên {{ mockRatingStats.totalRatings.toLocaleString() }} đánh giá
                </div>
              </div>

              <Separator />

              <div class="space-y-3">
                <div v-for="item in mockRatingStats.distribution" :key="item.stars" class="flex items-center gap-2">
                  <div class="flex items-center gap-1 w-12">
                    <span class="font-medium">{{ item.stars }}</span>
                    <Star class="h-4 w-4 fill-yellow-400 text-yellow-400" />
                  </div>
                  <Progress :value="item.percentage" class="h-2 flex-1" />
                  <div class="w-12 text-right text-sm text-gray-500">
                    {{ item.percentage }}%
                  </div>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Tác Phẩm Được Đánh Giá Cao</CardTitle>
            </CardHeader>
            <CardContent class="space-y-4">
              <div v-for="work in topRatedWorks" :key="work.title" class="flex items-center gap-3">
                <img
                  :src="work.cover"
                  :alt="work.title"
                  class="w-12 h-16 object-cover rounded"
                />
                <div class="flex-1 min-w-0">
                  <h3 class="font-medium truncate">{{ work.title }}</h3>
                  <div class="flex mt-1">
                    <Star
                      v-for="n in 5"
                      :key="n"
                      class="h-4 w-4"
                      :class="{
                          'fill-yellow-400 text-yellow-400': n <= work.rating,
                          'text-gray-300': n > work.rating,
                      }"
                    />
                  </div>
                  <div class="text-xs text-gray-500 mt-1">{{ work.totalRatings }} đánh giá</div>
                </div>
              </div>
            </CardContent>
            <CardFooter>
              <Button variant="outline" class="w-full flex gap-1">
                <ArrowUpRight class="h-4 w-4" />
                <span>Xem thống kê chi tiết</span>
              </Button>
            </CardFooter>
          </Card>
        </div>
      </div>
    </div>
  </div>
</template>