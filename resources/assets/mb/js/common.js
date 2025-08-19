
var ver_common = '1.0.0';

function queryString (item) {
	if(location){
	var svalue = location.search.match(new RegExp("[\?\&]" + item + "=([^\&]*)(\&?)", "i"));
	return svalue ? svalue[1] : svalue;
	}
	return '';
}


function setSession(name,d,hash){
	sessionStorage.setItem('ename', encodeURI(name));
	sessionStorage.setItem('name', encodeURI(name));
	sessionStorage.setItem('hash', encodeURI(hash));
	sessionStorage.setItem('uid', encodeURI(d.uid));
	sessionStorage.setItem('rid', encodeURI(d.rid));
	sessionStorage.setItem('iid', encodeURI(d.iid));
	sessionStorage.setItem('ssk', encodeURI(d.ssk));
	sessionStorage.setItem('txnkey', encodeURI(d.txnkey));
	sessionStorage.setItem('ctrlid', d.ctrlid);
	sessionStorage.setItem('roleid', d.roleid);
	if(d.uname)
		sessionStorage.setItem('uname', encodeURI(d.uname));
	else 
		sessionStorage.setItem('uname', encodeURI(d.name));
}


function emptyFunc()
{
	return false;
}


function chklaydate(dt,h,m,i){
	//{year: 2017, month: 8, date: 18, hours: 0, minutes: 0, seconds: 0}
	if(!dt.month){
		dt.month = 1;
	}
	if(!dt.date){
		dt.date = 1;
	}
//	if(!dt.hours){
		dt.hours = h;
//	}
//	if(!dt.minutes){
		dt.minutes = m;
//	}
//	if(!dt.seconds){
		dt.seconds = i;
//	}
}

function isFilterZh(val){
	var reg = new RegExp("[\\u4E00-\\u9FFF]+","g");
	if(reg.test(val)){
		return true;
	}
	return false;
}
var cn_phone = new String('133,149,153,173,177,180,181,189,199,130,131,132,145,155,156,166,171,175,176,185,186,166,134,135,136,137,138,139,147,150,151,152,157,158,159,172,178,182,183,184,187,188,198,');
function isFilterPhone(val) {
	if( val.length >= 3 ){
		if( cn_phone.indexOf(val.substr(0,3) + ',') >= 0 ){
			return true;
		}
	}
	return false;
}

