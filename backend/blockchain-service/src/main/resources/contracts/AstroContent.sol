// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract AstroContent {
    // Structure to store purchase records
    struct Purchase {
        string purchaseId;  // Same as transaction ID in your system
        address buyer;
        string contentId;   // Novel or chapter ID
        uint256 amount;
        uint256 timestamp;
    }
    
    // Mapping from purchase ID to Purchase details
    mapping(string => Purchase) public purchases;
    
    // Event emitted when purchase is recorded
    event PurchaseRecorded(string purchaseId, address buyer, string contentId);
    
    // Record a purchase
    function recordPurchase(string memory _purchaseId, string memory _contentId) public payable {
        // Store purchase information
        purchases[_purchaseId] = Purchase({
            purchaseId: _purchaseId,
            buyer: msg.sender,
            contentId: _contentId,
            amount: msg.value,
            timestamp: block.timestamp
        });
        
        // Emit event
        emit PurchaseRecorded(_purchaseId, msg.sender, _contentId);
    }
    
    // Verify if an address owns specific content
    function verifyOwnership(address _buyer, string memory _contentId) public view returns (bool) {
        // Iterate through purchases (simplified approach)
        // In production, you'd use more efficient data structures
        string[] memory purchaseIds = getPurchaseIds();
        for (uint i = 0; i < purchaseIds.length; i++) {
            Purchase memory purchase = purchases[purchaseIds[i]];
            if (purchase.buyer == _buyer && 
                keccak256(abi.encodePacked(purchase.contentId)) == keccak256(abi.encodePacked(_contentId))) {
                return true;
            }
        }
        return false;
    }
    
    // Helper function (simplified for demonstration)
    function getPurchaseIds() private view returns (string[] memory) {
        // In a real implementation, you would maintain an array of purchase IDs
        // This is just a placeholder
        string[] memory ids = new string[](0);
        return ids;
    }
}