// Mock data for earnings
export const mockEarningStats = {
    balance: 12540000,
    pendingBalance: 3250000,
    todayEarning: 850000,
    thisMonth: 9450000,
    lastMonth: 8200000,
    growth: 15.2,
    paymentMethods: [
        { id: 1, name: "Ngân hàng BIDV", number: "•••• 4582", logo: "https://upload.wikimedia.org/wikipedia/commons/8/8b/Logo_BIDV.svg", default: true },
        { id: 2, name: "Ngân hàng Vietcombank", number: "•••• 7896", logo: "https://upload.wikimedia.org/wikipedia/commons/6/68/Logo_Vietcombank.svg", default: false }
    ],
    revenueMonthly: [
        { month: 'Tháng 1', revenue: 5480000 },
        { month: 'Tháng 2', revenue: 6240000 },
        { month: 'Tháng 3', revenue: 5920000 },
        { month: 'Tháng 4', revenue: 7380000 },
        { month: 'Tháng 5', revenue: 8200000 },
        { month: 'Tháng 6', revenue: 9450000 }
    ],
    revenueBySource: [
        { source: 'Đọc trả phí', revenue: 6230000 },
        { source: 'Đăng ký VIP', revenue: 1820000 },
        { source: 'Tipưcing', revenue: 850000 },
        { source: 'Nội dung trả phí', revenue: 550000 }
    ]
};

// Mock data for transactions
export const mockTransactions = [
    {
        id: "TX-4582",
        type: "income",
        description: "Doanh thu từ đọc trả phí",
        amount: 2450000,
        date: "12/06/2023",
        time: "15:42",
        status: "completed",
        source: "Vượt Qua Vũ Trụ"
    },
    {
        id: "TX-4583",
        type: "income",
        description: "Tipưcing từ độc giả",
        amount: 500000,
        date: "11/06/2023",
        time: "09:21",
        status: "completed",
        source: "Tình Yêu Vĩnh Cửu"
    },
    {
        id: "TX-4584",
        type: "income",
        description: "Doanh thu từ gói VIP",
        amount: 1200000,
        date: "10/06/2023",
        time: "14:15",
        status: "completed",
        source: "Đăng ký VIP"
    },
    {
        id: "TX-4585",
        type: "withdrawal",
        description: "Rút tiền về tài khoản ngân hàng",
        amount: 5000000,
        date: "08/06/2023",
        time: "10:30",
        status: "processing",
        source: "BIDV - 4582"
    },
    {
        id: "TX-4586",
        type: "income",
        description: "Doanh thu từ chương trả phí",
        amount: 850000,
        date: "05/06/2023",
        time: "11:45",
        status: "completed",
        source: "Thế Giới Ngầm"
    },
    {
        id: "TX-4587",
        type: "income",
        description: "Tipưcing từ độc giả",
        amount: 300000,
        date: "03/06/2023",
        time: "20:12",
        status: "completed",
        source: "Vượt Qua Vũ Trụ"
    }
];

// Chart options
export const chartOptions = {
    responsive: true,
    scales: {
        y: {
            ticks: {
                callback: function(value) {
                    return (value / 1000000).toFixed(1) + 'tr';
                }
            }
        }
    },
    plugins: {
        tooltip: {
            callbacks: {
                label: function(context) {
                    return new Intl.NumberFormat('vi-VN', { 
                        style: 'currency', 
                        currency: 'VND' 
                    }).format(context.raw);
                }
            }
        }
    }
};