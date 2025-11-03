/**
 * Data for author profile settings
 */
export const authorProfile = {
    // Personal Information
    fullName: "Nguyễn Văn A",
    displayName: "A Nguyễn",
    email: "example@gmail.com",
    phone: "0912345678",
    bio: "Tác giả truyện khoa học viễn tưởng và lãng mạn. Tôi viết về những chuyến phiêu lưu vũ trụ và tình yêu xuyên không gian.",
    
    // Author Information
    penName: "Thiên Hà A Nguyễn",
    authorBio: "Tôi là một nhà văn chuyên về khoa học viễn tưởng và lãng mạn, với niềm đam mê kể những câu chuyện về vũ trụ bao la và những mối quan hệ sâu sắc giữa con người. Tác phẩm của tôi thường xoay quanh những cuộc phiêu lưu xuyên không gian và những mối tình vượt qua ranh giới của thời gian. Với hơn 5 năm kinh nghiệm viết lách, tôi luôn cố gắng mang đến cho độc giả những góc nhìn mới mẻ về tình yêu và cuộc sống.",
    website: "www.anguyenauthor.com",
    genres: [
      "Khoa học viễn tưởng",
      "Lãng mạn",
      "Phiêu lưu",
      "Kỳ ảo"
    ],
    
    // Images
    profileImageUrl: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png",
    authorCoverImageUrl: "/lovable-uploads/c3969d0a-8de7-4a0e-87bc-64752211c9d3.png",
    
    // Visibility Settings
    showEmail: false,
    showPhone: false,
    showSocial: true,
    
    // Social Media
    socialMedia: {
      facebook: {
        connected: false,
        url: ""
      },
      twitter: {
        connected: true,
        url: "twitter.com/anguyenauthor"
      },
      instagram: {
        connected: false,
        url: ""
      }
    },
    
    // Appearance Settings
    fontSize: 16,
    colorMode: 'light', // 'light' or 'dark'
    layoutMode: 'sidebar' // 'sidebar' or 'full'
  };
  
  /**
   * Security data
   */
  export const securityData = {
    lastLoginTime: "15/04/2024, 09:23:45",
    lastLoginIP: "192.168.1.1",
    twoFactorEnabled: false,
    loginHistory: [
      { date: "15/04/2024", time: "09:23:45", ip: "192.168.1.1", location: "Hồ Chí Minh, Việt Nam", device: "Chrome on Windows" },
      { date: "14/04/2024", time: "18:05:12", ip: "192.168.1.1", location: "Hồ Chí Minh, Việt Nam", device: "Chrome on Windows" },
      { date: "12/04/2024", time: "10:12:33", ip: "192.168.0.5", location: "Hồ Chí Minh, Việt Nam", device: "Safari on iOS" }
    ],
    sessionActive: [
      { id: "session1", device: "Chrome on Windows", location: "Hồ Chí Minh, Việt Nam", lastActive: "Hiện tại" },
      { id: "session2", device: "Safari on iOS", location: "Hồ Chí Minh, Việt Nam", lastActive: "1 giờ trước" }
    ]
  };
  
  /**
   * Author notification preferences
   */
  export const notificationPreferences = {
    email: {
      comments: true,
      likes: true,
      ratings: true,
      payments: true,
      systemUpdates: true,
      marketing: false
    },
    inApp: {
      comments: true,
      likes: true,
      ratings: true,
      payments: true,
      systemUpdates: true,
      marketing: true
    },
    publicationReminders: true,
    commentReplies: true,
    dailyReports: false,
    weeklyReports: true,
    monthlyReports: true
  };