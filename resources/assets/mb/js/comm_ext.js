var ver_common2 = '1.0.0';


function checkAcc(lloc)
{
	if(lloc.st){
		flag = parseInt('1'+lloc.st,16).toString(2).substr(1);
		if(flag.charAt(30) == '1' || flag.charAt(31) == '1'){
			return 1;
		}
	} else if(lloc.vst){
		var st = lloc.vst.substr(0, 10);
		flag = parseInt('1'+st,16).toString(2);//.substr(1);
		if(flag.charAt(20) == '1' || flag.charAt(21) == '1'){
			return 1;
		}
		
	}
	return 0;
}

function getGsmSig(st)
{
	var gp1	= 11;
	var gp2	= 10;
	var gs1	= 9 ;
	var gs2	= 8 ;
	
	var rsp = '';

	flag = parseInt('1'+st,16).toString(2).substr(1);
	return parseInt(flag.charAt(gs1) + flag.charAt(gs2), 2);
}


function getGsmSig2(st)
{
	var gp1	= 11;
	var gp2	= 10;
	var gs1	= 9 ;
	var gs2	= 8 ;
	
	var rsp = '';

	flag = parseInt('1'+st,16).toString(2).substr(1);
	return parseInt(flag.charAt(gs1) + flag.charAt(gs2), 2);
}

function formatVolt(volt,txt) {
	var volt = parseInt(volt) / 10
	if(!txt) txt = volt;
	if( volt >= 12.2 ) {
		return '<span style="background-color:green;width:100%"><font color="white">' + txt + 'V</font></span>';
	} else if( volt > 11.8 ){
		return '<span style="background-color:red;width:100%"><font color="white">' + txt + 'V</font></span>';
	} else if( volt > 11.5 ){
		return '<span style="background-color:blue;width:100%"><font color="white">' + txt + 'V</font></span>';
	} else {
		return '<span style="background-color:gray;width:100%"><font color="white">' + txt + 'V</font></span>';
	}
}

function formatDelay(delay) {
	val = '';
	if( delay < 60 ) {
		val = Math.round(delay) + __tr_o( 'index_hide', 'common.unit.sec');
	} else if( delay < 3600 ){
		val = Math.round(delay/60) + __tr_o( 'index_hide', 'common.unit.minute');
		if( Math.round(delay%60) > 0)
			val += Math.round(delay%60) + __tr_o( 'index_hide', 'common.unit.sec');
	} else if( delay < 86400 ){
		val = Math.round(delay/60/60) + __tr_o( 'index_hide', 'common.unit.hour');
		if( Math.round((delay%3600)/60) > 0)
			val += Math.round((delay%3600)/60) + __tr_o( 'index_hide', 'common.unit.minute');
	} else {
		val = Math.round(delay/86400) + __tr_o( 'index_hide', 'common.unit.day');
		if( Math.round((delay%86400)/3600) > 0)
			val += Math.round((delay%86400)/3600) + __tr_o( 'index_hide', 'common.unit.hour');
	}
	
	return val;
}


