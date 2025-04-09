<script setup lang="ts">
import { reactive, ref, onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { Card, CardContent } from '../../components/ui/card';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { Label } from '../../components/ui/label';
import { Textarea } from '../../components/ui/textarea';
import { RadioGroup, RadioGroupItem } from '../../components/ui/radio-group';
import { ArrowLeft, Save } from 'lucide-vue-next';
import { getVoucherById, updateVoucher } from '../../data/voucherData';
import { useToast } from '../../components/ui/toast/use-toast';
import type { VoucherStatus } from '../../data/voucherData';

// Router setup
const router = useRouter();
const route = useRoute();
const toast = useToast();
const id = computed(() => route.params.id as string);

// Form data using reactive
const formData = reactive({
  code: '',
  name: '',
  description: '',
  discountValue: 0,
  discountType: 'percentage' as 'percentage' | 'fixed',
  condition: '',
  quantity: 0,
  startDate: '',
  endDate: '',
  status: 'active' as VoucherStatus
});

// Date error states
const dateErrors = reactive({
  startDate: '',
  endDate: '',
  comparison: ''
});

// Fetch voucher data on component mount
onMounted(() => {
  if (!id.value) return;
  
  const voucherId = parseInt(id.value);
  const voucher = getVoucherById(voucherId);
  
  if (voucher) {
    // Update reactive object properties
    formData.code = voucher.code;
    formData.name = voucher.name;
    formData.description = voucher.description;
    formData.discountValue = voucher.discountValue;
    formData.discountType = voucher.discountType;
    formData.condition = voucher.condition;
    formData.quantity = voucher.quantity;
    formData.startDate = voucher.startDate;
    formData.endDate = voucher.endDate;
    formData.status = voucher.status;
  } else {
    toast.toast({
      title: "Lỗi",
      description: "Không tìm thấy voucher",
      variant: "destructive",
    });
    router.push('/admin/VoucherManagement');
  }
});

// Event handlers
const handleInputChange = (event: Event) => {
  const target = event.target as HTMLInputElement | HTMLTextAreaElement;
  formData[target.name as keyof typeof formData] = target.value;

  // Clear errors when input changes
  if (target.name === 'startDate' || target.name === 'endDate') {
    dateErrors[target.name as 'startDate' | 'endDate'] = '';
    dateErrors.comparison = '';
  }
};

const handleNumberInputChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  formData[target.name as keyof typeof formData] = parseFloat(target.value) || 0;
};

const handleRadioChange = (value: 'percentage' | 'fixed') => {
  formData.discountType = value;
};

const handleStatusChange = (value: VoucherStatus) => {
  formData.status = value;
};

const isValidDate = (dateString: string): boolean => {
  // Check for empty string
  if (!dateString.trim()) return false;
  
  // Check if format is DD/MM/YYYY
  const regEx = /^(\d{2})\/(\d{2})\/(\d{4})$/;
  if (!regEx.test(dateString)) return false;

  // Extract values
  const match = dateString.match(regEx) || [];
  const day = parseInt(match[1], 10);
  const month = parseInt(match[2], 10) - 1; // JS months are 0-indexed
  const year = parseInt(match[3], 10);
  
  // Create date object
  const date = new Date(year, month, day);
  
  // Check if date actually exists (handles leap years, etc.)
  return date.getDate() === day && 
         date.getMonth() === month && 
         date.getFullYear() === year;
};

const validateDates = (): boolean => {
  let isValid = true;

  // Reset errors
  dateErrors.startDate = '';
  dateErrors.endDate = '';
  dateErrors.comparison = '';

  // Validate start date
  if (!formData.startDate) {
    dateErrors.startDate = 'Vui lòng nhập ngày bắt đầu';
    isValid = false;
  } else if (!isValidDate(formData.startDate)) {
    dateErrors.startDate = 'Ngày không hợp lệ, vui lòng sử dụng định dạng DD/MM/YYYY';
    isValid = false;
  }

  // Validate end date
  if (!formData.endDate) {
    dateErrors.endDate = 'Vui lòng nhập ngày kết thúc';
    isValid = false;
  } else if (!isValidDate(formData.endDate)) {
    dateErrors.endDate = 'Ngày không hợp lệ, vui lòng sử dụng định dạng DD/MM/YYYY';
    isValid = false;
  }

  // Compare dates if both are valid
  if (isValid) {
    const parseDate = (dateStr: string): Date => {
      const [day, month, year] = dateStr.split('/').map(Number);
      return new Date(year, month - 1, day);
    };

    const startDate = parseDate(formData.startDate);
    const endDate = parseDate(formData.endDate);

    if (endDate <= startDate) {
      dateErrors.comparison = 'Ngày kết thúc phải sau ngày bắt đầu';
      isValid = false;
    }
  }

  return isValid;
};

const handleDateChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  const name = target.name;
  const value = target.value;
  
  // Convert from YYYY-MM-DD (input) to DD/MM/YYYY (display)
  if (value) {
    const [year, month, day] = value.split('-');
    const formattedDate = `${day}/${month}/${year}`;
    
    formData[name as 'startDate' | 'endDate'] = formattedDate;
  } else {
    formData[name as 'startDate' | 'endDate'] = '';
  }
  
  // Clear previous errors
  dateErrors[name as 'startDate' | 'endDate'] = '';
  dateErrors.comparison = '';
};

const formatDateForInput = (dateString: string): string => {
  if (!dateString) return '';
  
  // Convert from DD/MM/YYYY to YYYY-MM-DD for input element
  const [day, month, year] = dateString.split('/');
  return `${year}-${month}-${day}`;
};

