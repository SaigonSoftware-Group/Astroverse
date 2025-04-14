// Chart colors
export const COLORS = ['#8884d8', '#82ca9d', '#ffc658', '#ff8042', '#0088FE'];

// Monthly revenue data
export const revenueData = [
  { month: 'T1', revenue: 3200000 },
  { month: 'T2', revenue: 3800000 },
  { month: 'T3', revenue: 4200000 },
  { month: 'T4', revenue: 3900000 },
  { month: 'T5', revenue: 4800000 },
  { month: 'T6', revenue: 4500000 },
  { month: 'T7', revenue: 5200000 },
  { month: 'T8', revenue: 5800000 },
  { month: 'T9', revenue: 6200000 },
  { month: 'T10', revenue: 6800000 },
  { month: 'T11', revenue: 7500000 },
  { month: 'T12', revenue: 8200000 },
];

// Weekly reading activity data
export const readerActivityData = [
  { day: 'T2', views: 1200, likes: 320, comments: 65 },
  { day: 'T3', views: 1350, likes: 380, comments: 72 },
  { day: 'T4', views: 1450, likes: 410, comments: 88 },
  { day: 'T5', views: 1320, likes: 350, comments: 62 },
  { day: 'T6', views: 1480, likes: 420, comments: 75 },
  { day: 'T7', views: 1620, likes: 520, comments: 95 },
  { day: 'CN', views: 1800, likes: 580, comments: 120 },
];

// Revenue distribution by novel
export const novelPerformanceData = [
  { name: 'Yêu Trong Vũ Trụ Song Song', value: 35 },
  { name: 'Khi Các Vì Sao Chạm Nhau', value: 25 },
  { name: 'Bí Mật Của Những Vì Sao', value: 20 },
  { name: 'Cổng Thiên Hà', value: 15 },
  { name: 'Tiếng Gọi Từ Hành Tinh Xa', value: 5 },
];

// Recent comments from readers
export const recentComments = [
  {
    id: 1,
    user: 'NguyenVanA',
    novel: 'Yêu Trong Vũ Trụ Song Song',
    chapter: 'Chương 25: Cuộc Gặp Định Mệnh',
    comment: 'Chương này hay quá! Tôi rất thích cách tác giả xây dựng nhân vật.',
    time: '3 giờ trước'
  },
  {
    id: 2,
    user: 'TranThiB',
    novel: 'Khi Các Vì Sao Chạm Nhau',
    chapter: 'Chương 18: Hành Tinh Bí Ẩn',
    comment: 'Cốt truyện đang rất cuốn, nhưng tôi thấy đoạn này hơi khó hiểu. Liệu nhân vật chính có thực sự là người ngoài hành tinh?',
    time: '5 giờ trước'
  },
  {
    id: 3,
    user: 'LeVanC',
    novel: 'Yêu Trong Vũ Trụ Song Song',
    chapter: 'Chương 24: Vũ Trụ Sụp Đổ',
    comment: 'Phần miêu tả cảnh vũ trụ thật tuyệt vời, cảm giác như đang xem một bộ phim khoa học viễn tưởng Hollywood.',
    time: '8 giờ trước'
  }
];

// Author notifications
export const notifications = [
  {
    id: 1,
    type: 'comment',
    message: 'Bạn có 5 bình luận mới cần phản hồi',
    time: '2 giờ trước'
  },
  {
    id: 2,
    type: 'publish',
    message: 'Chương "Cuộc Gặp Định Mệnh" sẽ được xuất bản tự động trong 1 giờ nữa',
    time: '3 giờ trước'
  },
  {
    id: 3,
    type: 'payment',
    message: 'Thanh toán 2,550,000đ đã được chuyển vào tài khoản của bạn',
    time: '1 ngày trước'
  }
];

// Author tasks
export const authorTasks = [
  {
    id: 1,
    title: 'Cập nhật chương mới cho "Yêu Trong Vũ Trụ Song Song"',
    deadline: 'Hôm nay',
    completed: false,
    priority: 'high'
  },
  {
    id: 2,
    title: 'Phản hồi bình luận từ độc giả',
    deadline: 'Hôm nay',
    completed: true,
    priority: 'medium'
  },
  {
    id: 3,
    title: 'Viết nội dung cho chương tiếp theo',
    deadline: 'Ngày mai',
    completed: false,
    priority: 'medium'
  },
  {
    id: 4,
    title: 'Cập nhật thông tin tác giả',
    deadline: '20/04/2024',
    completed: false,
    priority: 'low'
  }
];

// Ratings data
export const novelRatings = [
  { title: 'Yêu Trong Vũ Trụ Song Song', rating: 4.8 },
  { title: 'Khi Các Vì Sao Chạm Nhau', rating: 4.5 },
  { title: 'Bí Mật Của Những Vì Sao', rating: 4.2 },
  { title: 'Cổng Thiên Hà', rating: 4.6 },
  { title: 'Tiếng Gọi Từ Hành Tinh Xa', rating: 3.9 }
];

// Author profile information
export const authorProfile = {
  name: 'Thiên Hà A Nguyễn',
  stats: {
    views: {
      total: 42580,
      growth: 8.2
    },
    likes: {
      total: 12315,
      growth: 15.3
    },
    comments: {
      total: 2485,
      growth: 4.6
    },
    revenue: {
      total: 8250000,
      growth: 12.8
    }
  }
};