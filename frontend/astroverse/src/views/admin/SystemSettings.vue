<script setup lang="ts">
import { ref } from 'vue';
import { 
  Card, 
  CardContent, 
  CardDescription, 
  CardFooter, 
  CardHeader, 
  CardTitle 
} from '../../components/ui/card';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { Label } from '../../components/ui/label';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../../components/ui/tabs';
import { Switch } from '../../components/ui/switch';
import { Separator } from '../../components/ui/separator';
import { Badge } from '../../components/ui/badge';
import { 
  Save, 
  Settings, 
  Shield, 
  Database, 
  Mail, 
  Bell, 
  Globe, 
  CloudUpload,
  CreditCard,
  Users,
  FileCog,
  ScrollText
} from 'lucide-vue-next';
import { 
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue 
} from '../../components/ui/select';
import { useToast } from '../../components/ui/toast';

// Get toast
const toast = useToast();

// General settings
const siteName = ref("AstroVerse");
const siteDescription = ref("Nền tảng đọc truyện chữ số 1 Việt Nam");
const contactEmail = ref("admin@astrove.com");
const maxUploadSize = ref("10");

// Email settings
const emailProvider = ref("smtp");
const smtpHost = ref("smtp.gmail.com");
const smtpPort = ref("587");
const smtpUsername = ref("notifications@astrove.com");
const smtpPassword = ref("********");

// Notification settings
const emailNotifications = ref(true);
const newStoryNotification = ref(true);
const newReportNotification = ref(true);
const systemUpdatesNotification = ref(true);

// Security settings
const twoFactorAuth = ref(false);
const passwordPolicy = ref("medium");
const sessionTimeout = ref("60");
const ipRestriction = ref(false);

// API settings
const apiRateLimit = ref("1000");
const enablePublicApi = ref(true);
const requireApiKey = ref(true);

// Event handlers
const handleSaveSettings = () => {
  // In a real app, this would save to backend
  toast.toast({
    title: "Thành công",
    description: "Cài đặt đã được lưu thành công!",
  });
};

const handleResetSettings = () => {
  // In a real app, this would reset to defaults
  toast.toast({
    title: "Thông báo",
    description: "Đã đặt lại về cài đặt mặc định",
  });
};
</script>

