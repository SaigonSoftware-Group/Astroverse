<script>
import { onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Card, CardContent } from '../../components/ui/card'
import { Button } from '../../components/ui/button'
import { Input } from '../../components/ui/input'
import { Label } from '../../components/ui/label'
import { RadioGroup, RadioGroupItem } from '../../components/ui/radio-group'
import { ArrowLeft, Save } from 'lucide-vue-next'
import { users } from '../../data/userData'
import { useToast } from '../../components/ui/toast'

import AccountMixin from '../../mixins/UserAccount/AccountMixin';
import DateFormatMixin from '../../mixins/DateFormatMixin';

export default {
  name: 'UserEditForm',
  mixins: [AccountMixin, DateFormatMixin],
  props: {
    accountId: {
      type: String,
      required: true
    }
  },
  components: {
    Card,
    CardContent,
    Button,
    Input,
    Label,
    RadioGroup,
    RadioGroupItem,
    ArrowLeft,
    Save
  },
  data() {
    return {
      formData: {
        accountId: this.accountId,
        username: '',
        alias: '',
        email: '',
        phone: '',
        birthDate: '',
        roleIdList: [],
        isPremium: 'Basic',
        status: 'ACTIVE',
      },
      route: useRoute(),
      router: useRouter(),
      toast: useToast().toast
    }
  },
  computed: {
    userId() {
      return this.route.params.id
    }
  },
  methods: {
    formatDateForInput(dateString) {
      if (!dateString) return ''
      const [day, month, year] = dateString.split('/')
      return `-${month}-${day}-${year}`
    },
    formatDateForOutput(dateString) {
      if (!dateString) return ''
      const date = new Date(dateString)
      return `${date.getDate().toString().padStart(2, '0')}/${(date.getMonth() + 1).toString().padStart(2, '0')}/${date.getFullYear()}`
    },

    async handleSubmit(e) {
      e.preventDefault() // prevent reload page, submiss from,...

      if (!this.formData.username || !this.formData.alias || !this.formData.email) {
        this.toast({
          title: 'Lỗi',
          description: 'Vui lòng điền đầy đủ thông tin bắt buộc',
          variant: 'destructive'
        })
        return
      }
      try {
        // const formattedDate = this.formatDateForOutput(this.formData.birthDate)

        this.formData.birthDate = this.formData.birthDate ? new Date(this.formData.birthDate) : null
        
        const payload = {
          ...this.formData,
          isPremium: this.formData.isPremium === 'Premium', // change to boolean
        }
        console.log('Form data:', payload);
        // Call the API to update the user information
        const response = await this.updateUserInfo(payload);

        this.toast({
          title: 'Thành công',
          description: 'Thông tin người dùng đã được cập nhật thành công',
          variant: 'default'
        })

        this.router.push(`/admin/UserManagement/${this.accountId}`)
      } catch (error) {
        this.toast({
          title: 'Lỗi',
          description: 'Không thể cập nhật thông tin người dùng. Vui lòng thử lại sau.',
          variant: 'destructive'
        })
      }
    },

    async getInformation() {
      const user = await this.fetchAccountById(this.accountId);

      if (user) {
        this.formData.username = user.username;
        this.formData.alias = user.alias;
        this.formData.email = user.email;
        this.formData.phone = user.phone;
        this.formData.birthDate = this.formatDateForInput(user.birthDate);
        this.formData.roleIdList = user.roleIdList;
        this.formData.isPremium = user.isPremium ? 'Premium' : 'Basic';
        this.formData.status = user.status;
      } else {
        this.toast({
          title: 'Lỗi',
          description: 'Không tìm thấy người dùng',
          variant: 'destructive'
        })
      }
    },
  },
  mounted() {
    console.log('EditUserPage mounted');
    this.getInformation();
  }
}
</script>

<template>
  <div class="space-y-6 animate-fadeIn">
    <div class="flex items-center gap-4">
      <Button variant="outline" size="icon" @click="router.push('/admin/UserManagement')">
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
                <Input id="username" name="username" placeholder="Nhập tên đăng nhập" v-model="formData.username"
                  required />
              </div>

              <div>
                <Label for="fullName">Họ và tên</Label>
                <Input id="fullName" name="fullName" placeholder="Nhập họ và tên" v-model="formData.alias"
                  required />
              </div>

              <div>
                <Label for="email">Email</Label>
                <Input id="email" name="email" type="email" placeholder="Nhập email" v-model="formData.email"
                  required />
              </div>

              <div>
                <Label for="phone">Số điện thoại</Label>
                <Input id="phone" name="phone" placeholder="Nhập số điện thoại" v-model="formData.phone" />
              </div>

              <div>
                <Label for="birthDate">Ngày sinh</Label>
                <Input id="birthDate" name="birthDate" type="date" v-model="formData.birthDate" />
              </div>
            </div>

            <div class="space-y-4">

              <div class="space-y-2">
                <Label>Vai trò</Label>
                <div class="flex flex-col gap-2">
                  <div class="flex items-center space-x-2">
                    <input type="checkbox" id="reader" value="ROL0002" v-model="formData.roleIdList"
                      class="h-4 w-4 rounded border-gray-300 text-blue-600" />
                    <Label for="reader">Người đọc</Label>
                  </div>
                  <div class="flex items-center space-x-2">
                    <input type="checkbox" id="author" value="ROL0003" v-model="formData.roleIdList"
                      class="h-4 w-4 rounded border-gray-300 text-blue-600" />
                    <Label for="author">Tác giả</Label>
                  </div>
                  <div class="flex items-center space-x-2">
                    <input type="checkbox" id="admin" value="ROL0001" v-model="formData.roleIdList"
                      class="h-4 w-4 rounded border-gray-300 text-blue-600" />
                    <Label for="admin">Admin</Label>
                  </div>
                </div>
              </div>

              <div class="space-y-2">
                <Label>Hạng thành viên</Label>
                <RadioGroup v-model="formData.isPremium" class="flex gap-4">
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
                <RadioGroup v-model="formData.status" class="flex gap-4">
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="ACTIVE" id="active" />
                    <Label for="active">Đã kích hoạt</Label>
                  </div>
                  <div class="flex items-center space-x-2">
                    <RadioGroupItem value="DEACTIVE" id="locked" />
                    <Label for="locked">Khoá tài khoản</Label>
                  </div>
                </RadioGroup>
              </div>

              <!-- <div class="flex items-center space-x-2 mt-4">
                <input type="checkbox" id="isVerified" v-model="formData.isVerified"
                  class="h-4 w-4 rounded border-gray-300 text-blue-600" />
                <Label for="isVerified">Đã xác thực tài khoản</Label>
              </div> -->
            </div>
          </div>

          <div class="flex justify-end gap-4">
            <Button type="button" variant="outline" @click="router.push(`/admin/UserManagement/${accountId}`)">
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
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}
</style>