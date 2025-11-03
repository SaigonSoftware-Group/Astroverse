// Mock data for ratings
export const mockRatings = [
    {
      id: 1,
      user: {
        name: "Trần Thị Minh",
        avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png",
        verified: true
      },
      work: "Vượt Qua Vũ Trụ",
      chapter: "Chương 24: Bí Mật Được Hé Lộ",
      rating: 5,
      comment: "Một chương tuyệt vời! Tôi thực sự ấn tượng với cách tác giả xây dựng những tình tiết bất ngờ và lối kể chuyện cuốn hút. Mỗi đoạn văn đều được trau chuốt kỹ lưỡng và đầy cảm xúc.",
      date: "12/06/2023",
      replied: true
    },
    {
      id: 2,
      user: {
        name: "Nguyễn Văn Hùng",
        avatar: "/lovable-uploads/59a866ba-9168-4790-8693-3dd5da57d255.png",
        verified: false
      },
      work: "Tình Yêu Vĩnh Cửu",
      chapter: "Chương 15: Gặp Gỡ Định Mệnh",
      rating: 4,
      comment: "Chương này hay nhưng có vài đoạn hơi dài dòng. Tôi thích cách tác giả mô tả cảm xúc của nhân vật chính khi gặp người yêu cũ.",
      date: "10/06/2023",
      replied: false
    },
    {
      id: 3,
      user: {
        name: "Lê Thị Hương",
        avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png",
        verified: true
      },
      work: "Vượt Qua Vũ Trụ",
      chapter: "Chương 30: Đối Mặt Với Quá Khứ",
      rating: 3,
      comment: "Chương này có nhiều tình tiết thú vị nhưng cái kết hơi gượng ép. Mong tác giả sẽ phát triển tốt hơn ở các chương sau.",
      date: "05/06/2023",
      replied: false
    },
    {
      id: 4,
      user: {
        name: "Phạm Anh Tuấn",
        avatar: "/lovable-uploads/59a866ba-9168-4790-8693-3dd5da57d255.png",
        verified: false
      },
      work: "Thế Giới Ngầm",
      chapter: "Chương 12: Kẻ Săn Đuổi",
      rating: 5,
      comment: "Quá hay! Những cảnh hành động được miêu tả rất sống động. Tôi không thể ngừng đọc cho đến khi kết thúc chương.",
      date: "01/06/2023",
      replied: true
    },
    {
      id: 5,
      user: {
        name: "Hoàng Minh Tuấn",
        avatar: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png",
        verified: true
      },
      work: "Vượt Qua Vũ Trụ",
      chapter: "Chương 25: Cuộc Chiến Bắt Đầu",
      rating: 2,
      comment: "Tôi không hài lòng với hướng phát triển của nhân vật chính trong chương này. Có vẻ như tác giả đang đi chệch khỏi tính cách ban đầu của nhân vật.",
      date: "25/05/2023",
      replied: false
    }
  ];
  
  // Mock data for rating statistics
  export const mockRatingStats = {
    avgRating: 4.2,
    totalRatings: 1245,
    distribution: [
      { stars: 5, count: 780, percentage: 62.7 },
      { stars: 4, count: 320, percentage: 25.7 },
      { stars: 3, count: 85, percentage: 6.8 },
      { stars: 2, count: 40, percentage: 3.2 },
      { stars: 1, count: 20, percentage: 1.6 }
    ]
  };
  
  // Top rated works data
  export const topRatedWorks = [
    {
      title: "Vượt Qua Vũ Trụ",
      cover: "/lovable-uploads/c3969d0a-8de7-4a0e-87bc-64752211c9d3.png",
      rating: 5,
      totalRatings: 486
    },
    {
      title: "Thế Giới Ngầm",
      cover: "/lovable-uploads/59a866ba-9168-4790-8693-3dd5da57d255.png",
      rating: 4,
      totalRatings: 342
    },
    {
      title: "Tình Yêu Vĩnh Cửu",
      cover: "/lovable-uploads/6fc8573d-4876-43d0-a3ca-48424870df80.png",
      rating: 4.3,
      totalRatings: 275
    }
  ];