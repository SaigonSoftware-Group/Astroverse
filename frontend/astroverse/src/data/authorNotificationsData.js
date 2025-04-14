// Define notification types
/**
 * @typedef {Object} Notification
 * @property {string} id - Unique identifier
 * @property {'comment' | 'like' | 'rating' | 'system' | 'payment' | 'message' | 'report'} type - Notification type
 * @property {string} title - Notification title
 * @property {string} content - Notification content
 * @property {string} time - Time description (e.g., "3 hours ago")
 * @property {boolean} read - Whether notification has been read
 * @property {string} [actionText] - Optional text for action button
 * @property {string} [actionLink] - Optional link for action button
 * @property {string} [relatedWork] - Optional related work title
 */

/**
 * Sample notification data
 * @type {Notification[]}
 */
export const notifications = [
    {
      id: 'notif1',
      type: 'system',
      title: 'Nhắc nhở xuất bản',
      content: 'Bạn đã lâu không cập nhật chương mới cho truyện "Yêu Trong Vũ Trụ Song Song". Việc xuất bản thường xuyên sẽ giúp tăng lượng độc giả.',
      time: '3 giờ trước',
      read: false,
      relatedWork: 'Yêu Trong Vũ Trụ Song Song'
    },
    {
      id: 'notif2',
      type: 'comment',
      title: 'Bình luận mới',
      content: 'NguyenVanA đã bình luận về chương 25: "Chương này hay quá! Tôi rất thích cách tác giả xây dựng nhân vật."',
      time: '5 giờ trước',
      read: false,
      actionText: 'Xem bình luận',
      actionLink: '#',
      relatedWork: 'Yêu Trong Vũ Trụ Song Song'
    },
    {
      id: 'notif3',
      type: 'rating',
      title: 'Đánh giá mới',
      content: 'Truyện của bạn vừa nhận được đánh giá 5 sao từ người đọc TranThiB.',
      time: '8 giờ trước',
      read: false,
      relatedWork: 'Yêu Trong Vũ Trụ Song Song'
    },
    {
      id: 'notif4',
      type: 'like',
      title: 'Lượt thích mới',
      content: '15 người đọc đã thích chương mới nhất của bạn trong 24 giờ qua.',
      time: '1 ngày trước',
      read: true,
      relatedWork: 'Khi Các Vì Sao Chạm Nhau'
    },
    {
      id: 'notif5',
      type: 'payment',
      title: 'Thanh toán thành công',
      content: 'Khoản thanh toán 2,550,000đ từ doanh thu tháng 3/2024 đã được chuyển vào tài khoản của bạn.',
      time: '2 ngày trước',
      read: true,
      actionText: 'Xem chi tiết',
      actionLink: '#'
    },
    {
      id: 'notif6',
      type: 'report',
      title: 'Nội dung vi phạm',
      content: 'Chương 18 của truyện "Yêu Trong Vũ Trụ Song Song" bị báo cáo vi phạm nội dung. Vui lòng kiểm tra và chỉnh sửa.',
      time: '3 ngày trước',
      read: true,
      actionText: 'Xem chi tiết',
      actionLink: '#',
      relatedWork: 'Yêu Trong Vũ Trụ Song Song'
    },
    {
      id: 'notif7',
      type: 'message',
      title: 'Tin nhắn mới',
      content: 'Biên tập viên LeThuC đã gửi cho bạn một tin nhắn về việc hợp tác xuất bản.',
      time: '4 ngày trước',
      read: true,
      actionText: 'Trả lời',
      actionLink: '#'
    }
];

/**
 * Get notification icon based on type
 * @param {string} type - Notification type
 * @returns {string} - Icon name
 */
export const getNotificationIconComponent = (type) => {
    switch (type) {
      case 'comment': return 'MessageCircle';
      case 'like': return 'Heart';
      case 'rating': return 'Star';
      case 'system': return 'Bell';
      case 'payment': return 'DollarSign';
      case 'report': return 'AlertTriangle';
      case 'message': return 'MessageSquare';
      default: return 'Bell';
    }
};

/**
 * Get notification icon color based on type
 * @param {string} type - Notification type
 * @returns {string} - CSS color class
 */
export const getNotificationIconColor = (type) => {
    switch (type) {
      case 'comment': return 'text-blue-500';
      case 'like': return 'text-red-500';
      case 'rating': return 'text-yellow-500';
      case 'system': return 'text-purple-500';
      case 'payment': return 'text-green-500';
      case 'report': return 'text-orange-500';
      case 'message': return 'text-cyan-500';
      default: return 'text-gray-500';
    }
};