const express = require('express');
const vehicleService = require('../services/vehicleService');

const router = express.Router();

/**
 * Login endpoint
 * POST /api/auth/login
 */
router.post('/login', async (req, res) => {
    try {
        const { username, password, deviceInfo } = req.body;
        
        if (!username || !password) {
            return res.status(400).json({
                success: false,
                error: 'Username and password are required'
            });
        }

        const result = await vehicleService.login(username, password, deviceInfo);
        
        if (result.success) {
            res.json({
                success: true,
                message: 'Login successful',
                token: result.token,
                session: {
                    uid: result.session.uid,
                    deviceCount: result.session.devices?.length || 0,
                    loginTime: result.session.loginTime
                }
            });
        } else {
            res.status(401).json({
                success: false,
                error: result.error || 'Login failed'
            });
        }
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

/**
 * Quick login with free account
 * POST /api/auth/login/free
 */
router.post('/login/free', async (req, res) => {
    try {
        const username = process.env.FREE_USERNAME || "888888";
        // The password is already hashed in env
        const password = "123456"; // Original password for free account
        
        const result = await vehicleService.login(username, password, {
            manufacturer: "API_Client",
            model: "NodeJS",
            release: "1.0"
        });
        
        if (result.success) {
            res.json({
                success: true,
                message: 'Free account login successful',
                token: result.token,
                session: {
                    uid: result.session.uid,
                    deviceCount: result.session.devices?.length || 0,
                    loginTime: result.session.loginTime
                }
            });
        } else {
            res.status(401).json({
                success: false,
                error: result.error || 'Free login failed'
            });
        }
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

/**
 * Logout endpoint
 * POST /api/auth/logout
 */
router.post('/logout', (req, res) => {
    try {
        const token = req.headers.authorization?.replace('Bearer ', '');
        
        if (token) {
            const authService = require('../services/authService');
            const validation = authService.validateToken(token);
            
            if (validation.valid) {
                authService.logout(validation.session.uid);
            }
        }
        
        res.json({
            success: true,
            message: 'Logged out successfully'
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

module.exports = router;