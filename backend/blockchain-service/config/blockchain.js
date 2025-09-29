import Web3 from 'web3';
import { createRequire } from 'module';
import env from './env.js';

const require = createRequire(import.meta.url);

// Import contract ABIs
const BankABI = require('../artifacts/contracts/Bank.sol/Bank.json').abi;
const BankTokenABI = require('../artifacts/contracts/BankToken.sol/BankToken.json').abi;

// Initialize web3 with EIP-1559 disabled and connection validation
let web3;
let bank;
let token;
let isBlockchainConnected = false;

// Initialize blockchain connection
async function initializeBlockchain() {
  try {
    console.log('Attempting to connect to blockchain at:', env.rpcUrl);
    web3 = new Web3(env.rpcUrl, {
      transactionType: '0x0', // Force legacy transactions
      timeout: 5000 // 5 second timeout
    });

    // Test connection with timeout
    const timeoutPromise = new Promise((_, reject) =>
      setTimeout(() => reject(new Error('Connection timeout')), 5000)
    );

    await Promise.race([web3.eth.net.isListening(), timeoutPromise]);
    
    console.log('✓ Blockchain connection successful');
    isBlockchainConnected = true;
    
    // Initialize contract instances only if connected
    bank = new web3.eth.Contract(BankABI, env.bankAddress);
    token = new web3.eth.Contract(BankTokenABI, env.tokenAddress);
    
    return true;
  } catch (error) {
    console.warn('⚠ Blockchain connection failed, running in offline mode:', error.message);
    isBlockchainConnected = false;
    return false;
  }
}

// Initialize connection
initializeBlockchain();

// await token.methods.transfer(env.bankAddress, web3.utils.toWei('1000000', 'ether'))
// .send({
//   from: env.bankOwnerAddress,
//   gas: env.defaultGas,
//   type: '0x0'
// });

// Add bank owner to wallet if private key is available
if (env.bankOwnerPrivateKey) {
  web3.eth.accounts.wallet.add(env.bankOwnerPrivateKey);
  console.log('Bank owner added to wallet');
}

export { web3, bank, token, isBlockchainConnected, initializeBlockchain };