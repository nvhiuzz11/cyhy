
function form_cfg_gen_upd_parser(item, opt)
{
    var val = item.format["defval"];
    if(!val){
        val = '';
    }
	if( !item.format ){
		return '';
	}
	if( item.format.type == 'bits' ) {
		var len  = parseInt(item.format["len"]);
		var pos  = parseInt(item.format["pos"]);
		var off  = parseInt(item.format["off"]);
		var size = parseInt(item.format["size"]);
		var adj  = parseInt(item.format["adj"]);
		var i = 0;
		var ival = 0;
		var index;
		var b64=[];
        var vfmt;
		var fld = item.format.field;
        if(!fld) {
            fld = item.field;
        }
		if( item.format["index"] ) {
			index = parseInt(item.format["index"], 16);
			pos = Math.floor(index / 8);
			off = index % 8;
			size = 1;
		}
		if( size < 0 )
		{
			size = 1;
		}
		if( pos < 0 )
		{
			pos = 0;
		}
		if( len < 1
				|| pos >= len
				|| off < 0
				|| off > 7
				|| (size + off > 8)
		) {
			return "0";
		}
		vfmt = opt[fld];
		if(vfmt) {
			try {
				b64 = base64ToByteArray(vfmt);
			} catch(exp) {
			}
		}
		if( !vfmt || (b64 && len > b64.length ) ) {
			vfmt = "";
			while(len > 0) {
				vfmt = "00" + vfmt;
				len --;
			}
			b64 = hex2bin(vfmt);
		}

		if( b64.length < len ) {
			return parseInt(item.format["defval"]);
		}
		for(i = 0; i < size; i ++) {
			if ((b64[pos] & (1 << (off+i))) > 0) {
				ival += 1 << i;
			}
		}

		if(adj) {
			ival += adj;
		}
		return ival;
	} else if ( item.format.type == 'int' ) {
		var len  = parseInt(item.format["len"]);
		var pos  = parseInt(item.format["pos"]);
		var big  = parseInt(item.format["bigend"]);
		var size = parseInt(item.format["size"]);
		var adj  = parseInt(item.format["adj"]);
		var i = 0;
		var ival = 0;
		var index;
		var b64=[];
        var vfmt;
		var fld = item.format.field;
        if(!fld) {
            fld = item.field;
        }
		if( size < 0 )
		{
			size = 1;
		}
		if( pos < 0 )
		{
			pos = 0;
		}
        if( len < 1
                || pos >= len
                || (size + pos > len)
		)
		{
			return "0";
		}
		vfmt = opt[fld];
		if(vfmt) {
			try {
				b64 = base64ToByteArray(vfmt);
			} catch(exp) {
			}
		}
		if( !vfmt || (b64 && len > b64.length ) ) {
			vfmt = "";
			while(len > 0) {
				vfmt = "00" + vfmt;
				len --;
			}
			b64 = hex2bin(vfmt);
		}

		if( b64.length < len ) {
			return parseInt(item.format["defval"]);
		}

        if( big > 0 )
        {
            for(i = 0; i < size; i ++) {
                ival *= 256;
                ival += ( b64[size + pos - i - 1] & 0xff );
            }
        }
        else
        {
            for(i = 0; i < size; i ++) {
                ival *= 256;
                ival += b64[ pos + i ] & 0xff;
            }
        }

		if(adj) {
			ival += adj;
		}
		return ival;
	} else if ( item.format.type == 'hex' ) {
		var len  = parseInt(item.format["len"]);
		var pos  = parseInt(item.format["pos"]);
		var size = parseInt(item.format["size"]);
		var i = 0;
		var index;
		var b64=[];
        var aval = [];
        var vfmt;
		var fld = item.format.field;
        if(!fld) {
            fld = item.field;
        }
		if( size < 0 )
		{
			size = 1;
		}
		if( pos < 0 )
		{
			pos = 0;
		}
        if( len < 1
                || pos >= len
                || (size + pos > len)
		)
		{
			return "";
		}
		vfmt = opt[fld];
		if(vfmt) {
			try {
				b64 = base64ToByteArray(vfmt);
			} catch(exp) {
			}
		}
		if( !vfmt || (b64 && len > b64.length ) ) {
			vfmt = "";
			while(len > 0) {
				vfmt = "00" + vfmt;
				len --;
			}
			b64 = hex2bin(vfmt);
		}

		if( b64.length < len ) {
			return val;
		}

        for(i = 0; i < size; i ++) {
            aval.push(b64[pos + i]);
        }

		return bin2hex(aval);
    } else if ( item.format.type == 'str' ) {
		var len  = parseInt(item.format["len"]);
		var pos  = parseInt(item.format["pos"]);
		var size = parseInt(item.format["size"]);
		var i = 0;
		var index;
		var b64=[];
        var vfmt;
		var fld = item.format.field;
        if(!fld) {
            fld = item.field;
        }
		if( size < 0 )
		{
			size = 1;
		}
		if( pos < 0 )
		{
			pos = 0;
		}
        if( len < 1
                || pos >= len
                || (size + pos > len)
		)
		{
			return "";
		}
		vfmt = opt[fld];
		if(vfmt) {
			try {
				b64 = base64ToByteArray(vfmt);
			} catch(exp) {
			}
		}
		if( !vfmt || (b64 && len > b64.length ) ) {
			vfmt = "";
			while(len > 0) {
				vfmt = "00" + vfmt;
				len --;
			}
			b64 = hex2bin(vfmt);
		}

		if( b64.length < len ) {
			return val;
		}

        for(i = 0; i < size; i ++) {
            val += new String( b64[pos + i] );
        }

		return val;
    } 
}
function form_cfg_gen_updval(item, body)
{
	if(item.format)
	{
		return form_cfg_gen_upd_parser(item, body);
	}
	else
	{
		return body[item.field];
	}
}

