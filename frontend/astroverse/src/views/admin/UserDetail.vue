<script>
import { defineComponent, ref, computed, defineAsyncComponent } from 'vue';
import { useToast } from '../../components/ui/toast';

import {
  ChevronLeft, Mail, Phone, User as UserIcon, Edit, Shield,
  Lock, BookOpen, Heart, Bell, ArrowLeft
} from 'lucide-vue-next';

import { Button } from '../../components/ui/button';
import {
  Tabs,
  TabsContent,
  TabsList,
  TabsTrigger
} from '../../components/ui/tabs';

import {
  Card,
  CardContent,
  CardHeader,
  CardTitle
} from '../../components/ui/card';

import { InfoRow, ContactItem, StatItem } from '../../components/users';

import AccountMixin from '../../mixins/UserAccount/AccountMixin';
import DateFormatMixin from '../../mixins/DateFormatMixin';
const UserStatusBadge = defineAsyncComponent(() =>
  import('../../components/users/UserStatusBadge.vue')
);
const MembershipBadge = defineAsyncComponent(() =>
  import('../../components/users/MembershipBadge.vue')
);

export default defineComponent({
  name: 'UserDetailPage',
  mixins: [AccountMixin, DateFormatMixin],
  props: {
    accountId: {
      type: String,
      required: true
    }
  },
  components: {
    InfoRow,
    ContactItem,
    StatItem,
    ChevronLeft,
    Mail,
    Phone,
    UserIcon,
    Edit,
    Shield,
    Lock,
    BookOpen,
    Heart,
    Bell,
    ArrowLeft,
    Button,
    Tabs,
    TabsContent,
    TabsList,
    TabsTrigger,
    Card,
    CardContent,
    CardHeader,
    CardTitle,
    UserStatusBadge,
    MembershipBadge
  },
  data() {
    return {
      activeTab: 'info',

      user: {},

      toast: useToast().toast
    };
  },
  computed: {
  },
  methods: {

    getRoles(roleIdList) {
      const roles = Array.isArray(roleIdList)
        ? roleIdList
        : roleIdList ? [roleIdList] : [];

      const roleNames = [];

      if (roles.includes('ROL0001')) roleNames.push('ADMIN');
      if (roles.includes('ROL0003')) roleNames.push('AUTHOR');
      if (roles.includes('ROL0002')) roleNames.push('USER');

      return roleNames.length > 0 ? roleNames : ['UNKNOWN'];
    },

    toggleUserStatus() {
      const newStatus = this.user.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE';
      const message = newStatus === 'ACTIVE' ? 'Mở khóa tài khoản thành công!' : 'Khóa tài khoản thành công!';

      const data = {
        accountId: this.user.accountId,
        username: this.user.username,
        email: this.user.email,
        alias: this.user.alias,
        status: newStatus 
      };



      this.updateUserInfo(data)
        .then(() => {
          this.user.status = newStatus;
          this.toast({
            title: 'Thành công',
            description: message,
            variant: 'default'
          });
        })
        .catch((error) => {
          console.error('Error updating user status:', error);
          this.toast({
            title: 'Lỗi',
            description: 'Có lỗi xảy ra khi cập nhật trạng thái người dùng.',
            variant: 'destructive'
          });
        })
    },
    handleEditUser() {
      this.$router.push(`/admin/UserManagement/edit/${this.accountId}`);
    }
  },

  async mounted() {
    console.log('UserDetailPage mounted');
    this.user = await this.fetchAccountById(this.accountId);
    console.log('User data:', this.user);
  }
});
</script>