///////////////////////////////////////////////////////////////////////////////
//
///////////////////////////////////////////////////////////////////////////////
function isMobile() {
	
    if (/Android|iPhone|iPad|iPod|rv:1.2.3.4|ucweb|midp|Windows Phone|windows ce|windows mobile|webOS|SymbianOS|BlackBerry/i.test(navigator.userAgent)) {
       return 1;
    } else {
		return 0;
    }
}
function getOsInfo() {  
	var userAgent = navigator.userAgent.toLowerCase();  
	var name = 'Unknown';  
	var version = "Unknown";  
	if(userAgent.indexOf("win") > -1) {  
		name = "Windows";  
		if(userAgent.indexOf("windows nt 5.0") > -1) {  
			version = "Windows 2000";  
		} else if(userAgent.indexOf("windows nt 5.1") > -1 || userAgent.indexOf("windows nt 5.2") > -1) {  
			version = "Windows XP";  
		} else if(userAgent.indexOf("windows nt 6.0") > -1) {  
			version = "Windows Vista";  
		} else if(userAgent.indexOf("windows nt 6.1") > -1 || userAgent.indexOf("windows 7") > -1) {  
			version = "Windows 7";  
		} else if(userAgent.indexOf("windows nt 6.2") > -1 || userAgent.indexOf("windows 8") > -1) {  
			version = "Windows 8";  
		} else if(userAgent.indexOf("windows nt 6.3") > -1) {  
			version = "Windows 8.1";  
		} else if(userAgent.indexOf("windows nt 6.2") > -1 || userAgent.indexOf("windows nt 10.0") > -1) {  
			version = "Windows 10";  
		} else {  
			version = "Unknown";  
		}  
		name = version;
	} else if(userAgent.indexOf("iphone") > -1) {  
		name = "Iphone";  
	} else if(userAgent.indexOf("mac") > -1) {  
		name = "Mac";  
	} else if(userAgent.indexOf("x11") > -1 || userAgent.indexOf("unix") > -1 || userAgent.indexOf("sunname") > -1 || userAgent.indexOf("bsd") > -1) {  
		name = "Unix";  
	} else if(userAgent.indexOf("linux") > -1) {  
		if(userAgent.indexOf("android") > -1) {  
			name = "Android"  
		} else {  
			name = "Linux";  
		}  
  
	} else {  
		name = "Unknown";  
	}  
	var os = new Object();  
	os.name =  name;  
	os.version = version;  
	return os;  
	//document.write("系统：" + os.name + "版本:" + os.name)  
}  
function getBrowerInfo(){  
  var userAgent = navigator.userAgent.toLowerCase();  
  if(userAgent.indexOf("opera") > -1 || userAgent.indexOf("opr") > -1){
    return 'Opera';
  }else if(userAgent.indexOf("compatible") > -1 && userAgent.indexOf("msie") > -1){ 
    return 'IE';
  }else if(userAgent.indexOf("edge") > -1){
    return 'Edge'; 
  }else if(userAgent.indexOf("firefox") > -1){
    return 'Firefox';
  }else if(userAgent.indexOf("safari") > -1 && userAgent.indexOf("chrome") == -1){ 
    return 'Safari';
  }else if(userAgent.indexOf("chrome") > -1 && userAgent.indexOf("safari") > -1){
    return 'Chrome';
  }else if(!!window.ActiveXObject || "ActiveXObject" in window){
    return 'IE>=11';
  }else{
    return 'Unkonwn';
  }  
}  

function getBrowerVersion(){
	var Sys = {};  
	var ua = navigator.userAgent.toLowerCase();  
	var s;  
	(s = ua.match(/rv:([\d.]+)\) like gecko/)) ? Sys.ie = s[1] :
	(s = ua.match(/msie ([\d\.]+)/)) ? Sys.ie = s[1] :  
	(s = ua.match(/edge\/([\d\.]+)/)) ? Sys.edge = s[1] :
	(s = ua.match(/firefox\/([\d\.]+)/)) ? Sys.firefox = s[1] :  
	(s = ua.match(/(?:opera|opr).([\d\.]+)/)) ? Sys.opera = s[1] :  
	(s = ua.match(/chrome\/([\d\.]+)/)) ? Sys.chrome = s[1] :  
	(s = ua.match(/version\/([\d\.]+).*safari/)) ? Sys.safari = s[1] : 0;  
	// 根据关系进行判断
	if (Sys.ie) return (Sys.ie);  
	if (Sys.edge) return (Sys.edge);
	if (Sys.firefox) return (Sys.firefox);  
	if (Sys.chrome) return (Sys.chrome);  
	if (Sys.opera) return (Sys.opera);  
	if (Sys.safari) return (Sys.safari);
	return 'Unkonwn';
}

///////////////////////////////////////////////////////////////////////////////
//
///////////////////////////////////////////////////////////////////////////////

Number.prototype.format2 = function (len) {
	var c = this + "";
	if (c.length == len) {
		return c;
	};
	if (c.length > len) {
		return c.substring(0, len);
	};
	if (c.length < len) {
		while (c.length != len) {
			if (c.indexOf(".") == -1) {
				c += ".";
			} else {
				c += "0";
			}
		}
	};
	return c;
};

function int16_to_hex(i) {
	i = i >> 0;
	var result = i.toString(16);
	var j = 0;
	while (j+result.length < 2){
		result = "0" + result;
		j++;
	}
	if (j+result.length > 2){
		result = result.substr(result.length-2, 2);
	}
    return result;
}