function form_cfg_gen_upd(fid, txn, body)
{
	var val;
	for(var it in txn)
	{
		if(it == 'operator'){
			continue;
		}
		if(txn[it]['ftype'] == 'combo'){
            var combobox = $(fid + ' [name=' + txn[it].field + ']').data("kendoComboBox");
            if(combobox){
				val = form_cfg_gen_updval(txn[it], body);
				if(val && val != ''){
					combobox.value(val);
					combobox.trigger("change");
				}
            } else {
//                console.log(txn[it].field);
            }
		}
		else if(txn[it]['ftype'] == 'listpicker'){
            var combobox = $(fid + ' [name=' + txn[it].field + ']').data("kendoDropDownList");
            if(combobox){
				val = form_cfg_gen_updval(txn[it], body);
				if(val && val != ''){
					combobox.value(val);
					combobox.trigger("change");
				}
            } else {
//                console.log(txn[it].field);
            }
		}
		else if(txn[it]['ftype'] == 'input'){
			val = form_cfg_gen_updval(txn[it], body);
			if(val && val != ''){
				$(fid + ' input[name=' + txn[it].field + ']').val(form_cfg_gen_updval(txn[it], body));
			}
		}
		else if(txn[it]['ftype'] == 'textarea'){
			val = form_cfg_gen_updval(txn[it], body);
			if(val && val != ''){
				$(fid + ' textarea[name=' + txn[it].field + ']').val(form_cfg_gen_updval(txn[it], body));
			}
		}
		else if(txn[it]['ftype'] == 'listswitch') {
			val = form_cfg_gen_updval(txn[it], body);
			if(val && val != ''){
				var obj = $(fid + ' input[name=' + txn[it].field + ']').data("kendoSwitch");
				obj.check(parseInt(form_cfg_gen_updval(txn[it], body)) ? true : false);
			}
		}
	}
}

