// Chart colors
export const COLORS = ['#3B82F6', '#EC4899', '#10B981', '#F59E0B', '#6366F1'];

// Mock data for likes
export const mockLikes = [
  {
    id: 1,
    user: {
      name: "Trần Văn Nam",
      avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png"
    },
    work: "Vượt Qua Vũ Trụ",
    chapter: "Chương 24: Bí Mật Được Hé Lộ",
    date: "12/06/2023",
    time: "15:42"
  },
  {
    id: 2,
    user: {
      name: "Lê Thị Hoa",
      avatar: "/lovable-uploads/59a866ba-9168-4790-8693-3dd5da57d255.png"
    },
    work: "Vượt Qua Vũ Trụ",
    chapter: "Chương 25: Cuộc Chiến Bắt Đầu",
    date: "12/06/2023",
    time: "14:30"
  },
  {
    id: 3,
    user: {
      name: "Nguyễn Văn Toàn",
      avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png"
    },
    work: "Tình Yêu Vĩnh Cửu",
    chapter: "Chương 15: Gặp Gỡ Định Mệnh",
    date: "11/06/2023",
    time: "22:15"
  },
  {
    id: 4,
    user: {
      name: "Phạm Thị Mai",
      avatar: "/lovable-uploads/59a866ba-9168-4790-8693-3dd5da57d255.png"
    },
    work: "Thế Giới Ngầm",
    chapter: "Chương 12: Kẻ Săn Đuổi",
    date: "10/06/2023",
    time: "08:45"
  },
  {
    id: 5,
    user: {
      name: "Hoàng Minh Quân",
      avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png"
    },
    work: "Vượt Qua Vũ Trụ",
    chapter: "Chương 24: Bí Mật Được Hé Lộ",
    date: "09/06/2023",
    time: "19:22"
  },
  {
    id: 6,
    user: {
      name: "Đỗ Văn Hùng",
      avatar: "/lovable-uploads/59a866ba-9168-4790-8693-3dd5da57d255.png"
    },
    work: "Thế Giới Ngầm",
    chapter: "Chương 11: Sự Trỗi Dậy",
    date: "08/06/2023",
    time: "10:05"
  },
  {
    id: 7,
    user: {
      name: "Lý Thị Lan",
      avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png"
    },
    work: "Tình Yêu Vĩnh Cửu",
    chapter: "Chương 14: Lời Thú Nhận",
    date: "07/06/2023",
    time: "23:10"
  }
];

// Mock data for statistics
export const mockLikeStats = {
  total: 24865,
  thisWeek: 1245,
  lastWeek: 1148,
  growth: 8.4,
  byWorks: [
    { name: "Vượt Qua Vũ Trụ", value: 12560, color: "#3B82F6" },
    { name: "Tình Yêu Vĩnh Cửu", value: 7820, color: "#EC4899" },
    { name: "Thế Giới Ngầm", value: 4485, color: "#10B981" }
  ],
  trend: [
    { date: "01/06", likes: 150 },
    { date: "02/06", likes: 180 },
    { date: "03/06", likes: 210 },
    { date: "04/06", likes: 190 },
    { date: "05/06", likes: 240 },
    { date: "06/06", likes: 220 },
    { date: "07/06", likes: 250 },
    { date: "08/06", likes: 270 },
    { date: "09/06", likes: 230 },
    { date: "10/06", likes: 210 },
    { date: "11/06", likes: 240 },
    { date: "12/06", likes: 260 }
  ],
  topChapters: [
    { chapter: "Vượt Qua Vũ Trụ - Chương 24", likes: 854, prevRank: 2 },
    { chapter: "Tình Yêu Vĩnh Cửu - Chương 15", likes: 792, prevRank: 1 },
    { chapter: "Vượt Qua Vũ Trụ - Chương 25", likes: 743, prevRank: 4 },
    { chapter: "Thế Giới Ngầm - Chương 12", likes: 682, prevRank: 3 },
    { chapter: "Tình Yêu Vĩnh Cửu - Chương 14", likes: 621, prevRank: 6 }
  ]
};

// Chart options
export const chartOptions = {
  pie: {
    responsive: true,
    plugins: {
      legend: {
        position: 'bottom',
      },
      tooltip: {
        callbacks: {
          label: function(context) {
            const label = context.label || '';
            const value = context.parsed || 0;
            const total = context.dataset.data.reduce((acc, data) => acc + data, 0);
            const percentage = Math.round((value / total) * 100);
            return `${label}: ${value.toLocaleString()} (${percentage}%)`;
          }
        }
      }
    },
    cutout: '60%'
  },
  line: {
    responsive: true,
    plugins: {
      legend: {
        display: true,
        position: 'top',
      }
    },
    scales: {
      x: {
        grid: {
          display: false
        }
      },
      y: {
        beginAtZero: true
      }
    }
  }
};