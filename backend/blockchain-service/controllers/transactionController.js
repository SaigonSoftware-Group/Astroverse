// --- controllers/transactionController.js ---
import TransactionService from '../services/transactionService.js';
import { verifyTransaction } from '../callback/transactionCallback.js';

export async function deposit(req, res) {
  try {
    const { address, amount, transactionId } = req.body;

    const result = await TransactionService.handleDeposit(address, amount);
    await verifyTransaction(transactionId);

    res.json(result);
  } catch (error) {
    res.status(error.status || 500).json({ error: error.message });
  }
}

export async function transfer(req, res) {
  try {
    console.log('req.body:', req.body);
    const { fromAddress, toAddress, amount, share, transactionId } = req.body;

    const result = await TransactionService.handleTransfer(fromAddress, toAddress, amount, share);
    console.log('result:', result);
    await verifyTransaction(transactionId);

    res.json(result);
  } catch (error) {
    res.status(error.status || 500).json({ error: error.message });
  }
}

export async function withdraw(req, res) {
  try {
    const { address, amount, share, transactionId } = req.body;
    const result = await TransactionService.handleWithdraw(address, amount, share);
    await verifyTransaction(transactionId);

    res.json(result);
  } catch (error) {
    res.status(error.status || 500).json({ error: error.message });
  }
}

export async function getTransactionHistory(req, res) {
  try {
    const { address } = req.params;
    const transactions = await TransactionService.handleGetTransactionHistory(address);
    res.json(transactions);
  } catch (error) {
    res.status(error.status || 500).json({ error: error.message });
  }
}
