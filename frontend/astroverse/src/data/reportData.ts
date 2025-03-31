
export interface Report {
    stt: number;
    id: string;
    type: string;
    target: string;
    date: string;
    status: string;
    processor?: string;
  }
  
  export const reportData: Report[] = [
    {
      stt: 1,
      id: 'BC0001',
      type: 'Truyện sai nội dung',
      target: 'Truyện "Hào quang lụi tàn"',
      date: '01/12/2024 8:23',
      status: 'Đã xử lý',
      processor: 'Admin "LocLe"'
    },
    {
      stt: 2,
      id: 'BC0002',
      type: 'Spam',
      target: 'Tài khoản "hoangtrungkiem"',
      date: '01/12/2024 8:23',
      status: 'Đã xử lý',
      processor: 'Admin "DUY"'
    },
    {
      stt: 3,
      id: 'BC0003',
      type: 'Vi phạm bản quyền',
      target: 'Truyện "Ký ức u buồn"',
      date: '01/12/2024 8:23',
      status: 'Đã xử lý',
      processor: 'Admin "DAT"'
    },
    {
      stt: 4,
      id: 'BC0004',
      type: 'Truyện sai thể loại',
      target: 'Truyện "Hành trình bất tận"',
      date: '01/12/2024 8:23',
      status: 'Chờ xử lý',
      processor: undefined
    },
    {
      stt: 5,
      id: 'BC0005',
      type: 'Từ ngữ không phù hợp',
      target: 'Bình luận trong truyện "Ánh sáng cuối trời"',
      date: '01/12/2024 8:23',
      status: 'Đã xử lý',
      processor: 'Admin "DUY"'
    },
    {
      stt: 6,
      id: 'BC0006',
      type: 'Truyện sai nội dung',
      target: 'Truyện "Hào quang lụi tàn"',
      date: '01/12/2024 8:23',
      status: 'Chờ xử lý',
      processor: undefined
    },
  ];
  