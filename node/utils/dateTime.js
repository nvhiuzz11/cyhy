const moment = require('moment');

/**
 * DateTime utility functions matching Android app format
 */
class DateTime {
    static format(format) {
        const now = moment();
        
        switch (format) {
            case 'Ymd':
                return now.format('YYYYMMDD');
            case 'his':
                return now.format('HHmmss');
            case 'YmdHis':
                return now.format('YYYYMMDDHHmmss');
            default:
                return now.format(format);
        }
    }
    
    static timezone() {
        return moment().utcOffset() / 60; // Hours offset from UTC
    }
    
    static currentTimeSecond() {
        return Math.floor(Date.now() / 1000);
    }
}

module.exports = DateTime;