const net = require('net');
const EventEmitter = require('events');

/**
 * TCP Client for communicating with ZXY268 servers
 */
class TCPClient extends EventEmitter {
    constructor(host, port) {
        super();
        this.host = host;
        this.port = port;
        this.socket = null;
        this.connected = false;
        this.timeout = 10000; // 10 seconds
    }

    connect() {
        return new Promise((resolve, reject) => {
            this.socket = new net.Socket();
            
            // Set timeout
            const timeoutId = setTimeout(() => {
                this.socket.destroy();
                reject(new Error('Connection timeout'));
            }, this.timeout);

            this.socket.connect(this.port, this.host, () => {
                clearTimeout(timeoutId);
                this.connected = true;
                console.log(`Connected to ${this.host}:${this.port}`);
                resolve();
            });

            this.socket.on('data', (data) => {
                try {
                    const response = data.toString('utf8');
                    this.emit('data', response);
                } catch (error) {
                    this.emit('error', error);
                }
            });

            this.socket.on('error', (error) => {
                clearTimeout(timeoutId);
                this.connected = false;
                this.emit('error', error);
                reject(error);
            });

            this.socket.on('close', () => {
                this.connected = false;
                this.emit('close');
            });
        });
    }

    send(data) {
        return new Promise((resolve, reject) => {
            if (!this.connected || !this.socket) {
                return reject(new Error('Not connected to server'));
            }

            // Set response timeout
            const timeoutId = setTimeout(() => {
                reject(new Error('Response timeout'));
            }, this.timeout);

            // Listen for response
            const responseHandler = (response) => {
                clearTimeout(timeoutId);
                this.removeListener('data', responseHandler);
                
                try {
                    // Try to parse JSON response
                    if (response.length > 40) {
                        const jsonPart = response.slice(0, -40);
                        const signature = response.slice(-40);
                        const parsed = JSON.parse(jsonPart);
                        resolve({ data: parsed, signature });
                    } else {
                        resolve({ raw: response });
                    }
                } catch (error) {
                    resolve({ raw: response });
                }
            };

            this.on('data', responseHandler);

            // Send data
            this.socket.write(data, 'utf8', (error) => {
                if (error) {
                    clearTimeout(timeoutId);
                    this.removeListener('data', responseHandler);
                    reject(error);
                }
            });
        });
    }

    disconnect() {
        if (this.socket) {
            this.socket.destroy();
            this.connected = false;
        }
    }
}

module.exports = TCPClient;