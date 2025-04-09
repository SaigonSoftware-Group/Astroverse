<script setup>
import { ref } from 'vue';
import { 
  Search, 
  BookOpen, 
  PenTool, 
  DollarSign, 
  BarChart2, 
  Users, 
  HelpCircle,
  ChevronDown
} from 'lucide-vue-next';
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "../../components/ui/card";
import { Button } from "../../components/ui/button";
import { Input } from "../../components/ui/input";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../../components/ui/tabs";
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from "../../components/ui/collapsible";

// Import data from the separated data file
import { 
  authoringFaqs, 
  paymentFaqs, 
  statisticsFaqs, 
  helpGuides 
} from '../../data/authorHelpData';

// State for search functionality
const searchQuery = ref('');

// Track open state for each FAQ
const openFaqs = ref({});

// Get the correct icon component based on icon name
const getIconComponent = (iconName) => {
  const icons = {
    BookOpen,
    PenTool,
    DollarSign,
    BarChart2,
    Users,
    HelpCircle
  };
  return icons[iconName] || HelpCircle;
};

// Toggle FAQ open state
const toggleFaq = (category, index) => {
  const key = `${category}-${index}`;
  openFaqs.value[key] = !openFaqs.value[key];
};

// Check if FAQ is open
const isFaqOpen = (category, index) => {
  const key = `${category}-${index}`;
  return !!openFaqs.value[key];
};
</script>

<template>
  <div class="space-y-6">
    <div class="mb-6">
      <h1 class="text-2xl font-semibold">Trung Tâm Trợ Giúp</h1>
      <p class="text-gray-500">Tìm câu trả lời cho các câu hỏi và hướng dẫn chi tiết về AstroVerse</p>
    </div>
    
    <div class="mb-8">
      <div class="relative w-full md:max-w-2xl mx-auto">
        <Input
          v-model="searchQuery"
          placeholder="Tìm kiếm hướng dẫn, câu hỏi thường gặp..."
          class="pr-10 h-12 text-base"
        />
        <Button class="absolute right-0 top-0 h-12 rounded-l-none">
          <Search class="h-5 w-5" />
        </Button>
      </div>
    </div>
    
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-10">
      <Card 
        v-for="(guide, index) in helpGuides" 
        :key="index" 
        class="hover:shadow-md transition-shadow"
      >
        <CardContent class="p-6 flex flex-col items-center text-center">
          <div class="mb-4">
            <component :is="getIconComponent(guide.icon)" class="h-10 w-10 text-blue-500" />
          </div>
          <h3 class="text-lg font-medium mb-2">{{ guide.title }}</h3>
          <p class="text-gray-500 text-sm mb-4">{{ guide.description }}</p>
          <Button variant="outline" size="sm" class="mt-auto">
            Xem hướng dẫn
          </Button>
        </CardContent>
      </Card>
    </div>
    
    <Card class="mb-8">
      <CardHeader>
        <CardTitle>Câu Hỏi Thường Gặp</CardTitle>
        <CardDescription>
          Câu trả lời cho những câu hỏi phổ biến nhất của tác giả
        </CardDescription>
      </CardHeader>
      <CardContent>
        <Tabs default-value="authoring">
          <TabsList class="mb-6">
            <TabsTrigger value="authoring">Viết & Xuất Bản</TabsTrigger>
            <TabsTrigger value="payment">Thanh Toán</TabsTrigger>
            <TabsTrigger value="statistics">Thống Kê</TabsTrigger>
          </TabsList>
          
          <TabsContent value="authoring" class="mt-0">
            <div>
              <div 
                v-for="(faq, index) in authoringFaqs" 
                :key="index"
                class="border-b last:border-b-0 py-4"
              >
                <div 
                  class="flex justify-between items-center cursor-pointer"
                  @click="toggleFaq('authoring', index)"
                >
                  <h3 class="font-medium text-lg">{{ faq.question }}</h3>
                  <Button variant="ghost" size="sm" class="h-8 w-8 p-0">
                    <ChevronDown 
                      class="h-5 w-5 transition-transform duration-200"
                      :class="{ 'transform rotate-180': isFaqOpen('authoring', index) }" 
                    />
                  </Button>
                </div>
                <div 
                  v-if="isFaqOpen('authoring', index)" 
                  class="pt-2 overflow-hidden transition-all duration-200"
                >
                  <p class="text-gray-700">{{ faq.answer }}</p>
                </div>
              </div>
            </div>
          </TabsContent>
          
          <TabsContent value="payment" class="mt-0">
            <div>
              <div 
                v-for="(faq, index) in paymentFaqs" 
                :key="index"
                class="border-b last:border-b-0 py-4"
              >
                <div 
                  class="flex justify-between items-center cursor-pointer"
                  @click="toggleFaq('payment', index)"
                >
                  <h3 class="font-medium text-lg">{{ faq.question }}</h3>
                  <Button variant="ghost" size="sm" class="h-8 w-8 p-0">
                    <ChevronDown 
                      class="h-5 w-5 transition-transform duration-200"
                      :class="{ 'transform rotate-180': isFaqOpen('payment', index) }" 
                    />
                  </Button>
                </div>
                <div 
                  v-if="isFaqOpen('payment', index)" 
                  class="pt-2 overflow-hidden transition-all duration-200"
                >
                  <p class="text-gray-700">{{ faq.answer }}</p>
                </div>
              </div>
            </div>
          </TabsContent>
          
          <TabsContent value="statistics" class="mt-0">
            <div>
              <div 
                v-for="(faq, index) in statisticsFaqs" 
                :key="index"
                class="border-b last:border-b-0 py-4"
              >
                <div 
                  class="flex justify-between items-center cursor-pointer"
                  @click="toggleFaq('statistics', index)"
                >
                  <h3 class="font-medium text-lg">{{ faq.question }}</h3>
                  <Button variant="ghost" size="sm" class="h-8 w-8 p-0">
                    <ChevronDown 
                      class="h-5 w-5 transition-transform duration-200"
                      :class="{ 'transform rotate-180': isFaqOpen('statistics', index) }" 
                    />
                  </Button>
                </div>
                <div 
                  v-if="isFaqOpen('statistics', index)" 
                  class="pt-2 overflow-hidden transition-all duration-200"
                >
                  <p class="text-gray-700">{{ faq.answer }}</p>
                </div>
              </div>
            </div>
          </TabsContent>
        </Tabs>
      </CardContent>
      <CardFooter class="flex justify-center border-t pt-6">
        <Button>
          Xem tất cả câu hỏi thường gặp
        </Button>
      </CardFooter>
    </Card>
    
    <Card class="mb-4">
      <CardHeader>
        <CardTitle>Vẫn Cần Trợ Giúp?</CardTitle>
        <CardDescription>
          Đội ngũ hỗ trợ của chúng tôi luôn sẵn sàng giúp đỡ bạn
        </CardDescription>
      </CardHeader>
      <CardContent class="flex flex-col md:flex-row gap-4 items-center justify-center">
        <Button class="w-full md:w-auto">
          Liên hệ hỗ trợ
        </Button>
        <Button variant="outline" class="w-full md:w-auto">
          Tham gia cộng đồng tác giả
        </Button>
      </CardContent>
    </Card>
  </div>
</template>