export type VoucherStatus = 'active' | 'expired' | 'used';

export interface Voucher {
  id: number;
  code: string;
  name: string;
  description: string;
  discountValue: number;
  discountType: 'percentage' | 'fixed';
  condition: string;
  quantity: number;
  startDate: string;
  endDate: string;
  status: VoucherStatus;
  usageCount?: number;
}

// Sample voucher data
export const vouchersData: Voucher[] = [
  {
    id: 1,
    code: 'NEWUSER10',
    name: 'Giảm 10% cho người dùng mới',
    description: 'Voucher dành riêng cho người dùng mới đăng ký tài khoản trên website truyện',
    discountValue: 10,
    discountType: 'percentage',
    condition: 'Áp dụng cho lần mua đầu tiên',
    quantity: 50,
    startDate: '01/12/2024',
    endDate: '31/12/2024',
    status: 'active'
  },
  {
    id: 2,
    code: 'BLACKFRIDAY50',
    name: 'Ưu đãi Black Friday 50%',
    description: 'Giảm giá đặc biệt nhân dịp Black Friday',
    discountValue: 50,
    discountType: 'percentage',
    condition: 'Áp dụng cho mọi đơn hàng',
    quantity: 0,
    startDate: '01/12/2024',
    endDate: '31/12/2024',
    status: 'used'
  },
  {
    id: 3,
    code: 'CHRISTMAS20',
    name: 'Giảm 20% dịp Giáng Sinh',
    description: 'Khuyến mãi đặc biệt dịp lễ Giáng Sinh',
    discountValue: 20,
    discountType: 'percentage',
    condition: 'Đơn hàng từ 100$ trở lên',
    quantity: 100,
    startDate: '01/12/2024',
    endDate: '31/12/2024',
    status: 'active'
  },
  {
    id: 4,
    code: 'AUTUMN25',
    name: 'Giảm 25% nhân dịp mùa thu',
    description: 'Ưu đãi đặc biệt cho mùa thu này',
    discountValue: 25,
    discountType: 'percentage',
    condition: 'Đơn hàng từ 200$ trở lên',
    quantity: 50,
    startDate: '01/12/2023',
    endDate: '31/12/2023',
    status: 'expired'
  },
  {
    id: 5,
    code: 'VIPPREMIUM5',
    name: 'Giảm 10% cho người dùng mới',
    description: 'Ưu đãi dành cho tài khoản VIP Premium',
    discountValue: 10,
    discountType: 'percentage',
    condition: 'Áp dụng cho lần mua đầu tiên',
    quantity: 50,
    startDate: '01/12/2024',
    endDate: '31/12/2024',
    status: 'active'
  },
  {
    id: 6,
    code: 'VIPPREMIUM6',
    name: 'Giảm 10% cho người dùng mới',
    description: 'Ưu đãi dành cho tài khoản VIP Premium',
    discountValue: 10,
    discountType: 'percentage',
    condition: 'Áp dụng cho lần mua đầu tiên',
    quantity: 50,
    startDate: '01/12/2024',
    endDate: '31/12/2024',
    status: 'active'
  }
];

export const getVouchers = () => vouchersData;
export const getVoucherById = (id: number) => vouchersData.find(voucher => voucher.id === id);

// Simulated API functions
export const createVoucher = (voucher: Omit<Voucher, 'id'>) => {
  const newVoucher = {
    ...voucher,
    id: vouchersData.length + 1
  };
  vouchersData.push(newVoucher);
  return newVoucher;
};

export const updateVoucher = (id: number, updatedData: Partial<Voucher>) => {
  const index = vouchersData.findIndex(voucher => voucher.id === id);
  if (index !== -1) {
    vouchersData[index] = { ...vouchersData[index], ...updatedData };
    return vouchersData[index];
  }
  return null;
};

export const deleteVoucher = (id: number) => {
  const index = vouchersData.findIndex(voucher => voucher.id === id);
  if (index !== -1) {
    const deletedVoucher = vouchersData[index];
    vouchersData.splice(index, 1);
    return deletedVoucher;
  }
  return null;
};
