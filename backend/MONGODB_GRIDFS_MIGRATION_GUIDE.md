# MongoDB GridFS Migration Guide

## Tổng quan

Dự án Astroverse đã chuyển đổi từ AWS S3 sang MongoDB GridFS để lưu trữ ảnh. File này mô tả các thay đổi và hướng dẫn sử dụng.

---

## 📋 Các thay đổi chính

### 1. **Services mới**

#### Content Service
- `MongoImageService.java` - Service quản lý upload/download ảnh bìa novel
- `GridFsConfig.java` - Configuration cho GridFS
- `S3ToMongoMigrationService.java` - Script migration từ S3 (optional)

#### Account Service  
- `MongoImageService.java` - Service quản lý upload/download avatar
- `GridFsConfig.java` - Configuration cho GridFS
- `S3ToMongoMigrationService.java` - Script migration từ S3 (optional)

### 2. **API Endpoints mới**

#### Content Service (Novel Images)

**Upload Image:**
```
POST /api/v1/novel/upload
Content-Type: multipart/form-data
Body: file (max 5MB, jpeg/png/gif/webp)

Response:
{
  "success": true,
  "payload": "http://localhost:8080/api/v1/novel/image/65f1a2b3c4d5e6f7g8h9i0j1",
  "timestamp": "2025-10-01T10:30:00"
}
```

**Get Image:**
```
GET /api/v1/novel/image/{fileId}

Response: Binary image data with proper Content-Type header
Cache-Control: max-age=31536000 (1 year)
```

**Delete Image:**
```
DELETE /api/v1/novel/image/{fileId}

Response:
{
  "success": true,
  "payload": null,
  "timestamp": "2025-10-01T10:30:00"
}
```

#### Account Service (Avatar Images)

**Upload Avatar:**
```
POST /api/v1/account/upload
Content-Type: multipart/form-data
Body: file (max 5MB, jpeg/png/gif/webp)

Response:
{
  "success": true,
  "payload": "http://localhost:8080/api/v1/account/image/65f1a2b3c4d5e6f7g8h9i0j1",
  "timestamp": "2025-10-01T10:30:00"
}
```

**Get Avatar:**
```
GET /api/v1/account/image/{fileId}

Response: Binary image data with proper Content-Type header
Cache-Control: max-age=31536000 (1 year)
```

**Delete Avatar:**
```
DELETE /api/v1/account/image/{fileId}

Response:
{
  "success": true,
  "payload": null,
  "timestamp": "2025-10-01T10:30:00"
}
```

### 3. **Configuration Changes**

AWS S3 configuration đã được comment out trong:
- `backend/config-server/src/main/resources/config/account-service.yaml`
- `backend/config-server/src/main/resources/config/content-service.yaml`

MongoDB URI vẫn giữ nguyên:
```yaml
spring:
  data:
    mongodb:
      uri: mongodb+srv://ThanhDat:dat@astroverse.lcquvtw.mongodb.net/contentServiceDatabase?retryWrites=true&w=majority
      authentication-database: admin
```

---

## 🚀 Cách sử dụng

### Upload ảnh từ Frontend

**Không cần thay đổi code frontend!** API upload vẫn giữ nguyên endpoint và format:

```javascript
// WritingPage.vue hoặc AccountPage.vue
const formData = new FormData();
formData.append('file', file);

const response = await uploadImage(formData);
const imageUrl = response.payload; // URL mới từ MongoDB GridFS
```

### Hiển thị ảnh

Sử dụng URL trả về từ API như bình thường:

```vue
<img :src="novel.coverArt" alt="Cover Art" />
<img :src="user.avatarPath" alt="Avatar" />
```

Browser sẽ tự động fetch ảnh từ MongoDB thông qua các endpoint `/image/{fileId}`.

---

## 🔄 Migration từ S3 sang MongoDB

Nếu bạn có dữ liệu ảnh cũ trên S3, sử dụng migration service:

### Content Service (Novel Cover Images)

```java
@Autowired
private S3ToMongoMigrationService migrationService;

public void runMigration() {
    int migratedCount = migrationService.migrateAllNovelCoverImages();
    System.out.println("Migrated " + migratedCount + " images successfully");
}
```

### Account Service (Avatar Images)

```java
@Autowired
private S3ToMongoMigrationService migrationService;

public void runMigration() {
    int migratedCount = migrationService.migrateAllAccountAvatars();
    System.out.println("Migrated " + migratedCount + " avatars successfully");
}
```

**Lưu ý:** Migration script sẽ:
1. Download ảnh từ S3 URL
2. Upload lên MongoDB GridFS
3. Cập nhật URL trong database
4. Skip các ảnh đã được migrate

---

## 🗄️ MongoDB GridFS Structure

### Collections

GridFS tạo 2 collections tự động:

1. **fs.files** - Metadata của files
   - `_id`: ObjectId của file
   - `filename`: Tên file
   - `contentType`: MIME type
   - `uploadDate`: Thời gian upload
   - `length`: Kích thước file