function form_cfg_gen_setval_format(item, opt, val)
{
	if( !item.format ){
		return val;
	}
	if( item.format.type == 'bits' ) {
		var len  = parseInt(item.format["len"]);
		var pos  = parseInt(item.format["pos"]);
		var off  = parseInt(item.format["off"]);
		var size = parseInt(item.format["size"]);
		var adj  = parseInt(item.format["adj"]);
		var i = 0;
		var ival = 0;
		var index;
		var fld = item.format.field;
		var vfmt;
		var bin;
		var b64=[];
		var blen = len;
        if(!fld) {
            fld = item.field;
        }
		if( item.format["index"] )
		{
			index = parseInt(item.format["index"], 16);
			pos = Math.floor(index / 8);
			off = index % 8;
			size = 1;
		}
		if( size < 0 )
		{
			size = 1;
		}
		if( pos < 0 )
		{
			pos = 0;
		}
		if( len < 1
				|| pos >= len
				|| off < 0
				|| off > 7
				|| (size + off > 8)
		)
		{
			return "0";
		}
		vfmt = opt[fld];
		if(vfmt) {
			try {
				b64 = base64ToByteArray(vfmt);
			} catch(exp) {
			}
		}
		if( !vfmt || (b64 && blen > b64.length ) ) {
			vfmt = "";
			while(len > 0) {
				vfmt = "00" + vfmt;
				len --;
			}
			b64 = hex2bin(vfmt);
			blen = parseInt(item.format["len"]);
		}
		ival = parseInt( val ) - (adj ? adj : 0);

		for(i = 0; i < size; i ++) {
			if ((ival & (1 << i)) > 0) {
				b64[pos] |= 1 << (off+i);
			} else {
				b64[pos] &= ~(1 << (off+i));
			}
		}

		opt[fld] = arrayBufferToBase64(b64);
	} else if ( item.format.type == 'int' ) {
		var len  = parseInt(item.format["len"]);
		var pos  = parseInt(item.format["pos"]);
		var big  = parseInt(item.format["bigend"]);
		var size = parseInt(item.format["size"]);
		var adj  = parseInt(item.format["adj"]);
		var i = 0;
		var ival = 0;
		var index;
		var fld = item.format.field;
		var vfmt;
		var bin;
		var b64=[];
		var blen = len;
        if(!fld) {
            fld = item.field;
        }
		if( size < 0 )
		{
			size = 1;
		}
		if( pos < 0 )
		{
			pos = 0;
		}
        if( len < 1
                || pos >= len
                || (size + pos > len)
		)
		{
			return "0";
		}
		vfmt = opt[fld];
		if(vfmt) {
			try {
				b64 = base64ToByteArray(vfmt);
			} catch(exp) {
			}
		}
		if( !vfmt || (b64 && blen > b64.length ) ) {
			vfmt = "";
			while(len > 0) {
				vfmt = "00" + vfmt;
				len --;
			}
			b64 = hex2bin(vfmt);
			blen = parseInt(item.format["len"]);
		}
		ival = parseInt( val ) - (adj ? adj : 0);

        if( big > 0 )
        {
            for(i = 0; i < size; i ++) {
                b64[pos + i] = (ival % 256) & 0xFF;
                ival /= 256;
            }
        }
        else
        {
            for(i = 0; i < size; i ++) {
                b64[size + pos - i - 1] = (ival % 256) & 0xFF;
                ival /= 256;
            }
        }

		opt[fld] = arrayBufferToBase64(b64);
	} else if ( item.format.type == 'hex' ) {
		var len  = parseInt(item.format["len"]);
		var pos  = parseInt(item.format["pos"]);
		var size = parseInt(item.format["size"]);
		var i = 0;
		var ival = '';
		var index;
		var fld = item.format.field;
		var vfmt;
		var bin;
		var b64=[];
		var blen = len;
        if(!fld) {
            fld = item.field;
        }
		if( size < 0 )
		{
			size = 1;
		}
		if( pos < 0 )
		{
			pos = 0;
		}
        if( len < 1
                || pos >= len
                || (size + pos > len)
		)
		{
			return "0";
		}
		vfmt = opt[fld];
		if(vfmt) {
			try {
				b64 = base64ToByteArray(vfmt);
			} catch(exp) {
			}
		}
		if( !vfmt || (b64 && blen > b64.length ) ) {
			vfmt = "";
			while(len > 0) {
				vfmt = "00" + vfmt;
				len --;
			}
			b64 = hex2bin(vfmt);
			blen = parseInt(item.format["len"]);
		}
        while( val.length < size * 2 )
        {
            val += '0';
        }
        val = hex2bin(val);
        if( val.length != size )
        {
            return;
        }

        for(i = 0; i < size; i ++) {
            b64[pos + i] = val[i];
        }

		opt[fld] = arrayBufferToBase64(b64);
	} else if ( item.format.type == 'str' ) {
		var len  = parseInt(item.format["len"]);
		var pos  = parseInt(item.format["pos"]);
		var size = parseInt(item.format["size"]);
		var i = 0;
		var ival = '';
		var index;
		var fld = item.format.field;
		var vfmt;
		var bin;
		var b64=[];
		var blen = len;
        if(!fld) {
            fld = item.field;
        }
		if( size < 0 )
		{
			size = 1;
		}
		if( pos < 0 )
		{
			pos = 0;
		}
        if( len < 1
                || pos >= len
                || (size + pos > len)
		)
		{
			return "0";
		}
		vfmt = opt[fld];
		if(vfmt) {
			try {
				b64 = base64ToByteArray(vfmt);
			} catch(exp) {
			}
		}
		if( !vfmt || (b64 && blen > b64.length ) ) {
			vfmt = "";
			while(len > 0) {
				vfmt = "00" + vfmt;
				len --;
			}
			b64 = hex2bin(vfmt);
			blen = parseInt(item.format["len"]);
		}
        val = new String(val);
        while( val.length < size )
        {
            val += ' ';
        }

        for(i = 0; i < size; i ++) {
            b64[pos + i] = val.charAt(i);
        }

		opt[fld] = arrayBufferToBase64(b64);
    }
}

