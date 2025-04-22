<script>
import { defineComponent } from 'vue';
import { useRouter } from 'vue-router';
import { Search, Plus } from 'lucide-vue-next';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';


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
import PagePagination from '../../components/PagePagination.vue';
import PaginationBeMixin from '../../mixins/PaginationBeMixin';
import DateFormatMixin from '../../mixins/DateFormatMixin';

export default defineComponent({
  mixins: [PaginationBeMixin, DateFormatMixin],
  name: 'UserManagement',
  components: {
    PagePagination,
    Button,
    Input,
    Search,
    Plus,
    Pagination,
    PaginationContent,
    PaginationItem,
    PaginationLink,
    PaginationNext,
    PaginationPrevious,
    Card,
    CardContent,
    CardHeader,
    CardTitle,
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableHeader,
    TableRow
  },
  data() {
    return {
      searchQuery: '',
      router: useRouter(),

      users: {},
    };
  },
  computed: {
    startIndex() {
      const currentPage = this.pagination.usersManagement.currentPage;
      const numberOfItems = this.pagination.usersManagement.numberOfItems;
      return (currentPage - 1) * numberOfItems;
    },


  },
  methods: {

    checkRole(roleIdList) {
      const roles = Array.isArray(roleIdList)
        ? roleIdList
        : roleIdList ? [roleIdList] : [];

      if (roles.includes('ROL0001')) return 'ADMIN';
      if (roles.includes('ROL0003')) return 'AUTHOR';
      if (roles.includes('ROL0002')) return 'USER';
      return 'UNKNOWN';
    },

    getPremium(isPremium) {
      return isPremium
        ? { label: 'Premium', class: 'bg-yellow-100 text-yellow-800 border border-yellow-200' }
        : { label: 'Basic', class: 'bg-blue-100 text-gray-700 border border-gray-200' };
    },

    getStatus(status) {
      switch (status) {
        case 'ACTIVE':
          return { Verify: true, label: 'Hoạt động', class: 'bg-green-100 text-green-800 border border-green-200' };
        case 'LOCKED':
          return { Verify: true, label: 'Bị khoá', class: 'bg-red-100 text-red-800 border border-red-200' };
        default:
          return { Verify: false, label: 'Chưa kích hoạt', class: 'bg-gray-100 text-gray-800 border border-gray-200' };
      }
    },


    navigateToUserDetail(userId) {
      this.router.push(`/admin/UserManagement/${userId}`);
    },
    handleEditUser(user) {
      this.router.push(`/admin/UserManagement/edit/${user.id}`);
    },
  },
  async mounted() {
    console.log('UserManagement component mounted');
    await this.fetchUsersPaginated();
    this.users = this.pagination.usersManagement.items;
  }
});
</script>


<template>
  <div class="space-y-6 animate-fadeIn">
    <!-- Header -->
    <div class="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-2 sm:gap-0">
      <div>
        <h1 class="text-3xl font-bold tracking-tight flex items-center gap-2">
          <svg xmlns="http://www.w3.org/2000/svg" class="w-6 h-6 text-blue-600" fill="none" viewBox="0 0 24 24"
            stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M17 20h5v-2a4 4 0 00-4-4h-1M9 20H4v-2a4 4 0 014-4h1m6-4v6m0-6V4m0 6H9m3 0h3" />
          </svg>
          Quản lý người dùng
        </h1>
        <p class="text-muted-foreground">Số tài khoản hiện tại: {{ users?.length }}</p>
      </div>
    </div>

    <Card>
      <!-- Search bar -->
      <CardHeader>
        <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <CardTitle class="text-base sm:text-lg">DANH SÁCH TÀI KHOẢN NGƯỜI DÙNG</CardTitle>
          <div class="relative w-full sm:w-72">
            <Search class="absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
            <Input placeholder="Tìm kiếm người dùng..."
              class="pl-9 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all"
              v-model="searchQuery" />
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
                <TableHead class="text-center">Vai Trò</TableHead>
                <TableHead class="text-center">Hạng</TableHead>
                <TableHead>Xác Thực</TableHead>
                <TableHead class="text-center">Trạng Thái</TableHead>
                <TableHead>Ngày Tạo</TableHead>
                <TableHead class="text-right">Hành Động</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              <TableRow v-for="(user, index) in users" :key="user.accountId" class="hover:bg-muted/50">
                <TableCell>{{ startIndex + index + 1 }}</TableCell>
                <TableCell class="font-medium">{{ user.accountId }}</TableCell>
                <TableCell>{{ user.username }}</TableCell>
                <TableCell>
                  <div class="flex justify-center">
                    <span class="w-16 text-center px-3 py-1 text-xs font-medium text-white rounded-full shadow-sm"
                      :class="{
                        'bg-blue-500': checkRole(user.roleIdList) === 'ADMIN',
                        'bg-green-500': checkRole(user.roleIdList) === 'AUTHOR',
                        'bg-gray-500': checkRole(user.roleIdList) === 'USER',
                        'bg-red-500': !['ADMIN', 'AUTHOR', 'USER'].includes(checkRole(user.roleIdList))
                      }">
                      {{
                      checkRole(user.roleIdList) === 'ADMIN' ? 'Admin' :
                      checkRole(user.roleIdList) === 'AUTHOR' ? 'Author' :
                      checkRole(user.roleIdList) === 'USER' ? 'User' :
                      'Không xác định'
                      }}
                    </span>
                  </div>
                </TableCell>


                <TableCell>
                  <span class="inline-flex justify-center items-center w-20 rounded-full px-3 py-1 text-xs font-medium"
                    :class="getPremium(user.isPremium).class">
                    {{ getPremium(user.isPremium).label }}
                  </span>
                </TableCell>
                <TableCell class="mt-2 flex justify-center items-center h-full">
                  <div v-if="getStatus(user.status).Verify" class="">
                    <svg class="h-5 w-5 text-green-600" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20"
                      fill="currentColor">
                      <path fill-rule="evenodd"
                        d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z"
                        clip-rule="evenodd" />
                    </svg>
                  </div>
                </TableCell>
                <TableCell>
                  <div class="flex justify-center">
                    <span
                      class="inline-flex justify-center items-center rounded-full px-3 py-1 text-xs font-medium whitespace-nowrap"
                      :class="getStatus(user.status).class">
                      {{ getStatus(user.status).label }}
                    </span>
                  </div>
                </TableCell>
                <TableCell>
                  <div class="whitespace-nowrap">
                    {{ formatedDate(user.created) }}
                  </div>
                </TableCell>
                <TableCell class="text-right">
                  <div class="flex justify-end gap-2">
                    <Button size="sm" variant="ghost" class="hover:bg-blue-100 text-blue-600"
                      @click="navigateToUserDetail(user.accountId)">
                      Chi tiết
                    </Button>
                    <Button size="sm" class="bg-amber-500 text-white hover:bg-amber-600" @click="handleEditUser(user)">
                      Chỉnh sửa
                    </Button>
                  </div>
                </TableCell>

              </TableRow>

              <TableRow v-if="users?.length === 0">
                <TableCell :colspan="9" class="text-center py-10 text-gray-500">
                  Không tìm thấy người dùng nào
                </TableCell>
              </TableRow>
            </TableBody>
          </Table>
        </div>

        <PagePagination :currentPage="pagination['usersManagement'].currentPage"
          :totalPages="pagination['usersManagement'].totalPages" @previousPage="previousPage('usersManagement')"
          @nextPage="nextPage('usersManagement')" />

      </CardContent>
    </Card>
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