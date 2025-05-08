// initdb for mongodb
// Connect to the MongoDB server (local or remote)


db = connect('mongodb://localhost/vetautet');

// // Create a collection named 'ticket'
// db.createCollection('ticket');

// // Insert documents into the 'ticket' collection
// db.ticket.insertMany([
//   {
//     name: 'Đợt Mở Bán Vé Ngày 12/12',
//     desc: 'Sự kiện mở bán vé đặc biệt cho ngày 12/12',
//     start_time: new Date('2024-12-12T00:00:00'),
//     end_time: null,
//     status: 'active',
//     updated_at: new Date(),
//     created_at: new Date()
//   },
//   {
//     name: 'Đợt Mở Bán Vé Ngày 01/01',
//     desc: 'Sự kiện mở bán vé cho ngày đầu năm mới 01/01',
//     start_time: new Date('2025-01-01T00:00:00'),
//     end_time: null,
//     status: 'active',
//     updated_at: new Date(),
//     created_at: new Date()
//   }
// ]);

// // Create a collection named 'ticket_item'
// db.createCollection('ticket_item');

// // Insert documents into the 'ticket_item' collection
// db.ticket_item.insertMany([
//   {
//     name: 'Vé Sự Kiện 12/12 - Hạng Phổ Thông',
//     description: 'Vé phổ thông cho sự kiện ngày 12/12',
//     stock_initial: 1000,
//     stock_available: 500,
//     is_stock_prepared: false
//   },
//   {
//     name: 'Vé Sự Kiện 12/12 - Hạng VIP',
//     description: 'Vé VIP cho sự kiện ngày 12/12',
//     stock_initial: 500,
//     stock_available: 500,
//     is_stock_prepared: true
//   },
//   {
//     name: 'Vé Sự Kiện 01/01 - Hạng Phổ Thông',
//     description: 'Vé phổ thông cho sự kiện ngày 01/01',
//     stock_initial: 2000,
//     stock_available: 1000,
//     is_stock_prepared: false
//   },
//   {
//     name: 'Vé Sự Kiện 01/01 - Hạng VIP',
//     description: 'Vé VIP cho sự kiện ngày 01/01',
//     stock_initial: 1000,
//     stock_available: 1000,
//     is_stock_prepared: true
//   }
// ]);

// // Optionally, you can create indexes or other configurations if needed
// // Example of creating an index on the 'name' field for faster searches
// db.ticket.createIndex({ name: 1 });
// db.ticket_item.createIndex({ name: 1 });

// // Print a success message
// print('Database initialized successfully!');