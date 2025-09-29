import crypto from 'crypto';
import { web3, bank, isBlockchainConnected } from '../config/blockchain.js';
import env from '../config/env.js';
import { getTokenBalance } from './tokenModel.js';
import User from '../schemas/userSchema.js';
import KeyUtil from '../utils/keyUtils.js';

export async function checkUserExists(address) {
    try {
        if (!isBlockchainConnected || !bank) {
            console.warn('⚠ Blockchain not connected, checking user in database only');
            const user = await User.findOne({ address: address });
            return !!user;
        }
        const userData = await bank.methods.users(address).call();
        return userData.exists;
    } catch (error) {
        console.warn('⚠ Blockchain call failed, falling back to database check:', error.message);
        const user = await User.findOne({ address: address });
        return !!user;
    }
}

export async function getUserDetails(address) {
    try {
        if (!isBlockchainConnected || !bank) {
            console.warn('⚠ Blockchain not connected, getting user details from database only');
            const user = await User.findOne({ address: address });
            if (!user) return null;
            
            return {
                address,
                username: user.username,
                email: user.email,
                createdAt: user.createdAt ? user.createdAt.toISOString() : new Date().toISOString(),
                balance: '0' // No balance info without blockchain
            };
        }

        const userData = await bank.methods.users(address).call();

        if (!userData.exists) {
            return null;
        }

        const balance = await getTokenBalance(address);

        return {
            address,
            username: userData.username,
            email: userData.email,
            createdAt: new Date(Number(userData.createdAt) * 1000).toISOString(),
            balance: web3.utils.fromWei(balance, 'ether')
        };
    } catch (error) {
        console.warn(`⚠ Blockchain call failed for ${address}, falling back to database:`, error.message);
        try {
            const user = await User.findOne({ address: address });
            if (!user) return null;
            
            return {
                address,
                username: user.username,
                email: user.email,
                createdAt: user.createdAt ? user.createdAt.toISOString() : new Date().toISOString(),
                balance: '0' // No balance info without blockchain
            };
        } catch (dbError) {
            console.error(`Failed to get details from database for ${address}:`, dbError.message);
            throw dbError;
        }
    }
}

export async function getAllUsers() {
    try {
        if (!isBlockchainConnected || !bank) {
            console.warn('⚠ Blockchain not connected, getting users from database only');
            const users = await User.find({});
            return users.map(user => ({
                address: user.address,
                username: user.username,
                email: user.email,
                createdAt: user.createdAt ? user.createdAt.toISOString() : new Date().toISOString(),
                balance: '0' // No balance info without blockchain
            }));
        }

        const userCount = await bank.methods.getUserCount().call();
        const users = [];

        for (let i = 0; i < Number(userCount); i++) {
            const address = await bank.methods.userAddresses(i).call();
            const user = await getUserDetails(address);

            if (user) {
                users.push(user);
            }
        }

        return users;
    } catch (error) {
        console.warn('⚠ Blockchain call failed, falling back to database:', error.message);
        try {
            const users = await User.find({});
            return users.map(user => ({
                address: user.address,
                username: user.username,
                email: user.email,
                createdAt: user.createdAt ? user.createdAt.toISOString() : new Date().toISOString(),
                balance: '0' // No balance info without blockchain
            }));
        } catch (dbError) {
            console.error('Failed to get users from database:', dbError.message);
            throw dbError;
        }
    }
}

export async function getUserByUsername(username) {
    try {
        if (!isBlockchainConnected || !bank) {
            console.warn('⚠ Blockchain not connected, searching user in database only');
            const user = await User.findOne({ username: username });
            if (!user) return null;
            
            return {
                address: user.address,
                username: user.username,
                email: user.email,
                createdAt: user.createdAt ? user.createdAt.toISOString() : new Date().toISOString(),
                balance: '0' // No balance info without blockchain
            };
        }

        const address = await bank.methods.usernameToAddress(username).call();

        if (address === '0x0000000000000000000000000000000000000000') {
            return null;
        }

        return getUserDetails(address);
    } catch (error) {
        console.warn(`⚠ Blockchain call failed for username ${username}, falling back to database:`, error.message);
        try {
            const user = await User.findOne({ username: username });
            if (!user) return null;
            
            return {
                address: user.address,
                username: user.username,
                email: user.email,
                createdAt: user.createdAt ? user.createdAt.toISOString() : new Date().toISOString(),
                balance: '0' // No balance info without blockchain
            };
        } catch (dbError) {
            console.error(`Failed to get user by username ${username} from database:`, dbError.message);
            throw dbError;
        }
    }
}