const byteArry  = [-1, -40, -1, -32, 0, 16, 74, 70, 73, 70, 0, 1, 2, 0, 0, 1, 0, 1, 0, 0, -1, -37, 0, 67, 0, 8, 6, 6, 7, 6, 5, 8, 7, 7, 7, 9, 9, 8, 10, 12, 20, 13, 12, 11, 11, 12, 25, 18, 19, 15, 20, 29, 26, 31, 30, 29, 26, 28, 28, 32, 36, 46, 39, 32, 34, 44, 35, 28, 28, 40, 55, 41, 44, 48, 49, 52, 52, 52, 31, 39, 57, 61, 56, 50, 60, 46, 51, 52, 50, -1, -37, 0, 67, 1, 9, 9, 9, 12, 11, 12, 24, 13, 13, 24, 50, 33, 28, 33, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, 50, -1, -64, 0, 17, 8, 0, 26, 0, 80, 3, 1, 34, 0, 2, 17, 1, 3, 17, 1, -1, -60, 0, 31, 0, 0, 1, 5, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, -1, -60, 0, -75, 16, 0, 2, 1, 3, 3, 2, 4, 3, 5, 5, 4, 4, 0, 0, 1, 125, 1, 2, 3, 0, 4, 17, 5, 18, 33, 49, 65, 6, 19, 81, 97, 7, 34, 113, 20, 50, -127, -111, -95, 8, 35, 66, -79, -63, 21, 82, -47, -16, 36, 51, 98, 114, -126, 9, 10, 22, 23, 24, 25, 26, 37, 38, 39, 40, 41, 42, 52, 53, 54, 55, 56, 57, 58, 67, 68, 69, 70, 71, 72, 73, 74, 83, 84, 85, 86, 87, 88, 89, 90, 99, 100, 101, 102, 103, 104, 105, 106, 115, 116, 117, 118, 119, 120, 121, 122, -125, -124, -123, -122, -121, -120, -119, -118, -110, -109, -108, -107, -106, -105, -104, -103, -102, -94, -93, -92, -91, -90, -89, -88, -87, -86, -78, -77, -76, -75, -74, -73, -72, -71, -70, -62, -61, -60, -59, -58, -57, -56, -55, -54, -46, -45, -44, -43, -42, -41, -40, -39, -38, -31, -30, -29, -28, -27, -26, -25, -24, -23, -22, -15, -14, -13, -12, -11, -10, -9, -8, -7, -6, -1, -60, 0, 31, 1, 0, 3, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, -1, -60, 0, -75, 17, 0, 2, 1, 2, 4, 4, 3, 4, 7, 5, 4, 4, 0, 1, 2, 119, 0, 1, 2, 3, 17, 4, 5, 33, 49, 6, 18, 65, 81, 7, 97, 113, 19, 34, 50, -127, 8, 20, 66, -111, -95, -79, -63, 9, 35, 51, 82, -16, 21, 98, 114, -47, 10, 22, 36, 52, -31, 37, -15, 23, 24, 25, 26, 38, 39, 40, 41, 42, 53, 54, 55, 56, 57, 58, 67, 68, 69, 70, 71, 72, 73, 74, 83, 84, 85, 86, 87, 88, 89, 90, 99, 100, 101, 102, 103, 104, 105, 106, 115, 116, 117, 118, 119, 120, 121, 122, -126, -125, -124, -123, -122, -121, -120, -119, -118, -110, -109, -108, -107, -106, -105, -104, -103, -102, -94, -93, -92, -91, -90, -89, -88, -87, -86, -78, -77, -76, -75, -74, -73, -72, -71, -70, -62, -61, -60, -59, -58, -57, -56, -55, -54, -46, -45, -44, -43, -42, -41, -40, -39, -38, -30, -29, -28, -27, -26, -25, -24, -23, -22, -14, -13, -12, -11, -10, -9, -8, -7, -6, -1, -38, 0, 12, 3, 1, 0, 2, 17, 3, 17, 0, 63, 0, -9, -6, 40, -94, -128, 25, 28, -79, -52, -91, -94, -111, 93, 67, 50, -110, -89, 35, 32, -112, 71, -44, 16, 65, -9, 20, -6, -55, -16, -25, -4, -125, 38, -1, 0, -81, -5, -49, -3, 41, -106, -99, -81, -53, 36, 90, 88, -14, -92, 104, -52, -73, 54, -16, -77, 33, -38, -37, 30, 100, 70, 0, -114, 65, 42, -60, 100, 114, 58, -126, 13, 79, 55, -69, -52, 110, -24, -2, -1, 0, -40, -89, -42, -33, -115, -117, 48, 106, -70, 117, -43, -28, -74, 118, -9, -10, -77, 93, 69, -97, 50, 24, -26, 86, 116, -63, -63, -54, -125, -111, -125, -59, 88, -110, 88, -31, 80, -46, -56, -88, -91, -107, 65, 99, -127, -110, 64, 3, -22, 73, 0, 123, -102, -55, -15, 12, 81, -38, 120, 90, -14, 91, 104, -42, 23, -80, -74, 121, -83, 12, 99, 111, -110, -24, -121, 105, 80, 58, 14, -40, -24, 65, 32, -126, 9, 20, -1, 0, 17, -1, 0, -56, 50, 31, -6, -1, 0, -77, -1, 0, -46, -104, -87, 57, 52, -99, -6, 23, 26, 48, -100, -95, -53, -76, -99, -65, 47, -13, 52, -28, -106, 56, 84, 52, -78, 42, 41, 101, 80, 88, -32, 100, -112, 0, -6, -110, 64, 30, -26, -97, 89, 62, 35, -1, 0, -112, 100, 63, -11, -1, 0, 103, -1, 0, -91, 49, 86, -75, 85, -11, -79, -117, -123, -87, -87, -9, 109, 125, -42, -1, 0, 48, -94, -118, 41, -103, -123, 20, 81, 64, 24, -47, -24, 51, 64, 101, 22, -38, -26, -93, 4, 82, 77, 36, -34, 82, 45, -71, 85, 46, -27, -37, 5, -94, 39, 25, 99, -44, -102, -42, -106, 40, -25, -123, -31, -102, 53, -110, 41, 20, -85, -93, -116, -85, 3, -63, 4, 30, -94, -97, 69, 74, -118, 91, 26, 78, -84, -26, -17, 45, -3, 18, -4, -116, -72, -76, 80, -77, 33, -97, 80, -68, -69, -126, 38, 13, 21, -67, -61, 35, 34, 17, -9, 73, 33, 67, 57, 94, -37, -39, -71, -61, 28, -80, 4, 94, -70, -75, -122, -14, -35, -32, -99, 55, 70, -40, -56, -55, 4, 16, 114, 8, 35, -112, 65, 0, -126, 57, 4, 2, 57, -87, -88, -90, -94, -106, -127, 42, -77, -109, 82, 111, 85, -14, 50, -30, -47, -33, -50, 71, -68, -44, -17, 47, -110, 54, 14, -111, 92, 8, -126, 7, 28, -122, 33, 17, 114, 71, 81, -100, -128, 112, 113, -112, 8, -44, -94, -118, 18, 72, 83, -87, 41, -17, -2, 95, -112, 81, 69, 20, -56, 63, -1, -39];
/**
 * byte数组转换成base64 数据
 * @param {byte[]} buffer
 */
