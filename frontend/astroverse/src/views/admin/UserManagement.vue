<script setup lang="ts">
import { ref, computed, defineAsyncComponent } from 'vue';
import { useRouter } from 'vue-router';
import { Search, Plus } from 'lucide-vue-next';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { User, users } from '../../data/userData';
const UserStatusBadge = defineAsyncComponent(() => 
  import('../../components/users/UserStatusBadge.vue')
);
const MembershipBadge = defineAsyncComponent(() => 
  import('../../components/users/MembershipBadge.vue')
);
import { 
  Pagination, 
  PaginationContent, 
  PaginationItem, 
  PaginationLink, 
  PaginationNext, 
  PaginationPrevious 
} from '../../components/ui/pagination';
import {
  Card,
  CardContent,
  CardHeader,
  CardTitle
} from '../../components/ui/card';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow
} from '../../components/ui/table';

const router = useRouter();
const searchQuery = ref('');
const currentPage = ref(1);
const usersPerPage = 6;

// Filter users based on search query
const filteredUsers = computed(() => users.filter(user => 
  user.username.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
  user.id.includes(searchQuery.value) ||
  user.fullName.toLowerCase().includes(searchQuery.value.toLowerCase())
));

// Pagination logic
const totalPages = computed(() => Math.ceil(filteredUsers.value.length / usersPerPage));
const indexOfLastUser = computed(() => currentPage.value * usersPerPage);
const indexOfFirstUser = computed(() => indexOfLastUser.value - usersPerPage);
const currentUsers = computed(() => 
  filteredUsers.value.slice(indexOfFirstUser.value, indexOfLastUser.value)
);

// Event handlers
const handlePageChange = (page: number) => {
  currentPage.value = page;
};

const handleAddUser = () => {
  // To be implemented: handle adding a new user
  alert('Add user functionality will be implemented here');
};

const navigateToUserDetail = (userId: string) => {
  router.push(`/admin/UserManagement/${userId}`);
};

const handleEditUser = (user: User) => {
  // To be implemented: handle editing a user
  // alert(`Edit user: ${user.username}`);
   router.push(`/admin/UserManagement/edit/${user.id}`);
};

const handleToggleUserStatus = (user: User) => {
  // To be implemented: handle locking/unlocking a user
  alert(`Toggle lock status for user: ${user.username}`);
};
</script>

<template>
  <div class="space-y-6 animate-fadeIn">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-3xl font-bold tracking-tight">Quản lý người dùng</h1>
        <p class="text-muted-foreground">Số tài khoản hiện tại: {{ users.length }}</p>
      </div>
      <!-- <Button class="flex items-center gap-2" @click="handleAddUser">
        <Plus :size="16" />
        <span>Thêm người dùng mới</span>
      </Button> -->
    </div>

    <Card>
      <CardHeader>
        <div class="flex flex-col sm:flex-row sm:items-center justify-between space-y-2 sm:space-y-0">
          <CardTitle>DANH SÁCH TÀI KHOẢN NGƯỜI DÙNG</CardTitle>
          <div class="relative w-full sm:w-64">
            <Search class="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
            <Input
              placeholder="Tìm kiếm người dùng..."
              class="pl-8"
              v-model="searchQuery"
            />
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <div class="rounded-md border overflow-hidden">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead class="w-16">STT</TableHead>
                <TableHead>ID</TableHead>
                <TableHead>Username</TableHead>
                <TableHead>Vai Trò</TableHead>
                <TableHead>Hạng</TableHead>
                <TableHead>Xác Thực</TableHead>
                <TableHead>Trạng Thái</TableHead>
                <TableHead>Ngày Tạo</TableHead>
                <TableHead class="text-right">Hành Động</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              <TableRow 
                v-for="(user, index) in currentUsers" 
                :key="user.id" 
                class="hover:bg-muted/50"
              >
                <TableCell>{{ indexOfFirstUser + index + 1 }}</TableCell>
                <TableCell class="font-medium">{{ user.id }}</TableCell>
                <TableCell>{{ user.username }}</TableCell>
                <TableCell>{{ user.role }}</TableCell>
                <TableCell>
                  <MembershipBadge :type="user.membership" />
                </TableCell>
                <TableCell>
                  <div v-if="user.isVerified" class="flex items-center justify-center w-5 h-5">
                    <svg class="h-5 w-5 text-green-600" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                      <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd" />
                    </svg>
                  </div>
                </TableCell>
                <TableCell>
                  <UserStatusBadge :status="user.status" />
                </TableCell>
                <TableCell>{{ user.createdAt }}</TableCell>
                <TableCell class="text-right">
                  <div class="flex justify-end gap-2">
                    <Button 
                      size="sm" 
                      variant="outline"
                      @click="navigateToUserDetail(user.id)"
                    >
                      Chi tiết
                    </Button>
                    <Button 
                      size="sm" 
                      variant="outline" 
                      class="bg-amber-500 text-white hover:bg-amber-600" 
                      @click="handleEditUser(user)"
                    >
                      Chỉnh sửa
                    </Button>
                    <Button 
                      size="sm" 
                      variant="outline" 
                      class="bg-red-500 text-white hover:bg-red-600"
                      @click="handleToggleUserStatus(user)"
                    >
                      Khóa
                    </Button>
                  </div>
                </TableCell>
              </TableRow>
              
              <TableRow v-if="currentUsers.length === 0">
                <TableCell :colspan="9" class="text-center py-10 text-gray-500">
                  Không tìm thấy người dùng nào
                </TableCell>
              </TableRow>
            </TableBody>
          </Table>
        </div>
        
        <div v-if="totalPages > 1" class="mt-4 flex justify-end">
          <Pagination>
            <PaginationContent>
              <PaginationItem>
                <PaginationPrevious 
                  @click="handlePageChange(Math.max(1, currentPage - 1))"
                  :class="currentPage === 1 ? 'pointer-events-none opacity-50' : 'cursor-pointer'"
                />
              </PaginationItem>
              
              <PaginationItem v-for="i in totalPages" :key="i">
                <PaginationLink
                  @click="handlePageChange(i)"
                  :is-active="currentPage === i"
                >
                  {{ i }}
                </PaginationLink>
              </PaginationItem>
              
              <PaginationItem>
                <PaginationNext 
                  @click="handlePageChange(Math.min(totalPages, currentPage + 1))"
                  :class="currentPage === totalPages ? 'pointer-events-none opacity-50' : 'cursor-pointer'"
                />
              </PaginationItem>
            </PaginationContent>
          </Pagination>
        </div>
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