export async function createUser(username, email = '') {
    try {
        // Check blockchain connection first
        if (!isBlockchainConnected || !web3 || !bank) {
            console.warn('⚠ Blockchain not connected, creating user in offline mode');
            
            // Create account locally without blockchain transactions
            const newAccount = web3 ? web3.eth.accounts.create() : {
                address: '0x' + crypto.randomBytes(20).toString('hex'),
                privateKey: '0x' + crypto.randomBytes(32).toString('hex')
            };

            const { dbShare, userShare1, userShare2, userShare3, encryptedPrivateKey } = KeyUtil.processPrivateKey(newAccount.privateKey);

            await User.create({
                address: newAccount.address,
                username,
                email,
                encryptedPrivateKey: encryptedPrivateKey,
                dbShare: dbShare,
            });

            return {
                username,
                email,
                address: newAccount.address,
                shares: [userShare1, userShare2, userShare3]
            };
        }

        // Create a new account
        const newAccount = web3.eth.accounts.create();

        // Add to wallet for signing
        web3.eth.accounts.wallet.add(newAccount.privateKey);
        
        console.log("newAccount", newAccount);
        console.log("env.bankOwnerAddress", env.bankOwnerAddress);
        console.log("newAccount.address", newAccount.address);
        
        try {
            // Fund with ETH for gas
            await web3.eth.sendTransaction({
                from: env.bankOwnerAddress,
                to: newAccount.address,
                value: web3.utils.toWei('0.5', 'ether'),
                gas: 21000,
                type: '0x0'
            });

            // Register user on blockchain
            await bank.methods.createUser(newAccount.address, username, email)
                .send({
                    from: env.bankOwnerAddress,
                    gas: env.defaultGas,
                    type: '0x0'
                });
        } catch (blockchainError) {
            console.warn('⚠ Blockchain transaction failed, but continuing with local user creation:', blockchainError.message);
        }

        const { dbShare, userShare1, userShare2, userShare3, encryptedPrivateKey } = KeyUtil.processPrivateKey(newAccount.privateKey);

        await User.create({
            address: newAccount.address,
            username,
            email,
            encryptedPrivateKey: encryptedPrivateKey,
            dbShare: dbShare,
        });

        return {
            username,
            email,
            address: newAccount.address,
            shares: [userShare1, userShare2, userShare3]
        };
    } catch (error) {
        console.error('Error creating user:', error.message);
        throw error;
    }
}

export async function changeUsername(address, newUsername, sender) {
    // Always update database
    await User.updateOne(
        { address: address },
        { username: newUsername },
        { new: true }
    );

    // Try to update on blockchain if connected
    if (!isBlockchainConnected || !bank) {
        console.warn('⚠ Blockchain not connected, username updated in database only');
        return { success: true, message: 'Username updated in database (blockchain offline)' };
    }

    try {
        return await bank.methods.changeUsername(address, newUsername)
            .send({
                from: sender,
                gas: env.defaultGas,
                type: '0x0'
            });
    } catch (error) {
        console.warn('⚠ Blockchain transaction failed for username change, but database updated:', error.message);
        return { success: true, message: 'Username updated in database (blockchain failed)' };
    }
}

export async function changeEmail(address, newEmail, sender) {
    // Always update database
    await User.updateOne(
        { address: address },
        { email: newEmail },
        { new: true }
    );

    // Try to update on blockchain if connected
    if (!isBlockchainConnected || !bank) {
        console.warn('⚠ Blockchain not connected, email updated in database only');
        return { success: true, message: 'Email updated in database (blockchain offline)' };
    }

    try {
        return await bank.methods.changeEmail(address, newEmail)
            .send({
                from: sender,
                gas: env.defaultGas,
                type: '0x0'
            });
    } catch (error) {
        console.warn('⚠ Blockchain transaction failed for email change, but database updated:', error.message);
        return { success: true, message: 'Email updated in database (blockchain failed)' };
    }
}