function arrayBufferToBase64(buffer) {
    var binary = '';
    var bytes = new Uint8Array(buffer);
    var len = bytes.byteLength;
    for (var i = 0; i < len; i++) {
        binary += String.fromCharCode( bytes[ i ] );
    }
    return window.btoa( binary );
}
function base64ToByteArray(base64String) {
    try {            
        var byteCharacters = atob(base64String);
        var bytesLength = byteCharacters.length;

        var begin = 0;
        var end = bytesLength;

        var bytes = new Array(end - begin);
        for (var offset = begin, i = 0; offset < end; ++i, ++offset) {
            bytes[i] = byteCharacters[offset].charCodeAt(0);
        }
        return bytes;
    } catch (e) {
        console.log("Couldn't convert to byte array: " + e);
        return undefined;
    }
}



var code = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".split(""); //索引表

/**
* @author laixiangran@163.com
* @description 将二进制序列转换为Base64编码
* @param {String}
* @return {String}
*/
function binToBase64(bitString) {
var result = "";
var tail = bitString.length % 6;
var bitStringTemp1 = bitString.substr(0, bitString.length - tail);
var bitStringTemp2 = bitString.substr(bitString.length - tail, tail);
for (var i = 0; i < bitStringTemp1.length; i += 6) {
  var index = parseInt(bitStringTemp1.substr(i, 6), 2);
  result += code[index];
}
bitStringTemp2 += new Array(7 - tail).join("0");
if (tail) {
  result += code[parseInt(bitStringTemp2, 2)];
  result += new Array((6 - tail) / 2 + 1).join("=");
}
return result;
}

