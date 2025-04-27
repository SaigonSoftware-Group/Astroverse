<script>
import { ref, computed, defineAsyncComponent } from 'vue'
import { Search, Eye } from 'lucide-vue-next'
import {
  Table, TableBody, TableCell, TableHead, TableHeader, TableRow
} from '../../components/ui/table'
import {
  Card, CardContent, CardHeader, CardTitle
} from '../../components/ui/card'
import { Input } from '../../components/ui/input'
import { Button } from '../../components/ui/button'
import {
  Pagination, PaginationContent, PaginationItem, PaginationLink, PaginationNext, PaginationPrevious
} from '../../components/ui/pagination'
import { transactionData } from '../../data/transactionData'
import { useToast } from '../../components/ui/toast'
import {
  Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogClose
} from '../../components/ui/dialog'

import PaginationBeMixin from '../../mixins/PaginationBeMixin'
import PagePagination from '../../components/PagePagination.vue'
import DateFormatMixin from '../../mixins/DateFormatMixin'
import AccountMixin from '../../mixins/UserAccount/AccountMixin'

const TransactionStatusBadge = defineAsyncComponent(() =>
  import('../../components/transactions/TransactionStatusBadge.vue')
)

export default {
  name: 'TransactionPage',
  mixins: [PaginationBeMixin, DateFormatMixin, AccountMixin],
  components: {
    Table, TableBody, TableCell, TableHead, TableHeader, TableRow,
    Card, CardContent, CardHeader, CardTitle,
    Input, Button,
    Pagination, PaginationContent, PaginationItem, PaginationLink, PaginationNext, PaginationPrevious,
    Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogClose,
    Search, Eye,
    TransactionStatusBadge,
    PagePagination,
  },
  data() {
    return {
      isUserSearch: false,
      searchQuery: '',

      selectedTransaction: null,
      openDialog: false,

      transactionData: [],
      userCache: {}, // Cache for user data to avoid multiple API calls
    }
  },
  computed: {
    startIndex() {
      const currentPage = this.pagination.transactionManagement.currentPage;
      const numberOfItems = this.pagination.transactionManagement.numberOfItems;
      return (currentPage - 1) * numberOfItems;
    }
  },
  methods: {
    handleViewTransaction(transaction) {
      this.selectedTransaction = transaction
      this.openDialog = true
    },
    setOpenDialog(value) {
      this.openDialog = value
    },
    showToast(message, type = 'success') {
      const { toast } = useToast()
      toast({
        title: type === 'error' ? 'Lỗi' : 'Thông báo',
        description: message,
        variant: type,
      })
    },

    async getUsername(userId) {
      if (this.userCache[userId]) {
        return this.userCache[userId].username
      }
      try {
        const res = await this.fetchAccountById(userId);
        const username = res.username;

        this.userCache[userId] = username; // Cache the user data
      } catch (error) {
        console.error('Error fetching user data:', error)
        this.showToast('Lỗi khi lấy thông tin người dùng', 'error')
      }
    },

    async searchByKeyword(keyword) {
      if (keyword !== '') {
        this.isUserSearch = true;
      } else {
        this.isUserSearch = false;
      }
      if (this.isUserSearch) {
        this.fetchTransByKeyWord(keyword);
        this.pagination.transactionManagement = this.pagination.searchTrans;
        this.pagination.transactionManagement.numberOfItems = 10;
      } else {
        await this.fetchTransactionData();
        this.transactionData = this.pagination.transactionManagement.items;
      }
    },

  },

  watch: {
    searchQuery: async function (newValue) {
      if (newValue === '') {
        console.log("Keyword is null!!!!")
        await this.fetchTransactionData();
        this.transactionData = this.pagination.transactionManagement.items;
        
      }
    },
    'pagination.transactionManagement.currentPage': async function (newPage, oldPage) {
      console.log("Page changed from", oldPage, "to", newPage);
      await this.fetchTransactionData();
      this.transactionData = this.pagination.transactionManagement.items;
      const userIds = [...new Set(this.transactionData.map(t => t.userId))];
      for (const userId of userIds) {
        await this.getUsername(userId);
      }
    }
  },

  async mounted() {
    // Fetch transaction data from API or other source if needed
    await this.fetchTransactionData();
    this.transactionData = this.pagination.transactionManagement.items;

    // Fetch user data for each transaction
    const userIds = [...new Set(this.transactionData.map(t => t.userId))];
    for (const userId of userIds) {
      await this.getUsername(userId);
    }
  }
}
</script>

