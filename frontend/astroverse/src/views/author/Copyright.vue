<script setup>
import { ref } from 'vue';
import { Card, CardContent } from "../../components/ui/card";
import { Button } from "../../components/ui/button";
import { 
  Shield, 
  Info, 
  FileText, 
  AlertTriangle, 
  Mail 
} from 'lucide-vue-next';

// Import data from the data file
import { copyrightInfo } from '../../data/authorCopyrightData';

// Get the correct icon component based on icon name
const getIconComponent = (iconName) => {
  const icons = {
    FileText,
    Info,
    AlertTriangle,
    Shield,
    Mail
  };
  return icons[iconName] || Shield;
};
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-2xl font-semibold">Bản Quyền</h1>
    <p class="text-gray-500">{{ copyrightInfo.introduction }}</p>
    
    <Card class="mb-6">
      <CardContent class="p-6">
        <div class="prose max-w-none">
          <div class="flex items-center mb-4">
            <Shield class="h-8 w-8 text-blue-500 mr-2" />
            <h2 class="text-xl font-semibold">{{ copyrightInfo.title }}</h2>
          </div>
          
          <!-- Render each section -->
          <template v-for="(section, index) in copyrightInfo.sections" :key="`section-${index}`">
            <h3 class="text-lg font-medium mt-6 mb-2">{{ section.title }}</h3>
            
            <p v-if="section.content" class="text-gray-700">
              {{ section.content }}
            </p>
            
            <!-- Info box -->
            <div v-if="section.infoBox" 
                 :class="`bg-${section.infoBox.type === 'warning' ? 'yellow' : 'blue'}-50 p-4 rounded-md my-4`">
              <div class="flex items-start">
                <component 
                  :is="section.infoBox.type === 'warning' ? AlertTriangle : Info" 
                  :class="`h-5 w-5 ${section.infoBox.type === 'warning' ? 'text-yellow-500' : 'text-blue-500'} mt-0.5 mr-2 flex-shrink-0`" 
                />
                <p :class="`${section.infoBox.type === 'warning' ? 'text-yellow-700' : 'text-blue-700'} text-sm`">
                  {{ section.infoBox.content }}
                </p>
              </div>
            </div>
            
            <!-- List items -->
            <ul v-if="section.list" class="list-disc pl-6 space-y-2 text-gray-700">
              <li v-for="(item, itemIndex) in section.list" :key="`item-${itemIndex}`">
                {{ item }}
              </li>
            </ul>
            
            <!-- License types grid -->
            <div v-if="section.licenseTypes" class="mt-4 grid grid-cols-1 md:grid-cols-2 gap-4">
              <div v-for="(license, licenseIndex) in section.licenseTypes" 
                   :key="`license-${licenseIndex}`" 
                   class="border rounded-md p-4">
                <div class="flex items-center mb-2">
                  <component 
                    :is="getIconComponent(license.icon)" 
                    :class="`h-5 w-5 ${license.iconColor} mr-2`" 
                  />
                  <h4 class="font-medium">{{ license.title }}</h4>
                </div>
                <p class="text-sm text-gray-600">
                  {{ license.description }}
                </p>
              </div>
            </div>
          </template>
          
          <div class="mt-8 flex items-center justify-between">
            <Button>
              Tìm hiểu thêm về bản quyền
            </Button>
            
            <div class="flex items-center text-sm text-gray-500">
              <Mail class="h-4 w-4 mr-1" />
              <span>{{ copyrightInfo.contactEmail }}</span>
            </div>
          </div>
          
          <p class="mt-4 text-gray-500 text-sm">
            Cập nhật lần cuối: {{ copyrightInfo.lastUpdated }}
          </p>
        </div>
      </CardContent>
    </Card>
  </div>
</template>