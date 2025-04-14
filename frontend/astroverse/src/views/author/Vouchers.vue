<script setup>
import { ref, computed } from 'vue';
import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from "../../components/ui/table";
import { Button } from "../../components/ui/button";
import { Input } from "../../components/ui/input";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../../components/ui/tabs";
import { Card, CardContent, CardHeader, CardTitle } from "../../components/ui/card";
import { Plus, Edit, Trash2, Copy } from 'lucide-vue-next';
import { Popover, PopoverContent, PopoverTrigger } from '../../components/ui/popover';

// Import data from the data file
import { vouchers, getVoucherStats } from '../../data/authorVouchersData';

// Get statistics
const stats = getVoucherStats();

// Search functionality
const searchTerm = ref('');
const filteredVouchers = computed(() => {
  if (!searchTerm.value) return vouchers;
  
  const term = searchTerm.value.toLowerCase();
  return vouchers.filter(voucher => 
    voucher.code.toLowerCase().includes(term) || 
    voucher.description.toLowerCase().includes(term)
  );
});

// Copy voucher code functionality
const copyToClipboard = (code) => {
  navigator.clipboard.writeText(code);
};
</script>

<template>
  <div class="space-y-6">
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center">
      <div>
        <h1 class="text-2xl font-semibold">Mã Khuyến Mãi</h1>
        <p class="text-gray-500">Quản lý mã khuyến mãi cho các tác phẩm của bạn</p>
      </div>
      <Button class="flex items-center gap-1 mt-4 md:mt-0">
        <Plus class="h-4 w-4" />
        <span>Tạo mã mới</span>
      </Button>
    </div>

    <!-- Statistics Cards -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
      <Card>
        <CardHeader class="pb-2">
          <CardTitle class="text-sm font-medium text-gray-500">Tổng Mã Khuyến Mãi</CardTitle>
        </CardHeader>
        <CardContent>
          <div class="text-2xl font-bold">{{ stats.totalVouchers }}</div>
          <p class="text-xs text-gray-500 mt-1">Đã tạo</p>
        </CardContent>
      </Card>
      
      <Card>
        <CardHeader class="pb-2">
          <CardTitle class="text-sm font-medium text-gray-500">Còn Hiệu Lực</CardTitle>
        </CardHeader>
        <CardContent>
          <div class="text-2xl font-bold text-green-600">
            {{ stats.activeVouchers }}
          </div>
          <p class="text-xs text-gray-500 mt-1">Mã đang hoạt động</p>
        </CardContent>
      </Card>
      
      <Card>
        <CardHeader class="pb-2">
          <CardTitle class="text-sm font-medium text-gray-500">Lượt Sử Dụng</CardTitle>
        </CardHeader>
        <CardContent>
          <div class="text-2xl font-bold text-blue-600">
            {{ stats.totalUsed }}
          </div>
          <p class="text-xs text-gray-500 mt-1">Tổng lượt dùng</p>
        </CardContent>
      </Card>
    </div>

    <!-- Tabs and Tables -->
    <Tabs default-value="active" class="w-full">
      <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-4">
        <TabsList>
          <TabsTrigger value="active">Đang hoạt động</TabsTrigger>
          <TabsTrigger value="expired">Đã hết hạn</TabsTrigger>
          <TabsTrigger value="all">Tất cả</TabsTrigger>
        </TabsList>

        <div class="mt-4 md:mt-0 w-full md:w-auto">
          <Input
            placeholder="Tìm kiếm mã..."
            class="max-w-xs"
            v-model="searchTerm"
          />
        </div>
      </div>

      <!-- Active Vouchers Tab -->
      <TabsContent value="active" class="mt-0">
        <Card>
          <CardContent class="p-0">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead class="w-[180px]">Mã Khuyến Mãi</TableHead>
                  <TableHead>Mô Tả</TableHead>
                  <TableHead class="w-[100px]">Mức Giảm</TableHead>
                  <TableHead class="w-[100px]">Đã Dùng</TableHead>
                  <TableHead class="w-[120px]">Hạn Sử Dụng</TableHead>
                  <TableHead class="text-right w-[160px]">Thao Tác</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                <TableRow 
                  v-for="voucher in filteredVouchers.filter(v => v.status === 'Còn hiệu lực')" 
                  :key="voucher.id"
                >
                  <TableCell class="font-medium">
                    <div class="flex items-center space-x-2">
                      <span class="font-mono bg-blue-50 px-2 py-1 rounded text-blue-600">
                        {{ voucher.code }}
                      </span>
                      <Popover>
                        <PopoverTrigger>
                          <Button 
                            variant="ghost" 
                            size="icon" 
                            class="h-6 w-6"
                            @click="copyToClipboard(voucher.code)"
                          >
                            <Copy class="h-3 w-3" />
                          </Button>
                        </PopoverTrigger>
                        <PopoverContent class="w-auto p-2">
                          <span class="text-xs">Đã sao chép!</span>
                        </PopoverContent>
                      </Popover>
                    </div>
                  </TableCell>
                  <TableCell class="max-w-[200px] truncate">{{ voucher.description }}</TableCell>
                  <TableCell><span class="font-semibold text-purple-600">{{ voucher.discount }}</span></TableCell>
                  <TableCell>
                    <span class="text-sm">{{ voucher.used }}/{{ voucher.limit }}</span>
                  </TableCell>
                  <TableCell>{{ voucher.expiry }}</TableCell>
                  <TableCell class="text-right space-x-1">
                    <Button variant="ghost" size="icon" class="h-8 w-8">
                      <Edit class="h-4 w-4" />
                    </Button>
                    <Button variant="ghost" size="icon" class="h-8 w-8 text-red-500">
                      <Trash2 class="h-4 w-4" />
                    </Button>
                  </TableCell>
                </TableRow>
                
                <tr v-if="filteredVouchers.filter(v => v.status === 'Còn hiệu lực').length === 0">
                  <td colspan="6" class="py-8 text-center text-gray-500">
                    Không có mã khuyến mãi nào đang hoạt động hoặc phù hợp với tìm kiếm
                  </td>
                </tr>
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      </TabsContent>

      <!-- Expired Vouchers Tab -->
      <TabsContent value="expired" class="mt-0">
        <Card>
          <CardContent class="p-0">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead class="w-[180px]">Mã Khuyến Mãi</TableHead>
                  <TableHead>Mô Tả</TableHead>
                  <TableHead class="w-[100px]">Mức Giảm</TableHead>
                  <TableHead class="w-[100px]">Đã Dùng</TableHead>
                  <TableHead class="w-[120px]">Hạn Sử Dụng</TableHead>
                  <TableHead class="text-right w-[160px]">Thao Tác</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                <TableRow 
                  v-for="voucher in filteredVouchers.filter(v => v.status === 'Hết hạn')" 
                  :key="voucher.id" 
                  class="opacity-60"
                >
                  <TableCell class="font-medium">
                    <div class="flex items-center space-x-2">
                      <span class="font-mono bg-gray-100 px-2 py-1 rounded text-gray-600">
                        {{ voucher.code }}
                      </span>
                    </div>
                  </TableCell>
                  <TableCell class="max-w-[200px] truncate">{{ voucher.description }}</TableCell>
                  <TableCell><span class="font-semibold text-gray-600">{{ voucher.discount }}</span></TableCell>
                  <TableCell>
                    <span class="text-sm">{{ voucher.used }}/{{ voucher.limit }}</span>
                  </TableCell>
                  <TableCell>{{ voucher.expiry }}</TableCell>
                  <TableCell class="text-right space-x-1">
                    <Button variant="ghost" size="icon" class="h-8 w-8">
                      <Edit class="h-4 w-4" />
                    </Button>
                    <Button variant="ghost" size="icon" class="h-8 w-8 text-red-500">
                      <Trash2 class="h-4 w-4" />
                    </Button>
                  </TableCell>
                </TableRow>
                
                <tr v-if="filteredVouchers.filter(v => v.status === 'Hết hạn').length === 0">
                  <td colspan="6" class="py-8 text-center text-gray-500">
                    Không có mã khuyến mãi nào hết hạn hoặc phù hợp với tìm kiếm
                  </td>
                </tr>
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      </TabsContent>

      <!-- All Vouchers Tab -->
      <TabsContent value="all" class="mt-0">
        <Card>
          <CardContent class="p-0">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead class="w-[180px]">Mã Khuyến Mãi</TableHead>
                  <TableHead>Mô Tả</TableHead>
                  <TableHead class="w-[100px]">Mức Giảm</TableHead>
                  <TableHead class="w-[100px]">Trạng Thái</TableHead>
                  <TableHead class="w-[120px]">Hạn Sử Dụng</TableHead>
                  <TableHead class="text-right w-[160px]">Thao Tác</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                <TableRow 
                  v-for="voucher in filteredVouchers" 
                  :key="voucher.id" 
                  :class="{'opacity-60': voucher.status === 'Hết hạn'}"
                >
                  <TableCell class="font-medium">
                    <div class="flex items-center space-x-2">
                      <span :class="[
                        'font-mono px-2 py-1 rounded',
                        voucher.status === 'Còn hiệu lực' ? 'bg-blue-50 text-blue-600' : 'bg-gray-100 text-gray-600'
                      ]">
                        {{ voucher.code }}
                      </span>
                      <Popover v-if="voucher.status === 'Còn hiệu lực'">
                        <PopoverTrigger>
                          <Button 
                            variant="ghost" 
                            size="icon" 
                            class="h-6 w-6"
                            @click="copyToClipboard(voucher.code)"
                          >
                            <Copy class="h-3 w-3" />
                          </Button>
                        </PopoverTrigger>
                        <PopoverContent class="w-auto p-2">
                          <span class="text-xs">Đã sao chép!</span>
                        </PopoverContent>
                      </Popover>
                    </div>
                  </TableCell>
                  <TableCell class="max-w-[200px] truncate">{{ voucher.description }}</TableCell>
                  <TableCell><span :class="['font-semibold', voucher.status === 'Còn hiệu lực' ? 'text-purple-600' : 'text-gray-600']">{{ voucher.discount }}</span></TableCell>
                  <TableCell>
                    <span :class="[
                      'px-2 py-1 rounded-full text-xs font-medium',
                      voucher.status === 'Còn hiệu lực' ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'
                    ]">{{ voucher.status }}</span>
                  </TableCell>
                  <TableCell>{{ voucher.expiry }}</TableCell>
                  <TableCell class="text-right space-x-1">
                    <Button variant="ghost" size="icon" class="h-8 w-8">
                      <Edit class="h-4 w-4" />
                    </Button>
                    <Button variant="ghost" size="icon" class="h-8 w-8 text-red-500">
                      <Trash2 class="h-4 w-4" />
                    </Button>
                  </TableCell>
                </TableRow>
                
                <tr v-if="filteredVouchers.length === 0">
                  <td colspan="6" class="py-8 text-center text-gray-500">
                    Không tìm thấy mã khuyến mãi nào phù hợp với tìm kiếm
                  </td>
                </tr>
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      </TabsContent>
    </Tabs>
  </div>
</template>