/**
* @author laixiangran@163.com
* @description 将base64编码转换为二进制序列
* @param {String}
* @return {String}
*/
function base64ToBin(str) {
var bitString = "";
var tail = 0;
for (var i = 0; i < str.length; i++) {
  if (str[i] != "=") {
	var decode = code.indexOf(str[i]).toString(2);
	bitString += (new Array(7 - decode.length)).join("0") + decode;
  } else {
	tail++;
  }
}
return bitString.substr(0, bitString.length - tail * 2);
}
function bin2hex(s) {
	var r="";
	var hexes = new Array ("0","1","2","3","4","5","6","7","8","9","a","b","c","d","e","f");
	for (var i=0; i<s.length; i++)
	{
		chr = s[i];
		r += hexes [s[i] >> 4] + hexes [s[i] & 0xf];
	}
	return r;
}
function hex2bin(str) {
	if(!str)
	return '';
	var rawStr = str.trim();
	var len = rawStr.length;
	if(len % 2 !== 0) {
		alert("Illegal Format ASCII Code!");
		return "";
	}
	var curCharCode;
	var resultStr = new Uint8Array(len/2);
	for(var i = 0; i < len;i = i + 2) {
		curCharCode = parseInt(rawStr.substr(i, 2), 16);
		resultStr[i/2] = curCharCode;
	}
	return resultStr;
}
  
function checkRate(nubmer)  
{  
	var re =  /^[0-9a-zA-Z:;,]*$/g;  //判断字符串是否为数字和字母组合     //判断正整数 /^[1-9]+[0-9]*]*$/    
	if (!re.test(nubmer)){
		return false;  
	} else{
		return true;  
	}
}  

