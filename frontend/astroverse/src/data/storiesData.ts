export interface Story {
  stt: number;
  id: string;
  title: string;
  author: string;
  genre: string;
  status: 'completed' | 'in progress' | 'hidden';  // Changed to lowercase to match component requirements
  createdAt: string;
  coverImage?: string;
  description?: string;
  alternateName?: string;
  chapters?: Chapter[];
  pendingApproval?: boolean;
  rejectionReason?: string;
  alternateAuthors?: string;
  // Add missing properties
  views: number;
  likes: number;
  comments: number;
}

export interface Chapter {
  id: number;
  title: string;
  content: string;
  createdAt?: string;  // Add missing property
  isLocked?: boolean;  // Add missing property
}

export const storiesData: Story[] = [
  {
    stt: 1,
    id: '000001',
    title: 'Ánh Trăng Lạnh Lùng',
    author: 'Trần Minh Hải',
    genre: 'Lãng mạn Tâm lý',
    status: 'in progress',  // Changed to lowercase
    createdAt: '01/12/2024',
    description: 'Ánh Trăng Lạnh Lùng là một câu chuyện đan xen giữa tình yêu, thù hận và những bí mật u tối dưới ánh trăng lạnh lẽo. Khi cô gái trẻ Lâm Thiên Y vô tình bước chân vào thế giới đầy âm mưu của gia tộc họ Trần, cô không chỉ phải đối mặt với những nguy hiểm từ quá khứ mà còn phải đấu tranh với cảm xúc mãnh liệt dành cho Trần Dạ - một chàng trai mang vẻ ngoài lạnh lùng nhưng trái tim ấn giấu nỗi đau sâu sắc. Liệu ánh trăng có thể soi sáng lối thoát cho họ, hay chỉ khiến mọi thứ thêm u ám?',
    coverImage: '../../../public/AnhTrangLanhLung.jpg',
    alternateAuthors: 'Gogwang, Kim Haema',
    alternateName: 'Be The Actor',
    pendingApproval: true,
    views: 12540,
    likes: 1250,
    comments: 356,
    chapters: [
      {
        id: 1,
        title: 'Bắt Đầu Cuộc Phiêu Lưu',
        content: 'Tiếng bành tàu lăn đều trên đường ray tạo thành những âm thanh nhịp nhàng, lẫn vào không khí trưa mịch cụi sủm. Trên khoang tàu hạng hai đơn sơ, Lâm Thiên Y thư mình bên cửa sổ, bàn tay có năm chặt tấm vé tàu đã hơi nhàu nát. Điểm đến của chuyến hành trình: Trần Ưng Lâm.\n\nĐó không phải là một cái tên quen thuộc, thậm chí khi tra bản đồ, có công chỉ tìm thấy một dấu chấm nhỏ bé trên nền xanh thẫm của rừng núi miền tây. Nhưng với Thiên Y, cái tên ấy đã mang một sức mạnh kỳ bí. Nó được nhắc đến trong những trang nhật ký cuối cùng của mẹ cô, thứ duy nhất còn sót lại của người phụ nữ mà cô chưa từng có hội gọi bằng tiếng "mẹ" trọn vẹn.\n\nTrời vẫn còn mờ tối, ánh sáng nhạt từ mặt trời bị màn sương dày che khuất. Thiên Y khẽ ngả đầu vào cửa kính lạnh ngắt, lòng có trăm ngàn những cảm xúc lẫn lộn. Từ ngày ba mươi tuổi, cô thấy mình như mất phương hướng. Không còn người thân, không còn lý do để ở lại thành phố nhộn nhịp có đầy sợi là nhà suốt hai mươi năm qua.\n\nCuộc sống tẻ nhạt ấy bỗng nhiên bị xáo trộn bởi những dòng chữ viết tay cũ kỹ trong cuốn nhật ký. Những bí mật được giấu kín, những lời nhắn như đầy ám ý về một vùng đất xa xôi, nơi mẹ cô từng sống. "Nguyệt Lâm, nơi mọi chuyện bắt đầu... và kết thúc." Chính những dòng chữ ấy đã thôi thúc cô nối bộ mọi thứ để lên chuyến tàu này, dù có không chắc điều gì đang chờ đợi mình ở phía trước.\n\nTàu giảm tốc, tiếng thông báo vang lên khiến cô giật mình:\n\n"Trạm cuối: Trần Nguyệt Lâm. Hành khách chuẩn bị xuống tàu."\n\nThiên Y nhanh chóng chỉnh lại chiếc khăn quàng cổ, bước xuống sân ga nhỏ. Một làn gió lạnh tạt qua khiến cô bất giác rùng mình. Khung cảnh trước mắt không giống bất cứ nơi nào cô từng đến. Những ngôi nhà gỗ cổ kính nằm im lìm bên cạnh những con đường lát đá cổ kỹ, bao phủ bởi màn sương mờ ảo. Ánh trăng từ trên cao vẫn còn le lói, phủ lên toàn bộ trấn một sắc bạc lạnh lẽo, như thể thời gian đã dừng lại nơi đây.\n\nĐứng giữa không gian vắng lặng ấy, Thiên Y cảm giác như mình đang bước vào một thế giới hoàn toàn khác. Có đứa mắt nhìn xung quanh, không có lấy một bóng người nào ở sân ga. Chỉ có tiếng gió rít qua những cành cây khô và tiếng chim đêm vàng vàng từ xa, tạo nên một không khí vừa bình yên, vừa rờn rợn.',
        createdAt: '01/12/2024',
        isLocked: false
      },
      {
        id: 2,
        title: 'Bàn Đồ Bí Ẩn',
        content: 'Nội dung chương 2...',
        createdAt: '05/12/2024',
        isLocked: true
      }
    ]
  },
  {
    stt: 2,
    id: '000002',
    title: 'Hành Trình Vô Tận',
    author: 'Nguyễn Ngọc',
    genre: 'Kinh dị Hành động',
    status: 'completed',  // Changed to lowercase
    createdAt: '28/11/2024',
    description: 'Cuộc phiêu lưu của nhóm bạn trẻ khám phá những bí ẩn của thế giới siêu nhiên.',
    coverImage: '../../../public/HanhTrinhVoTan.jpg',
    pendingApproval: true,
    views: 8750,
    likes: 980,
    comments: 245,
    chapters: []
  },
  {
    stt: 3,
    id: '000003',
    title: 'Cô Gái Trong Làng',
    author: 'Mai Lan',
    genre: 'Tình cảm Hài hước',
    status: 'hidden',  // Changed to lowercase
    createdAt: '15/11/2024',
    description: 'Câu chuyện về cô gái trẻ với khả năng đặc biệt, có thể nghe được tiếng nói từ trái tim mọi người.',
    coverImage: '../../../public/CoGaiTrongLang.webp',
    pendingApproval: true,
    rejectionReason: 'Nội dung chưa phù hợp',
    views: 5230,
    likes: 623,
    comments: 189,
    chapters: []
  },
  {
    stt: 4,
    id: '000004',
    title: 'Lời Nguyền Đỏ',
    author: 'Ngô Thanh Hà',
    genre: 'Trinh thám Phiêu lưu',
    status: 'in progress',  // Changed to lowercase
    createdAt: '30/10/2024',
    description: 'Một thám tử trẻ đối mặt với vụ án bí ẩn liên quan đến lời nguyền cổ xưa.',
    pendingApproval: true,
    views: 9120,
    likes: 1040,
    comments: 284,
    chapters: []
  },
  {
    stt: 5,
    id: '000005',
    title: 'Bí Ẩn Rừng Xanh',
    author: 'Lê Văn Dương',
    genre: 'Kinh dị Bí ẩn',
    status: 'completed',  // Changed to lowercase
    createdAt: '01/10/2024',
    description: 'Nhóm nhà khoa học khám phá khu rừng nhiệt đới với những sinh vật chưa từng được biết đến.',
    pendingApproval: true,
    views: 7630,
    likes: 854,
    comments: 221,
    chapters: []
  },
  {
    stt: 6,
    id: '000006',
    title: 'Vùng Dương Mãi Xanh',
    author: 'Trần Quang Khải',
    genre: 'Khoa học viễn tưởng',
    status: 'completed',  // Changed to lowercase
    createdAt: '20/10/2024',
    description: 'Thế giới tương lai nơi con người đã chinh phục các hành tinh và tạo ra các thuộc địa trong không gian.',
    coverImage: "public/lovable-uploads/1f001375-8a5c-4a96-aba8-38a12e216ea9.png",
    pendingApproval: true,
    rejectionReason: 'Ngôn ngữ chưa chỉnh chu',
    views: 6840,
    likes: 745,
    comments: 198,
    chapters: []
  },
  {
    stt: 7,
    id: '000007',
    title: 'Thần Đạo Đan Tôn',
    author: 'Cô Đơn Địa Phi',
    genre: 'Tiên Hiệp',
    status: 'in progress',  // Changed to lowercase
    createdAt: '01/12/2024',
    description: 'Lăng Hàn - Một Đan Đế đại danh đỉnh định mang trong thân mình tuyệt thế công pháp vì truy cầu bước cuối, xé bỏ tấm màn thành thần nhưng thất bại đã phải bỏ mình. Thế nhưng ông trời dường như không muốn tuyệt dường người, Lăng Hàn đã được trọng sinh vào một thiếu niên cùng tên và điều may mắn nhất là "Bất Diệt Thiên Kinh" ấn ký vẫn còn nằm nguyên trong tâm thức hắn. \n Từ nay về sau sóng gió cuộn trào nổi lên, Đan Đế ngày xưa bây giờ phải cùng tranh phong với vô số thiên tài trẻ tuổi, lại bắt đầu một truyền thuyết mới như để chứng minh với trời đất: Ta, là người mạnh nhất!',
    coverImage: '/ThanDaoDangTon.jpg',
    alternateAuthors: 'Gogwang, Kim Haema',
    alternateName: 'Be The Actor',
    pendingApproval: true,
    views: 53425,
    likes: 1324,
    comments: 543,
    chapters: [
      {
        id: 1,
        title: 'Sống lại',
        content: '"Vũ Quốc, Lăng Gia ở Thương Vân Trấn, trăng treo giữa trời. Lăng Hàn bỏ ra ròng rã mười giây, mới rốt cục khẳng định, hắn xác thực chuyển thế sống lại. Đối với một cường giả Thiên Nhân Cảnh mà nói, cần mất mười giây mới có thể khẳng định một chuyện, đây tuyệt đối khó mà tin nổi, nhưng cũng đồng dạng chứng minh, sự tình phát sinh ở trên người hắn, là khó mà tin nổi cỡ nào. Đời trước, hắn đứng trên đỉnh cao của võ đạo, ở đan đạo cũng có thành tựu cổ kim chưa thấy, khai sáng Tam Hỏa Dẫn thuật, gợi ra một hồi cách mạng ở Luyện Đan giới, được người tôn là Đan Đế. Nhưng hắn vẫn chưa thỏa mãn, còn muốn tiến thêm một bước, đạt đến Phá Hư Cảnh, Phá Toái Hư Không, hóa Phàm thành Thần trong truyền thuyết. Vì thế, hắn thăm dò vô số di tích, cuối cùng tiến vào Hắc Huyết Cốc, trải qua tầng tầng nguy hiểm, sau đó tìm tới một Cổ Tháp thần bí. Không có để hắn thất vọng, trên Cổ Tháp có văn tự màu vàng, chính là một bộ công pháp vô thượng, tên là Bất Diệt Thiên Kinh, luyện đến cảnh giới tối cao, thân thể bất hư bất hủ, cùng thiên địa đồng thọ! Nhưng cho dù lấy tu vi Thiên Nhân Cảnh của Lăng Hàn, vẫn cảm thấy Bất Diệt Thiên Kinh kia khó hiểu mịt mờ, thật giống như xem một quyển thiên thư, hoàn toàn không có manh mối.',
        createdAt: '01/12/2024',
        isLocked: false
      },
      {
        id: 2,
        title: 'Cường thế',
        content: 'Trương Viễn sắp điên rồi, hắn lại bị một phế vật tát liền hai cái! Trong cơn giận dữ, hắn cũng không suy nghĩ, dựa vào cái gì một phế vật Luyện Thể tầng hai, có thể quất Luyện Thể tầng bốn như hắn hai bạt tai, hét lớn một tiếng, nhào tới Lăng Hàn. \n Hiện tại hắn chỉ có một ý nghĩ, chính là tàn nhẫn đánh tên rác rưởi này một trận. \n Hắn đấm ra một quyền, sức mạnh mười phần, có tiếng kình phong vang lên. \n Lăng Hàn rất bình tĩnh, ở kiếp trước, hắn chỉ gảy ngón tay liền có thể giải quyết 10 ngàn tên Trương Viễn, nhưng bây giờ hắn chỉ là Luyện Thể tầng hai. Có chút phiền phức, nhưng cũng chỉ là một chút phiền toái nhỏ mà thôi, dù sao hiện tại chủ đạo thân thể này, cũng đã từng là cường giả Thiên Nhân Cảnh, tầm mắt còn ở đó! \n Chỉ cần Trương Viễn vừa nhấc tay, chân hơi động, Lăng Hàn liền có thể suy đoán ra cú đấm này đánh về nơi nào, bước chân sẽ đi tới đâu, bởi vậy, trong nháy mắt cú đấm của Trương Viễn đánh đến, Lăng Hàn đã có phản ứng. \n Hô, cú đấm này đánh tới, Trương Viễn không khỏi lộ ra nụ cười gằn đáng sợ, hắn thấy nếu một quyền này oanh trúng, thì trong nháy mắt có thể khiến Lăng Hàn mất đi năng lực phản kháng, chỉ có thể mặc hắn đánh. \n Đánh trúng rồi! \n Hả? \n Trương Viễn lộ vẻ kinh ngạc, bởi vì cú đấm này nhìn như đánh vào mặt Lăng Hàn, nhưng thực tế lại lệch một chút, Lăng Hàn lui về phía sau môt bước, vừa đúng tránh qua cú đấm này. \n Không dư một phần, không thiếu một phân, thật giống như dùng thước đo ra, vừa vặn đứng ở trước chóp mũi của Lăng Hàn. \n Nhất định là đúng dịp, Trương Viễn nói ở trong lòng. \n Đúng lúc này, Lăng Hàn lại tát tới. \n Đùng, thanh âm lanh lảnh vang lên, Trương Viễn lại trúng một cái tát. \n - Đáng chết! \n Trương Viễn nhổ mấy bãi nước miếng, hét lớn một tiếng, sau đó hắn lại vung quyền đánh tới Lăng Hàn. \n Lăng Hàn như chuyển động cùng lúc, người hơi ngửa ra sau, hô, cú đấm của Trương Viễn lại đánh hụt. Hắn phất tay, chân phải thuận thế đá ra, phốc, đá vào giữa hai chân của Trương Viễn. \n- Gào… \n Coi như là Luyện Thể tầng bốn thì lại làm sao, vẫn không thể luyện thành Thiết Đản công, ăn một cước này, Trương Viễn quỳ xuống đất, hai tay ôm đũng quần, trên mặt chảy ra mồ hôi lạnh. \n - Ngươi thật âm hiểm! \n Trương Viễn co giật nói, khuôn mặt vặn vẹo đến không thành hình người. \n Đùng! \n Lăng Hàn lại quất tới một bạt tai, Trương Viễn phun ra mấy cái răng gãy. Lăng Hàn đương nhiên sẽ không đồng tình, nói: \n - Chó chính là chó, quả nhiên không thể mọc ngà voi. \n Trương Viễn giận dữ, hắn lại quỳ trên mặt đất, bị một Luyện Thể tầng hai tát tai, đây là nhục nhã thế nào? Hắn muốn phản kích, nhưng một cước kia, đã đánh tan năng lực phản kháng của hắn, hơi động liền đau “bi” đến đòi mạng. \n Nhưng tuyệt không thể để cho Lăng Hàn phá hỏng chuyện tốt của Lăng Trọng Khoan, bằng không hắn là không hoàn thành nhiệm vụ. Lấy tính cách của Lăng Trọng Khoan, hắn là tuyệt đối không sống được. \n - Hàn… Hàn thiếu gia, ngươi nghe ta nói, ngươi không thể rời nơi này, kỳ thực, kỳ thực ngươi đã trúng độc, rời khỏi gian phòng này sẽ độc phát thân vong. \n Hắn nhanh trí, làm sao cũng phải lưu Lăng Hàn ở lại chỗ này. \n Lăng Hàn không khỏi bật cười, loại biểu diễn vụng về này có thể lừa hắn? Lăng Hàn nâng cước đạp bay Trương Viễn, hiện tại không thể lãng phí thời gian với chó săn, hắn nhất định phải ngăn cản gian kế của Lăng Trọng Khoan, bằng không phụ thân liều mạng sẽ thành áo cưới cho người khác. \n Còn Trương Viễn, Lăng Hàn đương nhiên sẽ không để loại tiểu nhân vật này ở trong lòng, ngược lại là Lăng Trọng Khoan, chỉ cần thấy hắn xuất hiện, tất nhiên sẽ xử lý Trương Viễn, căn bản không cần ô uế tay hắn. \n- Không nên đi! Không nên đi a! \nTrương Viễn cầu xin mang theo tiếng khóc từ phía sau truyền đến, hắn phảng phất đã thấy kết cục thê thảm của mình. \n Tự gây nghiệt không thể sống, không đáng giá đồng tình. \n Lăng Hàn đi nhanh, mấy phút sau, hắn đi tới một phòng khách, còn chưa tiến vào liền nghe bên trong truyền ra một thanh âm già nua mà vang dội: \n - Lưu tiểu thư, xin mời, xin mời! \n Phòng khách có hai cổng nội ngoại, nội môn liên tiếp nội viện, ngoại môn là dẫn tới đại môn, xuyên thấu qua rèm cửa, chỉ thấy một nhóm năm người đang đi vào, bốn nam một nữ. \n Ngoại trừ cô gái kia, bốn nam tử Lăng Hàn đều biết, đều là Lăng gia tộc nhân, trong đó tên lão nhân khoảng sáu mươi chính là Đại chấp sự Lăng Trọng Khoan, ba người khác, có hai cái là trung niên chừng bốn mươi tuổi, đều là con trai của Lăng Trọng Khoan, mà cuối cùng là một tên thiếu niên, so với Lăng Hàn hơi lớn hơn một hai tuổi, chính là Trưởng Tôn của Lăng Trọng Khoan… Lăng Mộ Vân. \n Lăng Hàn nhìn lại nữ tử duy nhất kia, cho dù lấy ánh mắt Thiên Nhân Cảnh kiếp trước của hắn, hai mắt cũng sáng ngời, cô gái này thật đẹp, mắt như thu thủy, da trắng như tuyết, dung nhan chim sa cá lăn, cũng khoảng mười bảy mười tám tuổi, nhưng đã có phong thái họa quốc ương dân. \n Chỉ là vẻ mặt của nàng quá lạnh, phảng phất như một tòa băng sơn, bài xích bất luận người nào tiếp cận. \n Thiếu nữ này tất nhiên chính là người của Hổ Dương Học Viện, tới rất vừa vặn. \n Hả? \n Con ngươi của Lăng Hàn hơi phóng to, hắn phát hiện một sự tình càng vừa vặn, khóe miệng không khỏi lộ ra một nụ cười. \n Song phương phân chủ khách ngồi xuống, vài tên thị nữ dâng trà thơm, cung kính đứng hầu ở bên cạnh năm người. \n - Người mà Lăng Gia các ngươi chuẩn bị đưa đi học viện đã chuẩn bị kỹ càng chưa? \n Lưu Vũ Đồng mở miệng nói, âm thanh lành lạnh lại êm tai, còn có một tia xem thường. Nàng ghét nhất chính là hành vi thương lượng cửa sau, tuy phụng lệnh mà đến, nhưng đối với sư đệ tương lai kia lại không có chút hảo cảm. \n - Chuẩn bị kỹ càng, chuẩn bị kỹ càng! \n Lăng Trọng Khoan liền vội vàng nói, tuy tuổi tác của hắn đủ để làm gia gia của thiếu nữ, nhưng cảnh giới của song phương lại ngang nhau, đều là Tụ Nguyên Cảnh. \n Võ không trưởng ấu, cường giả vi tôn. \n Thậm chí, Lăng Trọng Khoan có loại cảm giác, tu vi của thiếu nữ này còn cao hơn hắn một ít, hắn là Tụ Nguyên tầng sáu, mà thiếu nữ, có khả năng là tầng bảy, thậm chí tầng tám. \n Điều này cũng làm cho hắn càng thêm bức thiết muốn đưa Tôn Tử của mình tiến vào Hổ Dương Học Viện, không ra mấy năm, tất có thể vượt qua Lăng Đông Hành, giúp hắn đoạt lại vị trí Gia chủ. \n - Mộ Vân, còn không mau tới bái kiến Lưu sư tỷ! \n Lão gia hoả quay đầu nói với Lăng Mộ Vân. \n - Vâng, gia gia! \n Lăng Mộ Vân mười phần cung kính, chắp tay nói với Lưu Vũ Đồng. \n - Mộ Vân bái kiến Lưu sư tỷ! \n Ánh mắt của hắn có một tia hừng hực, đối với mỹ nữ lãnh diễm, lại vô cùng mạnh mẽ kia tràn ngập dã tâm. \n Hắn tin tưởng, chỉ cần có thể ở chung nhiều chút thời gian, tất có thể đoạt được tâm của mỹ nhân. \n Lưu Vũ Đồng hơi kinh ngạc, nàng nhớ người mà Lăng Gia thương lượng cửa sau tên Lăng Hàn. Có điều, cái này cùng nàng có quan hệ gì, nàng chỉ phụ trách đến dẫn người về học viện mà thôi. \n - Nếu chuẩn bị kỹ càng,vậy liền lên đường đi. \n Nàng lạnh nhạt nói. \n - Lưu tiểu thư, xin ở lại hàn xá thêm mấy ngày, cho chúng ta bày tỏ tâm ý a. \n Lăng Trọng Khoan vội vàng nói, hắn muốn kéo quan hệ với thiếu nữ này, ngày sau có thể chăm sóc cháu trai một chút. \n - Không cần! \n Lưu Vũ Đồng lạnh lùng từ chối, liền muốn xoay người rời đi. \n - Tạm thời dừng chân! \n Một thanh âm vang lên, Lăng Hàn bước ra ngoài. \n Sắc mặt của bốn người Lăng Trọng Khoan đều hơi có chút biến hóa, mặc kệ bọn họ xem thường phế vật Lăng Gia này ra sao, nhưng hiện tại bọn hắn là tặc, làm kẻ trộm đương nhiên sẽ có chút chột dạ. \n - Hàn đệ, không phải ngươi bị thương sao, nhanh trở về tĩnh dưỡng a. \n Lăng Mộ Vân phản ứng cực nhanh, bước đến bên người Lăng Hàn, đưa tay tóm tới, hắn muốn hạn chế Lăng Hàn ngay lập tức, không cho đối phương có cơ hội mở miệng. \n Hắn là Luyện Thể tầng bảy, thực lực tuyệt đối không phải Trương Viễn có thể sánh được."',
        createdAt: '05/12/2024',
        isLocked: true
      }
    ]
  },
];