<template>
  <div class="flex flex-col space-y-6 animate-fadeIn">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold">Cài đặt hệ thống</h1>
        <p class="text-muted-foreground mt-1">
          Quản lý cấu hình và cài đặt cho hệ thống AstroVerse
        </p>
      </div>
      <div class="flex space-x-2">
        <Button variant="outline" @click="handleResetSettings">
          Đặt lại mặc định
        </Button>
        <Button @click="handleSaveSettings">
          <Save class="h-4 w-4 mr-2" />
          Lưu cài đặt
        </Button>
      </div>
    </div>

    <Tabs default-value="general" class="w-full">
      <TabsList class="mb-4 flex flex-wrap">
        <TabsTrigger value="general" class="flex items-center">
          <Settings class="h-4 w-4 mr-2" />
          <span>Chung</span>
        </TabsTrigger>
        <TabsTrigger value="email" class="flex items-center">
          <Mail class="h-4 w-4 mr-2" />
          <span>Email</span>
        </TabsTrigger>
        <TabsTrigger value="notifications" class="flex items-center">
          <Bell class="h-4 w-4 mr-2" />
          <span>Thông báo</span>
        </TabsTrigger>
        <TabsTrigger value="security" class="flex items-center">
          <Shield class="h-4 w-4 mr-2" />
          <span>Bảo mật</span>
        </TabsTrigger>
        <TabsTrigger value="api" class="flex items-center">
          <Database class="h-4 w-4 mr-2" />
          <span>API</span>
        </TabsTrigger>
        <TabsTrigger value="content" class="flex items-center">
          <ScrollText class="h-4 w-4 mr-2" />
          <span>Nội dung</span>
        </TabsTrigger>
        <TabsTrigger value="payment" class="flex items-center">
          <CreditCard class="h-4 w-4 mr-2" />
          <span>Thanh toán</span>
        </TabsTrigger>
      </TabsList>

      <!-- General Settings Tab -->
      <TabsContent value="general">
        <Card>
          <CardHeader>
            <CardTitle>Cài đặt chung</CardTitle>
            <CardDescription>
              Cấu hình cài đặt cơ bản cho nền tảng AstroVerse
            </CardDescription>
          </CardHeader>
          <CardContent class="space-y-6">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div class="space-y-2">
                <Label for="site-name">Tên trang web</Label>
                <Input
                  id="site-name"
                  v-model="siteName"
                />
                <p class="text-xs text-muted-foreground">
                  Tên hiển thị của nền tảng
                </p>
              </div>

              <div class="space-y-2">
                <Label for="site-description">Mô tả trang web</Label>
                <Input
                  id="site-description"
                  v-model="siteDescription"
                />
                <p class="text-xs text-muted-foreground">
                  Mô tả ngắn gọn về nền tảng
                </p>
              </div>

              <div class="space-y-2">
                <Label for="contact-email">Email liên hệ</Label>
                <Input
                  id="contact-email"
                  type="email"
                  v-model="contactEmail"
                />
                <p class="text-xs text-muted-foreground">
                  Email hiển thị cho người dùng khi cần liên hệ
                </p>
              </div>

              <div class="space-y-2">
                <Label for="site-language">Ngôn ngữ mặc định</Label>
                <Select :model-value="'vi'">
                  <SelectTrigger id="site-language">
                    <SelectValue placeholder="Chọn ngôn ngữ" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="vi">Tiếng Việt</SelectItem>
                    <SelectItem value="en">English</SelectItem>
                  </SelectContent>
                </Select>
                <p class="text-xs text-muted-foreground">
                  Ngôn ngữ mặc định của hệ thống
                </p>
              </div>
            </div>

            <Separator />

            <div class="space-y-4">
              <h3 class="text-lg font-medium">Cài đặt tệp tin</h3>
              
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div class="space-y-2">
                  <Label for="max-upload-size">Kích thước tải lên tối đa (MB)</Label>
                  <Input
                    id="max-upload-size"
                    type="number"
                    v-model="maxUploadSize"
                  />
                  <p class="text-xs text-muted-foreground">
                    Giới hạn kích thước tệp tin tải lên (MB)
                  </p>
                </div>

                <div class="space-y-2">
                  <Label for="allowed-file-types">Loại tệp tin cho phép</Label>
                  <Select default-value="standard">
                    <SelectTrigger id="allowed-file-types">
                      <SelectValue placeholder="Chọn loại tệp tin" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="standard">Standard (JPG, PNG, PDF)</SelectItem>
                      <SelectItem value="extended">Extended (JPG, PNG, PDF, GIF, SVG)</SelectItem>
                      <SelectItem value="all">All Media Types</SelectItem>
                    </SelectContent>
                  </Select>
                  <p class="text-xs text-muted-foreground">
                    Các định dạng tệp tin được phép tải lên
                  </p>
                </div>
              </div>

              <div class="flex items-center space-x-2">
                <Switch id="optimize-images" :checked="true" />
                <Label for="optimize-images" class="cursor-pointer">
                  Tự động tối ưu hóa hình ảnh khi tải lên
                </Label>
              </div>
            </div>

            <Separator />

            <div class="space-y-4">
              <h3 class="text-lg font-medium">Thông tin hệ thống</h3>
              
              <div class="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
                <div class="bg-gray-50 p-3 rounded-md">
                  <p class="font-medium">Phiên bản hệ thống</p>
                  <p class="text-muted-foreground">v2.5.1 <Badge variant="secondary" class="ml-2">Latest</Badge></p>
                </div>
                <div class="bg-gray-50 p-3 rounded-md">
                  <p class="font-medium">Ngày cập nhật cuối</p>
                  <p class="text-muted-foreground">15/08/2023 22:45:10</p>
                </div>
                <div class="bg-gray-50 p-3 rounded-md">
                  <p class="font-medium">Tình trạng máy chủ</p>
                  <p class="text-green-600">Hoạt động bình thường</p>
                </div>
                <div class="bg-gray-50 p-3 rounded-md">
                  <p class="font-medium">Tài nguyên hệ thống</p>
                  <p class="text-muted-foreground">CPU: 23% | RAM: 3.2GB/8GB | Disk: 58%</p>
                </div>
              </div>
            </div>
          </CardContent>
          <CardFooter class="border-t px-6 py-4">
            <div class="flex justify-between w-full">
              <Button variant="outline" @click="handleResetSettings">
                Đặt lại mặc định
              </Button>
              <Button @click="handleSaveSettings">
                <Save class="h-4 w-4 mr-2" />
                Lưu cài đặt
              </Button>
            </div>
          </CardFooter>
        </Card>
      </TabsContent>

      <!-- Email Settings Tab -->
      <TabsContent value="email">
        <Card>
          <CardHeader>
            <CardTitle>Cài đặt Email</CardTitle>
            <CardDescription>
              Cấu hình dịch vụ email để gửi thông báo và thông tin tới người dùng
            </CardDescription>
          </CardHeader>
          <CardContent class="space-y-6">
            <div class="space-y-2">
              <Label for="email-provider">Nhà cung cấp dịch vụ email</Label>
              <Select
                v-model="emailProvider"
              >
                <SelectTrigger id="email-provider">
                  <SelectValue placeholder="Chọn nhà cung cấp" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="smtp">SMTP Server</SelectItem>
                  <SelectItem value="sendgrid">SendGrid</SelectItem>
                  <SelectItem value="mailchimp">Mailchimp</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <div v-if="emailProvider === 'smtp'" class="space-y-4">
              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div class="space-y-2">
                  <Label for="smtp-host">SMTP Host</Label>
                  <Input
                    id="smtp-host"
                    v-model="smtpHost"
                  />
                </div>
                <div class="space-y-2">
                  <Label for="smtp-port">SMTP Port</Label>
                  <Input
                    id="smtp-port"
                    v-model="smtpPort"
                  />
                </div>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div class="space-y-2">
                  <Label for="smtp-username">SMTP Username</Label>
                  <Input
                    id="smtp-username"
                    v-model="smtpUsername"
                  />
                </div>
                <div class="space-y-2">
                  <Label for="smtp-password">SMTP Password</Label>
                  <Input
                    id="smtp-password"
                    type="password"
                    v-model="smtpPassword"
                  />
                </div>
              </div>

              <div class="flex items-center space-x-2">
                <Switch id="smtp-ssl" :checked="true" />
                <Label for="smtp-ssl" class="cursor-pointer">Sử dụng SSL/TLS</Label>
              </div>
            </div>

            <Separator />

            <div class="space-y-4">
              <h3 class="text-lg font-medium">Mẫu email</h3>
              
              <div class="space-y-2">
                <Label for="email-template">Mẫu email mặc định</Label>
                <Select default-value="default">
                  <SelectTrigger id="email-template">
                    <SelectValue placeholder="Chọn mẫu email" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="default">Mặc định</SelectItem>
                    <SelectItem value="modern">Hiện đại</SelectItem>
                    <SelectItem value="minimal">Tối giản</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <div class="space-y-2">
                <Label for="email-footer">Chân trang email</Label>
                <Input
                  id="email-footer"
                  placeholder="© 2023 AstroVerse - Nền tảng đọc truyện chữ số 1 Việt Nam"
                />
                <p class="text-xs text-muted-foreground">
                  Văn bản xuất hiện ở cuối tất cả các email
                </p>
              </div>

              <div class="flex items-center space-x-2">
                <Button variant="outline" class="flex items-center">
                  <Mail class="h-4 w-4 mr-2" />
                  Gửi email thử nghiệm
                </Button>
              </div>
            </div>
          </CardContent>
          <CardFooter class="border-t px-6 py-4">
            <div class="flex justify-between w-full">
              <Button variant="outline" @click="handleResetSettings">
                Đặt lại mặc định
              </Button>
              <Button @click="handleSaveSettings">
                <Save class="h-4 w-4 mr-2" />
                Lưu cài đặt
              </Button>
            </div>
          </CardFooter>
        </Card>
      </TabsContent>

      <!-- Notifications Settings Tab -->
      <TabsContent value="notifications">
        <Card>
        <CardHeader>
            <CardTitle>Cài đặt thông báo</CardTitle>
            <CardDescription>
            Quản lý thông báo hệ thống và cảnh báo
            </CardDescription>
        </CardHeader>
        <CardContent class="space-y-6">
            <div class="space-y-4">
            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Thông báo qua email</h3>
                <p class="text-sm text-muted-foreground">
                    Gửi thông báo qua email tới người dùng và quản trị viên
                </p>
                </div>
                <Switch 
                :checked="emailNotifications"
                @update:checked="emailNotifications = $event"
                />
            </div>

            <Separator />

            <div class="space-y-4">
                <h3 class="text-lg font-medium">Thông báo dành cho quản trị viên</h3>
                
                <div class="space-y-3">
                <div class="flex items-center justify-between">
                    <Label for="new-story-notif" class="cursor-pointer flex-1">
                    <span class="font-medium">Truyện mới được tải lên</span>
                    <p class="text-sm text-muted-foreground">
                        Thông báo khi có truyện mới được tải lên hệ thống
                    </p>
                    </Label>
                    <Switch 
                    id="new-story-notif"
                    :checked="newStoryNotification"
                    @update:checked="newStoryNotification = $event"
                    :disabled="!emailNotifications"
                    />
                </div>

                <div class="flex items-center justify-between">
                    <Label for="new-report-notif" class="cursor-pointer flex-1">
                    <span class="font-medium">Báo cáo vi phạm mới</span>
                    <p class="text-sm text-muted-foreground">
                        Thông báo khi có báo cáo vi phạm mới từ người dùng
                    </p>
                    </Label>
                    <Switch 
                    id="new-report-notif"
                    :checked="newReportNotification"
                    @update:checked="newReportNotification = $event"
                    :disabled="!emailNotifications"
                    />
                </div>

                <div class="flex items-center justify-between">
                    <Label for="system-updates-notif" class="cursor-pointer flex-1">
                    <span class="font-medium">Cập nhật hệ thống</span>
                    <p class="text-sm text-muted-foreground">
                        Thông báo về các cập nhật và bảo trì hệ thống
                    </p>
                    </Label>
                    <Switch 
                    id="system-updates-notif"
                    :checked="systemUpdatesNotification"
                    @update:checked="systemUpdatesNotification = $event"
                    :disabled="!emailNotifications"
                    />
                </div>
                </div>
            </div>

            <Separator />

            <div class="space-y-4">
                <h3 class="text-lg font-medium">Cài đặt thông báo trang web</h3>
                
                <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div class="space-y-2">
                    <Label for="notif-duration">Thời gian hiển thị (giây)</Label>
                    <Select default-value="5">
                    <SelectTrigger id="notif-duration">
                        <SelectValue placeholder="Chọn thời gian" />
                    </SelectTrigger>
                    <SelectContent>
                        <SelectItem value="3">3 giây</SelectItem>
                        <SelectItem value="5">5 giây</SelectItem>
                        <SelectItem value="7">7 giây</SelectItem>
                        <SelectItem value="10">10 giây</SelectItem>
                    </SelectContent>
                    </Select>
                </div>

                <div class="space-y-2">
                    <Label for="notif-position">Vị trí hiển thị</Label>
                    <Select default-value="top-right">
                    <SelectTrigger id="notif-position">
                        <SelectValue placeholder="Chọn vị trí" />
                    </SelectTrigger>
                    <SelectContent>
                        <SelectItem value="top-right">Góc trên bên phải</SelectItem>
                        <SelectItem value="top-left">Góc trên bên trái</SelectItem>
                        <SelectItem value="bottom-right">Góc dưới bên phải</SelectItem>
                        <SelectItem value="bottom-left">Góc dưới bên trái</SelectItem>
                    </SelectContent>
                    </Select>
                </div>
                </div>

                <div class="flex items-center space-x-2">
                <Switch id="sound-notification" :checked="true" />
                <Label for="sound-notification" class="cursor-pointer">
                    Âm thanh thông báo
                </Label>
                </div>
            </div>
            </div>
        </CardContent>
        <CardFooter class="border-t px-6 py-4">
            <div class="flex justify-between w-full">
            <Button variant="outline" @click="handleResetSettings">
                Đặt lại mặc định
            </Button>
            <Button @click="handleSaveSettings">
                <Save class="h-4 w-4 mr-2" />
                Lưu cài đặt
            </Button>
            </div>
        </CardFooter>
        </Card>
        </TabsContent>

        <!-- Security Settings Tab -->
        <TabsContent value="security">
        <Card>
        <CardHeader>
            <CardTitle>Cài đặt bảo mật</CardTitle>
            <CardDescription>
            Cấu hình các thiết lập bảo mật cho hệ thống
            </CardDescription>
        </CardHeader>
        <CardContent class="space-y-6">
            <div class="space-y-4">
            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Xác thực hai yếu tố (2FA)</h3>
                <p class="text-sm text-muted-foreground">
                    Yêu cầu mã xác thực bổ sung khi đăng nhập
                </p>
                </div>
                <Switch 
                :checked="twoFactorAuth"
                @update:checked="twoFactorAuth = $event"
                />
            </div>

            <div class="space-y-2 pt-2">
                <Label for="password-policy">Chính sách mật khẩu</Label>
                <Select
                v-model="passwordPolicy"
                >
                <SelectTrigger id="password-policy">
                    <SelectValue placeholder="Chọn chính sách" />
                </SelectTrigger>
                <SelectContent>
                    <SelectItem value="low">Cơ bản (ít nhất 6 ký tự)</SelectItem>
                    <SelectItem value="medium">Trung bình (ít nhất 8 ký tự, chữ và số)</SelectItem>
                    <SelectItem value="high">Cao (ít nhất 10 ký tự, chữ, số và ký tự đặc biệt)</SelectItem>
                </SelectContent>
                </Select>
            </div>

            <div class="space-y-2">
                <Label for="session-timeout">Thời gian hết hạn phiên (phút)</Label>
                <Input
                id="session-timeout"
                type="number"
                v-model="sessionTimeout"
                />
                <p class="text-xs text-muted-foreground">
                Thời gian không hoạt động trước khi phiên hết hạn
                </p>
            </div>

            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Hạn chế IP</h3>
                <p class="text-sm text-muted-foreground">
                    Chỉ cho phép truy cập từ danh sách IP đã được phê duyệt
                </p>
                </div>
                <Switch 
                :checked="ipRestriction"
                @update:checked="ipRestriction = $event"
                />
            </div>

            <div v-if="ipRestriction" class="space-y-2 pt-2">
                <Label for="allowed-ips">IP được phép</Label>
                <Input
                id="allowed-ips"
                placeholder="192.168.1.1, 10.0.0.1"
                value="192.168.1.1, 10.0.0.1"
                />
                <p class="text-xs text-muted-foreground">
                Danh sách các địa chỉ IP được phép truy cập, phân cách bằng dấu phẩy
                </p>
            </div>

            <Separator />

            <div class="space-y-2">
                <h3 class="text-lg font-medium">Ghi nhật ký bảo mật</h3>
                
                <div class="flex items-center space-x-2">
                <Switch id="login-attempts" :checked="true" />
                <Label for="login-attempts" class="cursor-pointer">
                    Ghi lại các lần đăng nhập thất bại
                </Label>
                </div>
                
                <div class="flex items-center space-x-2">
                <Switch id="user-activities" :checked="true" />
                <Label for="user-activities" class="cursor-pointer">
                    Ghi lại hoạt động của quản trị viên
                </Label>
                </div>

                <div class="flex items-center space-x-2 mt-4">
                <Button variant="secondary" class="flex items-center">
                    <Shield class="h-4 w-4 mr-2" />
                    Xem nhật ký bảo mật
                </Button>
                </div>
            </div>
            </div>
        </CardContent>
        <CardFooter class="border-t px-6 py-4">
            <div class="flex justify-between w-full">
            <Button variant="outline" @click="handleResetSettings">
                Đặt lại mặc định
            </Button>
            <Button @click="handleSaveSettings">
                <Save class="h-4 w-4 mr-2" />
                Lưu cài đặt
            </Button>
            </div>
        </CardFooter>
        </Card>
        </TabsContent>

        <!-- API Settings Tab -->
        <TabsContent value="api">
        <Card>
        <CardHeader>
            <CardTitle>Cài đặt API</CardTitle>
            <CardDescription>
            Quản lý cấu hình API và giới hạn truy cập
            </CardDescription>
        </CardHeader>
        <CardContent class="space-y-6">
            <div class="space-y-4">
            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Cho phép API công khai</h3>
                <p class="text-sm text-muted-foreground">
                    Bật/tắt khả năng truy cập API công khai
                </p>
                </div>
                <Switch 
                :checked="enablePublicApi"
                @update:checked="enablePublicApi = $event"
                />
            </div>

            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Yêu cầu API Key</h3>
                <p class="text-sm text-muted-foreground">
                    Yêu cầu khóa API cho tất cả các yêu cầu API
                </p>
                </div>
                <Switch 
                :checked="requireApiKey"
                @update:checked="requireApiKey = $event"
                :disabled="!enablePublicApi"
                />
            </div>

            <div class="space-y-2 pt-2">
                <Label for="api-rate-limit">Giới hạn tỷ lệ API (yêu cầu/ngày)</Label>
                <Input
                id="api-rate-limit"
                type="number"
                v-model="apiRateLimit"
                :disabled="!enablePublicApi"
                />
                <p class="text-xs text-muted-foreground">
                Số lượng yêu cầu API tối đa cho mỗi khóa API mỗi ngày
                </p>
            </div>

            <Separator />

            <div class="space-y-4">
                <h3 class="text-lg font-medium">Quản lý khóa API</h3>
                
                <div class="bg-gray-50 p-4 rounded-md">
                <div class="flex justify-between items-center">
                    <div>
                    <h4 class="font-medium">Khóa API mặc định</h4>
                    <p class="text-sm text-muted-foreground">
                        Được tạo: 01/06/2023
                    </p>
                    </div>
                    <div class="flex space-x-2">
                    <Button variant="outline" size="sm">
                        Xem khóa
                    </Button>
                    <Button variant="outline" size="sm">
                        Tái tạo
                    </Button>
                    </div>
                </div>
                <div class="mt-2">
                    <p class="text-sm">
                    <span class="font-medium">Trạng thái:</span>
                    <Badge variant="default" class="bg-green-500">Kích hoạt</Badge>
                    </p>
                    <p class="text-sm mt-1">
                    <span class="font-medium">Sử dụng hôm nay:</span> 243/1000 yêu cầu
                    </p>
                </div>
                </div>

                <div class="flex items-center space-x-2">
                <Button class="flex items-center">
                    <Database class="h-4 w-4 mr-2" />
                    Tạo khóa API mới
                </Button>
                </div>
            </div>

            <Separator />

            <div class="space-y-2">
                <h3 class="text-lg font-medium">Tài liệu API</h3>
                <p class="text-sm text-muted-foreground">
                Cung cấp cho nhà phát triển thông tin về cách sử dụng API của bạn
                </p>
                
                <div class="flex items-center space-x-2 mt-4">
                <Button variant="outline" class="flex items-center">
                    <Globe class="h-4 w-4 mr-2" />
                    Xem tài liệu API
                </Button>
                </div>
            </div>
            </div>
        </CardContent>
        <CardFooter class="border-t px-6 py-4">
            <div class="flex justify-between w-full">
            <Button variant="outline" @click="handleResetSettings">
                Đặt lại mặc định
            </Button>
            <Button @click="handleSaveSettings">
                <Save class="h-4 w-4 mr-2" />
                Lưu cài đặt
            </Button>
            </div>
        </CardFooter>
        </Card>
        </TabsContent>

        <!-- Content Settings Tab -->
        <TabsContent value="content">
        <Card>
        <CardHeader>
            <CardTitle>Cài đặt nội dung</CardTitle>
            <CardDescription>
            Quản lý cài đặt liên quan đến nội dung truyện và tương tác người dùng
            </CardDescription>
        </CardHeader>
        <CardContent class="space-y-6">
            <div class="space-y-4">
            <h3 class="text-lg font-medium">Duyệt nội dung</h3>

            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Duyệt trước truyện</h3>
                <p class="text-sm text-muted-foreground">
                    Yêu cầu duyệt trước khi truyện được xuất bản
                </p>
                </div>
                <Switch :checked="true" />
            </div>

            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Bật bộ lọc nội dung</h3>
                <p class="text-sm text-muted-foreground">
                    Lọc từ ngữ không phù hợp trong nội dung truyện và bình luận
                </p>
                </div>
                <Switch :checked="true" />
            </div>

            <div class="space-y-2 pt-2">
                <Label for="content-filter">Mức độ lọc nội dung</Label>
                <Select default-value="moderate">
                <SelectTrigger id="content-filter">
                    <SelectValue placeholder="Chọn mức độ lọc" />
                </SelectTrigger>
                <SelectContent>
                    <SelectItem value="low">Thấp (chỉ lọc nội dung cực kỳ xúc phạm)</SelectItem>
                    <SelectItem value="moderate">Trung bình (lọc hầu hết nội dung không phù hợp)</SelectItem>
                    <SelectItem value="high">Cao (lọc nghiêm ngặt mọi nội dung có thể không phù hợp)</SelectItem>
                </SelectContent>
                </Select>
            </div>

            <Separator />

            <h3 class="text-lg font-medium">Cài đặt tương tác</h3>

            <div class="space-y-2">
                <Label for="max-comment-length">Độ dài tối đa của bình luận</Label>
                <Input
                id="max-comment-length"
                type="number"
                :value="500"
                />
                <p class="text-xs text-muted-foreground">
                Số ký tự tối đa cho một bình luận
                </p>
            </div>

            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Cho phép đánh giá</h3>
                <p class="text-sm text-muted-foreground">
                    Cho phép người dùng đánh giá truyện
                </p>
                </div>
                <Switch :checked="true" />
            </div>

            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Yêu cầu xác minh email để bình luận</h3>
                <p class="text-sm text-muted-foreground">
                    Người dùng phải xác minh email trước khi bình luận
                </p>
                </div>
                <Switch :checked="true" />
            </div>

            <Separator />

            <h3 class="text-lg font-medium">Phân loại nội dung</h3>

            <div class="space-y-2">
                <Label for="age-restriction">Phân loại độ tuổi</Label>
                <Select default-value="all">
                <SelectTrigger id="age-restriction">
                    <SelectValue placeholder="Chọn phân loại" />
                </SelectTrigger>
                <SelectContent>
                    <SelectItem value="all">Tất cả độ tuổi</SelectItem>
                    <SelectItem value="13+">13+</SelectItem>
                    <SelectItem value="16+">16+</SelectItem>
                    <SelectItem value="18+">18+</SelectItem>
                </SelectContent>
                </Select>
                <p class="text-xs text-muted-foreground">
                Hạn chế độ tuổi mặc định cho nội dung mới
                </p>
            </div>

            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Yêu cầu xác minh tuổi cho nội dung 18+</h3>
                <p class="text-sm text-muted-foreground">
                    Yêu cầu người dùng xác nhận tuổi trước khi xem nội dung 18+
                </p>
                </div>
                <Switch :checked="true" />
            </div>
            </div>
        </CardContent>
        <CardFooter class="border-t px-6 py-4">
            <div class="flex justify-between w-full">
            <Button variant="outline" @click="handleResetSettings">
                Đặt lại mặc định
            </Button>
            <Button @click="handleSaveSettings">
                <Save class="h-4 w-4 mr-2" />
                Lưu cài đặt
            </Button>
            </div>
        </CardFooter>
        </Card>
        </TabsContent>

        <!-- Payment Settings Tab -->
        <TabsContent value="payment">
        <Card>
        <CardHeader>
            <CardTitle>Cài đặt thanh toán</CardTitle>
            <CardDescription>
            Quản lý cấu hình thanh toán và giao dịch
            </CardDescription>
        </CardHeader>
        <CardContent class="space-y-6">
            <div class="space-y-4">
            <h3 class="text-lg font-medium">Cổng thanh toán</h3>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div class="bg-gray-50 p-4 rounded-md border">
                <div class="flex items-center justify-between">
                    <div class="flex items-center">
                    <CreditCard class="h-6 w-6 mr-2 text-blue-600" />
                    <div>
                        <h4 class="font-medium">VNPay</h4>
                        <p class="text-xs text-muted-foreground">Cổng thanh toán chính</p>
                    </div>
                    </div>
                    <Switch :checked="true" />
                </div>
                </div>

                <div class="bg-gray-50 p-4 rounded-md border">
                <div class="flex items-center justify-between">
                    <div class="flex items-center">
                    <CreditCard class="h-6 w-6 mr-2 text-red-600" />
                    <div>
                        <h4 class="font-medium">MOMO</h4>
                        <p class="text-xs text-muted-foreground">Ví điện tử</p>
                    </div>
                    </div>
                    <Switch :checked="true" />
                </div>
                </div>

                <div class="bg-gray-50 p-4 rounded-md border">
                <div class="flex items-center justify-between">
                    <div class="flex items-center">
                    <CreditCard class="h-6 w-6 mr-2 text-green-600" />
                    <div>
                        <h4 class="font-medium">ZaloPay</h4>
                        <p class="text-xs text-muted-foreground">Ví điện tử</p>
                    </div>
                    </div>
                    <Switch :checked="false" />
                </div>
                </div>

                <div class="bg-gray-50 p-4 rounded-md border">
                <div class="flex items-center justify-between">
                    <div class="flex items-center">
                    <CreditCard class="h-6 w-6 mr-2 text-purple-600" />
                    <div>
                        <h4 class="font-medium">Stripe</h4>
                        <p class="text-xs text-muted-foreground">Thanh toán quốc tế</p>
                    </div>
                    </div>
                    <Switch :checked="false" />
                </div>
                </div>
            </div>

            <Separator />

            <h3 class="text-lg font-medium">Cài đặt đơn vị tiền tệ</h3>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div class="space-y-2">
                <Label for="currency">Đơn vị tiền tệ mặc định</Label>
                <Select default-value="vnd">
                    <SelectTrigger id="currency">
                    <SelectValue placeholder="Chọn đơn vị tiền tệ" />
                    </SelectTrigger>
                    <SelectContent>
                    <SelectItem value="vnd">VND (Việt Nam Đồng)</SelectItem>
                    <SelectItem value="usd">USD (US Dollar)</SelectItem>
                    <SelectItem value="eur">EUR (Euro)</SelectItem>
                    </SelectContent>
                </Select>
                </div>

                <div class="space-y-2">
                <Label for="currency-format">Định dạng tiền tệ</Label>
                <Select default-value="dot">
                    <SelectTrigger id="currency-format">
                    <SelectValue placeholder="Chọn định dạng" />
                    </SelectTrigger>
                    <SelectContent>
                    <SelectItem value="dot">1.000.000 ₫</SelectItem>
                    <SelectItem value="comma">1,000,000 ₫</SelectItem>
                    <SelectItem value="space">1 000 000 ₫</SelectItem>
                    </SelectContent>
                </Select>
                </div>
            </div>

            <Separator />

            <h3 class="text-lg font-medium">Cài đặt giao dịch</h3>

            <div class="space-y-2">
                <Label for="min-transaction">Giao dịch tối thiểu (VNĐ)</Label>
                <Input
                id="min-transaction"
                type="number"
                :value="10000"
                />
                <p class="text-xs text-muted-foreground">
                Số tiền tối thiểu cho một giao dịch
                </p>
            </div>

            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Gửi hóa đơn tự động</h3>
                <p class="text-sm text-muted-foreground">
                    Gửi hóa đơn qua email sau mỗi giao dịch thành công
                </p>
                </div>
                <Switch :checked="true" />
            </div>

            <div class="flex items-center justify-between">
                <div>
                <h3 class="font-medium">Cho phép hoàn tiền</h3>
                <p class="text-sm text-muted-foreground">
                    Cho phép người dùng yêu cầu hoàn tiền trong vòng 24 giờ
                </p>
                </div>
                <Switch :checked="true" />
            </div>
            </div>
        </CardContent>
        <CardFooter class="border-t px-6 py-4">
            <div class="flex justify-between w-full">
            <Button variant="outline" @click="handleResetSettings">
                Đặt lại mặc định
            </Button>
            <Button @click="handleSaveSettings">
                <Save class="h-4 w-4 mr-2" />
                Lưu cài đặt
            </Button>
            </div>
        </CardFooter>
        </Card>
        </TabsContent>
        </Tabs>
    </div>
</template>