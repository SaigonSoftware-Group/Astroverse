<script setup>
import { ref } from 'vue';
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "../../components/ui/card";
import { Button } from "../../components/ui/button";
import { Input } from "../../components/ui/input";
import { Label } from "../../components/ui/label";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../../components/ui/tabs";
import { Separator } from "../../components/ui/separator";
import { Badge } from "../../components/ui/badge";
import { Avatar, AvatarImage, AvatarFallback } from "../../components/ui/avatar";
import { Switch } from "../../components/ui/switch";

import { 
  UserIcon, 
  LockClosedIcon,
  CreditCardIcon,
  BellIcon,
  EyeIcon,
  LanguageIcon,
  PencilIcon,
  CheckIcon,
  XMarkIcon,
  GlobeAltIcon,
} from '@heroicons/vue/24/outline';

// Import social media and other required icons from lucide-vue-next
import { 
  Save as SaveIcon,
  Facebook as FacebookIcon, 
  Twitter as TwitterIcon, 
  Instagram as InstagramIcon, 
  Link as LinkIcon,
  Image as ImageIcon, // Add the ImageIcon import
  Archive as ArchiveIcon, // Add any other icons used in the template
  Mail as MailIcon
} from 'lucide-vue-next';

// Import data from dedicated file
import { authorProfile, securityData, notificationPreferences } from '../../data/authorSettingsData';

// Reactive state initialized from imported data
const showEmail = ref(authorProfile.showEmail);
const showPhone = ref(authorProfile.showPhone);
const showSocial = ref(authorProfile.showSocial);
const profileImageUrl = ref(authorProfile.profileImageUrl);
const authorCoverImageUrl = ref(authorProfile.authorCoverImageUrl);
const fontSize = ref(authorProfile.fontSize);
const colorMode = ref(authorProfile.colorMode);
const layoutMode = ref(authorProfile.layoutMode);
</script>