function formatOnline(lloc,val,skip){
	var delay;
	var ldt = new Date().getTime();
	if(lloc && lloc.sdt){
		if(parseInt(lloc.sdt) > 2000000000)
		{
			delay = ldt - lloc.sdt;
		}
		else
		{
			delay = ldt - lloc.sdt*1000;
		}
	} else {
		val += skip?'':'('+__tr_o( 'index_hide', 'device.online.01') + ')';
		return val;
	}
	if( lloc && lloc.gsmol == '1' ) {
		if(checkAcc(lloc)){
			val += skip?'':'('+__tr_o( 'index_hide', 'device.online.2')+ ')';
			return '<span style="background-color:green;width:100%"><font color="white">' + val + '</font></span>';
		} else {
			val += skip?'':'('+__tr_o( 'index_hide', 'device.online.1')+ ')';
			return '<font color="green">' + val + '</font>';
		}
	}
	if( lloc && lloc.gsmol == '2' ) {
		if(checkAcc(lloc)){
			val += skip?'':'(' + __tr_o( 'index_hide', 'device.online.2') +'/' + __tr_o( 'index_hide', 'device.online.5') + ')';
			return '<span style="background-color:#663366;width:100%"><font color="white">' + val + '</font></span>';
		} else {
			val += skip?'':'(' + __tr_o( 'index_hide', 'device.online.1') +'/' + __tr_o( 'index_hide', 'device.online.5') + ')';
			return '<span style="background-color:#663366;width:100%"><font color="white">' + val + '</font></span>';
		}
	} else if(lloc.sdt == '0'){
		val += skip?'':__tr_o( 'index_hide', 'device.online.01');
		return val;
	} else if( delay < 900000 && lloc.expire_date ){
		if( ldt / 1000 - parseInt( lloc.expire_date ) < 900)
		{
			val += skip?'':('(' + __tr_o( 'index_hide', 'device.online.1') + Math.round(delay / 1000/60) + __tr_o( 'index_hide', 'common.unit.minute') + ')');
			return '<span style="background-color:green;width:100%"><font color="red">' + val + '</font></span>';
		}
		else
		{
			val += skip?'':('(' + __tr_o( 'index_hide', 'device.online.0') + Math.round(delay / 1000/60) + __tr_o( 'index_hide', 'common.unit.minute') + ')');
			return '<span style="background-color:red;width:100%"><font color="white">' + val + '</font></span>';
		}
	} else if( delay < 3600000 ){
		val += skip?'':('(' + __tr_o( 'index_hide', 'device.online.0') + Math.round(delay / 1000/60) + __tr_o( 'index_hide', 'common.unit.minute') + ')');
		return '<span style="background-color:red;width:100%"><font color="white">' + val + '</font></span>';
	} else if( delay < 24 * 3600 * 1000 ){
		val += skip?'':('(' + __tr_o( 'index_hide', 'device.online.0') + Math.round(delay / 1000/60/60) +  __tr_o( 'index_hide', 'common.unit.hour') + ')');
		return '<span style="background-color:blue;width:100%"><font color="white">' + val + '</font></span>';
	} else {
		if( parseInt(lloc.sdt) > 0 )
		{
			val += skip?'':('(' + __tr_o( 'index_hide', 'device.online.0') + Math.round(delay / 1000/60/60/24) +  __tr_o( 'index_hide', 'common.unit.day') + ')');
		}
		else
		{
			val += skip?'':__tr_o( 'index_hide', 'device.online.01');
		}
		return '<font color="gray">' + val + '</font>';
	}
}

function formatStatus(lloc){
	var delay;
	var val = '';
	var ldt = new Date().getTime();
	if(lloc && lloc.sdt){
		if(parseInt(lloc.sdt) > 2000000000)
		{
			delay = ldt - lloc.sdt;
		}
		else
		{
			delay = ldt - lloc.sdt*1000;
		}
	} else {
		val += __tr_o( 'index_hide', 'device.online.01');
		return val;
	}
	if( lloc && lloc.gsmol == '1' ) {
		if(checkAcc(lloc)){
			if(parseInt(lloc.rdt) > 0) {
				val += '('+__tr_o( 'index_hide', 'device.online.2') +'):' + formatDelay(ldt/1000 - lloc.rdt) ;
			} else {
				val += __tr_o( 'index_hide', 'device.online.2');
			}
			val = '<span style="background-color:green;width:100%"><font color="white">' + val + '</font></span>';
		} else {
			if(parseInt(lloc.idt) > 0) {
				val += '(停车):' + formatDelay(ldt/1000 - lloc.idt) ;
			} else {
				val += '(停车)';
			}
			val = '<font color="green">' + val + '</font>';
		}
	}
	else if( lloc && lloc.gsmol == '2' ) {
		if(checkAcc(lloc)){
			if(parseInt(lloc.rdt) > 0) {
				val += '(到期/行驶):' + formatDelay(ldt/1000 - lloc.rdt) ;
			} else {
				val += '(到期/行驶)';
			}
			val = '<span style="background-color:#663366;width:100%"><font color="white">' + val + '</font></span>';
		} else {
			if(parseInt(lloc.rdt) > 0) {
				val += '(停车/到期):' + formatDelay(ldt/1000 - lloc.idt) ;
			} else {
				val += '(停车/到期)';
			}
			val = '<span style="background-color:#663366;width:100%"><font color="white">' + val + '</font></span>';
		}
	}  else {
		if( parseInt(lloc.sdt) > 0 )
		{
			val += '(离线)' + formatDelay(delay/1000);
		}
		else
		{
			val += __tr_o( 'index_hide', 'device.online.01');
		}
		val = '<font color="gray">' + val + '</font>';
	}

	if(lloc.vst) {
		val += getVstInfo(lloc.vst);
	}
	
	return val;
}


