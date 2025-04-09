<script setup>
import { ref } from 'vue';
import { Card, CardContent } from "../../components/ui/card";
import { Button } from "../../components/ui/button";
import { 
  Lock, 
  Shield, 
  Eye, 
  Server, 
  UserPlus, 
  AlarmClock,
  UserCheck,
  FileText,
  Mail
} from 'lucide-vue-next';

// Import data from the data file
import { privacyPolicy } from '../../data/authorPrivacyData';

// Get the correct icon component based on icon name
const getIconComponent = (iconName) => {
  const icons = {
    Lock,
    Shield,
    Eye,
    Server,
    UserPlus,
    AlarmClock,
    UserCheck,
    FileText,
    Mail
  };
  return icons[iconName] || Lock;
};
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-2xl font-semibold">{{ privacyPolicy.title }}</h1>
    <p class="text-gray-500">Tìm hiểu cách chúng tôi bảo vệ thông tin cá nhân của bạn</p>
    
    <Card class="mb-6">
      <CardContent class="p-6">
        <div class="prose max-w-none">
          <div class="flex items-center mb-4">
            <Lock class="h-8 w-8 text-blue-500 mr-2" />
            <h2 class="text-xl font-semibold">{{ privacyPolicy.title }}</h2>
          </div>

          <p class="text-gray-700">
            {{ privacyPolicy.introduction }}
          </p>
          
          <!-- Render each section -->
          <template v-for="(section, index) in privacyPolicy.sections" :key="`section-${index}`">
            <h3 class="text-lg font-medium mt-6 mb-2 flex items-center">
              <component :is="getIconComponent(section.icon)" class="h-5 w-5 mr-2 text-blue-500" />
              {{ section.title }}
            </h3>
            
            <p v-if="section.text" class="text-gray-700">
              {{ section.text }}
            </p>
            
            <ul v-if="section.items" class="list-disc pl-6 space-y-2 text-gray-700">
              <li v-for="(item, itemIndex) in section.items" :key="`item-${itemIndex}`">
                {{ item }}
              </li>
            </ul>
            
            <p v-if="section.note" class="text-gray-700 mt-4">
              {{ section.note }}
            </p>
          </template>

          <p class="mt-8 text-gray-500 text-sm">
            Cập nhật lần cuối: {{ privacyPolicy.lastUpdated }}
          </p>

          <div class="mt-8">
            <Button>
              Tải xuống chính sách bảo mật
            </Button>
          </div>
        </div>
      </CardContent>
    </Card>
  </div>
</template>