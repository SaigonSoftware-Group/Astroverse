<script setup>
import { ref, onMounted } from 'vue';
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "../../components/ui/card";
import { Button } from "../../components/ui/button";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../../components/ui/tabs";
import { Badge } from "../../components/ui/badge";
import { 
  Wallet, 
  CreditCard, 
  Download, 
  BookOpen, 
  Calendar, 
  ArrowUpRight, 
  ArrowUp, 
  ArrowDown,
  DollarSign,
  BarChart3,
  Clock,
  FileText,
  ChevronDown,
  CircleDollarSign,
  Receipt,
  Building,
  PiggyBank,
  Plus,
  UserCheck
} from 'lucide-vue-next';
import { Separator } from "../../components/ui/separator";
import { Progress } from "../../components/ui/progress";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "../../components/ui/select";
import { RadioGroup, RadioGroupItem } from "../../components/ui/radio-group";
import { Label } from "../../components/ui/label";
import { Input } from "../../components/ui/input";
import Chart from 'chart.js/auto';
import { useToast } from '../../components/ui/toast';

// Import data from data file
import { mockEarningStats, mockTransactions, chartOptions } from '../../data/authorEarningsData';

// Component state
const activeTab = ref("overview");
const withdrawAmount = ref("");
const selectedPaymentMethod = ref("1");
const toast = useToast();

// Format currency
const formatCurrency = (amount) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount);
};

// Set up charts
const initCharts = () => {
  // Monthly revenue chart
  setTimeout(() => {
    const revenueCtx = document.getElementById('revenueChart');
    if (revenueCtx) {
      new Chart(revenueCtx, {
        type: 'bar',
        data: {
          labels: mockEarningStats.revenueMonthly.map(item => item.month),
          datasets: [{
            label: 'Doanh thu',
            data: mockEarningStats.revenueMonthly.map(item => item.revenue),
            backgroundColor: '#8884d8',
            borderWidth: 1
          }]
        },
        options: chartOptions
      });
    }
  }, 100);
};

// Handle withdrawal
const handleWithdraw = () => {
  if (!withdrawAmount.value) {
    toast.toast({
      title: "Lỗi",
      description: "Vui lòng nhập số tiền cần rút",
      variant: "destructive"
    });
    return;
  }
  
  const amount = parseFloat(withdrawAmount.value.replace(/[,.]/g, ''));
  if (isNaN(amount)) {
    toast.toast({
      title: "Lỗi",
      description: "Số tiền không hợp lệ",
      variant: "destructive"
    });
    return;
  }
  
  if (amount < 500000) {
    toast.toast({
      title: "Lỗi",
      description: "Số tiền tối thiểu là 500.000₫",
      variant: "destructive"
    });
    return;
  }
  
  if (amount > (mockEarningStats.balance - mockEarningStats.pendingBalance)) {
    toast.toast({
      title: "Lỗi",
      description: "Số dư không đủ",
      variant: "destructive"
    });
    return;
  }
  
  toast.toast({
    title: "Thành công",
    description: `Đã gửi yêu cầu rút ${formatCurrency(amount)}`,
  });
  
  withdrawAmount.value = "";
};

