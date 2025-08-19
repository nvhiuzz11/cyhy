const crypto = require('crypto');

/**
 * SHA1 hash function
 */
function sha1(data) {
    return crypto.createHash('sha1').update(data, 'utf8').digest('hex').toUpperCase();
}

/**
 * HMAC-SHA1 signature for authentication
 */
function hmacSha1(key, data) {
    return crypto.createHmac('sha1', key).update(data, 'utf8').digest('hex').toUpperCase();
}

/**
 * MD5 hash function
 */
function md5(data) {
    return crypto.createHash('md5').update(data, 'utf8').digest('hex');
}

/**
 * Generate unique Session Serial Number (SSN)
 */
function generateSSN(uid) {
    const timestamp = new Date().toISOString().replace(/[-:T]/g, '').substr(0, 14);
    const sequence = Math.floor(Math.random() * 10000).toString().padStart(4, '0');
    return `${uid}${timestamp}${sequence}`;
}

/**
 * Generate device UUID
 */
function generateDeviceUUID() {
    return crypto.randomUUID().replace(/-/g, '').toUpperCase();
}

module.exports = {
    sha1,
    hmacSha1,
    md5,
    generateSSN,
    generateDeviceUUID
};