function getSt(path, flag, ok)
{
	if(flag == ok)
	{
		return '<span style="background-color:green;width:100%"><font color="white">' + path[flag] + '</font></span>'
	}
	else
	{
		return '<span style="background-color:red;width:100%"><font color="white">' + path[flag] + '</font></span>'
	}
}

var dor_lf	  	= 8;
var dor_lb	  	= 7;
var dor_rf	  	= 6;
var dor_rb	  	= 5;
var dor_trk	  	= 4;
var dor_frn	  	= 3;
var lig_big  	= 2;
var lig_smal  	= 1;

var wnd_lf	  	= 16;
var wnd_lb	  	= 15;
var wnd_rf	  	= 14;
var wnd_rb	  	= 13;
var wnd_top	  	= 12;

var lig_left	= 10;
var lig_right	= 9;

var brk_han     = 24;
var brk_fot 	= 23; 
var vcl_air 	= 22; 
var vcl_acc 	= 21; 
var vcl_eng 	= 20; 
var vcl_lok 	= 19; 
var vcl_repair  = 18;
var vcl_anit	= 16;

var gps_power	= 32;
var gps_loc		= 31;
var gps_opn		= 30;
var gps_cls		= 29;
var gps_sig1 	= 28;
var gps_sig2 	= 27;
var gsm_sig1	= 26;
var gsm_sig2	= 25;

var alm_dor_open 	= 40;
var alm_ultrasonic 	= 39;
var alm_vib 		= 38;
var alm_dor 		= 37;
var alm_acc 		= 36;
var alm_belt_m		= 35;
var alm_bat			= 34;
var alm_tpms		= 33;
	
function getVstInfo(vst,sep, dor) {

	var rsp = '';
	var st = vst.substr(0, 10);

	flag = parseInt('1'+st,16).toString(2);//.substr(1);
	rsp += __tr_o( 'index_hide', 'device.dev_st.vcl_lok')+ ' : ';
	if(flag.charAt(vcl_lok 	)=='0') {
		rsp += '<span style="background-color:green;width:100%"><font color="white">' + __tr_o( 'index_hide', 'device.st_open.0') + '</font></span>'
	} else {
		rsp += '<span style="background-color:red;width:100%"><font color="white">' + __tr_o( 'index_hide', 'device.st_open.1') + '</font></span>'
	};
	if( !sep ) sep = '';
	rsp += sep +  __tr_o( 'index_hide', 'device.dev_st.vcl_eng') + ' : ';
	if(flag.charAt(vcl_eng 	)=='1') {
		rsp += '<span style="background-color:red;width:100%"><font color="white">' + __tr_o( 'index_hide', 'device.st_open.1') + '</font></span>'
	} else {
		rsp += '<span style="background-color:green;width:100%"><font color="white">' + __tr_o( 'index_hide', 'device.st_open.0') + '</font></span>'
	};

	return rsp;
}

function isEngOn(vst) {
	var rsp = '';
	var st = vst.substr(0, 10);

	flag = parseInt('1'+st,16).toString(2);//.substr(1);
	if(flag.charAt(vcl_eng 	)=='1') {
		return 1;
	} else {
		return 0;
	};
}

function fmtVst(ll, st, gn)
{
	if( !gn ){
		gn = '0';
	}
	var res = '';
	if(st == gn){
		res = '<font color="green">'
	} else {
		res = '<font color="red">'
	}
	res  += __tr_o( 'index_hide', ll + st) + '</font>';
	return res;
}


