export type TransactionStatus = "success" | "failed";
export type TransactionType = "Nạp tiền" | "Nâng Premium" | "Mua truyện";
export type TransactionCurrency = "VND" | "Sao";

export interface Transaction {
  id: string;
  stt: number;
  transactionId: string;
  username: string;
  type: TransactionType;
  amount: number;
  currency: TransactionCurrency;
  paymentMethod: string;
  status: TransactionStatus;
  date: string;
}

export const transactionData: Transaction[] = [
  {
    id: "1",
    stt: 1,
    transactionId: "GD0001",
    username: "nguyenvana",
    type: "Nạp tiền",
    amount: 50000,
    currency: "VND",
    paymentMethod: "Ví điện tử",
    status: "success",
    date: "01/12/2024 8:23"
  },
  {
    id: "2",
    stt: 2,
    transactionId: "GD0002",
    username: "thienvucanh",
    type: "Nâng Premium",
    amount: 1000,
    currency: "Sao",
    paymentMethod: "Sao",
    status: "success",
    date: "01/10/2024 13:23"
  },
  {
    id: "3",
    stt: 3,
    transactionId: "GD0003",
    username: "nguyenlinhhuyen",
    type: "Mua truyện",
    amount: 30,
    currency: "Sao",
    paymentMethod: "Sao",
    status: "success",
    date: "01/02/2024 8:23"
  },
  {
    id: "4",
    stt: 4,
    transactionId: "GD0004",
    username: "docgiabongdem",
    type: "Mua truyện",
    amount: 50,
    currency: "Sao",
    paymentMethod: "Sao",
    status: "failed",
    date: "01/02/2024 7:03"
  },
  {
    id: "5",
    stt: 5,
    transactionId: "GD0005",
    username: "hoangtrungkiem",
    type: "Nạp tiền",
    amount: 100000,
    currency: "VND",
    paymentMethod: "Ví điện tử",
    status: "success",
    date: "01/12/2023 8:23"
  },
  {
    id: "6",
    stt: 6,
    transactionId: "GD0006",
    username: "kiepmongphieudu",
    type: "Nâng Premium",
    amount: 1000,
    currency: "Sao",
    paymentMethod: "Sao",
    status: "success",
    date: "01/12/2022 8:23"
  }
];