function sha1(msg){
    function rotate_left(n,s) {
        var t4 = ( n<<s ) | (n>>>(32-s));
        return t4;
    };
    function lsb_hex(val) {
        var str="";
        var i;
        var vh;
        var vl;
        for( i=0; i<=6; i+=2 ) {
            vh = (val>>>(i*4+4))&0x0f;
            vl = (val>>>(i*4))&0x0f;
            str += vh.toString(16) + vl.toString(16);
        }
        return str;
    };
    function cvt_hex(val) {
        var str="";
        var i;
        var v;
        for( i=7; i>=0; i-- ) {
            v = (val>>>(i*4))&0x0f;
            str += v.toString(16);
        }
        return str;
    };
    function Utf8Encode(string) {
        string = string.replace(/\r\n/g,"\n");
        var utftext = "";
        for (var n = 0; n < string.length; n++) {
            var c = string.charCodeAt(n);
            if (c < 128) {
                utftext += String.fromCharCode(c);
            }
            else if((c > 127) && (c < 2048)) {
                utftext += String.fromCharCode((c >> 6) | 192);
                utftext += String.fromCharCode((c & 63) | 128);
            }
            else {
                utftext += String.fromCharCode((c >> 12) | 224);
                utftext += String.fromCharCode(((c >> 6) & 63) | 128);
                utftext += String.fromCharCode((c & 63) | 128);
            }
        }
        return utftext;
    };
    var blockstart;
    var i, j;
    var W = new Array(80);
    var H0 = 0x67452301;
    var H1 = 0xEFCDAB89;
    var H2 = 0x98BADCFE;
    var H3 = 0x10325476;
    var H4 = 0xC3D2E1F0;
    var A, B, C, D, E;
    var temp;
    msg = Utf8Encode(msg);
    var msg_len = msg.length;
    var word_array = new Array();
    for( i=0; i<msg_len-3; i+=4 ) {
        j = msg.charCodeAt(i)<<24 | msg.charCodeAt(i+1)<<16 |
        msg.charCodeAt(i+2)<<8 | msg.charCodeAt(i+3);
        word_array.push( j );
    }
    switch( msg_len % 4 ) {
        case 0:
            i = 0x080000000;
        break;
        case 1:
            i = msg.charCodeAt(msg_len-1)<<24 | 0x0800000;
        break;
        case 2:
            i = msg.charCodeAt(msg_len-2)<<24 | msg.charCodeAt(msg_len-1)<<16 | 0x08000;
        break;
        case 3:
            i = msg.charCodeAt(msg_len-3)<<24 | msg.charCodeAt(msg_len-2)<<16 | msg.charCodeAt(msg_len-1)<<8  | 0x80;
        break;
    }
    word_array.push( i );
    while( (word_array.length % 16) != 14 ) word_array.push( 0 );
    word_array.push( msg_len>>>29 );
    word_array.push( (msg_len<<3)&0x0ffffffff );
    for ( blockstart=0; blockstart<word_array.length; blockstart+=16 ) {
        for( i=0; i<16; i++ ) W[i] = word_array[blockstart+i];
        for( i=16; i<=79; i++ ) W[i] = rotate_left(W[i-3] ^ W[i-8] ^ W[i-14] ^ W[i-16], 1);
        A = H0;
        B = H1;
        C = H2;
        D = H3;
        E = H4;
        for( i= 0; i<=19; i++ ) {
            temp = (rotate_left(A,5) + ((B&C) | (~B&D)) + E + W[i] + 0x5A827999) & 0x0ffffffff;
            E = D;
            D = C;
            C = rotate_left(B,30);
            B = A;
            A = temp;
        }
        for( i=20; i<=39; i++ ) {
            temp = (rotate_left(A,5) + (B ^ C ^ D) + E + W[i] + 0x6ED9EBA1) & 0x0ffffffff;
            E = D;
            D = C;
            C = rotate_left(B,30);
            B = A;
            A = temp;
        }
        for( i=40; i<=59; i++ ) {
            temp = (rotate_left(A,5) + ((B&C) | (B&D) | (C&D)) + E + W[i] + 0x8F1BBCDC) & 0x0ffffffff;
            E = D;
            D = C;
            C = rotate_left(B,30);
            B = A;
            A = temp;
        }
        for( i=60; i<=79; i++ ) {
            temp = (rotate_left(A,5) + (B ^ C ^ D) + E + W[i] + 0xCA62C1D6) & 0x0ffffffff;
            E = D;
            D = C;
            C = rotate_left(B,30);
            B = A;
            A = temp;
        }
        H0 = (H0 + A) & 0x0ffffffff;
        H1 = (H1 + B) & 0x0ffffffff;
        H2 = (H2 + C) & 0x0ffffffff;
        H3 = (H3 + D) & 0x0ffffffff;
        H4 = (H4 + E) & 0x0ffffffff;
    }
    var temp = cvt_hex(H0) + cvt_hex(H1) + cvt_hex(H2) + cvt_hex(H3) + cvt_hex(H4);
    return temp.toUpperCase();
}
function fmtgmt (dt, fmt) {  
  var val = '';
  var chr;
  var i = 0;
  for( i = 0; i < fmt.length; i ++ ){
    chr = fmt.charAt(i);
    if( chr == 'Y' ){
      val += dt.getFullYear() ;
    } else if( chr == 'M' || chr == 'm' ){
		if(dt.getMonth() < 9){
			val += '0';
			val += dt.getMonth() + 1 ;
		} else {
			val += dt.getMonth() + 1 ;
		}
    } else if(chr == 'd' || chr == 'D' ){
		if(dt.getDate() < 10){
			val += '0';
			val += dt.getDate() ;
		} else {
			val += dt.getDate() ;
		}
    }else if(chr == 'h' || chr == 'H' ){
		if(dt.getHours() > 9){
			val += dt.getHours() ;
		} else {
			val += '0';
			val += dt.getHours() ;
		}
    }else if(chr == 'i' ){
	  if(dt.getMinutes() > 9){
		  val += dt.getMinutes() ;
	  } else {
		  val += '0';
		  val += dt.getMinutes() ;
	  }
    }else if(chr == 's' ){
	  if(dt.getSeconds() > 0){
		  val += dt.getSeconds() ;
	  } else {
		  val += '0';
		  val += dt.getSeconds() ;
	  }
    }else if(chr == 'y' ){
      val += dt.getYear() ;
    } else {
      val += chr;
    }
  }
	return val;
}
function dateNextMonth(time, n) {
	var year = time.getFullYear();
	var month = time.getMonth() + n;
	if (month > 11) {
	  month = month - 12 + n;
	  year = year + 1;
	}
	time.setFullYear(year);
	time.setMonth(month);
	time.setDate(1);
	return time;
}

