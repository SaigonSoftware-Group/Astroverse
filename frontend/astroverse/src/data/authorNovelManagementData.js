// Mock data for works
export const mockWorks = [
    {
      id: 1,
      title: "Vượt Qua Vũ Trụ",
      cover: "/lovable-uploads/c3969d0a-8de7-4a0e-87bc-64752211c9d3.png",
      chapters: 35,
      status: "Đang Đăng",
      views: 15234,
      likes: 1205,
      comments: 342,
      lastUpdated: "2 ngày trước",
      category: "Khoa Học Viễn Tưởng",
      description: "Câu chuyện về một phi hành gia trẻ phát hiện ra bí mật kinh hoàng của vũ trụ."
    },
    {
      id: 2,
      title: "Tình Yêu Vĩnh Cửu",
      cover: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png",
      chapters: 22,
      status: "Hoàn Thành",
      views: 9876,
      likes: 876,
      comments: 198,
      lastUpdated: "1 tuần trước",
      category: "Lãng Mạn",
      description: "Cuộc tình vượt thời gian và không gian của hai linh hồn đã thề nguyện bên nhau."
    },
    {
      id: 3,
      title: "Thế Giới Ngầm",
      cover: "/lovable-uploads/59a866ba-9168-4790-8693-3dd5da57d255.png",
      chapters: 18,
      status: "Đang Đăng",
      views: 7821,
      likes: 605,
      comments: 164,
      lastUpdated: "3 ngày trước",
      category: "Phiêu Lưu",
      description: "Khám phá thế giới bí ẩn dưới lòng đất nơi có những sinh vật kỳ lạ và mối nguy hiểm rình rập."
    },
    {
      id: 4,
      title: "Kẻ Săn Đêm",
      cover: "/lovable-uploads/c3969d0a-8de7-4a0e-87bc-64752211c9d3.png",
      chapters: 42,
      status: "Đang Đăng",
      views: 18234,
      likes: 1458,
      comments: 412,
      lastUpdated: "1 ngày trước",
      category: "Kinh Dị",
      description: "Những cuộc săn đuổi bí ẩn diễn ra trong bóng tối của thành phố, nơi con người không dám bước chân vào."
    },
    {
      id: 5,
      title: "Lửa Rồng",
      cover: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png",
      chapters: 28,
      status: "Hoàn Thành",
      views: 12453,
      likes: 987,
      comments: 234,
      lastUpdated: "2 tuần trước",
      category: "Giả Tưởng",
      description: "Cuộc phiêu lưu của chàng hiệp sĩ trẻ tuổi cùng với rồng lửa cổ đại để chống lại thế lực bóng tối."
    },
    {
      id: 6,
      title: "Chinh Phục Đỉnh Cao",
      cover: "/lovable-uploads/59a866ba-9168-4790-8693-3dd5da57d255.png",
      chapters: 15,
      status: "Đang Đăng",
      views: 6542,
      likes: 523,
      comments: 112,
      lastUpdated: "5 ngày trước",
      category: "Động Lực",
      description: "Hành trình vượt qua giới hạn bản thân để chinh phục những đỉnh cao không tưởng trong sự nghiệp và cuộc sống."
    }
  ];
  
// Mock data for reading stats
export const mockReadingStats = [
    { name: 'T2', views: 400, likes: 240, comments: 100 },
    { name: 'T3', views: 300, likes: 139, comments: 80 },
    { name: 'T4', views: 200, likes: 98, comments: 50 },
    { name: 'T5', views: 278, likes: 120, comments: 60 },
    { name: 'T6', views: 189, likes: 88, comments: 45 },
    { name: 'T7', views: 239, likes: 148, comments: 70 },
    { name: 'CN', views: 349, likes: 210, comments: 90 },
];
  
// Mock data for drafts
export const mockDrafts = [
    {
      id: 1,
      title: "Vũ Trụ Bí Ẩn - Chương 36",
      lastEdited: "2 giờ trước"
    },
    {
      id: 2,
      title: "Ý Tưởng Mới - Khoa Học Kỳ Ảo",
      lastEdited: "3 ngày trước"
    },
    {
      id: 3,
      title: "Thế Giới Ngầm - Chương 19",
      lastEdited: "1 tuần trước"
    }
];

// Chart animation options
export const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
        legend: {
            position: 'top',
        },
        tooltip: {
            callbacks: {
                label: function(context) {
                    let label = context.dataset.label || '';
                    if (label) {
                        label += ': ';
                    }
                    return label + context.parsed.y.toLocaleString();
                }
            }
        }
    },
    scales: {
        x: {
            grid: {
            display: false
            }
        },
        y: {
            beginAtZero: true,
            grid: {
                color: '#E5E7EB'
            },
                ticks: {
                color: '#374151',
                callback: function(value) {
                    return value.toLocaleString();
                }
            }
        }
    },
    animation: {
        duration: 2000,
        easing: 'easeOutQuart',
        delay: (context) => context.dataIndex * 100
    },
    animations: {
        y: {
            from: 0
        }
    }
};

// Stats summary data
export const statsSummary = [
    {
        title: "Lượt đọc tuần này",
        value: 1955, 
        change: 15,
        color: "blue"
    },
    {
        title: "Lượt thích tuần này",
        value: 1043,
        change: 8,
        color: "pink"
    },
    {
        title: "Bình luận tuần này",
        value: 495,
        change: -3,
        color: "emerald"
    }
];