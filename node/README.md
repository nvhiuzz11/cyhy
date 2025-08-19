# ZXY268 Vehicle Control API

Node.js API để điều khiển xe qua hệ thống tracking ZXY268 dựa trên phân tích source code Android app.

## 🚀 Quick Start

### 1. Cài đặt dependencies
```bash
cd /Users/admin/Downloads/cyhy/node
npm install
```

### 2. Khởi động server
```bash
npm start
# hoặc
npm run dev  # for development with nodemon
```

API sẽ chạy trên `http://localhost:3000`

## 📡 API Endpoints

### Authentication

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "your_username",
  "password": "your_password",
  "deviceInfo": {
    "manufacturer": "iPhone",
    "model": "iPhone 14",
    "release": "16.0"
  }
}
```

#### Quick Login (Free Account)
```http
POST /api/auth/login/free
```
Sử dụng tài khoản free `888888/123456` đã hardcoded trong app.

#### Logout
```http
POST /api/auth/logout
Authorization: Bearer <token>
```

### Vehicle Control

**Tất cả endpoints vehicle cần Authorization header:**
```
Authorization: Bearer <token_from_login>
```

#### Khóa xe
```http
POST /api/vehicle/lock
```

#### Mở khóa xe
```http
POST /api/vehicle/unlock
```

#### Khởi động xe
```http
POST /api/vehicle/start
```

#### Tắt máy xe
```http
POST /api/vehicle/stop
```

#### Tìm xe (Còi/Đèn)
```http
POST /api/vehicle/find
```

#### Mở cốp xe
```http
POST /api/vehicle/trunk/open
```

#### Lấy trạng thái xe
```http
GET /api/vehicle/status
```

#### Lệnh tùy chỉnh
```http
POST /api/vehicle/command
Content-Type: application/json

{
  "code": "303120",
  "mode": 1,
  "description": "Start engine"
}
```

## 🔧 Command Codes

Dựa trên phân tích source code:

- `303101` - Tìm xe (寻车/Find Vehicle)
- `303110` - Khóa/Mở khóa xe (锁车/Lock Vehicle)
- `303120` - Khởi động/Tắt máy xe (启动/Start Engine)
- `303130` - Mở cốp xe (estimated)
- `901011` - Truy vấn trạng thái (History/Status Query)

## 🛡️ Security Features

### Authentication Flow
1. **Login**: Username/Password → SHA1 hash
2. **Session**: Server trả về `uid`, `ssk`, `txnkey`
3. **Requests**: JSON + HMAC-SHA1 signature
4. **Validation**: Server verify HMAC với shared `txnkey`

### TCP Protocol
- **Primary**: `s1.zxy268.com:3050`
- **Backup**: `s1.htrack.cn:3050`
- **Fallback**: `www.topm2m.net:3050`

## 📱 Example Usage

### 1. Login
```bash
curl -X POST http://localhost:3000/api/auth/login/free
```

Response:
```json
{
  "success": true,
  "message": "Free account login successful",
  "token": "eyJ1aWQiOiI4ODg4ODgiLCJ0aW1lc3RhbXAiOjE2OTk5OTk5OTl9",
  "session": {
    "uid": "888888",
    "deviceCount": 1,
    "loginTime": 1699999999
  }
}
```

### 2. Khởi động xe
```bash
curl -X POST http://localhost:3000/api/vehicle/start \
  -H "Authorization: Bearer eyJ1aWQiOiI4ODg4ODgiLCJ0aW1lc3RhbXAiOjE2OTk5OTk5OTl9"
```

### 3. Kiểm tra trạng thái
```bash
curl -X GET http://localhost:3000/api/vehicle/status \
  -H "Authorization: Bearer eyJ1aWQiOiI4ODg4ODgiLCJ0aW1lc3RhbXAiOjE2OTk5OTk5OTl9"
```

## 🔍 API Documentation

Truy cập `http://localhost:3000/api` để xem full documentation với examples.

## ⚙️ Configuration

File `.env`:
```env
PORT=3000
ZXY_HOST=s1.zxy268.com
ZXY_BACKUP_HOST=s1.htrack.cn
ZXY_FALLBACK_HOST=www.topm2m.net
ZXY_COMMAND_PORT=3050
ZXY_STATUS_PORT=3010
FREE_USERNAME=888888
FREE_PASSWORD_HASH=1F82C942BEFDA29B6ED487A51DA199F78FCE7F05
```

## 🚨 Important Notes

1. **Authentication**: API sử dụng same authentication mechanism như Android app
2. **TCP Protocol**: Giao tiếp qua TCP socket, không phải HTTP REST
3. **Certificate Pinning**: Production app có SSL pinning, cần bypass nếu test thật
4. **Rate Limiting**: Server có thể có rate limiting, tránh spam requests
5. **Session Management**: Session expire sau 24h, cần login lại

## 🧪 Testing

```bash
# Health check
curl http://localhost:3000/health

# API documentation
curl http://localhost:3000/api

# Free login test
curl -X POST http://localhost:3000/api/auth/login/free
```

## 📁 Project Structure

```
/node/
├── package.json
├── server.js              # Main server
├── .env                   # Configuration
├── utils/
│   ├── crypto.js         # SHA1, HMAC, UUID utils
│   └── dateTime.js       # Date/time formatting
├── services/
│   ├── tcpClient.js      # TCP socket client
│   ├── authService.js    # Authentication logic
│   └── vehicleService.js # Vehicle control logic
└── routes/
    ├── auth.js           # Auth endpoints
    └── vehicle.js        # Vehicle endpoints
```

## ⚠️ Disclaimer

API này được tạo cho mục đích nghiên cứu và testing dựa trên phân tích source code. Sử dụng có trách nhiệm và tuân thủ các quy định pháp luật.