// Initialize charts when component is mounted
onMounted(() => {
  initCharts();
});
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-2xl font-semibold">Thu Nhập & Thanh Toán</h1>
    
    <Tabs v-model="activeTab" class="w-full">
      <TabsList class="grid grid-cols-3 mb-6">
        <TabsTrigger value="overview" class="flex items-center gap-1">
          <Wallet class="h-4 w-4" />
          <span>Tổng Quan</span>
        </TabsTrigger>
        <TabsTrigger value="transactions" class="flex items-center gap-1">
          <Receipt class="h-4 w-4" />
          <span>Giao Dịch</span>
        </TabsTrigger>
        <TabsTrigger value="payment" class="flex items-center gap-1">
          <CreditCard class="h-4 w-4" />
          <span>Thanh Toán</span>
        </TabsTrigger>
      </TabsList>
      
      <TabsContent value="overview">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-6">
          <Card>
            <CardContent class="p-6">
              <div class="flex justify-between items-start">
                <div>
                  <p class="text-sm font-medium text-gray-500">Số Dư Hiện Tại</p>
                  <h3 class="text-2xl font-bold mt-1">{{ formatCurrency(mockEarningStats.balance) }}</h3>
                  <p class="text-xs text-gray-500 mt-1">Có thể rút: {{ formatCurrency(mockEarningStats.balance - mockEarningStats.pendingBalance) }}</p>
                </div>
                <div class="p-3 bg-green-100 rounded-full">
                  <Wallet class="h-5 w-5 text-green-600" />
                </div>
              </div>
              
              <Separator class="my-4" />
              
              <div class="flex justify-between">
                <Button variant="outline" size="sm">
                  <ArrowUpRight class="h-4 w-4 mr-1" />
                  Chi tiết
                </Button>
                <Button size="sm">
                  <Download class="h-4 w-4 mr-1" />
                  Rút tiền
                </Button>
              </div>
            </CardContent>
          </Card>
          
          <Card>
            <CardContent class="p-6">
              <div class="flex justify-between items-start">
                <div>
                  <p class="text-sm font-medium text-gray-500">Thu Nhập Hôm Nay</p>
                  <h3 class="text-2xl font-bold mt-1">{{ formatCurrency(mockEarningStats.todayEarning) }}</h3>
                  <p class="text-xs text-gray-500 mt-1">Cập nhật lúc 15:42</p>
                </div>
                <div class="p-3 bg-blue-100 rounded-full">
                  <CircleDollarSign class="h-5 w-5 text-blue-600" />
                </div>
              </div>
              
              <Separator class="my-4" />
              
              <div class="flex justify-between">
                <div class="text-xs text-gray-500">So với trung bình</div>
                <div class="flex items-center text-xs text-green-600 font-medium">
                  <ArrowUp class="h-3 w-3 mr-1" />
                  +8.2%
                </div>
              </div>
            </CardContent>
          </Card>
          
          <Card>
            <CardContent class="p-6">
              <div class="flex justify-between items-start">
                <div>
                  <p class="text-sm font-medium text-gray-500">Thu Nhập Tháng Này</p>
                  <h3 class="text-2xl font-bold mt-1">{{ formatCurrency(mockEarningStats.thisMonth) }}</h3>
                  <div class="flex items-center mt-1">
                    <div :class="`flex items-center text-xs ${mockEarningStats.growth > 0 ? 'text-green-600' : 'text-red-600'}`">
                      <ArrowUp v-if="mockEarningStats.growth > 0" class="h-3 w-3 mr-1" />
                      <ArrowDown v-else class="h-3 w-3 mr-1" />
                      {{ mockEarningStats.growth }}%
                    </div>
                    <span class="text-xs text-gray-500 ml-1">so với tháng trước</span>
                  </div>
                </div>
                <div class="p-3 bg-purple-100 rounded-full">
                  <BarChart3 class="h-5 w-5 text-purple-600" />
                </div>
              </div>
              
              <Separator class="my-4" />
              
              <div class="flex justify-between">
                <div class="text-xs text-gray-500">Mục tiêu tháng</div>
                <div class="text-xs font-medium">75%</div>
              </div>
              <Progress :value="75" class="h-1.5 mt-2" />
            </CardContent>
          </Card>
        </div>
        
        <div class="grid grid-cols-1 lg:grid-cols-5 gap-6">
          <Card class="lg:col-span-3">
            <CardHeader>
              <CardTitle>Thu Nhập Theo Tháng</CardTitle>
              <CardDescription>
                Biểu đồ doanh thu 6 tháng gần nhất
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div class="h-80">
                <canvas id="revenueChart"></canvas>
              </div>
              
              <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mt-6">
                <Card>
                  <CardContent class="p-4">
                    <div class="flex items-center justify-between mb-2">
                      <div class="bg-blue-100 p-2 rounded-full">
                        <BookOpen class="h-4 w-4 text-blue-600" />
                      </div>
                      <ArrowUpRight class="h-4 w-4 text-gray-400" />
                    </div>
                    <div class="text-sm font-medium text-gray-500">Đọc Trả Phí</div>
                    <div class="text-xl font-bold mt-1">{{ formatCurrency(mockEarningStats.revenueBySource[0].revenue) }}</div>
                  </CardContent>
                </Card>
                
                <Card>
                  <CardContent class="p-4">
                    <div class="flex items-center justify-between mb-2">
                      <div class="bg-purple-100 p-2 rounded-full">
                        <UserCheck class="h-4 w-4 text-purple-600" />
                      </div>
                      <ArrowUpRight class="h-4 w-4 text-gray-400" />
                    </div>
                    <div class="text-sm font-medium text-gray-500">Đăng Ký VIP</div>
                    <div class="text-xl font-bold mt-1">{{ formatCurrency(mockEarningStats.revenueBySource[1].revenue) }}</div>
                  </CardContent>
                </Card>
                
                <Card>
                  <CardContent class="p-4">
                    <div class="flex items-center justify-between mb-2">
                      <div class="bg-green-100 p-2 rounded-full">
                        <DollarSign class="h-4 w-4 text-green-600" />
                      </div>
                      <ArrowUpRight class="h-4 w-4 text-gray-400" />
                    </div>
                    <div class="text-sm font-medium text-gray-500">Tipưcing</div>
                    <div class="text-xl font-bold mt-1">{{ formatCurrency(mockEarningStats.revenueBySource[2].revenue) }}</div>
                  </CardContent>
                </Card>
                
                <Card>
                  <CardContent class="p-4">
                    <div class="flex items-center justify-between mb-2">
                      <div class="bg-amber-100 p-2 rounded-full">
                        <FileText class="h-4 w-4 text-amber-600" />
                      </div>
                      <ArrowUpRight class="h-4 w-4 text-gray-400" />
                    </div>
                    <div class="text-sm font-medium text-gray-500">Nội dung trả phí</div>
                    <div class="text-xl font-bold mt-1">{{ formatCurrency(mockEarningStats.revenueBySource[3].revenue) }}</div>
                  </CardContent>
                </Card>
              </div>
            </CardContent>
          </Card>
          
          <Card class="lg:col-span-2">
            <CardHeader>
              <CardTitle>Giao Dịch Gần Đây</CardTitle>
            </CardHeader>
            <CardContent class="space-y-4">
              <div v-for="transaction in mockTransactions.slice(0, 4)" 
                   :key="transaction.id" 
                   class="flex items-center justify-between py-3 border-b last:border-0">
                <div class="flex items-center gap-3">
                  <div :class="`p-2 rounded-full ${
                    transaction.type === 'income' ? 'bg-green-100' : 'bg-orange-100'
                  }`">
                    <ArrowUp v-if="transaction.type === 'income'" class="h-4 w-4 text-green-600" />
                    <ArrowDown v-else class="h-4 w-4 text-orange-600" />
                  </div>
                  <div>
                    <div class="font-medium text-sm truncate max-w-[150px]">{{ transaction.description }}</div>
                    <div class="text-xs text-gray-500">{{ transaction.date }}</div>
                  </div>
                </div>
                <div :class="`font-semibold ${
                  transaction.type === 'income' ? 'text-green-600' : 'text-orange-600'
                }`">
                  {{ transaction.type === 'income' ? '+' : '-' }}
                  {{ formatCurrency(transaction.amount) }}
                </div>
              </div>
            </CardContent>
            <CardFooter>
              <Button variant="outline" class="w-full gap-1">
                <ArrowUpRight class="h-4 w-4" />
                <span>Xem tất cả</span>
              </Button>
            </CardFooter>
          </Card>
        </div>
      </TabsContent>
      
      <TabsContent value="transactions">
        <Card>
          <CardHeader>
            <CardTitle>Lịch Sử Giao Dịch</CardTitle>
            <CardDescription>
              Thông tin chi tiết về các giao dịch của bạn
            </CardDescription>
          </CardHeader>
          <CardContent>
            <div class="flex flex-col lg:flex-row justify-between gap-4 mb-6">
              <div class="flex flex-col sm:flex-row gap-4">
                <Select default-value="all">
                  <SelectTrigger class="w-full sm:w-[160px]">
                    <SelectValue placeholder="Loại giao dịch" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">Tất cả</SelectItem>
                    <SelectItem value="income">Thu nhập</SelectItem>
                    <SelectItem value="withdrawal">Rút tiền</SelectItem>
                  </SelectContent>
                </Select>
                
                <Select default-value="thisMonth">
                  <SelectTrigger class="w-full sm:w-[160px]">
                    <SelectValue placeholder="Thời gian" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="thisMonth">Tháng này</SelectItem>
                    <SelectItem value="lastMonth">Tháng trước</SelectItem>
                    <SelectItem value="last3Months">3 tháng gần đây</SelectItem>
                    <SelectItem value="custom">Tùy chỉnh</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              
              <Button variant="outline">
                <Download class="h-4 w-4 mr-1" />
                Xuất báo cáo
              </Button>
            </div>
            
            <div class="space-y-4">
              <div v-for="transaction in mockTransactions" 
                   :key="transaction.id" 
                   class="flex items-center justify-between p-4 border rounded-lg hover:bg-gray-50 transition-colors">
                <div class="flex items-center gap-3">
                  <div :class="`p-2.5 rounded-full ${
                    transaction.type === 'income' ? 'bg-green-100' : 'bg-orange-100'
                  }`">
                    <ArrowUp v-if="transaction.type === 'income'" class="h-5 w-5 text-green-600" />
                    <ArrowDown v-else class="h-5 w-5 text-orange-600" />
                  </div>
                  <div>
                    <div class="font-medium">{{ transaction.description }}</div>
                    <div class="text-xs text-gray-500 mt-1">#{{ transaction.id }} • {{ transaction.source }}</div>
                  </div>
                </div>
                
                <div class="hidden md:flex flex-col items-center">
                  <Badge :variant="
                    transaction.status === 'completed' ? 'default' : 
                    transaction.status === 'processing' ? 'outline' : 'destructive'
                  " class="capitalize">
                    {{ transaction.status === 'completed' ? 'Hoàn tất' : 
                       transaction.status === 'processing' ? 'Đang xử lý' : 'Thất bại' }}
                  </Badge>
                </div>
                
                <div class="text-right">
                  <div :class="`font-semibold ${
                    transaction.type === 'income' ? 'text-green-600' : 'text-orange-600'
                  }`">
                    {{ transaction.type === 'income' ? '+' : '-' }}
                    {{ formatCurrency(transaction.amount) }}
                  </div>
                  <div class="flex items-center justify-end gap-1 text-xs text-gray-500 mt-1">
                    <Calendar class="h-3 w-3" />
                    <span>{{ transaction.date }}</span>
                    <span>•</span>
                    <Clock class="h-3 w-3" />
                    <span>{{ transaction.time }}</span>
                  </div>
                </div>
              </div>
            </div>
          </CardContent>
          <CardFooter>
            <Button variant="outline" class="w-full gap-1">
              <ChevronDown class="h-4 w-4" />
              <span>Tải thêm</span>
            </Button>
          </CardFooter>
        </Card>
      </TabsContent>
      
      <TabsContent value="payment">
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <Card class="lg:col-span-2">
            <CardHeader>
              <CardTitle>Rút Tiền</CardTitle>
              <CardDescription>
                Rút tiền từ tài khoản AstroVerse về tài khoản ngân hàng của bạn
              </CardDescription>
            </CardHeader>
            <CardContent class="space-y-6">
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <Card>
                  <CardContent class="p-4">
                    <div class="flex items-center justify-between mb-2">
                      <div class="bg-green-100 p-2 rounded-full">
                        <PiggyBank class="h-4 w-4 text-green-600" />
                      </div>
                    </div>
                    <div class="text-sm font-medium text-gray-500">Số Dư Khả Dụng</div>
                    <div class="text-2xl font-bold mt-1">{{ formatCurrency(mockEarningStats.balance - mockEarningStats.pendingBalance) }}</div>
                  </CardContent>
                </Card>
                
                <Card>
                  <CardContent class="p-4">
                    <div class="flex items-center justify-between mb-2">
                      <div class="bg-blue-100 p-2 rounded-full">
                        <Clock class="h-4 w-4 text-blue-600" />
                      </div>
                    </div>
                    <div class="text-sm font-medium text-gray-500">Số Dư Đang Xử Lý</div>
                    <div class="text-2xl font-bold mt-1">{{ formatCurrency(mockEarningStats.pendingBalance) }}</div>
                  </CardContent>
                </Card>
              </div>
              
              <div class="space-y-4">
                <div class="space-y-2">
                  <Label for="withdrawAmount">Số Tiền Muốn Rút</Label>
                  <div class="relative">
                    <DollarSign class="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-500 h-4 w-4" />
                    <Input 
                      id="withdrawAmount" 
                      class="pl-9" 
                      placeholder="Nhập số tiền" 
                      v-model="withdrawAmount"
                    />
                  </div>
                  <div class="flex justify-between text-xs text-gray-500">
                    <span>Tối thiểu: 500.000₫</span>
                    <span>Tối đa: {{ formatCurrency(mockEarningStats.balance - mockEarningStats.pendingBalance) }}</span>
                  </div>
                </div>
                
                <div class="space-y-2">
                  <Label>Phương Thức Thanh Toán</Label>
                  <RadioGroup v-model="selectedPaymentMethod">
                    <div 
                      v-for="method in mockEarningStats.paymentMethods" 
                      :key="method.id" 
                      :class="`flex items-center justify-between p-4 border rounded-lg ${method.id.toString() === selectedPaymentMethod ? 'border-primary bg-primary/5' : ''}`"
                    >
                      <div class="flex items-center">
                        <RadioGroupItem :value="method.id.toString()" :id="`method-${method.id}`" class="mr-4" />
                        <div class="flex items-center">
                          <div class="bg-white border rounded p-1.5 mr-3">
                            <Building class="h-5 w-5 text-blue-600" />
                          </div>
                          <div>
                            <Label :for="`method-${method.id}`" class="font-medium cursor-pointer">{{ method.name }}</Label>
                            <div class="text-xs text-gray-500">{{ method.number }}</div>
                          </div>
                        </div>
                      </div>
                      <Badge v-if="method.default" variant="outline" class="ml-auto bg-green-50 text-green-600 border-green-200">Mặc định</Badge>
                    </div>
                  </RadioGroup>
                </div>
              </div>
            </CardContent>
            <CardFooter class="flex flex-col sm:flex-row gap-3">
              <Button variant="outline" class="w-full sm:w-auto">Hủy</Button>
              <Button @click="handleWithdraw" class="w-full sm:w-auto">Xác nhận rút tiền</Button>
            </CardFooter>
          </Card>
          
          <div class="space-y-6">
            <Card>
              <CardHeader>
                <CardTitle>Phương Thức Thanh Toán</CardTitle>
              </CardHeader>
              <CardContent class="space-y-4">
                <div 
                  v-for="method in mockEarningStats.paymentMethods" 
                  :key="method.id" 
                  class="flex items-center justify-between p-3 border rounded-lg"
                >
                  <div class="flex items-center">
                    <div class="bg-white border rounded p-1.5 mr-3">
                      <Building class="h-4 w-4 text-blue-600" />
                    </div>
                    <div>
                      <div class="font-medium">{{ method.name }}</div>
                      <div class="text-xs text-gray-500">{{ method.number }}</div>
                    </div>
                  </div>
                  <Badge v-if="method.default" variant="outline" class="bg-green-50 text-green-600 border-green-200">Mặc định</Badge>
                </div>
              </CardContent>
              <CardFooter>
                <Button variant="outline" class="w-full flex gap-1">
                  <Plus class="h-4 w-4" />
                  <span>Thêm tài khoản mới</span>
                </Button>
              </CardFooter>
            </Card>
            
            <Card>
              <CardHeader>
                <CardTitle>Thông Tin Thanh Toán</CardTitle>
              </CardHeader>
              <CardContent class="space-y-4">
                <div class="space-y-2">
                  <div class="flex justify-between">
                    <span class="text-sm text-gray-500">Chu kỳ thanh toán</span>
                    <span class="font-medium">Hàng tháng</span>
                  </div>
                  <div class="flex justify-between">
                    <span class="text-sm text-gray-500">Ngày thanh toán tiếp theo</span>
                    <span class="font-medium">01/07/2023</span>
                  </div>
                  <div class="flex justify-between">
                    <span class="text-sm text-gray-500">Phí giao dịch</span>
                    <span class="font-medium">1%</span>
                  </div>
                </div>
                
                <Separator />
                
                <div>
                  <div class="text-sm font-medium mb-2">Lịch sử rút tiền gần đây</div>
                  <div class="space-y-3">
                    <div class="flex justify-between text-sm">
                      <span>08/06/2023</span>
                      <span class="font-medium">{{ formatCurrency(5000000) }}</span>
                    </div>
                    <div class="flex justify-between text-sm">
                      <span>10/05/2023</span>
                      <span class="font-medium">{{ formatCurrency(7500000) }}</span>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>
        </div>
      </TabsContent>
    </Tabs>
  </div>
</template>