function form_cfg_gen_setval(item, opt, val)
{
	if(item.format) {
		opt[item.field] = form_cfg_gen_setval_format(item, opt, val);
	} else {
		opt[item.field] = val;
	}
}

function form_cfg_gen_get_req(fid, cfg, opt,param)
{
	txn = cfg;

	for(var it in txn) {
		if(it == 'operator' || it == 's_config') {
			continue;
		}
		if(cfg && cfg['tabidx']){
			if(cfg['tabidx'] != txn[it].tab){
				continue;
			}
		}
		if(txn[it]['ftype'] == 'listpicker') {
            var combobox = $(fid +' [name=' + txn[it].field + ']').data("kendoDropDownList");
            if(combobox) {
				form_cfg_gen_setval(txn[it], opt, combobox.value());
            } else {
//                console.log(txn[it].field);
            }
		}
		if(txn[it]['ftype'] == 'combo') {
            var combobox = $(fid +' [name=' + txn[it].field + ']').data("kendoComboBox");
            if(combobox) {
				form_cfg_gen_setval(txn[it], opt, combobox.value());
            } else {
//                console.log(txn[it].field);
            }
		}
		if(txn[it]['ftype'] == 'input') {
			form_cfg_gen_setval(txn[it], opt, $(fid +' input[name=' + txn[it].field + ']').val());
		}
		if(txn[it]['ftype'] == 'listswitch') {
			form_cfg_gen_setval(txn[it], opt, $(fid +' input[name=' + txn[it].field + ']').is(':checked') ? 1:0);
		}
	}

	if(param) {
		if(param.field) {
			for(var i in param.field ) {
				opt[i] = param.field[i];
			}
		}
		if(param.txn) {
			for(var i in param.txn ) {
				if(param.txn[i] == 's_prod_code'){
					if( txn['operator'] && txn['operator']['prod_code'] ){
						opt[i] = txn['operator']['prod_code'];
					}
				} else if(param.txn[i] == 's_tiid'){
					if(app.devcmd.cfg_iid){
						opt[i] = app.devcmd.cfg_iid;
					} else {
						if( ufapp.curtid.dtype ){
							opt[i] = ufapp.curtid.tiid;
						}
					}
				} else if(param.txn[i] == 's_txncode') {
					if( txn['operator'] && txn['operator']['txncode'] ) {
						opt[i] = txn['operator']['txncode'];
					}
				}
			}
		}
	}
}

function form_cfg_gen_Switch(fid, form, fld, txncode)
{
	var res = '<div class="form-group row col-sm-11">';
	res += '<label class="col-form-label text-right w-40">' + __tr_o('form_cfg_gen_hide', fld["label"]) + '：</label>';
	res += '<div class="w-60">	<input  type="checkbox"  name="' + txncode + '">	</input>';
	res += '</div></div>';
	form.append(res);
	$(fid + ' [name=' + txncode + ']').kendoSwitch({
		messages: {
			checked: "YES",
			unchecked: "NO"
		},
		onColor:"success",
		offColor:"info",
		size:"small",
		onSwitchChange:function(event,state){
		   if(state==true){
				console.log("开启");
			  }else{
			   console.log("关闭");
			  }
		  }
	 });
}

