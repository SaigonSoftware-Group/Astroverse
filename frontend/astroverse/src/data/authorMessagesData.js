// Mock data for contacts and messages
export const contactGroups = {
    favorites: [
        { id: 1, name: "Nguyễn Văn A", avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png", lastSeen: "Trực tuyến", unread: 3, status: "online", favorite: true },
        { id: 2, name: "Trần Thị B", avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png", lastSeen: "5 phút trước", unread: 0, status: "away", favorite: true },
    ],
    recent: [
        { id: 3, name: "Lê Văn C", avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png", lastSeen: "30 phút trước", unread: 1, status: "offline", favorite: false },
        { id: 4, name: "Phạm Thị D", avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png", lastSeen: "1 giờ trước", unread: 0, status: "online", favorite: false },
        { id: 5, name: "Hoàng Văn E", avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png", lastSeen: "Hôm qua", unread: 0, status: "away", favorite: false },
        { id: 6, name: "Nhóm Biên Tập", avatar: "/lovable-uploads/59a866ba-9168-4790-8693-3dd5da57d255.png", lastSeen: "2 giờ trước", unread: 2, status: "online", favorite: false, isGroup: true, members: 5 },
        { id: 7, name: "Nguyễn Thị F", avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png", lastSeen: "3 ngày trước", unread: 0, status: "offline", favorite: false },
        { id: 8, name: "Tác Giả Mới", avatar: "/lovable-uploads/59a866ba-9168-4790-8693-3dd5da57d255.png", lastSeen: "1 tuần trước", unread: 0, status: "offline", favorite: false, isGroup: true, members: 12 },
    ]
};
  
export const messageData = {
    1: [
        { id: 1, senderId: 1, text: "Xin chào, bạn khoẻ không?", timestamp: "09:30", date: "Hôm nay" },
        { id: 2, senderId: 0, text: "Chào bạn, tôi khoẻ. Cảm ơn bạn đã hỏi thăm!", timestamp: "09:32", date: "Hôm nay" },
        // Additional messages...
        { id: 9, senderId: 1, text: "Cảm ơn bạn rất nhiều! Tôi sẽ thử ngay bây giờ.", timestamp: "09:41", date: "Hôm nay", status: "read" },
        { id: 10, senderId: 0, text: "Không có gì, rất vui được giúp đỡ bạn. Nếu có vấn đề gì khác, cứ hỏi tôi nhé!", timestamp: "09:42", date: "Hôm nay" },
        { id: 11, senderId: 1, text: "Tôi sẽ làm vậy. Chúc bạn một ngày tốt lành!", timestamp: "09:43", date: "Hôm nay", status: "delivered" },
        { id: 12, senderId: 0, text: "Chúc bạn ngày mới vui vẻ!", timestamp: "09:44", date: "Hôm nay" },
    ],
    3: [
        { id: 1, senderId: 3, text: "Xin chào, tôi là Lê Văn C.", timestamp: "15:10", date: "Hôm qua" },
        { id: 2, senderId: 0, text: "Chào bạn C, rất vui được gặp bạn.", timestamp: "15:12", date: "Hôm qua" },
        // Additional messages...
    ],
    6: [
        { id: 1, senderId: 0, text: "Xin chào nhóm biên tập!", timestamp: "10:00", date: "2 ngày trước" },
        { id: 2, senderId: 6, text: "Chào A, chúng tôi cần thảo luận về lịch xuất bản tháng tới.", timestamp: "10:05", date: "2 ngày trước", senderName: "Trưởng nhóm biên tập" },
        // Additional messages...
    ]
};

// Helper functions for message status
export const getStatusIcon = (status) => {
    switch(status) {
        case "online":
            return true;
        case "away":
            return true;
        case "offline":
            return true;
        default:
            return false;
    }
};
  
export const getStatusClass = (status) => {
    switch(status) {
        case "online":
            return "bg-green-500";
        case "away":
            return "bg-yellow-500";
        case "offline":
            return "bg-gray-400";
        default:
            return "";
    }
};

export const getMessageStatus = (message) => {
    if (message.senderId !== 0) return null;
  
    switch(message.status) {
        case "sending":
            return "Đang gửi...";
        case "sent":
            return "Đã gửi";
        case "delivered":
            return "Đã chuyển";
        case "read":
            return "Đã đọc";
        default:
            return null;
    }
};

export const getMessageStatusClass = (message) => {
    if (message.senderId !== 0) return "";
    
    switch(message.status) {
        case "sending":
        case "sent":
        case "delivered":
            return "text-gray-400";
        case "read":
            return "text-blue-500";
        default:
            return "";
    }
};