function getVStatus(vst)
{
	var rsp = '';

	if(!vst){
		return '';
	}
	var st = vst.substr(0, 10);

	flag = parseInt('1'+st,16).toString(2);//.substr(1);
	rsp += __tr_o( 'index_hide', 'device.dev_st.dor_lf') 		+ ' : ' + fmtVst('device.st_open.', [flag.charAt(dor_rb	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.dor_lb') 		+ ' : ' + fmtVst('device.st_open.', [flag.charAt(dor_lb	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.dor_rf') 		+ ' : ' + fmtVst('device.st_open.', [flag.charAt(dor_rf	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.dor_rb') 		+ ' : ' + fmtVst('device.st_open.', [flag.charAt(dor_lf	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.dor_trk') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(dor_trk)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.dor_frn') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(dor_frn)] ) + '<br/>';
	rsp += __tr_o( 'index_hide', 'device.dev_st.wnd_lf')  	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(wnd_rb	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.wnd_lb') 		+ ' : ' + fmtVst('device.st_open.', [flag.charAt(wnd_lb	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.wnd_rf') 		+ ' : ' + fmtVst('device.st_open.', [flag.charAt(wnd_rf	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.wnd_rb') 		+ ' : ' + fmtVst('device.st_open.', [flag.charAt(wnd_lf	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.wnd_top') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(wnd_top	)] ) + '<br/>';
	rsp += __tr_o( 'index_hide', 'device.dev_st.lig_big')     + ' : ' + fmtVst('device.st_open.', [flag.charAt(lig_big)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.lig_smal') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(lig_smal)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.lig_left') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(lig_left)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.lig_right') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(lig_right)] ) + '<br/>';
	rsp += __tr_o( 'index_hide', 'device.dev_st.gps_power') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(gps_power  )] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.gps_loc') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(gps_loc    )] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.gps_opn') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(gps_opn    )] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.gps_cls') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(gps_cls    )] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.gsm') 		+ ' : '   + flag.charAt(gsm_sig2) + flag.charAt(gsm_sig1) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.gps') 		+ ' : '   + flag.charAt(gps_sig2) + flag.charAt(gps_sig1) + '<br/>';
	rsp += __tr_o( 'index_hide', 'device.dev_st.alm_dor')  	+ ' : ' + fmtVst('device.st_alert.', [flag.charAt(alm_dor 		)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.alm_acc')  	+ ' : ' + fmtVst('device.st_alert.', [flag.charAt(alm_acc 		)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.alm_vib')  	+ ' : ' + fmtVst('device.st_alert.', [flag.charAt(alm_vib 		)] ) + '<br/>';
	rsp += __tr_o( 'index_hide', 'device.dev_st.alm_dor_open') + ' : ' + fmtVst('device.st_alert.', [flag.charAt(alm_dor_open 	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.alm_ultrasonic') + ' : ' + fmtVst('device.st_alert.', [flag.charAt(alm_ultrasonic	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.alm_belt_m') 	+ ' : ' + fmtVst('device.st_alert.', [flag.charAt(alm_belt_m		)] ) + '<br/>';
	rsp += __tr_o( 'index_hide', 'device.dev_st.alm_bat') 	+ ' : ' + fmtVst('device.st_alert.', [flag.charAt(alm_bat			)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.alm_tpms')	+ ' : ' + fmtVst('device.st_alert.', [flag.charAt(alm_tpms		)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.vcl_repair') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(vcl_repair  )] ) + '<br/>';
	rsp += __tr_o( 'index_hide', 'device.dev_st.brk_han') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(brk_han     )] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.brk_fot') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(brk_fot 	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.vcl_air') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(vcl_air 	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.vcl_acc') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(vcl_acc 	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.vcl_eng') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(vcl_eng 	)] ) + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.vcl_lok') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(vcl_lok 	)=='1'?'0':'1'], '0') + ' ';
	rsp += __tr_o( 'index_hide', 'device.dev_st.vcl_anit') 	+ ' : ' + fmtVst('device.st_open.', [flag.charAt(vcl_anit	)] ) + '<br/>';
	
	return rsp;
}


