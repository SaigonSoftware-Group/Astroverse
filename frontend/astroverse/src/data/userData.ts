export interface UserTransaction {
  id: string;
  type: string;
  amount: string;
  status: 'Thành công' | 'Đang xử lý' | 'Thất bại';
  date: string;
}

export interface UserStats {
  storiesRead: number;
  storiesLiked: number;
  storiesFollowed: number;
}

export interface User {
  id: string;
  username: string;
  fullName: string;
  email: string;
  phone: string;
  birthDate?: date; //string
  role: string;
  status: 'Hoạt động' | 'Bị khóa';
  membership: 'Premium' | 'Basic';
  isVerified: boolean;
  createdAt: string;
  transactions?: UserTransaction[];
  stats?: UserStats;
}

  
  export const users: User[] = [
    {
      id: '000001',
      username: 'nguyenvana',
      role: 'Người đọc',
      membership: 'Premium',
      isVerified: true,
      status: 'Hoạt động',
      createdAt: '01/12/2024',
      fullName: 'Nguyễn Văn A',
      birthDate: '03/08/2002',
      email: 'nguyenvana@gmail.com',
      phone: '094561237',
      transactions: [
        {
          id: 'GD00010',
          type: 'Nâng Premium',
          amount: '200,000VND',
          status: 'Thành công',
          date: '01/12/2024 8:23'
        },
        {
          id: 'GD00008',
          type: 'Nạp Tiền',
          amount: '100,000VND',
          status: 'Thành công',
          date: '01/12/2024 8:00'
        }
      ],
      stats: {
        storiesRead: 12,
        storiesLiked: 8,
        storiesFollowed: 4
      }
    },
    {
      id: '000002',
      username: 'trantheb',
      role: 'Tác giả',
      membership: 'Premium',
      isVerified: true,
      status: 'Hoạt động',
      createdAt: '28/11/2024',
      fullName: 'Trần Thế B',
      birthDate: '15/04/1998',
      email: 'trantheb@gmail.com',
      phone: '0912345678'
    },
    {
      id: '000003',
      username: 'leminhtuan',
      role: 'Người đọc',
      membership: 'Premium',
      isVerified: true,
      status: 'Bị khóa',
      createdAt: '15/11/2024',
      fullName: 'Lê Minh Tuấn',
      birthDate: '22/05/1995',
      email: 'leminhtuan@gmail.com',
      phone: '0987654321'
    },
    {
      id: '000004',
      username: 'dinhhoaganh',
      role: 'Tác giả',
      membership: 'Basic',
      isVerified: false,
      status: 'Hoạt động',
      createdAt: '30/10/2024',
      fullName: 'Đinh Hoàng Anh',
      birthDate: '10/10/1999',
      email: 'dinhhoaganh@gmail.com',
      phone: '0967123456'
    },
    {
      id: '000005',
      username: 'phamthithuy',
      role: 'Tác giả',
      membership: 'Premium',
      isVerified: true,
      status: 'Hoạt động',
      createdAt: '01/10/2024',
      fullName: 'Phạm Thị Thủy',
      birthDate: '05/03/1997',
      email: 'phamthithuy@gmail.com',
      phone: '0945678123'
    },
    {
      id: '000006',
      username: 'nguyenhuyhoang',
      role: 'Người đọc',
      membership: 'Basic',
      isVerified: false,
      status: 'Bị khóa',
      createdAt: '20/10/2024',
      fullName: 'Nguyễn Huy Hoàng',
      birthDate: '18/02/2000',
      email: 'nguyenhuyhoang@gmail.com',
      phone: '0932156789'
    }
  ];