<template>
  <div class="space-y-6">
    <div class="mb-6">
      <h1 class="text-2xl font-semibold">Cài Đặt Tài Khoản</h1>
      <p class="text-gray-500">Quản lý thông tin cá nhân và cài đặt tài khoản của bạn</p>
    </div>

    <Tabs default-value="profile" class="w-full">
      <TabsList class="mb-6 flex overflow-auto max-w-full pb-1">
        <TabsTrigger value="profile" class="flex items-center gap-1">
          <UserIcon class="h-4 w-4" />
          <span>Hồ sơ</span>
        </TabsTrigger>
        <TabsTrigger value="security" class="flex items-center gap-1">
          <LockClosedIcon class="h-4 w-4" />
          <span>Bảo mật</span>
        </TabsTrigger>
        <TabsTrigger value="payment" class="flex items-center gap-1">
          <CreditCardIcon class="h-4 w-4" />
          <span>Thanh toán</span>
        </TabsTrigger>
        <TabsTrigger value="notifications" class="flex items-center gap-1">
          <BellIcon class="h-4 w-4" />
          <span>Thông báo</span>
        </TabsTrigger>
        <TabsTrigger value="appearance" class="flex items-center gap-1">
          <EyeIcon class="h-4 w-4" />
          <span>Giao diện</span>
        </TabsTrigger>
        <TabsTrigger value="language" class="flex items-center gap-1">
          <LanguageIcon class="h-4 w-4" />
          <span>Ngôn ngữ</span>
        </TabsTrigger>
        <TabsTrigger value="author" class="flex items-center gap-1">
          <PencilIcon class="h-4 w-4" />
          <span>Tác giả</span>
        </TabsTrigger>
      </TabsList>

      <!-- Profile Tab -->
      <TabsContent value="profile">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <Card class="md:col-span-2">
            <CardHeader>
              <CardTitle>Thông Tin Cá Nhân</CardTitle>
              <CardDescription>
                Cập nhật thông tin cá nhân của bạn
              </CardDescription>
            </CardHeader>
            <CardContent class="space-y-4">
              <div class="space-y-4">
                <div class="flex justify-center">
                  <div class="relative">
                    <Avatar class="h-24 w-24">
                      <AvatarImage :src="profileImageUrl" />
                      <AvatarFallback>AN</AvatarFallback>
                    </Avatar>
                    <Button class="absolute -right-1 -bottom-1 h-8 w-8 rounded-full p-0">
                      <PencilIcon class="h-4 w-4" />
                    </Button>
                  </div>
                </div>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div class="space-y-2">
                  <Label for="fullName">Họ và tên</Label>
                  <Input id="fullName" :value="authorProfile.fullName" />
                </div>
                <div class="space-y-2">
                  <Label for="displayName">Tên hiển thị</Label>
                  <Input id="displayName" :value="authorProfile.displayName" />
                </div>
              </div>

              <div class="space-y-2">
                <Label for="email">Email</Label>
                <Input id="email" type="email" :value="authorProfile.email" />
              </div>

              <div class="space-y-2">
                <Label for="phone">Số điện thoại</Label>
                <Input id="phone" :value="authorProfile.phone" />
              </div>

              <div class="space-y-2">
                <Label for="bio">Giới thiệu</Label>
                <textarea
                  id="bio"
                  class="w-full min-h-[100px] rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2"
                >{{ authorProfile.bio }}</textarea>
              </div>
            </CardContent>
            <CardFooter>
              <Button class="ml-auto">
                <SaveIcon class="h-4 w-4 mr-1" />
                Lưu thay đổi
              </Button>
            </CardFooter>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Liên Kết Mạng Xã Hội</CardTitle>
            </CardHeader>
            <CardContent class="space-y-4">
              <div class="flex items-center justify-between">
                <div class="flex items-center">
                  <FacebookIcon class="h-5 w-5 text-blue-600 mr-2" />
                  <span>Facebook</span>
                </div>
                <Button variant="outline" size="sm">Kết nối</Button>
              </div>

              <div class="flex items-center justify-between">
                <div class="flex items-center">
                  <TwitterIcon class="h-5 w-5 text-blue-400 mr-2" />
                  <span>Twitter</span>
                </div>
                <Button variant="outline" size="sm" class="bg-green-50 text-green-600 border-green-200">
                  <CheckIcon class="h-4 w-4 mr-1" />
                  Đã kết nối
                </Button>
              </div>

              <div class="flex items-center justify-between">
                <div class="flex items-center">
                  <InstagramIcon class="h-5 w-5 text-pink-500 mr-2" />
                  <span>Instagram</span>
                </div>
                <Button variant="outline" size="sm">Kết nối</Button>
              </div>
            </CardContent>
          </Card>
        </div>
      </TabsContent>

      <!-- Security Tab -->
      <TabsContent value="security">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <Card class="md:col-span-2">
            <CardHeader>
              <CardTitle>Bảo Mật Tài Khoản</CardTitle>
              <CardDescription>
                Quản lý mật khẩu và bảo mật tài khoản của bạn
              </CardDescription>
            </CardHeader>
            <CardContent class="space-y-4">
              <div class="space-y-2">
                <Label for="currentPassword">Mật khẩu hiện tại</Label>
                <Input id="currentPassword" type="password" placeholder="************" />
              </div>
              
              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div class="space-y-2">
                  <Label for="newPassword">Mật khẩu mới</Label>
                  <Input id="newPassword" type="password" placeholder="************" />
                </div>
                <div class="space-y-2">
                  <Label for="confirmPassword">Xác nhận mật khẩu mới</Label>
                  <Input id="confirmPassword" type="password" placeholder="************" />
                </div>
              </div>
              
              <div class="bg-blue-50 p-3 rounded-md text-blue-800 text-sm">
                <p>Mật khẩu phải có ít nhất 8 ký tự, bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt.</p>
              </div>
            </CardContent>
            <CardFooter>
              <Button>Cập nhật mật khẩu</Button>
            </CardFooter>
          </Card>
          
          <div class="space-y-6">
            <Card>
              <CardHeader>
                <CardTitle>Xác Thực Hai Yếu Tố</CardTitle>
                <CardDescription>
                  Thêm một lớp bảo mật cho tài khoản của bạn
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div class="flex items-center justify-between">
                  <div>
                    <p class="font-medium">Trạng thái: 
                      <span :class="securityData.twoFactorEnabled ? 'text-green-600' : 'text-red-600'">
                        {{ securityData.twoFactorEnabled ? 'Đã kích hoạt' : 'Chưa kích hoạt' }}
                      </span>
                    </p>
                    <p class="text-sm text-gray-500 mt-1">Bảo vệ tài khoản của bạn bằng cách xác minh danh tính qua mã OTP.</p>
                  </div>
                  <Button :variant="securityData.twoFactorEnabled ? 'destructive' : 'default'" size="sm">
                    {{ securityData.twoFactorEnabled ? 'Vô hiệu hóa' : 'Kích hoạt' }}
                  </Button>
                </div>
              </CardContent>
            </Card>
            
            <Card>
              <CardHeader>
                <CardTitle>Đăng Nhập Gần Đây</CardTitle>
                <CardDescription>
                  Hoạt động đăng nhập gần đây vào tài khoản của bạn
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div class="space-y-3">
                  <div v-for="(session, index) in securityData.sessionActive" :key="index" class="flex justify-between items-center">
                    <div>
                      <p class="font-medium">{{ session.device }}</p>
                      <p class="text-sm text-gray-500">{{ session.location }} • {{ session.lastActive }}</p>
                    </div>
                    <Button v-if="index !== 0" variant="outline" size="sm" class="text-red-600 hover:text-red-700">
                      Đăng xuất
                    </Button>
                    <Badge v-else>Hiện tại</Badge>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>
        </div>
      </TabsContent>

      <!-- Author Tab -->  
      <TabsContent value="author">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <Card class="md:col-span-2">
            <CardHeader>
              <CardTitle>Thông Tin Tác Giả</CardTitle>
              <CardDescription>
                Cập nhật thông tin hiển thị cho độc giả
              </CardDescription>
            </CardHeader>
            <CardContent class="space-y-4">
              <div class="space-y-2">
                <Label for="penName">Bút danh</Label>
                <Input id="penName" :value="authorProfile.penName" />
              </div>

              <div class="space-y-2">
                <Label for="authorBio">Tiểu sử tác giả</Label>
                <textarea
                  id="authorBio"
                  class="w-full min-h-[150px] rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2"
                >{{ authorProfile.authorBio }}</textarea>
              </div>

              <div class="space-y-2">
                <Label for="website">Website</Label>
                <div class="flex">
                  <div class="flex items-center bg-gray-100 px-3 rounded-l-md border border-r-0 border-gray-300">
                    <GlobeAltIcon class="h-4 w-4 text-gray-500" />
                  </div>
                  <Input id="website" class="rounded-l-none" :value="authorProfile.website" />
                </div>
              </div>

              <Separator />

              <div>
                <h3 class="font-medium mb-2">Thể loại chính</h3>
                <div class="flex flex-wrap gap-2">
                  <Badge v-for="genre in authorProfile.genres" :key="genre">{{ genre }}</Badge>
                  <Button variant="outline" size="sm" class="h-6 text-xs">+ Thêm thể loại</Button>
                </div>
              </div>
            </CardContent>
            <CardFooter>
              <Button class="ml-auto">
                <SaveIcon class="h-4 w-4 mr-1" />
                Lưu thay đổi
              </Button>
            </CardFooter>
          </Card>

          <div class="space-y-6">
            <Card>
              <CardHeader>
                <CardTitle>Ảnh Bìa Tác Giả</CardTitle>
                <CardDescription>
                  Thêm ảnh bìa cho trang tác giả của bạn
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div class="mb-4 rounded-md overflow-hidden border">
                  <img
                    :src="authorCoverImageUrl"
                    alt="Author Cover"
                    class="w-full h-32 object-cover"
                  />
                </div>
                <Button class="w-full">
                  <ImageIcon class="h-4 w-4 mr-1" />
                  Thay đổi ảnh bìa
                </Button>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle>Hiển Thị Công Khai</CardTitle>
                <CardDescription>
                  Kiểm soát thông tin hiển thị cho độc giả
                </CardDescription>
              </CardHeader>
              <CardContent class="space-y-4">
                <div class="flex items-center justify-between">
                  <span>Hiển thị email</span>
                  <Switch v-model="showEmail" />
                </div>

                <div class="flex items-center justify-between">
                  <span>Hiển thị số điện thoại</span>
                  <Switch v-model="showPhone" />
                </div>

                <div class="flex items-center justify-between">
                  <span>Hiển thị mạng xã hội</span>
                  <Switch v-model="showSocial" />
                </div>
              </CardContent>
            </Card>
          </div>
        </div>
      </TabsContent>

      <!-- Appearance Tab -->
      <TabsContent value="appearance">
        <Card>
          <CardHeader>
            <CardTitle>Tùy Chỉnh Giao Diện</CardTitle>
            <CardDescription>
              Điều chỉnh giao diện phù hợp với bạn
            </CardDescription>
          </CardHeader>
          <CardContent class="space-y-6">
            <div>
              <div class="flex items-center justify-between mb-4">
                <h3 class="text-lg font-medium">Cỡ chữ</h3>
                <span class="text-sm text-gray-500">{{ fontSize }}px</span>
              </div>
              <div class="flex flex-col space-y-2">
                <input 
                  type="range" 
                  min="12" 
                  max="20" 
                  step="1" 
                  v-model="fontSize"
                  class="w-full h-2 bg-gray-200 rounded-lg appearance-none cursor-pointer"
                />
                <div class="flex justify-between text-sm text-gray-500">
                  <span>Nhỏ</span>
                  <span>Lớn</span>
                </div>
              </div>
            </div>

            <div>
              <h3 class="text-lg font-medium mb-4">Chế độ màu</h3>
              <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                <Card
                  :class="['border cursor-pointer', colorMode === 'light' ? 'border-blue-500 border-2' : '']"
                  @click="colorMode = 'light'"
                >
                  <CardContent class="p-4 flex flex-col items-center">
                    <div class="bg-white rounded-md border p-4 w-full h-24 mb-2"></div>
                    <span>Sáng</span>
                  </CardContent>
                </Card>

                <Card
                  :class="['border cursor-pointer', colorMode === 'dark' ? 'border-blue-500 border-2' : '']"
                  @click="colorMode = 'dark'"
                >
                  <CardContent class="p-4 flex flex-col items-center">
                    <div class="bg-gray-900 rounded-md border border-gray-700 p-4 w-full h-24 mb-2"></div>
                    <span>Tối</span>
                  </CardContent>
                </Card>
              </div>
            </div>

            <div>
              <div class="flex items-center justify-between mb-4">
                <h3 class="text-lg font-medium">Bố cục</h3>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <Card
                  :class="['border cursor-pointer', layoutMode === 'sidebar' ? 'border-blue-500 border-2' : '']"
                  @click="layoutMode = 'sidebar'"
                >
                  <CardContent class="p-4 flex flex-col items-center">
                    <div class="flex w-full h-24 mb-2 border rounded-md overflow-hidden">
                      <div class="w-1/5 bg-gray-100 border-r"></div>
                      <div class="w-4/5 bg-white"></div>
                    </div>
                    <span>Có thanh bên</span>
                  </CardContent>
                </Card>

                <Card
                  :class="['border cursor-pointer', layoutMode === 'full' ? 'border-blue-500 border-2' : '']"
                  @click="layoutMode = 'full'"
                >
                  <CardContent class="p-4 flex flex-col items-center">
                    <div class="flex w-full h-24 mb-2 border rounded-md overflow-hidden bg-white"></div>
                    <span>Toàn màn hình</span>
                  </CardContent>
                </Card>
              </div>
            </div>
          </CardContent>
          <CardFooter>
            <Button class="ml-auto">Áp dụng thay đổi</Button>
          </CardFooter>
        </Card>
      </TabsContent>

      <!-- Notifications Tab -->
      <TabsContent value="notifications">
        <Card>
          <CardHeader>
            <CardTitle>Cài Đặt Thông Báo</CardTitle>
            <CardDescription>
              Quản lý các thông báo bạn nhận được
            </CardDescription>
          </CardHeader>
          <CardContent>
            <div class="space-y-6">
              <div>
                <h3 class="text-lg font-medium mb-3">Thông báo qua email</h3>
                <div class="space-y-3">
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="font-medium">Bình luận mới</p>
                      <p class="text-sm text-gray-500">Nhận thông báo khi có bình luận mới về tác phẩm của bạn</p>
                    </div>
                    <Switch v-model="notificationPreferences.email.comments" />
                  </div>
                  
                  <Separator />
                  
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="font-medium">Lượt thích mới</p>
                      <p class="text-sm text-gray-500">Nhận thông báo khi có người thích tác phẩm của bạn</p>
                    </div>
                    <Switch v-model="notificationPreferences.email.likes" />
                  </div>
                  
                  <Separator />
                  
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="font-medium">Đánh giá mới</p>
                      <p class="text-sm text-gray-500">Nhận thông báo khi có đánh giá mới về tác phẩm của bạn</p>
                    </div>
                    <Switch v-model="notificationPreferences.email.ratings" />
                  </div>
                  
                  <Separator />
                  
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="font-medium">Thanh toán và giao dịch</p>
                      <p class="text-sm text-gray-500">Nhận thông báo về các giao dịch tài chính</p>
                    </div>
                    <Switch v-model="notificationPreferences.email.payments" />
                  </div>
                </div>
              </div>
              
              <Separator />
              
              <div>
                <h3 class="text-lg font-medium mb-3">Thông báo trong ứng dụng</h3>
                <div class="space-y-3">
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="font-medium">Nhắc nhở xuất bản</p>
                      <p class="text-sm text-gray-500">Nhận nhắc nhở khi lâu không cập nhật chương mới</p>
                    </div>
                    <Switch v-model="notificationPreferences.publicationReminders" />
                  </div>
                  
                  <Separator />
                  
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="font-medium">Phản hồi bình luận</p>
                      <p class="text-sm text-gray-500">Nhận thông báo khi có phản hồi cho bình luận của bạn</p>
                    </div>
                    <Switch v-model="notificationPreferences.commentReplies" />
                  </div>
                </div>
              </div>
              
              <Separator />
              
              <div>
                <h3 class="text-lg font-medium mb-3">Báo cáo thống kê</h3>
                <div class="space-y-3">
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="font-medium">Báo cáo hàng ngày</p>
                      <p class="text-sm text-gray-500">Nhận báo cáo tổng hợp hoạt động hàng ngày</p>
                    </div>
                    <Switch v-model="notificationPreferences.dailyReports" />
                  </div>
                  
                  <Separator />
                  
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="font-medium">Báo cáo hàng tuần</p>
                      <p class="text-sm text-gray-500">Nhận báo cáo tổng hợp hoạt động hàng tuần</p>
                    </div>
                    <Switch v-model="notificationPreferences.weeklyReports" />
                  </div>
                  
                  <Separator />
                  
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="font-medium">Báo cáo hàng tháng</p>
                      <p class="text-sm text-gray-500">Nhận báo cáo tổng hợp hoạt động hàng tháng</p>
                    </div>
                    <Switch v-model="notificationPreferences.monthlyReports" />
                  </div>
                </div>
              </div>
            </div>
          </CardContent>
          <CardFooter>
            <Button class="ml-auto">Lưu thay đổi</Button>
          </CardFooter>
        </Card>
      </TabsContent>
    </Tabs>
  </div>
</template>