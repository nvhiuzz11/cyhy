require('dotenv').config();
const express = require('express');
const bodyParser = require('body-parser');

// Import routes
const authRoutes = require('./routes/auth');
const vehicleRoutes = require('./routes/vehicle');

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(bodyParser.json());
app.use(bodyParser.urlencoded({ extended: true }));

// CORS headers
app.use((req, res, next) => {
    res.header('Access-Control-Allow-Origin', '*');
    res.header('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE, OPTIONS');
    res.header('Access-Control-Allow-Headers', 'Origin, X-Requested-With, Content-Type, Accept, Authorization');
    
    if (req.method === 'OPTIONS') {
        return res.sendStatus(200);
    }
    
    next();
});

// API Routes
app.use('/api/auth', authRoutes);
app.use('/api/vehicle', vehicleRoutes);

// Health check endpoint
app.get('/health', (req, res) => {
    res.json({
        success: true,
        message: 'ZXY268 Vehicle Control API is running',
        timestamp: new Date().toISOString(),
        version: '1.0.0'
    });
});

// API documentation endpoint
app.get('/api', (req, res) => {
    res.json({
        success: true,
        message: 'ZXY268 Vehicle Control API',
        version: '1.0.0',
        endpoints: {
            auth: {
                'POST /api/auth/login': 'Login with username/password',
                'POST /api/auth/login/free': 'Login with free account (888888/123456)',
                'POST /api/auth/logout': 'Logout current session'
            },
            vehicle: {
                'POST /api/vehicle/lock': 'Lock vehicle',
                'POST /api/vehicle/unlock': 'Unlock vehicle',
                'POST /api/vehicle/start': 'Start engine',
                'POST /api/vehicle/stop': 'Stop engine',
                'POST /api/vehicle/find': 'Find vehicle (horn/light)',
                'POST /api/vehicle/trunk/open': 'Open trunk',
                'GET /api/vehicle/status': 'Get vehicle status',
                'POST /api/vehicle/command': 'Execute custom command'
            }
        },
        authentication: {
            method: 'Bearer Token',
            header: 'Authorization: Bearer <token>',
            note: 'Get token from login endpoint'
        },
        examples: {
            login: {
                url: 'POST /api/auth/login',
                body: {
                    username: 'your_username',
                    password: 'your_password',
                    deviceInfo: {
                        manufacturer: 'iPhone',
                        model: 'iPhone 14',
                        release: '16.0'
                    }
                }
            },
            freeLogin: {
                url: 'POST /api/auth/login/free',
                body: {}
            },
            lockVehicle: {
                url: 'POST /api/vehicle/lock',
                headers: {
                    'Authorization': 'Bearer <your_token>'
                }
            },
            customCommand: {
                url: 'POST /api/vehicle/command',
                headers: {
                    'Authorization': 'Bearer <your_token>'
                },
                body: {
                    code: '303120',
                    mode: 1,
                    description: 'Start engine'
                }
            }
        }
    });
});

// Error handling middleware
app.use((error, req, res, next) => {
    console.error('Error:', error);
    res.status(500).json({
        success: false,
        error: 'Internal server error',
        message: process.env.NODE_ENV === 'development' ? error.message : 'Something went wrong'
    });
});

// 404 handler
app.use('*', (req, res) => {
    res.status(404).json({
        success: false,
        error: 'Endpoint not found',
        message: `${req.method} ${req.originalUrl} is not available`
    });
});

// Start server
app.listen(PORT, () => {
    console.log('🚗 ZXY268 Vehicle Control API started');
    console.log(`📡 Server running on port ${PORT}`);
    console.log(`🌐 API Documentation: http://localhost:${PORT}/api`);
    console.log(`❤️  Health Check: http://localhost:${PORT}/health`);
    console.log('');
    console.log('Available endpoints:');
    console.log('  POST /api/auth/login - Login with credentials');
    console.log('  POST /api/auth/login/free - Quick login (888888/123456)');
    console.log('  POST /api/vehicle/lock - Lock vehicle');
    console.log('  POST /api/vehicle/unlock - Unlock vehicle');
    console.log('  POST /api/vehicle/start - Start engine');
    console.log('  POST /api/vehicle/trunk/open - Open trunk');
    console.log('  GET /api/vehicle/status - Get status');
    console.log('');
    console.log('🔐 Don\'t forget to set Authorization: Bearer <token> header');
});