function form_cfg_gen_DropDown(fid, form, fld, txn)
{
	var res = '<div class="form-group row col-sm-11">';
	res += '<label class="col-form-label text-right w-40">' + __tr_o('form_cfg_gen_hide', fld["label"]) + '：</label>';
	// if(fld.bind && fld.bind.query=='1'){
	// 	res += '<div class="w-60">	<select name="' + fld["field"] + '" class="w-100"><option>Apple</option>	</select></div>' + '<div style="position:absolute;margin-left:' + (app.conwidth-60) + 'px"><button name="' + fld["field"] + '_qry" class="k-button k-button-icon" type="button" title=""><i class="fa fa-search"></i></button><div>';
	// } else {
		res += '<div class="w-60">	<select name="' + fld["field"] + '" class="k-widget k-dropdown w-100">';
	// }


	if(fld.option) {
		for( var it in fld.option) {
			res += '<option value="' + fld.option[it].val + '">' + __tr_o('form_cfg_gen_hide', fld.option[it].key) + '</option>'
			// data.push( {text:__tr_o('form_cfg_gen_hide', fld.option[it].key), value:fld.option[it].val})
		}
		res += '</select></div>';
		res += '</div>';
		form.append(res);

		var data = [];
		var dropdown = $(fid + " [name=" + fld["field"] + "]").kendoDropDownList({
			close:function(e){
			},
			change: function(e){
			}
		});
	} else if( fld.bind ){
		if(fld.bind.type == 'pf_cfg'){
			$(fid + " [name=" + fld["field"] + "]").kendoDropDownList({
				dataTextField: "remark",  
				dataValueField: "text",  
				dataSource: data,
				change: function(e) {
					var val = this.value();
					var row;
					row = app.devcmd.cfg_name[fld.field + '_' + val]
					if(fld.onchange && row) {
						eval(fld.onchange);
					}
				}
			});
			getPfCfgComboData(txn, fld, fid + " [name=" + fld["field"] + "]", 'kendoDropDownList');
		}
		if(fld.bind.query=='1') {
			$(fid + " [name=" + fld["field"] + "_qry]").click(function(){
				getPfCfgComboData(txn, fld, fid + " [name=" + fld["field"] + "]", 'kendoDropDownList');
			});
		}
	}
}

function form_cfg_gen_Combo(fid, form, fld, txn)
{
	var res = '<div class="form-group row col-sm-11">';
	res += '<label class="col-form-label text-right w-40">' + __tr_o('form_cfg_gen_hide', fld["label"]) + '：</label>';
	if(fld.bind && fld.bind.query=='1'){
		res += '<div class="w-60">	<select name="' + fld["field"] + '" class="w-100">	</select></div>' + '<div style="position:absolute;margin-left:' + (app.conwidth-60) + 'px"><button name="' + fld["field"] + '_qry" class="k-button k-button-icon" type="button" title=""><i class="fa fa-search"></i></button><div>';
	} else {
		res += '<div class="w-60">	<select name="' + fld["field"] + '" class="w-100">	</select></div>';
	}
	form.append(res);
	if(fld.option) {
		var data = [];
		for( var it in fld.option) {
			data.push( {text:__tr_o('form_cfg_gen_hide', fld.option[it].key), value:fld.option[it].val})
		}
		$(fid + " [name=" + fld["field"] + "]").kendoComboBox({
			dataTextField: "text",  
			dataValueField: "value",  
			filter: "contains",
			dataSource: data
		});
	} else if( fld.bind ){
		if(fld.bind.type == 'pf_cfg'){
			$(fid + " [name=" + fld["field"] + "]").kendoComboBox({
				dataTextField: "remark",  
				dataValueField: "text",  
				dataSource: data,
				filter: "contains",
				change: function(e) {
					var val = this.value();
					var row;
					row = app.devcmd.cfg_name[fld.field + '_' + val]
					if(fld.onchange && row) {
						eval(fld.onchange);
					}
				}
			});
			getPfCfgComboData(txn, fld, fid + " [name=" + fld["field"] + "]", 'kendoComboBox');
		}
		if(fld.bind.query=='1') {
			$(fid + " [name=" + fld["field"] + "_qry]").click(function(){
				getPfCfgComboData(txn, fld, fid + " [name=" + fld["field"] + "]", 'kendoComboBox');
			});
		}
	}
}

function form_cfg_gen_Input(fid, form, fld,code)
{
	var res = '<div class="form-group row col-sm-11">';
	res += '<label class="col-form-label text-right w-40">' + __tr_o('form_cfg_gen_hide', fld["label"]) + '：</label>';
	res += '<div class="w-60">	<input type="text" class="k-textbox w-100" name="' + fld["field"] + '">	</input>';
	res += '</div></div>';
	form.append(res);

	var obj = $(fid + " [name=" + fld["field"] + "]");
	if(fld.disabled == "1") {
		obj.attr("disabled",true);
	}
	if(fld.required == "1") {
		obj.attr("required",true);
	}
}

