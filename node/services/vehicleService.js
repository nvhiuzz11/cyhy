const TCPClient = require('./tcpClient');
const authService = require('./authService');

/**
 * Vehicle control service for ZXY268 tracking system
 */
class VehicleService {
    constructor() {
        this.hosts = [
            process.env.ZXY_HOST,
            process.env.ZXY_BACKUP_HOST,
            process.env.ZXY_FALLBACK_HOST
        ];
        this.commandPort = parseInt(process.env.ZXY_COMMAND_PORT);
        this.statusPort = parseInt(process.env.ZXY_STATUS_PORT);
    }

    /**
     * Login to vehicle system
     */
    async login(username, password, deviceInfo = {}) {
        const loginRequest = authService.createLoginRequest(username, password, deviceInfo);
        
        for (const host of this.hosts) {
            try {
                const client = new TCPClient(host, this.commandPort);
                await client.connect();
                
                const response = await client.send(loginRequest);
                client.disconnect();
                
                const result = authService.processLoginResponse(response);
                if (result.success) {
                    return result;
                }
            } catch (error) {
                console.log(`Failed to connect to ${host}: ${error.message}`);
                continue;
            }
        }
        
        throw new Error('Unable to connect to any ZXY268 server');
    }

    /**
     * Send vehicle command
     */
    async sendCommand(session, commandCode, mode = 1) {
        const bodyData = {
            mode: mode,
            action: "execute"
        };
        
        const request = authService.createAuthenticatedRequest(session, commandCode, bodyData);
        
        for (const host of this.hosts) {
            try {
                const client = new TCPClient(host, this.commandPort);
                await client.connect();
                
                const response = await client.send(request);
                client.disconnect();
                
                return this.processCommandResponse(response);
            } catch (error) {
                console.log(`Failed to send command to ${host}: ${error.message}`);
                continue;
            }
        }
        
        throw new Error('Unable to send command to any ZXY268 server');
    }

    /**
     * Lock vehicle
     */
    async lockVehicle(token) {
        const validation = authService.validateToken(token);
        if (!validation.valid) {
            throw new Error(validation.error);
        }
        
        return await this.sendCommand(validation.session, "303110", 1);
    }

    /**
     * Unlock vehicle
     */
    async unlockVehicle(token) {
        const validation = authService.validateToken(token);
        if (!validation.valid) {
            throw new Error(validation.error);
        }
        
        return await this.sendCommand(validation.session, "303110", 0);
    }

    /**
     * Start engine
     */
    async startEngine(token) {
        const validation = authService.validateToken(token);
        if (!validation.valid) {
            throw new Error(validation.error);
        }
        
        return await this.sendCommand(validation.session, "303120", 1);
    }

    /**
     * Stop engine
     */
    async stopEngine(token) {
        const validation = authService.validateToken(token);
        if (!validation.valid) {
            throw new Error(validation.error);
        }
        
        return await this.sendCommand(validation.session, "303120", 0);
    }

    /**
     * Find vehicle (Horn/Light)
     */
    async findVehicle(token) {
        const validation = authService.validateToken(token);
        if (!validation.valid) {
            throw new Error(validation.error);
        }
        
        return await this.sendCommand(validation.session, "303101", 1);
    }

    /**
     * Open trunk
     */
    async openTrunk(token) {
        const validation = authService.validateToken(token);
        if (!validation.valid) {
            throw new Error(validation.error);
        }
        
        // Trunk command may use different code, adjust based on actual system
        return await this.sendCommand(validation.session, "303130", 1);
    }

    /**
     * Get vehicle status
     */
    async getVehicleStatus(token) {
        const validation = authService.validateToken(token);
        if (!validation.valid) {
            throw new Error(validation.error);
        }
        
        const request = authService.createAuthenticatedRequest(
            validation.session, 
            "901011", // Status query code
            { query: "status" }
        );
        
        for (const host of this.hosts) {
            try {
                const client = new TCPClient(host, this.statusPort);
                await client.connect();
                
                const response = await client.send(request);
                client.disconnect();
                
                return this.processStatusResponse(response);
            } catch (error) {
                console.log(`Failed to get status from ${host}: ${error.message}`);
                continue;
            }
        }
        
        throw new Error('Unable to get vehicle status');
    }

    /**
     * Process command response
     */
    processCommandResponse(response) {
        try {
            if (response.data) {
                const result = response.data;
                return {
                    success: true,
                    code: result.sys_head?.code,
                    message: result.body?.message || 'Command executed',
                    data: result.body
                };
            } else {
                return {
                    success: false,
                    message: 'Unknown response format',
                    raw: response.raw
                };
            }
        } catch (error) {
            return {
                success: false,
                message: error.message,
                raw: response.raw
            };
        }
    }

    /**
     * Process status response
     */
    processStatusResponse(response) {
        try {
            if (response.data && response.data.body) {
                const status = response.data.body;
                return {
                    success: true,
                    status: {
                        engine: status.eng || "0", // 0=off, 1=on
                        lock: status.lockst || "0", // 0=unlocked, 1=locked
                        door: status.doorst || "0", // Door status
                        acc: status.acc || "0", // ACC status
                        location: {
                            lat: status.lat,
                            lng: status.lng,
                            speed: status.speed
                        },
                        timestamp: status.gpstime || status.timestamp
                    }
                };
            } else {
                return {
                    success: false,
                    message: 'Invalid status response'
                };
            }
        } catch (error) {
            return {
                success: false,
                message: error.message
            };
        }
    }
}

module.exports = new VehicleService();