//add by jun 通知消息
function getNStatus(nti)
{
    
	//var gps	 = 8;
	var start_rem  = 7;
	var fire_rem	= 6;
	var fortify_rem	= 5;
	var withdrawal_rem	= 4;
	var n_trip_rem	= 3;
	var n_poweroff_alm = 2;
	
	var alm_dor_open= 16;
	var alm_ultrasonic	= 15;
	var alm_vib	  	= 14;
	var alm_dor	  	= 13;
	var alm_acc	  	= 12;
	var alm_belt_m	= 11;
	var n_poweroff_alm	= 10;
	var alm_tpms	= 9;

	
	var n_overspeed  = 24;
	var alm_bat 	= 23; 
	var n_oil_alm 	= 22;  
	var n_inout_alm 	= 19; 
	var n_in_elec  = 18;
	var n_out_elec	= 17;
	
	var n_autolock	= 32;
	var n_autowarning	= 31;
	
	
	var gps 	= 40;
	var n_elec 	= 39;
	var n_bt = 38;
	
	
	var rsp = '';

	var st = nti.substr(0, 10);
//	console.log(st);

	flag = parseInt('1'+st,16).toString(2);//.substr(1);
	rsp += '&nbsp;:' + LLang.Device.Status.n_sta_rem	 + ' : ' + LLang.Device.Status.open[flag.charAt(start_rem	)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_cutoff_rem	    + ' : ' + LLang.Device.Status.open[flag.charAt(fire_rem	)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_fortify_rem	    + ' : ' + LLang.Device.Status.open[flag.charAt(fortify_rem	)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_withdrawal_rem	    + ' : ' + LLang.Device.Status.open[flag.charAt(withdrawal_rem	)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_trip_rem	    + ' : ' + LLang.Device.Status.open[flag.charAt(n_trip_rem)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_poweroff_alm	    + ' : ' + LLang.Device.Status.open[flag.charAt(n_poweroff_alm)] + '\n';
	rsp += '&nbsp;' + LLang.Device.Status.alm_dor_open	    + ' : ' + LLang.Device.Status.open[flag.charAt(alm_dor_open	)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.alm_ultrasonic	    + ' : ' + LLang.Device.Status.open[flag.charAt(alm_ultrasonic	)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.alm_vib	    + ' : ' + LLang.Device.Status.open[flag.charAt(alm_vib	)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.alm_dor	    + ' : ' + LLang.Device.Status.open[flag.charAt(alm_dor	)] + '\n';
	rsp += '&nbsp;' + LLang.Device.Status.alm_acc 		+ ' : ' + LLang.Device.Status.open[flag.charAt(alm_acc)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.alm_belt_m 		+ ' : ' + LLang.Device.Status.open[flag.charAt(alm_belt_m)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_poweroff_alm 		+ ' : ' + LLang.Device.Status.open[flag.charAt(n_poweroff_alm)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.alm_tpms 	+ ' : ' + LLang.Device.Status.open[flag.charAt(alm_tpms)] + '\n';
	rsp += 'GPS:' + LLang.Device.Status.n_overspeed	    + ' : ' + LLang.Device.Status.open[flag.charAt(n_overspeed  )] + '';
	rsp += '&nbsp;' + LLang.Device.Status.alm_bat	    + ' : ' + LLang.Device.Status.open[flag.charAt(alm_bat    )] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_oil_alm	    + ' : ' + LLang.Device.Status.open[flag.charAt(n_oil_alm    )] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_inout_alm	    + ' : ' + LLang.Device.Status.open[flag.charAt(n_inout_alm    )] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_in_elec + ' : '   + flag.charAt(gsm_sig2) + flag.charAt(n_in_elec) + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_out_elec + ' : '   + flag.charAt(gps_sig2) + flag.charAt(n_out_elec) + '\n';
	rsp += '&nbsp;' + LLang.Device.Status.n_autolock 		 + ' : ' + LLang.Device.Status.alert[flag.charAt(n_autolock 		)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_autowarning 		 + ' : ' + LLang.Device.Status.alert[flag.charAt(n_autowarning 		)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_gpsLocation + ' : ' + LLang.Device.Status.alert[flag.charAt(gps 		)] + '\n';
	rsp += '&nbsp;' +  LLang.Device.Status.n_elec 	 + ' : ' + LLang.Device.Status.alert[flag.charAt(n_elec	)] + '';
	rsp += '&nbsp;' + LLang.Device.Status.n_bt + ' : ' + LLang.Device.Status.alert[flag.charAt(n_bt	)] + '';
	
	return rsp;
}
