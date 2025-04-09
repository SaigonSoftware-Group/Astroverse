<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { Card, CardContent } from '../../components/ui/card';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { Label } from '../../components/ui/label';
import { RadioGroup, RadioGroupItem } from '../../components/ui/radio-group';
import { ArrowLeft, Save } from 'lucide-vue-next';
import { users } from '../../data/userData';
import { useToast } from '../../components/ui/toast';

// Get route and router to handle navigation and params
const route = useRoute();
const router = useRouter();
const { toast } = useToast();
const id = computed(() => route.params.id as string);

// Define form data with TypeScript types
const formData = reactive({
  username: '',
  fullName: '',
  email: '',
  phone: '',
  birthDate: '',
  role: 'Người đọc' as 'Người đọc' | 'Tác giả' | 'Admin',
  membership: 'Basic' as 'Premium' | 'Basic',
  status: 'Hoạt động' as 'Hoạt động' | 'Bị khóa',
  isVerified: false
});

// Load user data when component mounts
onMounted(() => {
  if (!id.value) return;
  
  const user = users.find(user => user.id === id.value);
  
  if (user) {
    // Format dates for input elements
    const formatDateForInput = (dateString: string) => {
      if (!dateString) return '';
      const [day, month, year] = dateString.split('/');
      return `${year}-${month}-${day}`;
    };

    // Populate form with user data
    formData.username = user.username;
    formData.fullName = user.fullName;
    formData.email = user.email;
    formData.phone = user.phone;
    formData.birthDate = formatDateForInput(user.birthDate);
    formData.role = user.role as 'Người đọc' | 'Tác giả' | 'Admin';
    formData.membership = user.membership;
    formData.status = user.status;
    formData.isVerified = user.isVerified;
  } else {
    toast({
      title: "Lỗi",
      description: "Không tìm thấy người dùng",
      variant: "destructive",
    });
    router.push('/admin/UserManagement');
  }
});

// Handle form submission
const handleSubmit = (e: Event) => {
  e.preventDefault();
  
  // Basic validation
  if (!formData.username || !formData.fullName || !formData.email) {
    toast({
      title: "Lỗi",
      description: "Vui lòng điền đầy đủ thông tin bắt buộc",
      variant: "destructive",
    });
    return;
  }

  if (!id.value) return;
  
  try {
    // Format dates back to DD/MM/YYYY
    const formatDateForOutput = (dateString: string) => {
      if (!dateString) return '';
      const date = new Date(dateString);
      return `${date.getDate().toString().padStart(2, '0')}/${(date.getMonth() + 1).toString().padStart(2, '0')}/${date.getFullYear()}`;
    };

    // In a real app, we would update the user data here
    // For demo purposes, just show success message
    toast({
      title: "Thành công",
      description: "Thông tin người dùng đã được cập nhật thành công",
      variant: "default",
    });
    router.push('/admin/UserManagement');
  } catch (error) {
    toast({
      title: "Lỗi",
      description: "Không thể cập nhật thông tin người dùng. Vui lòng thử lại sau.",
      variant: "destructive",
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
        @click="router.push('/admin/UserManagement')"
      >
        <ArrowLeft :size="16" />
      </Button>
      <div>
        <h1 class="text-3xl font-bold tracking-tight">Quản lý người dùng</h1>
        <p class="text-muted-foreground">Chỉnh sửa thông tin người dùng</p>
      </div>
    </div>

    <Card>
      <CardContent class="p-6">
        <form @submit="handleSubmit" class="space-y-6">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div class="space-y-4">
              <div>
                <Label for="username">Tên đăng nhập</Label>
                <Input
                  id="username"
                  name="username"
                  placeholder="Nhập tên đăng nhập"
                  v-model="formData.username"
                  required
                />
              </div>
              
              <div>
                <Label for="fullName">Họ và tên</Label>
                <Input
                  id="fullName"
                  name="fullName"
                  placeholder="Nhập họ và tên"
                  v-model="formData.fullName"
                  required
                />
              </div>
              
              <div>
                <Label for="email">Email</Label>
                <Input
                  id="email"
                  name="email"
                  type="email"
                  placeholder="Nhập email"
                  v-model="formData.email"
                  required
                />
              </div>
              
              <div>
                <Label for="phone">Số điện thoại</Label>
                <Input
                  id="phone"
                  name="phone"
                  placeholder="Nhập số điện thoại"
                  v-model="formData.phone"
                />
              </div>
              
              <div>
                <Label for="birthDate">Ngày sinh</Label>
                <Input
                  id="birthDate"
                  name="birthDate"
                  type="date"
                  v-model="formData.birthDate"
                />
              </div>
            </div>
            
            <div class="space-y-4">
              <div class="space-y-2">
                <Label>Vai trò</Label>
                <RadioGroup 
                  v-model="formData.role"
                  class="flex flex-col gap-2"
                >
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="Người đọc" id="reader" />
                    <Label for="reader">Người đọc</Label>
                  </div>
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="Tác giả" id="author" />
                    <Label for="author">Tác giả</Label>
                  </div>
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="Admin" id="admin" />
                    <Label for="admin">Admin</Label>
                  </div>
                </RadioGroup>
              </div>
              
              <div class="space-y-2">
                <Label>Hạng thành viên</Label>
                <RadioGroup 
                  v-model="formData.membership"
                  class="flex gap-4"
                >
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="Basic" id="basic" />
                    <Label for="basic">Basic</Label>
                  </div>
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="Premium" id="premium" />
                    <Label for="premium">Premium</Label>
                  </div>
                </RadioGroup>
              </div>
              
              <div class="space-y-2">
                <Label>Trạng thái</Label>
                <RadioGroup 
                  v-model="formData.status"
                  class="flex gap-4"
                >
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="Hoạt động" id="active" />
                    <Label for="active">Hoạt động</Label>
                  </div>
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="Bị khóa" id="locked" />
                    <Label for="locked">Bị khóa</Label>
                  </div>
                </RadioGroup>
              </div>
              
              <div class="flex items-center space-x-2 mt-4">
                <input
                  type="checkbox"
                  id="isVerified"
                  v-model="formData.isVerified"
                  class="h-4 w-4 rounded border-gray-300 text-blue-600"
                />
                <Label for="isVerified">Đã xác thực tài khoản</Label>
              </div>
            </div>
          </div>
          
          <div class="flex justify-end gap-4">
            <Button 
              type="button" 
              variant="outline" 
              @click="router.push('/admin/UserManagement')"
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