function datePrevtMonth(time, n) {
	var year = time.getFullYear();
	var month = time.getMonth() - n;
	if (month < 0) {
	  month = month + 12 - n;
	  year = year - 1;
	}
	time.setFullYear(year);
	time.setMonth(month);
	time.setDate(1);
	return time;
}
  

function formatgmt (txn, fmt) {
	var value = null;
	var str = new String(txn);
	if (!txn) {
		return '';
	}
	if (str.length == 10)
		value = new Date(parseInt(txn) * 1000);
	else if (str.length == 13)
		value = new Date(parseInt(txn));
	else {
		return '';
	}

	if (value != null) {
		return fmtgmt(value, fmt); //('yyyy-MM-dd hh:mm');
	} else {
		return '';
	}
}

function dtformat (dt, fmt) {
	return fmtgmt(dt, fmt);
}

function triptime (delay) {
	if(delay == '-' || parseInt(delay) == 0){
		return '-';
	}
	var dt = '';
	if(delay > 86400){
		dt += Math.round(delay/86400) + __tr_o( 'index_hide', 'common.unit.day');
		delay = delay % 86400;
		if(delay > 3600){
			dt += Math.round(delay/3600) + __tr_o( 'index_hide', 'common.unit.hour');
			delay = delay % 3600;
		}
		if(delay > 60){
			dt += Math.round(delay/60) + __tr_o( 'index_hide', 'common.unit.minute');
			delay = delay % 60;
		}
	} else {
		if(delay > 3600){
			dt += Math.round(delay/3600) + __tr_o( 'index_hide', 'common.unit.hour');
			delay = delay % 3600;
		}
		if(delay > 60){
			dt += Math.round(delay/60) + __tr_o( 'index_hide', 'common.unit.minute');
			delay = delay % 60;
		}
		if( delay > 0){
			dt += delay + __tr_o( 'index_hide', 'common.unit.sec');
		}
	}
	return dt;
}


function thas(obj, key) {
	var ar = key.split('.');
	var i = 0;
	var tree = obj;
	while(i < ar.length) {
		if( typeof(tree) == 'object' ) {
			tree = tree[ar[i]];
		} else {
			tree == undefined;
			break;
		}
		i ++
	}
	return tree == undefined ? false : true;
}

function tnode(obj, key) {
	if(!obj || !key)
	{
		return {};
	}

	var ar = key.split('.');
	var i = 0;
	var tree = obj;
	var item = {};
	while(i < ar.length) {
		tree = tree[ar[i]];
		if( typeof(tree) != 'object' ){
			tree = {};
		}
		i ++
	}

	return tree;
}

function tget(obj, key) {
	if(!key){
		return '';
	}
	var ar = key.split('.');
	var i = 0;
	var tree = obj;
	while(i < ar.length) {
		if( typeof(tree) == 'object' ){
			tree = tree[ar[i]];
		} else {
			tree == undefined;
			break;
		}
		i ++
	}
//	if( typeof(tree) == 'string' ){
	if( tree != undefined ){
		return tree;
	} else {
		return '';
	}
}

