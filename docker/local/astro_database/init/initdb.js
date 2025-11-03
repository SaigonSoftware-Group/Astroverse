db = connect("mongodb+srv://ThanhDat:dat@astroverse.lcquvtw.mongodb.net/");

db = db.getSiblingDB("accountServiceDatabase");
db.createCollection("role");

// Insert documents into the 'ticket' collection
db.role.insertMany([
  {
    roleId: "ROL0001",
    roleName: "ADMIN",
    description: "Admin role with full permissions",
    created: ISODate("2025-03-10T04:34:07.547Z"),
    updated: ISODate("2025-03-10T04:34:07.547Z"),
    _class: "com.account.account_service.models.RoleEntity",
  },
  {
    roleId: "ROL0002",
    roleName: "USER",
    description: "Standard user with limited permissions",
    created: ISODate("2025-03-11T02:51:46.346Z"),
    updated: ISODate("2025-03-11T02:51:46.346Z"),
    _class: "com.account.account_service.models.RoleEntity",
  },
  {
    roleId: "ROL0003",
    roleName: "AUTHOR",
    description: "Content creator with publishing rights",
    created: ISODate("2025-03-11T02:51:49.176Z"),
    updated: ISODate("2025-03-11T02:51:49.176Z"),
    _class: "com.account.account_service.models.RoleEntity",
  },
]);

db.account.insertOne({
  accountId: "ACC0000000",
  email: "locle1907@gmail.com",
  username: "locle1907",
  password: "10000:6MrmruK0aRuwbkHBqv3p8w==:bs2v4zDF5+V7Ip+syyHqFkYQu/4M+Ry7VZTZJRFJDAwoKu+0YQj52n9CXeFlnMc77BU3UhcX6xbvdgEJq9s1Qg==",
  alias: "Admin",
  roleIdList: ["ROL0001"],
  status: "ACTIVE",
});

db = db.getSiblingDB("ManagementDatabase");

db.createCollection("sequences");

db.sequences.insertMany([
  {
    _id: "role",
    seq: 4,
  },
]);