2. **fs.chunks** - Nội dung file (chia nhỏ thành chunks 255KB)
   - `_id`: ObjectId của chunk
   - `files_id`: Reference đến file trong fs.files
   - `n`: Số thứ tự chunk
   - `data`: Binary data

### Indexes (Recommended)

Chạy trong MongoDB shell để tăng performance:

```javascript
use contentServiceDatabase;
db.fs.files.createIndex({ "filename": 1 });
db.fs.files.createIndex({ "uploadDate": -1 });
db.fs.chunks.createIndex({ "files_id": 1, "n": 1 });

use accountServiceDatabase;
db.fs.files.createIndex({ "filename": 1 });
db.fs.files.createIndex({ "uploadDate": -1 });
db.fs.chunks.createIndex({ "files_id": 1, "n": 1 });
```

---

## 🔍 Kiểm tra và Debug

### Test Upload

```bash
# Content Service
curl -X POST "http://localhost:8080/api/v1/novel/upload" \
  -H "Content-Type: multipart/form-data" \
  -F "file=@/path/to/image.jpg"

# Account Service
curl -X POST "http://localhost:8080/api/v1/account/upload" \
  -H "Content-Type: multipart/form-data" \
  -F "file=@/path/to/avatar.jpg"
```

### Test Download

```bash
# Get image
curl "http://localhost:8080/api/v1/novel/image/65f1a2b3c4d5e6f7g8h9i0j1" \
  --output downloaded_image.jpg

# Check headers
curl -I "http://localhost:8080/api/v1/novel/image/65f1a2b3c4d5e6f7g8h9i0j1"
```

### Xem files trong MongoDB

```javascript
// MongoDB Shell
use contentServiceDatabase;

// Liệt kê tất cả files
db.fs.files.find().pretty();

// Đếm số files
db.fs.files.count();

// Tìm file theo ID
db.fs.files.findOne({ _id: ObjectId("65f1a2b3c4d5e6f7g8h9i0j1") });

// Xóa file
db.fs.chunks.deleteMany({ files_id: ObjectId("65f1a2b3c4d5e6f7g8h9i0j1") });
db.fs.files.deleteOne({ _id: ObjectId("65f1a2b3c4d5e6f7g8h9i0j1") });
```

---

## ⚠️ Lưu ý quan trọng

### Ưu điểm
✅ Đơn giản hóa infrastructure (chỉ cần MongoDB)  
✅ Giảm chi phí (không cần AWS S3)  
✅ Dễ backup (toàn bộ data trong 1 database)  
✅ Không cần thay đổi frontend  

### Nhược điểm
⚠️ Performance có thể chậm hơn S3 với traffic cao  
⚠️ MongoDB storage sẽ tăng nhanh  
⚠️ Backup database sẽ lớn hơn  
⚠️ Khó scale horizontally như S3  

### Best Practices

1. **Caching**: Browser cache được set 1 năm (`max-age=31536000`)
2. **Validation**: Chỉ chấp nhận image/* với max 5MB
3. **Indexes**: Tạo indexes cho performance tốt hơn
4. **Monitoring**: Theo dõi MongoDB storage usage
5. **Backup**: Backup MongoDB thường xuyên

### Khi nào nên quay lại S3?

Cân nhắc quay lại S3 nếu:
- Traffic ảnh > 10,000 requests/day
- Storage > 100GB
- Cần CDN global
- Cần image processing/resizing

---

## 📚 Tài liệu tham khảo

- [MongoDB GridFS Documentation](https://docs.mongodb.com/manual/core/gridfs/)
- [Spring Data MongoDB GridFS](https://docs.spring.io/spring-data/mongodb/docs/current/reference/html/#mongo.gridfs)
- [GridFS Best Practices](https://www.mongodb.com/docs/manual/core/gridfs/#when-to-use-gridfs)

---

## 🆘 Troubleshooting

### Lỗi: "File not found with ID"
- Kiểm tra ObjectId format có đúng không
- Xem file có tồn tại trong `fs.files` collection

### Lỗi: "File size exceeds limit"
- Giới hạn hiện tại là 5MB
- Tăng giới hạn trong `MongoImageService.java` nếu cần

### Lỗi: "Failed to upload file to MongoDB GridFS"
- Kiểm tra MongoDB connection
- Xem MongoDB có đủ disk space không
- Check MongoDB authentication

### Performance chậm
- Tạo indexes (xem phần MongoDB Indexes ở trên)
- Cân nhắc thêm cache layer (Redis)
- Optimize MongoDB configuration

---

## 📝 Changelog

**Version 1.0.0 (October 2025)**
- Initial migration from AWS S3 to MongoDB GridFS
- Added MongoImageService for both services
- Added GridFsConfig
- Added migration scripts
- Updated API controllers and endpoints
- Disabled AWS S3 configuration

---

**Liên hệ:** Nếu có vấn đề, liên hệ team backend để được hỗ trợ.