function form_cfg_gen_Textarea(fid, form, fld,code)
{
	var res = '<div class="form-group row col-sm-11">';
	res += '<label class="col-form-label text-right w-40">' + __tr_o('form_cfg_gen_hide', fld["label"]) + '：</label>';
	res += '<div class="w-60">	<textarea type="text" class="k-textbox w-100" name="' + fld["field"] + '" style="height:' + fld['height'] + '"></textarea>';
	res += '</div></div>';
	form.append(res);

	var obj = $(fid + " [name=" + fld["field"] + "]");
	if(fld.disabled == "1") {
		obj.attr("disabled",true);
	}
	if(fld.required == "1") {
		obj.attr("required",true);
	}
}

function form_cfg_gen_ProcessBar(fid, form, fld,code)
{
	var res = '<div class="form-group row col-sm-11">';
	res += '<label class="col-form-label text-right w-40">' + __tr_o('form_cfg_gen_hide', fld["label"]) + '：</label>';
	res += '<div class="w-60">	<div class="col-form-label w-100" name="' + fld["field"] + '"></textarea>';
	res += '</div></div>';
	form.append(res);

	$(fid + " [name=" + fld["field"] + "]") .kendoProgressBar({
        animation: {
            duration: 100
        },
        showStatus: true,
        change: function (e) {
        },
        complete: function (e) {
        }
    });
}

function form_cfg_gen_role_Form(fid, cfg, rows)
{
	var count = 0;
	var form = $(fid);
	var cfg;
	var txn;
	var stab='',spage='';
	var contain;
	var ftype;
	var fld ;

    form.html('');

	for(var it in cfg)
	{
		fld = new String(it);
        if( rows[ cfg[ it ].field ] || fld.substring(0,4) == 'FUNC' )
        {
            txn = cfg[ it ];
            contain = form;
            conid = fid;
			if(fld.substring(0, 4) == "FUNC"){
				txn.label = __tr_o('cfg_device_hide', cfg[it].label);
			} else {
				txn.label = __trcmd_o('cfg_device_hide', cfg[it].field);
			}
            if( txn['type'] ) {
                ftype = txn['type'];
            } else {
                ftype = txn['ftype'];
            }
            if(ftype == 'listpicker') {
                form_cfg_gen_DropDown( conid, contain, txn, txn.field );
            }
            else if(ftype == 'textfield') {
                form_cfg_gen_Input( conid, contain, txn, txn.field );
            }
            else if(ftype == 'listswitch' || ftype == 'switch') {
                form_cfg_gen_Switch( conid, contain, txn, txn.field );
            }
            else if(ftype == 'textarea') {
                form_cfg_gen_Textarea( conid, contain, txn, txn.field );
            }
            else if(ftype == 'listproc') {
                form_cfg_gen_ProcessBar( conid, contain, txn, txn.field );
            }
            count ++;
        }
	}
	
	setContainerView();
}

function form_cfg_gen_Form(fid, cfg)
{
	var count = 0;
	var form = $(fid);
	var cfg;
	var txn;
	var contain;
	var ftype;

    form.html('');
	for(var it in cfg)
	{
		txn = cfg[ it ];
		contain = form;
		conid = fid;
		txn.label = __tr_o('cfg_app_hide', cfg[it].label);
		if( txn['type'] ){
			ftype = txn['type'];
		} else {
			ftype = txn['ftype'];
		}

		if(ftype == 'listpicker') {
			form_cfg_gen_DropDown( conid, contain, txn, txn.field );
		}
		else if(ftype == 'textfield') {
			form_cfg_gen_Input( conid, contain, txn, txn.field );
		}
		else if(ftype == 'listswitch' || ftype == 'switch') {
			form_cfg_gen_Switch( conid, contain, txn, txn.field );
		}
		else if(ftype == 'textarea'){
			form_cfg_gen_Textarea( conid, contain, txn, txn.field );
		}
		else if(ftype == 'listproc'){
			form_cfg_gen_ProcessBar( conid, contain, txn, txn.field );
		}
		count ++;
	}
	
	setContainerView();
}