<template>
  <!-- <div v-if="!user" class="space-y-4">
    <div class="flex justify-between items-center">
      <h2 class="text-2xl font-bold">Không tìm thấy người dùng</h2>
    </div>
    <router-link to="/admin/UserManagement" class="flex items-center gap-2 text-blue-500 hover:underline">
      <ChevronLeft :size="16" />
      <span>Quay lại danh sách người dùng</span>
    </router-link>
  </div> -->

  <div class="space-y-6 animate-fadeIn">
    <div class="flex justify-between items-center">
      <div class="flex items-center gap-2">
        <Button variant="outline" size="icon" @click="$router.push('/admin/UserManagement')">
          <ArrowLeft class="h-4 w-4" />
        </Button>
        <h1 class="text-3xl font-bold tracking-tight">Quản lý người dùng</h1>
      </div>
      <!-- <div class="space-y-1">
        <div class="flex items-center gap-3">
          <router-link 
            to="/UserManagement" 
            class="flex items-center gap-1 text-sm text-gray-500 hover:text-blue-500 transition-colors"
          >
            <ChevronLeft :size="16" />
            <span>Quay lại</span>
          </router-link>
        </div>
        <h1 class="text-2xl font-bold">Quản lý người dùng</h1>
      </div> -->
      <div class="flex space-x-2">
        <Button class="bg-blue-500 hover:bg-blue-700" @click="handleEditUser()">
          <Edit :size="16" class="mr-2" />
          Chỉnh sửa
        </Button>
        <Button v-if="user?.status === 'ACTIVE'" variant="outline"
          class="border-red-500 text-red-500 hover:bg-red-50" @click="toggleUserStatus">
          <Lock :size="16" class="mr-2" />
          Khóa tài khoản
        </Button>
        <Button v-else variant="outline" class="border-green-500 text-green-500 hover:bg-green-50"
          @click="toggleUserStatus">
          <Shield :size="16" class="mr-2" />
          Mở khóa tài khoản
        </Button>
      </div>
    </div>

    <!-- Move Tabs outside both content sections -->
    <Tabs v-model="activeTab" default-value="info">
      <TabsList class="mb-6">
        <TabsTrigger value="info">Thông tin người dùng</TabsTrigger>
        <TabsTrigger value="transactions">Giao dịch</TabsTrigger>
      </TabsList>

      <TabsContent value="info" class="space-y-4">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <!-- Left Column -->
          <div class="md:col-span-2 space-y-6">
            <Card class="shadow-md border-gray-200">

              <CardHeader class="border-b">
                <CardTitle class="text-lg font-semibold text-gray-800">
                  Thông tin người dùng
                </CardTitle>
              </CardHeader>

              <CardContent class="space-y-6 pt-6">
                <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <InfoRow label="ID" :value="user.accountId" />
                  <InfoRow label="Username" :value="user.username" />
                  <InfoRow label="Họ và tên" :value="user.alias" />
                  <InfoRow label="Ngày sinh" :value="user.birthDate || 'Đang cập nhật'" />

                  <!-- Vai trò -->
                  <div>
                    <p class="text-sm font-medium text-gray-500">Vai trò:</p>
                    <div class="mt-1 flex flex-wrap gap-2">
                      <span v-for="role in getRoles(user.roleIdList)" :key="role"
                        class="text-xs font-semibold px-3 py-1 rounded-full shadow" :class="{
                          'bg-blue-500 text-white': role === 'ADMIN',
                          'bg-green-500 text-white': role === 'AUTHOR',
                          'bg-gray-500 text-white': role === 'USER',
                          'bg-red-500 text-white': role === 'UNKNOWN'
                        }">
                        {{ role }}
                      </span>
                    </div>
                  </div>

                  <InfoRow label="Hạng thành viên">
                    <MembershipBadge :type="user?.isPremium || false" />
                  </InfoRow>

                  <InfoRow label="Trạng thái">
                    <UserStatusBadge :status="user?.status || 'Đang cập nhật'" />
                  </InfoRow>

                  <InfoRow label="Xác thực" :value="user?.status === 'ACTIVE' ? 'Đã xác thực' : 'Chưa xác thực'" />

                  <InfoRow label="Quốc gia" :value="user.country || 'Đang cập nhật'" />

                  <InfoRow label="Giới tính" :value="user.gender || 'Đang cập nhật'" />

                  <InfoRow label="Số dư" :value="String(user.balance) || 0 "/>

                  <InfoRow label="Đăng nhập lần cuối" :value="formatedDate(user.lastLogin)" />
                  <InfoRow label="Ngày tạo tài khoản" :value="formatedDate(user.created)" />
                  <InfoRow label="Ngày cập nhật tài khoản" :value="formatedDate(user.updated)" />
                </div>
              </CardContent>
            </Card>
          </div>

          <!-- Right Column -->
          <div class="space-y-6">
            <!-- Contact Info -->
            <Card class="shadow-md border-gray-200">
              <CardHeader class="border-b">
                <CardTitle class="text-lg font-semibold text-gray-800">
                  Thông tin liên hệ
                </CardTitle>
              </CardHeader>
              <CardContent class="space-y-4 pt-4">
                <ContactItem icon="Mail" label="Email" :value="user.email || 'Đang cập nhật'" color="blue" />
                <ContactItem icon="Phone" label="Số điện thoại" :value="user.phone || 'Đang cập nhật'" color="green" />
              </CardContent>
            </Card>

            <!-- Stats -->
            <Card v-if="user?.stats" class="shadow-md border-gray-200">
              <CardHeader class="border-b">
                <CardTitle class="text-lg font-semibold text-gray-800">📊 Thống kê hoạt động</CardTitle>
              </CardHeader>
              <CardContent class="space-y-4">
                <div class="grid gap-4">
                  <StatItem icon="BookOpen" label="Số truyện đã đọc" :value="user.stats.read || 0" color="purple" />
                  <StatItem icon="Heart" label="Số truyện đã thích" :value="user.stats.liked || 0" color="red" />
                  <StatItem icon="Bell" label="Số truyện theo dõi" :value="user.stats.followed || 0" color="blue" />
                </div>
              </CardContent>
            </Card>
          </div>
        </div>
      </TabsContent>


      <!-- Transactions Tab Content -->
      <!-- <TabsContent value="transactions" class="space-y-6">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          
          <div class="md:col-span-2">
            <Card>
              <CardHeader>
                <CardTitle>Các Giao Dịch Đã Thực Hiện</CardTitle>
              </CardHeader>
              <CardContent>
                <div v-if="user.transactions && user.transactions.length > 0" class="overflow-x-auto">
                  <table class="min-w-full divide-y divide-gray-200">
                    <thead class="bg-gray-50">
                      <tr>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">STT</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Mã Giao Dịch</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Loại Giao Dịch</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Số Tiền</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Trạng Thái</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Ngày Thực Hiện</th>
                      </tr>
                    </thead>
                    <tbody class="bg-white divide-y divide-gray-200">
                      <tr 
                        v-for="(transaction, index) in user.transactions" 
                        :key="transaction.id" 
                        class="hover:bg-gray-50 transition-colors"
                      >
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ index + 1 }}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{{ transaction.id }}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ transaction.type }}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ transaction.amount }}</td>
                        <td class="px-6 py-4 whitespace-nowrap">
                          <span :class="`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${
                            transaction.status === 'Thành công' 
                              ? 'bg-green-100 text-green-800' 
                              : transaction.status === 'Đang xử lý'
                                ? 'bg-yellow-100 text-yellow-800'
                                : 'bg-red-100 text-red-800'
                          }`">
                            {{ transaction.status }}
                          </span>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ transaction.date }}</td>
                      </tr>
                    </tbody>
                  </table>
                </div>
                <p v-else class="text-gray-500">Không có giao dịch nào.</p>
              </CardContent>
            </Card>
          </div>

          
          <div class="space-y-6">
            <Card>
              <CardHeader>
                <CardTitle>Tóm tắt giao dịch</CardTitle>
              </CardHeader>
              <CardContent class="space-y-4">
                <div class="flex items-center gap-3">
                  <div class="bg-blue-100 rounded-full p-3">
                    <div class="h-6 w-6 flex items-center justify-center text-blue-600 font-bold">₫</div>
                  </div>
                  <div>
                    <p class="text-sm font-medium">Tổng số giao dịch</p>
                    <p class="text-2xl font-bold">{{ user.transactions?.length || 0 }}</p>
                  </div>
                </div>
                <div class="flex items-center gap-3">
                  <div class="bg-green-100 rounded-full p-3">
                    <div class="h-6 w-6 flex items-center justify-center text-green-600 font-bold">₫</div>
                  </div>
                  <div>
                    <p class="text-sm font-medium">Tổng chi tiêu</p>
                    <p class="text-2xl font-bold">
                    {{
                      user.transactions 
                        ? user.transactions.reduce((sum, t) => {
                            
                            const amount = parseFloat(t.amount.replace(/[^\d.-]/g, ''));
                            
                            
                            return isNaN(amount) ? sum : sum + amount;
                          }, 0).toLocaleString()
                        : 0
                    }} ₫
                  </p>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>
        </div>
      </TabsContent> -->
    </Tabs>

    <!-- <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <div class="md:col-span-2">
        <Tabs v-model="activeTab" default-value="info" class="space-y-4">
          <TabsList>
            <TabsTrigger value="info">Thông tin người dùng</TabsTrigger>
            <TabsTrigger value="transactions">Giao dịch</TabsTrigger>
          </TabsList>
          
          <TabsContent value="info" class="space-y-4">
            <Card>
              <CardHeader>
                <CardTitle>Thông tin người dùng</CardTitle>
              </CardHeader>
              <CardContent class="space-y-4">
                <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <p class="text-sm font-medium text-gray-500">ID:</p>
                    <p class="mt-1 text-sm font-medium text-gray-900">{{ user.id }}</p>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-500">Username:</p>
                    <p class="mt-1 text-sm font-medium text-gray-900">{{ user.username }}</p>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-500">Họ và tên:</p>
                    <p class="mt-1 text-sm font-medium text-gray-900">{{ user.fullName }}</p>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-500">Ngày sinh:</p>
                    <p class="mt-1 text-sm font-medium text-gray-900">{{ user.birthDate }}</p>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-500">Email:</p>
                    <p class="mt-1 text-sm font-medium text-gray-900">{{ user.email }}</p>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-500">Phone:</p>
                    <p class="mt-1 text-sm font-medium text-gray-900">{{ user.phone }}</p>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-500">Vai trò:</p>
                    <p class="mt-1 text-sm font-medium text-gray-900">{{ user.role }}</p>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-500">Hạng thành viên:</p>
                    <MembershipBadge :type="user.membership" />
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-500">Trạng thái:</p>
                    <UserStatusBadge :status="user.status" />
                  </div>
                  <div>
                    <p class="text-sm font-medium text-gray-500">Xác thực:</p>
                    <p class="mt-1 text-sm font-medium text-gray-900">
                      {{ user.isVerified ? 'Đã xác thực' : 'Chưa xác thực' }}
                    </p>
                  </div>
                </div>
              </CardContent>
            </Card>
          </TabsContent>
          
          <TabsContent value="transactions" class="space-y-4">
            <Card>
              <CardHeader>
                <CardTitle>Các Giao Dịch Đã Thực Hiện</CardTitle>
              </CardHeader>
              <CardContent>
                <div v-if="user.transactions && user.transactions.length > 0" class="overflow-x-auto">
                  <table class="min-w-full divide-y divide-gray-200">
                    <thead class="bg-gray-50">
                      <tr>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">STT</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Mã Giao Dịch</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Loại Giao Dịch</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Số Tiền</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Trạng Thái</th>
                        <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Ngày Thực Hiện</th>
                      </tr>
                    </thead>
                    <tbody class="bg-white divide-y divide-gray-200">
                      <tr 
                        v-for="(transaction, index) in user.transactions" 
                        :key="transaction.id" 
                        class="hover:bg-gray-50 transition-colors"
                      >
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ index + 1 }}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{{ transaction.id }}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ transaction.type }}</td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ transaction.amount }}</td>
                        <td class="px-6 py-4 whitespace-nowrap">
                          <span :class="`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${
                            transaction.status === 'Thành công' 
                              ? 'bg-green-100 text-green-800' 
                              : transaction.status === 'Đang xử lý'
                                ? 'bg-yellow-100 text-yellow-800'
                                : 'bg-red-100 text-red-800'
                          }`">
                            {{ transaction.status }}
                          </span>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ transaction.date }}</td>
                      </tr>
                    </tbody>
                  </table>
                </div>
                <p v-else class="text-gray-500">Không có giao dịch nào.</p>
              </CardContent>
            </Card>
          </TabsContent>
        </Tabs>
      </div>
      
      <div class="space-y-6">
        <Card>
          <CardHeader>
            <CardTitle>Thông tin liên hệ</CardTitle>
          </CardHeader>
          <CardContent class="space-y-4">
            <div class="flex items-center gap-3">
              <div class="bg-blue-100 rounded-full p-2">
                <Mail class="h-5 w-5 text-blue-500" />
              </div>
              <div>
                <p class="text-xs text-gray-500">Email</p>
                <p class="text-sm font-medium">{{ user.email }}</p>
              </div>
            </div>
            <div class="flex items-center gap-3">
              <div class="bg-green-100 rounded-full p-2">
                <Phone class="h-5 w-5 text-green-600" />
              </div>
              <div>
                <p class="text-xs text-gray-500">Số điện thoại</p>
                <p class="text-sm font-medium">{{ user.phone }}</p>
              </div>
            </div>
          </CardContent>
        </Card>
        
        <Card v-if="user.stats">
          <CardHeader>
            <CardTitle>Thống kê hoạt động</CardTitle>
          </CardHeader>
          <CardContent class="space-y-4">
            <div class="grid grid-cols-1 gap-4">
              <div class="flex items-center gap-3">
                <div class="bg-purple-100 rounded-full p-3">
                  <BookOpen class="h-6 w-6 text-purple-600" />
                </div>
                <div>
                  <p class="text-sm font-medium">Số truyện đã đọc</p>
                  <p class="text-2xl font-bold">{{ user.stats.storiesRead }}</p>
                </div>
              </div>
              <div class="flex items-center gap-3">
                <div class="bg-red-100 rounded-full p-3">
                  <Heart class="h-6 w-6 text-red-600" />
                </div>
                <div>
                  <p class="text-sm font-medium">Số truyện đã thích</p>
                  <p class="text-2xl font-bold">{{ user.stats.storiesLiked }}</p>
                </div>
              </div>
              <div class="flex items-center gap-3">
                <div class="bg-blue-100 rounded-full p-3">
                  <Bell class="h-6 w-6 text-blue-500" />
                </div>
                <div>
                  <p class="text-sm font-medium">Số truyện theo dõi</p>
                  <p class="text-2xl font-bold">{{ user.stats.storiesFollowed }}</p>
                </div>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>
    </div> -->
  </div>
</template>

<style scoped>
.animate-fadeIn {
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}
</style>