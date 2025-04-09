// Define types and data for vouchers

/**
 * Voucher data type
 * @typedef {Object} Voucher
 * @property {string} id - Unique identifier
 * @property {string} code - Voucher code
 * @property {string} date - Creation date
 * @property {string} description - Voucher description
 * @property {string} discount - Discount amount (percentage or fixed)
 * @property {'Còn hiệu lực' | 'Hết hạn'} status - Voucher status
 * @property {number} used - Number of times used
 * @property {number} limit - Usage limit
 * @property {string} expiry - Expiry date
 */

/**
 * Voucher data
 */
export const vouchers = [
    {
      id: 'VC001',
      code: 'NEWCHAPTER30',
      date: '12/03/2024',
      description: 'Giảm 30% cho độc giả mua chương VIP mới',
      discount: '30%',
      status: 'Còn hiệu lực',
      used: 42,
      limit: 100,
      expiry: '30/06/2024'
    },
    {
      id: 'VC002',
      code: 'VIPWEEK50',
      date: '01/04/2024',
      description: 'Giảm 50% cho gói VIP 1 tuần',
      discount: '50%',
      status: 'Còn hiệu lực',
      used: 18,
      limit: 50,
      expiry: '15/04/2024'
    },
    {
      id: 'VC003',
      code: 'FANS25',
      date: '11/02/2024',
      description: 'Khuyến mãi dành cho người hâm mộ trung thành',
      discount: '25%',
      status: 'Hết hạn',
      used: 75,
      limit: 75,
      expiry: '11/03/2024'
    },
    {
      id: 'VC004',
      code: 'NEWYEAR2024',
      date: '31/12/2023',
      description: 'Khuyến mãi đặc biệt dịp năm mới 2024',
      discount: '40%',
      status: 'Hết hạn',
      used: 120,
      limit: 200,
      expiry: '15/01/2024'
    }
  ];
  
  /**
   * Gets voucher statistics
   * @returns {Object} Statistics for vouchers
   */
  export const getVoucherStats = () => {
    const totalVouchers = vouchers.length;
    const activeVouchers = vouchers.filter(v => v.status === 'Còn hiệu lực').length;
    const totalUsed = vouchers.reduce((acc, v) => acc + v.used, 0);
  
    return {
      totalVouchers,
      activeVouchers,
      totalUsed
    };
  };