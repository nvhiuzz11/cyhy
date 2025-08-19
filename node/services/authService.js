const { sha1, hmacSha1, generateSSN } = require('../utils/crypto');
const DateTime = require('../utils/dateTime');

/**
 * Authentication service handling login and session management
 */
class AuthService {
    constructor() {
        this.sessions = new Map(); // In-memory session store
    }

    /**
     * Create login request payload
     */
    createLoginRequest(username, password, deviceInfo = {}) {
        const hashedPassword = sha1(password);
        const timestamp = DateTime.format('his');
        const transDate = DateTime.format('Ymd');
        const ssn = generateSSN(username);

        const request = {
            sys_head: {
                ver: "1.0",
                code: "100001", // Login transaction code
                consumer_ssn: ssn,
                trans_date: transDate,
                trans_time: timestamp,
                chnl: "android",
                build_make: deviceInfo.manufacturer || "Unknown",
                build_model: deviceInfo.model || "API_Client",
                build_release: deviceInfo.release || "1.0",
                distribute: process.env.DISTRIBUTE || "default",
                aver: process.env.APP_VERSION || "1.0.0"
            },
            app_head: {
                lang: "en",
                ssk: "",
                uid: "",
                timezone: DateTime.timezone()
            },
            body: {
                name: username,
                paswd: hashedPassword,
                pushchnl: "firebase", // Push channel
                pushid: generateSSN(username), // Push token
                timezone: DateTime.timezone(),
                cli_key: deviceInfo.uuid || generateSSN(username)
            }
        };

        const json = JSON.stringify(request);
        // For login, use empty key for HMAC
        const signature = hmacSha1("", json);
        
        return json + signature;
    }

    /**
     * Process login response and create session
     */
    processLoginResponse(response) {
        try {
            if (response.data && response.data.body) {
                const body = response.data.body;
                
                if (body.acct) {
                    // Extract session info
                    const session = {
                        uid: body.acct.uid || body.uid,
                        ssk: body.acct.ssk || body.ssk,
                        txnkey: body.acct.txnkey || body.txnkey,
                        tid: body.acct.tid || body.tid,
                        loginTime: Date.now(),
                        devices: body.dev || []
                    };

                    // Store session
                    this.sessions.set(session.uid, session);
                    
                    return {
                        success: true,
                        session: session,
                        token: this.generateSessionToken(session)
                    };
                }
            }
            
            return { success: false, error: 'Invalid login response' };
        } catch (error) {
            return { success: false, error: error.message };
        }
    }

    /**
     * Generate session token for API authentication
     */
    generateSessionToken(session) {
        const tokenData = {
            uid: session.uid,
            timestamp: Date.now()
        };
        
        return Buffer.from(JSON.stringify(tokenData)).toString('base64');
    }

    /**
     * Validate session token
     */
    validateToken(token) {
        try {
            const tokenData = JSON.parse(Buffer.from(token, 'base64').toString());
            const session = this.sessions.get(tokenData.uid);
            
            if (!session) {
                return { valid: false, error: 'Session not found' };
            }

            // Check if session is expired (24 hours)
            if (Date.now() - session.loginTime > 24 * 60 * 60 * 1000) {
                this.sessions.delete(tokenData.uid);
                return { valid: false, error: 'Session expired' };
            }

            return { valid: true, session };
        } catch (error) {
            return { valid: false, error: 'Invalid token' };
        }
    }

    /**
     * Create authenticated request for vehicle commands
     */
    createAuthenticatedRequest(session, commandCode, bodyData = {}) {
        const timestamp = DateTime.format('his');
        const transDate = DateTime.format('Ymd');
        const ssn = generateSSN(session.uid);

        const request = {
            sys_head: {
                ver: "1.0",
                code: commandCode,
                consumer_ssn: ssn,
                trans_date: transDate,
                trans_time: timestamp,
                chnl: "android",
                build_make: "API_Client",
                build_model: "NodeJS",
                build_release: "1.0",
                distribute: process.env.DISTRIBUTE || "default",
                aver: process.env.APP_VERSION || "1.0.0"
            },
            app_head: {
                lang: "en",
                ssk: session.ssk,
                uid: session.uid,
                tid: session.tid,
                timezone: DateTime.timezone()
            },
            body: {
                tid: session.tid,
                ...bodyData
            }
        };

        const json = JSON.stringify(request);
        const signature = hmacSha1(session.txnkey || "", json);
        
        return json + signature;
    }

    /**
     * Get session by UID
     */
    getSession(uid) {
        return this.sessions.get(uid);
    }

    /**
     * Remove session
     */
    logout(uid) {
        return this.sessions.delete(uid);
    }
}

module.exports = new AuthService();