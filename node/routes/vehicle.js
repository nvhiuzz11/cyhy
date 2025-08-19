const express = require('express');
const vehicleService = require('../services/vehicleService');

const router = express.Router();

/**
 * Middleware to extract token from Authorization header
 */
function extractToken(req, res, next) {
    const authHeader = req.headers.authorization;
    
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
        return res.status(401).json({
            success: false,
            error: 'Authorization token required'
        });
    }
    
    req.token = authHeader.replace('Bearer ', '');
    next();
}

/**
 * Lock vehicle
 * POST /api/vehicle/lock
 */
router.post('/lock', extractToken, async (req, res) => {
    try {
        const result = await vehicleService.lockVehicle(req.token);
        res.json({
            success: true,
            message: 'Vehicle locked successfully',
            data: result
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

/**
 * Unlock vehicle
 * POST /api/vehicle/unlock
 */
router.post('/unlock', extractToken, async (req, res) => {
    try {
        const result = await vehicleService.unlockVehicle(req.token);
        res.json({
            success: true,
            message: 'Vehicle unlocked successfully',
            data: result
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

/**
 * Start engine
 * POST /api/vehicle/start
 */
router.post('/start', extractToken, async (req, res) => {
    try {
        const result = await vehicleService.startEngine(req.token);
        res.json({
            success: true,
            message: 'Engine started successfully',
            data: result
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

/**
 * Stop engine
 * POST /api/vehicle/stop
 */
router.post('/stop', extractToken, async (req, res) => {
    try {
        const result = await vehicleService.stopEngine(req.token);
        res.json({
            success: true,
            message: 'Engine stopped successfully',
            data: result
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

/**
 * Find vehicle (Horn/Light)
 * POST /api/vehicle/find
 */
router.post('/find', extractToken, async (req, res) => {
    try {
        const result = await vehicleService.findVehicle(req.token);
        res.json({
            success: true,
            message: 'Find vehicle command sent',
            data: result
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

/**
 * Open trunk
 * POST /api/vehicle/trunk/open
 */
router.post('/trunk/open', extractToken, async (req, res) => {
    try {
        const result = await vehicleService.openTrunk(req.token);
        res.json({
            success: true,
            message: 'Trunk opened successfully',
            data: result
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

/**
 * Get vehicle status
 * GET /api/vehicle/status
 */
router.get('/status', extractToken, async (req, res) => {
    try {
        const result = await vehicleService.getVehicleStatus(req.token);
        res.json({
            success: true,
            message: 'Vehicle status retrieved',
            ...result
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

/**
 * Execute custom command
 * POST /api/vehicle/command
 */
router.post('/command', extractToken, async (req, res) => {
    try {
        const { code, mode = 1, description } = req.body;
        
        if (!code) {
            return res.status(400).json({
                success: false,
                error: 'Command code is required'
            });
        }

        const authService = require('../services/authService');
        const validation = authService.validateToken(req.token);
        
        if (!validation.valid) {
            return res.status(401).json({
                success: false,
                error: validation.error
            });
        }

        const result = await vehicleService.sendCommand(validation.session, code, mode);
        
        res.json({
            success: true,
            message: description || `Command ${code} executed`,
            data: result
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

module.exports = router;