function setinternal(obj, key, idx, val) {
	if( idx < key.length - 1 ){
		if( typeof(obj[key[idx]]) != 'object' ) {
			obj[key[idx]] = {};
		}
		setinternal(obj[key[idx]], key, idx + 1, val);
	} else {
		obj[key[idx]] = val;
	}
}

function tset(obj, key, val) {
	var ar = key.split('.');
	var i = 0;
	var tree = obj;
	var item = {};
	if( key == ''){
		obj = val;
	}
	else if( ar.length == 1 ){
		obj[key] = val;
	} else if(ar.length > 1 ){
		setinternal(obj, ar, 0, val);
	}

}

function makeHexAddr(opt,fld, haddr,len)
{
	var i = 0;
	var ret = '';
	var addr = parseInt(haddr, 16);
	var saddr;
	while( i < len )
	{
		saddr = addr.toString(16).toUpperCase();
		ret += (opt[saddr] == '' || !opt[saddr]) ? '00' : opt[saddr];
		i++;
		addr ++;
	}
	opt[fld] = ret;
}
function splitHexAddr(opt,fld, haddr,len)
{
	var i = 0;
	var addr = parseInt(haddr, 16);
	var saddr;
	var val = opt[fld];
	if( val.length >= len *2 )
	{
		while( i < len )
		{
			saddr = addr.toString(16).toUpperCase();
			console.log(saddr + ' ' + val.substr(i*2, 2))
			opt[saddr] = val.substr(i*2, 2);
			i++;
			addr ++;
		}
	}
}

function rgbToHex2(clr){
	if(!clr){
		return '#808080';
	}
	var colorArr = clr.replace(/(?:\(|\)|rgb|RGB)*/g,"").split(",");

	var strHex = "#";
	for(var i=0; i<colorArr.length; i++){
		var hex = Number(colorArr[i]).toString(16);
		if(hex.length<2){
			hex = "0" + hex;
		}
		strHex += hex;
	}
	if(strHex.length !== 7){
		if(clr == "rgba(0, 0, 0, 0)"){
			return '#000000'
		} else {
			return clr;
		}
	}
	return strHex;
}
function fmt_money(amt){
	return parseInt(amt)/100;
}

function number_format(number, decimals, dec_point, thousands_sep,roundtag) {
  /*
  * 参数说明：
  * number：要格式化的数字
  * decimals：保留几位小数
  * dec_point：小数点符号
  * thousands_sep：千分位符号
  * roundtag:舍入参数，默认 "ceil" 向上取,"floor"向下取,"round" 四舍五入
  * */
  if(!dec_point){
	dec_point = '.'
  }
  if(!thousands_sep){
	thousands_sep = ','
  }
  number = (number + '').replace(/[^0-9+-Ee.]/g, '');
  roundtag = roundtag || "ceil"; //"ceil","floor","round"
  var n = !isFinite(+number) ? 0 : +number,
    prec = !isFinite(+decimals) ? 0 : Math.abs(decimals),
    sep = (typeof thousands_sep === 'undefined') ? ',' : thousands_sep,
    dec = (typeof dec_point === 'undefined') ? '.' : dec_point,
    s = '',
    toFixedFix = function (n, prec) {
  
      var k = Math.pow(10, prec);
      console.log();
  
      return '' + parseFloat(Math[roundtag](parseFloat((n * k).toFixed(prec*2))).toFixed(prec*2)) / k;
    };
  s = (prec ? toFixedFix(n, prec) : '' + Math.round(n)).split('.');
  var re = /(-?\d+)(\d{3})/;
  while (re.test(s[0])) {
    s[0] = s[0].replace(re, "$1" + sep + "$2");
  }
  
  if ((s[1] || '').length < prec) {
    s[1] = s[1] || '';
    s[1] += new Array(prec - s[1].length + 1).join('0');
  }
  return s.join(dec);
}