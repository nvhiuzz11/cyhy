// Example Node.js usage with personal credentials
const axios = require('axios');

const API_BASE = 'http://localhost:3000';
const USERNAME = 'YOUR_USERNAME'; // Replace with your username
const PASSWORD = 'YOUR_PASSWORD'; // Replace with your password

class VehicleController {
    constructor() {
        this.token = null;
        this.baseURL = API_BASE;
    }

    async login() {
        try {
            const response = await axios.post(`${this.baseURL}/api/auth/login`, {
                username: USERNAME,
                password: PASSWORD,
                deviceInfo: {
                    manufacturer: 'iPhone',
                    model: 'iPhone 14',
                    release: '16.0'
                }
            });

            if (response.data.success) {
                this.token = response.data.token;
                console.log('✅ Login successful!');
                console.log('Token:', this.token);
                return true;
            } else {
                console.error('❌ Login failed:', response.data.error);
                return false;
            }
        } catch (error) {
            console.error('❌ Login error:', error.message);
            return false;
        }
    }

    async makeRequest(method, endpoint, data = null) {
        if (!this.token) {
            throw new Error('Not logged in. Call login() first.');
        }

        try {
            const config = {
                method,
                url: `${this.baseURL}/api/vehicle${endpoint}`,
                headers: {
                    'Authorization': `Bearer ${this.token}`,
                    'Content-Type': 'application/json'
                }
            };

            if (data && (method === 'POST' || method === 'PUT')) {
                config.data = data;
            }

            const response = await axios(config);
            return response.data;
        } catch (error) {
            throw new Error(`Request failed: ${error.message}`);
        }
    }

    async lockVehicle() {
        console.log('🔒 Locking vehicle...');
        const result = await this.makeRequest('POST', '/lock');
        console.log('Lock result:', result);
        return result;
    }

    async unlockVehicle() {
        console.log('🔓 Unlocking vehicle...');
        const result = await this.makeRequest('POST', '/unlock');
        console.log('Unlock result:', result);
        return result;
    }

    async startEngine() {
        console.log('🚗 Starting engine...');
        const result = await this.makeRequest('POST', '/start');
        console.log('Start result:', result);
        return result;
    }

    async stopEngine() {
        console.log('🛑 Stopping engine...');
        const result = await this.makeRequest('POST', '/stop');
        console.log('Stop result:', result);
        return result;
    }

    async findVehicle() {
        console.log('🔍 Finding vehicle (horn/light)...');
        const result = await this.makeRequest('POST', '/find');
        console.log('Find result:', result);
        return result;
    }

    async openTrunk() {
        console.log('📦 Opening trunk...');
        const result = await this.makeRequest('POST', '/trunk/open');
        console.log('Trunk result:', result);
        return result;
    }

    async getStatus() {
        console.log('📊 Getting vehicle status...');
        const result = await this.makeRequest('GET', '/status');
        console.log('Status result:', result);
        return result;
    }

    async sendCustomCommand(code, mode = 1, description = '') {
        console.log(`🎛️  Sending custom command: ${code}`);
        const result = await this.makeRequest('POST', '/command', {
            code,
            mode,
            description
        });
        console.log('Custom command result:', result);
        return result;
    }
}

// Example usage
async function main() {
    const vehicle = new VehicleController();

    try {
        // Login first
        const loginSuccess = await vehicle.login();
        if (!loginSuccess) {
            console.error('Failed to login. Please check credentials.');
            return;
        }

        // Wait a bit between commands
        const delay = (ms) => new Promise(resolve => setTimeout(resolve, ms));

        // Get current status
        await vehicle.getStatus();
        await delay(2000);

        // Lock vehicle
        await vehicle.lockVehicle();
        await delay(2000);

        // Unlock vehicle
        await vehicle.unlockVehicle();
        await delay(2000);

        // Find vehicle
        await vehicle.findVehicle();
        await delay(2000);

        // Start engine
        await vehicle.startEngine();
        await delay(2000);

        // Get status again
        await vehicle.getStatus();

        console.log('✅ All commands completed successfully!');

    } catch (error) {
        console.error('❌ Error:', error.message);
    }
}

// Run if this file is executed directly
if (require.main === module) {
    console.log('🚗 Vehicle Control Example');
    console.log('==========================');
    console.log('⚠️  Make sure to:');
    console.log('1. Replace YOUR_USERNAME and YOUR_PASSWORD with real credentials');
    console.log('2. Start the API server: npm start');
    console.log('3. Install axios: npm install axios');
    console.log('');
    
    // Uncomment the line below to run the example
    // main();
}

module.exports = VehicleController;