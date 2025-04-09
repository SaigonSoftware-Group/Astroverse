<script setup>
import { ref } from 'vue';
import { Card, CardContent } from "../../components/ui/card";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../../components/ui/tabs";

// Import data from the data file
import { 
  termsOfService,
  authorRules,
  contentRules,
  copyrightPolicy
} from '../../data/authorTermsData';

// Active tab state (optional if you want to control the active tab programmatically)
const activeTab = ref('terms');
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-2xl font-semibold">Điều Khoản Dịch Vụ</h1>
    <p class="text-gray-500">Tìm hiểu về các quy định và điều khoản khi sử dụng nền tảng của chúng tôi</p>
    
    <Tabs v-model="activeTab" class="w-full">
      <TabsList class="mb-6">
        <TabsTrigger value="terms">Điều khoản</TabsTrigger>
        <TabsTrigger value="author">Quy định tác giả</TabsTrigger>
        <TabsTrigger value="content">Quy định nội dung</TabsTrigger>
        <TabsTrigger value="copyright">Bản quyền</TabsTrigger>
      </TabsList>

      <!-- Terms of Service Tab -->
      <TabsContent value="terms">
        <Card>
          <CardContent class="p-6">
            <div class="prose max-w-none">
              <h2 class="text-xl font-semibold mb-4">{{ termsOfService.title }}</h2>
              
              <div class="space-y-4">
                <p v-for="(paragraph, index) in termsOfService.introduction" 
                   :key="`intro-${index}`" 
                   class="text-gray-700">
                  {{ paragraph }}
                </p>
                
                <template v-for="(section, index) in termsOfService.sections" :key="`section-${index}`">
                  <h3 class="text-lg font-medium mt-6 mb-2">{{ section.title }}</h3>
                  
                  <ul v-if="section.items" class="list-disc pl-6 space-y-2 text-gray-700">
                    <li v-for="(item, itemIndex) in section.items" :key="`item-${itemIndex}`">
                      {{ item }}
                    </li>
                  </ul>
                  
                  <p v-if="section.text" class="text-gray-700">
                    {{ section.text }}
                  </p>
                </template>
                
                <p class="mt-8 text-gray-500 text-sm">
                  Cập nhật lần cuối: {{ termsOfService.lastUpdated }}
                </p>
              </div>
            </div>
          </CardContent>
        </Card>
      </TabsContent>

      <!-- Author Rules Tab -->
      <TabsContent value="author">
        <Card>
          <CardContent class="p-6">
            <div class="prose max-w-none">
              <h2 class="text-xl font-semibold mb-4">{{ authorRules.title }}</h2>
              
              <div class="space-y-4">
                <p class="text-gray-700">
                  {{ authorRules.introduction }}
                </p>
                
                <template v-for="(section, index) in authorRules.sections" :key="`author-section-${index}`">
                  <h3 class="text-lg font-medium mt-6 mb-2">{{ section.title }}</h3>
                  
                  <ul v-if="section.items" class="list-disc pl-6 space-y-2 text-gray-700">
                    <li v-for="(item, itemIndex) in section.items" :key="`author-item-${itemIndex}`">
                      {{ item }}
                    </li>
                  </ul>
                  
                  <p v-if="section.text" class="text-gray-700">
                    {{ section.text }}
                  </p>
                </template>
                
                <p class="mt-8 text-gray-500 text-sm">
                  Cập nhật lần cuối: {{ authorRules.lastUpdated }}
                </p>
              </div>
            </div>
          </CardContent>
        </Card>
      </TabsContent>

      <!-- Content Rules Tab -->
      <TabsContent value="content">
        <Card>
          <CardContent class="p-6">
            <div class="prose max-w-none">
              <h2 class="text-xl font-semibold mb-4">{{ contentRules.title }}</h2>
              
              <div class="space-y-4">
                <p class="text-gray-700">
                  {{ contentRules.introduction }}
                </p>
                
                <template v-for="(section, index) in contentRules.sections" :key="`content-section-${index}`">
                  <h3 class="text-lg font-medium mt-6 mb-2">{{ section.title }}</h3>
                  
                  <ul v-if="section.items" class="list-disc pl-6 space-y-2 text-gray-700">
                    <li v-for="(item, itemIndex) in section.items" :key="`content-item-${itemIndex}`">
                      {{ item }}
                    </li>
                  </ul>
                  
                  <p v-if="section.text" class="text-gray-700">
                    {{ section.text }}
                  </p>
                </template>
                
                <p class="mt-8 text-gray-500 text-sm">
                  Cập nhật lần cuối: {{ contentRules.lastUpdated }}
                </p>
              </div>
            </div>
          </CardContent>
        </Card>
      </TabsContent>

      <!-- Copyright Policy Tab -->
      <TabsContent value="copyright">
        <Card>
          <CardContent class="p-6">
            <div class="prose max-w-none">
              <h2 class="text-xl font-semibold mb-4">{{ copyrightPolicy.title }}</h2>
              
              <div class="space-y-4">
                <p class="text-gray-700">
                  {{ copyrightPolicy.introduction }}
                </p>
                
                <template v-for="(section, index) in copyrightPolicy.sections" :key="`copyright-section-${index}`">
                  <h3 class="text-lg font-medium mt-6 mb-2">{{ section.title }}</h3>
                  
                  <p v-if="section.text" class="text-gray-700">
                    {{ section.text }}
                  </p>
                  
                  <ul v-if="section.items" class="list-disc pl-6 space-y-2 text-gray-700">
                    <li v-for="(item, itemIndex) in section.items" :key="`copyright-item-${itemIndex}`">
                      {{ item }}
                    </li>
                  </ul>
                </template>
                
                <p class="mt-8 text-gray-500 text-sm">
                  Cập nhật lần cuối: {{ copyrightPolicy.lastUpdated }}
                </p>
              </div>
            </div>
          </CardContent>
        </Card>
      </TabsContent>
    </Tabs>
  </div>
</template>