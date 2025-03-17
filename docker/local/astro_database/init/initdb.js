
// initdb for mongodb
// Connect to the MongoDB server (local or remote)

db = connect("mongodb://root:12345@localhost:27017");

db = db.getSiblingDB("accountServiceDatabase");
// // Create a collection named 'ticket'
db.createCollection("role");

// Insert documents into the 'ticket' collection
db.role.insertMany([
  {
    roleId: "ROL0001",
    roleName: "ADMIN",
    description: "Admin role with full permissions",
    created: {
      $date: "2025-03-10T04:34:07.547Z",
    },
    updated: {
      $date: "2025-03-10T04:34:07.547Z",
    },
    _class: "com.account.account_service.models.RoleEntity",
  },
  {
    roleId: "ROL0002",
    roleName: "USER",
    description: "Standard user with limited permissions",
    created: {
      $date: "2025-03-11T02:51:46.346Z",
    },
    updated: {
      $date: "2025-03-11T02:51:46.346Z",
    },
    _class: "com.account.account_service.models.RoleEntity",
  },
  {
    roleId: "ROL0003",
    roleName: "AUTHOR",
    description: "Content creator with publishing rights",
    created: {
      $date: "2025-03-11T02:51:49.176Z",
    },
    updated: {
      $date: "2025-03-11T02:51:49.176Z",
    },
    _class: "com.account.account_service.models.RoleEntity",
  },
]);

db = db.getSiblingDB("ManagementDatabase");

db.createCollection("sequences");

db.sequences.insertMany([
  {
    _id: "role",
    seq: 4,
  },
]);