<template>
  <div class="space-y-6 animate-fadeIn">
    <div>
      <h1 class="text-3xl font-bold tracking-tight">Quản lý Giao Dịch</h1>
      <p class="text-muted-foreground">Số giao dịch đã thực hiện: {{ transactionData.length }}</p>
    </div>

    <Card>
      <CardHeader>
        <div class="flex flex-col sm:flex-row sm:items-center justify-between space-y-2 sm:space-y-0">
          <CardTitle>DANH SÁCH CÁC GIAO DỊCH</CardTitle>
          <div class="relative w-full sm:w-64">
            <Search class="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
            <Input placeholder="Tìm kiếm giao dịch..." class="pl-8" v-model="searchQuery"
              @keydown.enter="searchByKeyword(searchQuery)" />
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <div class="rounded-md border overflow-hidden">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead class="w-16">STT</TableHead>
                <TableHead>Mã GD</TableHead>
                <TableHead>Username</TableHead>
                <TableHead>Loại Giao Dịch</TableHead>
                <TableHead>Số Tiền</TableHead>
                <TableHead>Đơn Vị</TableHead>
                <TableHead>Phương Thức</TableHead>
                <TableHead>Trạng Thái</TableHead>
                <TableHead>Ngày Thực Hiện</TableHead>
                <TableHead class="text-right">Thao Tác</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              <TableRow v-for="(transaction, index) in transactionData" :key="transaction.transactionId"
                class="hover:bg-muted/50">
                <TableCell>{{ startIndex + index + 1 }}</TableCell>
                <TableCell class="font-medium">{{ transaction.transactionId }}</TableCell>
                <TableCell>
                  <span v-if="userCache[transaction.userId]">
                    {{ userCache[transaction.userId] }}
                  </span>
                  <span v-else>
                    Đang tải...
                  </span>
                </TableCell>
                <TableCell>{{ transaction.transactionType }}</TableCell>
                <TableCell>{{ transaction.amount.toLocaleString() }}</TableCell>
                <TableCell>{{ transaction.transactionType === 'TRANSFER' ? 'SAO' : 'VND' }}</TableCell>
                <TableCell>{{ transaction.paymentMethod }}</TableCell>
                <TableCell class="whitespace-nowrap">
                  <TransactionStatusBadge :status="transaction.status" />
                </TableCell>
                <TableCell>{{ formatedDate(transaction.createAt) }}</TableCell>
                <TableCell class="text-right">
                  <Button size="icon" variant="outline" @click="handleViewTransaction(transaction)" class="h-8 w-8">
                    <Eye :size="16" />
                    <!-- <Eye class="h-4 w-4" /> -->
                  </Button>
                </TableCell>
              </TableRow>

              <TableRow v-if="transactionData.length === 0">
                <TableCell :colspan="10" class="text-center py-10 text-gray-500">
                  Không tìm thấy giao dịch nào
                </TableCell>
              </TableRow>
            </TableBody>
          </Table>
        </div>

        <PagePagination :currentPage="pagination['transactionManagement'].currentPage"
          :totalPages="pagination['transactionManagement'].totalPages"
          @previousPage="previousPage('transactionManagement')" @nextPage="nextPage('transactionManagement')"
          @goToPage="goToPage('transactionManagement', $event)" />

      </CardContent>
    </Card>

    <!-- Dialog for transaction details -->
    <Dialog :open="openDialog" @update:open="setOpenDialog">
      <DialogContent class="max-w-3xl">
        <DialogHeader>
          <DialogTitle>Chi tiết giao dịch: {{ selectedTransaction?.transactionId }}</DialogTitle>
          <DialogDescription>
            Thực hiện vào: {{ formatedDate(selectedTransaction?.createAt) }}
          </DialogDescription>
        </DialogHeader>

        <div v-if="selectedTransaction" class="space-y-4 mt-2">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <p class="text-sm font-medium text-gray-500">Loại giao dịch</p>
              <p class="text-base">{{ selectedTransaction.transactionType }}</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Người dùng</p>
              <p v-if="userCache[selectedTransaction.userId]" class="text-base">
                {{ userCache[selectedTransaction.userId] }}
              </p>
              <p v-else class="text-base">Đang tải...</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Số tiền</p>
              <p class="text-base">{{ selectedTransaction.amount.toLocaleString() }} {{ selectedTransaction.currency }}
              </p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Phương thức</p>
              <p class="text-base">{{ selectedTransaction.paymentMethod }}</p>
            </div>
            <div>
              <p class="text-sm font-medium text-gray-500">Trạng thái</p>
              <TransactionStatusBadge :status="selectedTransaction.status" />
            </div>
          </div>

          <div>
            <p class="text-sm font-medium text-gray-500">Nội dung giao dịch</p>
            <p class="text-base p-3 bg-gray-50 rounded-md mt-1">
              Nội dung chi tiết của giao dịch sẽ được hiển thị ở đây. Hiện tại thông tin này chưa có trong dữ liệu mẫu.
            </p>
          </div>
        </div>

        <div class="mt-6 flex justify-end gap-2">
          <DialogClose as-child>
            <Button variant="outline">Đóng</Button>
          </DialogClose>
        </div>
      </DialogContent>
    </Dialog>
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