const handleSubmit = (event: Event) => {
  event.preventDefault();
  
  // Basic validation
  if (!formData.code || !formData.name || !formData.condition) {
    toast.toast({
      title: "Lỗi",
      description: "Vui lòng điền đầy đủ thông tin bắt buộc",
      variant: "destructive",
    });
    return;
  }

  // Validate dates
  if (!validateDates()) {
    toast.toast({
      title: "Lỗi",
      description: "Vui lòng kiểm tra lại thông tin ngày",
      variant: "destructive",
    });
    return;
  }

  try {
    updateVoucher(parseInt(id.value), formData);
    
    toast.toast({
      title: "Thành công",
      description: "Voucher đã được cập nhật thành công",
    });
    router.push('/admin/VoucherManagement');
  } catch (error) {
    toast.toast({
      title: "Lỗi",
      description: "Không thể cập nhật voucher. Vui lòng thử lại sau.",
      variant: "destructive"
    });
  }
};
</script>

<template>
  <div class="space-y-6 animate-fadeIn">
    <div class="flex items-center gap-4">
      <Button 
        variant="outline" 
        size="icon" 
        @click="router.push('/admin/VoucherManagement')"
      >
        <ArrowLeft :size="16" />
      </Button>
      <div>
        <h1 class="text-3xl font-bold tracking-tight">Quản lý Voucher</h1>
        <p class="text-muted-foreground">Chỉnh sửa voucher</p>
      </div>
    </div>

    <Card>
      <CardContent class="p-6">
        <form @submit="handleSubmit" class="space-y-6">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div class="space-y-4">
              <div>
                <Label for="code">Mã Voucher</Label>
                <Input
                  id="code"
                  name="code"
                  placeholder="Nhập mã voucher"
                  v-model="formData.code"
                  @input="handleInputChange"
                  required
                />
              </div>
              
              <div>
                <Label for="name">Tên Voucher</Label>
                <Input
                  id="name"
                  name="name"
                  placeholder="Nhập tên voucher"
                  v-model="formData.name"
                  @input="handleInputChange"
                  required
                />
              </div>
              
              <div>
                <Label for="description">Mô tả Voucher</Label>
                <Textarea
                  id="description"
                  name="description"
                  placeholder="Nhập mô tả chi tiết về voucher"
                  v-model="formData.description"
                  @input="handleInputChange"
                  rows="4"
                />
              </div>
              
              <div class="space-y-2">
                <Label>Loại giảm giá</Label>
                <RadioGroup 
                  :value="formData.discountType"
                  @update:value="handleRadioChange"
                  class="flex gap-4"
                >
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="percentage" id="percentage" />
                    <Label for="percentage">Phần trăm (%)</Label>
                  </div>
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="fixed" id="fixed" />
                    <Label for="fixed">Giá trị cố định (đ)</Label>
                  </div>
                </RadioGroup>
              </div>
              
              <div>
                <Label for="discountValue">Giá trị giảm</Label>
                <Input
                  id="discountValue"
                  name="discountValue"
                  type="number"
                  :placeholder="formData.discountType === 'percentage' ? 'Nhập % giảm giá' : 'Nhập số tiền giảm giá'"
                  :value="formData.discountValue"
                  @input="handleNumberInputChange"
                  required
                />
              </div>
            </div>
            
            <div class="space-y-4">
              <div>
                <Label for="condition">Điều kiện áp dụng</Label>
                <Input
                  id="condition"
                  name="condition"
                  placeholder="Nhập điều kiện áp dụng"
                  v-model="formData.condition"
                  @input="handleInputChange"
                  required
                />
              </div>
              
              <div>
                <Label for="quantity">Số lượng</Label>
                <Input
                  id="quantity"
                  name="quantity"
                  type="number"
                  placeholder="Nhập số lượng voucher"
                  :value="formData.quantity"
                  @input="handleNumberInputChange"
                  required
                />
              </div>
              
              <div>
                <Label for="startDate">Ngày bắt đầu (DD/MM/YYYY)</Label>
                <Input
                  id="startDate"
                  name="startDate"
                  type="date"
                  :value="formatDateForInput(formData.startDate)"
                  @input="handleDateChange"
                  required
                />
                <p v-if="dateErrors.startDate" class="text-sm text-red-500 mt-1">{{ dateErrors.startDate }}</p>
              </div>
              
              <div>
                <Label for="endDate">Ngày kết thúc (DD/MM/YYYY)</Label>
                <Input
                  id="endDate"
                  name="endDate"
                  type="date"
                  :value="formatDateForInput(formData.endDate)"
                  @input="handleDateChange"
                  required
                />
                <p v-if="dateErrors.endDate" class="text-sm text-red-500 mt-1">{{ dateErrors.endDate }}</p>
                <p v-if="dateErrors.comparison" class="text-sm text-red-500 mt-1">{{ dateErrors.comparison }}</p>
              </div>
              
              <div class="space-y-2">
                <Label>Trạng thái</Label>
                <RadioGroup 
                  :value="formData.status"
                  @update:value="handleStatusChange"
                  class="flex flex-col gap-2"
                >
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="active" id="active" />
                    <Label for="active">Còn hiệu lực</Label>
                  </div>
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="expired" id="expired" />
                    <Label for="expired">Hết hiệu lực</Label>
                  </div>
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="used" id="used" />
                    <Label for="used">Đã dùng hết</Label>
                  </div>
                </RadioGroup>
              </div>
            </div>
          </div>
          
          <div class="flex justify-end gap-4">
            <Button 
              type="button" 
              variant="outline" 
              @click="router.push('/admin/VoucherManagement')"
            >
              Hủy
            </Button>
            <Button type="submit" class="bg-green-500 hover:bg-green-600 gap-2">
              <Save :size="16" />
              Lưu
            </Button>
          </div>
        </form>
      </CardContent>
    </Card>
  </div>
</template>

<style scoped>
.animate-fadeIn {
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
</style>