
var ver_lapi = '1.0.0';
var lapi = {
	invoke : function (options){
		$.fn.invoke(options);
	},
	OnCommand: function (opt, txncode,loading, alert, succeed, failed) {
		$.fn.invoke({txncode : txncode,loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	getUsrInf : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '200102',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	setUsrInf : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100023',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	setUsrInfApp : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100031',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrDel : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100030',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrDelBat : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '200201',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrBindPhone : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100040',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrUnbindPhone : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100041',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrBindTerm : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100042',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrUnbindTerm : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100043',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrBindModule : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100111',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrUnbindModule : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100112',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	resetUsrTerm : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100029',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrModPaswd : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100022',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrAddChild : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100024',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrAddApp : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100024',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	usrRegister : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '100011',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	getDevInf : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '201012',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	getMaintain : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '20101109',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	saveMaintain : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '103016',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	setDevInf : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101010',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devEnable : function (opt, loading, alert, succeed, failed) {
		opt.status = '0';
		$.fn.invoke({txncode : '103014',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devDisable : function (opt, loading, alert, succeed, failed) {
		opt.status = '1';
		$.fn.invoke({txncode : '103014',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devRefresh : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101010',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	getDevVehicle : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '20101107',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	setDevVehicle : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '103012',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	getDevDriver : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '20101106',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	setDevDriver : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '103013',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devAssign : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101030',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devDevTypeUpd : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101032',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	getSimInfo : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '106233',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	getSimSync : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '106234',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	getProdList : function (opt, loading, alert, succeed, failed) {
		// opt = {};
		opt.iid = app.CurInstID;
		$.fn.invoke({txncode : '101147',loading : loading,showAlert : alert,body : opt
			,succeed: function(rsp,body){
				if( !body.rows ){
					body.rows = [];
				}
				succeed(rsp, body);
			},failed: failed});
	},
	getUsrTree : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '200104',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devGroupList : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '201031',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devListStatus : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '201032',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devGroupListStatus : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '201033',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devGroupListDetl : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '20103301',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devGroupListMini : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '20103311',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devGroupAdd:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101040',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devGroupUpd:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101041',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devGroupDel:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101042',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	devGroupAssign:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101043',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	tripList : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '901010',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	tripDetl : function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '90101102',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	instAlertList:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '201060',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	instAlertConfig:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '201061',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	insetAlertAssign:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101060',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	instAlertDel:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101061',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	instAlertSave:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101062',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	instAlertLog:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '201070',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	insetAlertLock:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101070',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	instAlertUnlock:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101071',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	instAlertClose:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101072',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
	instAlertOpen:function (opt, loading, alert, succeed, failed) {
		$.fn.invoke({txncode : '101073',loading : loading,showAlert : alert,body : opt
			,succeed: succeed,failed: failed});
	},
}