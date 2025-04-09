// Sample data for reader statistics
export const readerData = [
    { date: '01/04', views: 420, readers: 350, likes: 120, comments: 28 },
    { date: '02/04', views: 460, readers: 380, likes: 145, comments: 32 },
    { date: '03/04', views: 510, readers: 410, likes: 155, comments: 40 },
    { date: '04/04', views: 490, readers: 390, likes: 150, comments: 35 },
    { date: '05/04', views: 520, readers: 420, likes: 170, comments: 42 },
    { date: '06/04', views: 580, readers: 470, likes: 190, comments: 48 },
    { date: '07/04', views: 620, readers: 495, likes: 205, comments: 52 },
];

// Sample data for top novels
export const topNovels = [
    { 
        id: 1, 
        title: 'Yêu Trong Vũ Trụ Song Song', 
        genre: 'Lãng mạn', 
        views: 12450,
        viewsChange: 8.2,
        likes: 5230,
        likesChange: 12.5,
        income: '3,250,000đ'
    },
    { 
        id: 2, 
        title: 'Khi Các Vì Sao Chạm Nhau', 
        genre: 'Khoa học viễn tưởng', 
        views: 9850,
        viewsChange: -2.1,
        likes: 4180,
        likesChange: 5.6,
        income: '2,780,000đ'
    },
    { 
        id: 3, 
        title: 'Bí Mật Của Những Vì Sao', 
        genre: 'Bí ẩn', 
        views: 8750,
        viewsChange: 6.3,
        likes: 3120,
        likesChange: 4.2,
        income: '1,950,000đ'
    },
    { 
        id: 4, 
        title: 'Cổng Thiên Hà', 
        genre: 'Phiêu lưu', 
        views: 7620,
        viewsChange: 10.5,
        likes: 2875,
        likesChange: 15.8,
        income: '1,680,000đ'
    },
    { 
        id: 5, 
        title: 'Tiếng Gọi Từ Hành Tinh Xa', 
        genre: 'Kỳ ảo', 
        views: 6950,
        viewsChange: -1.8,
        likes: 2340,
        likesChange: -2.3,
        income: '1,420,000đ'
    },
];

// Sample data for demographics
export const ageGroups = [
    { name: '16-24', value: 35 },
    { name: '25-34', value: 40 },
    { name: '35-44', value: 15 },
    { name: '45+', value: 10 },
];
  
export const genderGroups = [
    { name: 'Nam', value: 45 },
    { name: 'Nữ', value: 52 },
    { name: 'Khác', value: 3 },
];
  
// Summary statistics 
export const summaryStats = {
    views: {
      total: 15248,
      change: 8.2
    },
    readers: {
      total: 5782,
      change: 5.1
    },
    likes: {
      total: 3429,
      change: 12.8
    },
    income: {
      total: 12580000,
      change: 3.2,
      formatted: '12,580,000đ'
    }
};

// Chart configuration options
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
        y: {
            beginAtZero: true,
            ticks: {
                callback: function(value) {
                    return value.toLocaleString();
                }
            }
        }
    },
    animation: {
        duration: 1000,
        easing: 'easeOutQuad'
    }
};