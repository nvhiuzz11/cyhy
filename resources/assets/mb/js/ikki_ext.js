var skeleton = '<li class="media"><figure></figure><div class="media-body"><h5></h5><p></p><p></p><p></p></div></li>';

/* 初始化 ****************************************************************************/
$(function () {
    // 移动端
    if (/Android|iPhone|iPad|iPod|Windows Phone|webOS|SymbianOS|BlackBerry/i.test(navigator.userAgent)) { }

    // 回车搜索
    $('#section').on('keyup', '#searchKeywords', function (event) {
        if (event.keyCode === 13) {
            conditionSearch();
        }
    });

    var ulogo = sessionStorage.getItem('usr_logo');
    if (ulogo && ulogo.length > 0) {
        $('#head_logo1').css('background-image', "url(" + ulogo + ")");
        // alert(ulogo);
    } else {
        if (location.href.indexOf('qj.zxy268.com') > 0) {
            $('#head_logo1').css('background-image', "url(img/qj_logo.png)");
        } else {
            $('#head_logo1').css('background-image', "url(img/logo.png)");
        }
    }
});

/* Ajax 提交 ****************************************************************************/
(function ($) {
    $.fn.ajaxPost = function (options) {
        var defaults = { // 参数默认值
            ajaxAsync: true,
            ajaxType: 'get', // Gitee Pages 演示只支持 get 请求，正常使用请改回 post 请求
            ajaxData: '',
            urlType: 'static', // Gitee Pages 演示接口为静态 json 文件，正常使用请改回 api 类型
            ajaxUrl: 'json/response.json', // Gitee Pages 模拟返回的 json 文件，正常使用请改回空字符串
            ajaxContentType: 'application/json; charset=UTF-8', // 标准表单提交请使用：application/x-www-form-urlencoded
            finished: noFunc,
            succeed: noFunc,
            failed: noFunc,
            isMsg: false
        },
            opts = $.extend({}, defaults, options),
            urls = '';
        if (opts.ajaxType === 'get') {
            $.ajaxSetup({
                cache: false
            });
        }
        if (opts.urlType === 'api') {
            urls = apiPath + opts.ajaxUrl;
        } else if (opts.urlType === 'static') {
            urls = opts.ajaxUrl;
        }
        $.ajax({
            headers: {
                'Authorization': sessionStorage.getItem('token'),
            },
            async: opts.ajaxAsync,
            type: opts.ajaxType,
            data: JSON.stringify(opts.ajaxData), // 标准表单提交请去除：JSON.stringify
            url: urls,
            contentType: opts.ajaxContentType,
            dataType: 'json',
            success: function (res, status, xhr) {
                if (res.result !== 'denied') {
                    if (opts.urlType === 'api') {
                        sessionStorage.setItem('token', xhr.getResponseHeader('Authorization'));
                    }
                    opts.finished(res);
                    if (res.result === 'y') {
                        opts.succeed(res);
                        if (opts.isMsg && res.msg.length > 0) {
                            alertMsgNoBtn(res.msg, 'success');
                        }
                    } else if (res.result === 'n') {
                        opts.failed(res);
                        if (res.msg.length > 0) {
                            alertMsg(res.msg, 'error');
                        }
                    }
                } else {
                    logout();
                }
            },
            error: function (xhr) {
                errorMsg(xhr);
            }
        });
    };
})(jQuery);

// 带数据流的 Ajax 提交
(function ($) {
    $.fn.ajaxPostBlob = function (options) {
        var defaults = { // 参数默认值
            ajaxAsync: true,
            ajaxType: 'get', // Gitee Pages 演示只支持 get 请求，正常使用请改回 post 请求
            ajaxData: '',
            ajaxUrl: 'json/response.json', // Gitee Pages 模拟返回的 json 文件，正常使用请改回空字符串
            finished: noFunc,
            succeed: noFunc,
            failed: noFunc,
            isMsg: true
        },
            opts = $.extend({}, defaults, options);
        $.ajax({
            headers: {
                'Authorization': sessionStorage.getItem('token'),
            },
            async: opts.ajaxAsync,
            type: opts.ajaxType,
            data: new FormData(opts.ajaxData),
            url: apiPath + opts.ajaxUrl,
            processData: false,
            contentType: false,
            dataType: 'json',
            success: function (res, status, xhr) {
                if (res.result !== 'denied') {
                    sessionStorage.setItem('token', xhr.getResponseHeader('Authorization'));
                    opts.finished(res);
                    if (res.result === 'y') {
                        opts.succeed(res);
                        if (opts.isMsg && res.msg.length > 0) {
                            alertMsgNoBtn(res.msg, 'success');
                        }
                    } else if (res.result === 'n') {
                        opts.failed(res);
                        if (res.msg.length > 0) {
                            alertMsg(res.msg, 'error');
                        }
                    }
                } else {
                    logout();
                }
            },
            error: function (xhr) {
                errorMsg(xhr);
            }
        });
    };
})(jQuery);

function hide_loading(options) {
    if (options.loading) {
        var myWindow = $("#globol_dialog").data('kendoDialog');
        if (myWindow) {
            $('#globol_dialog_loading').hide();
        } else {
            // if(options.loadingid != true && options.loadingid != 1) {
            //     $('#' + options.loadingid + '_loading').hide();
            //     $('#' + options.loadingid + '_loading').remove();
            // } else 
            if (app && app.pop_dlg_id) {
                $('#' + app.pop_dlg_id + '_loading').hide();
                $('#' + app.pop_dlg_id + '_loading').remove();
            } else {
                $('#loading').hide();
            }
        }
    }
}

/* Ajax 请求 ****************************************************************************/
(function ($) {
    $.fn.invoke = function (options) {
		var dt = new Date();
		var uid = sessionStorage.getItem('uid');
        var Opt = {};
        var async = options.sync;
        var tout = options.req_timeout;
        if( !async ){
            async = true;
        }
		if( !options.body )
		{
			options.body = {};
		}
		if(!uid)
		{
			uid = '00000000';
		}
		Opt.sys_head = {};
		Opt.app_head = {};
		Opt.sys_head.code = options.txncode;
		Opt.sys_head.consumer_ssn = uid + new String( dt.getTime() + _seq ++ ).slice(-23+uid.length);
		Opt.sys_head.trans_date = dtformat( dt, 'YMd' );
		Opt.sys_head.trans_time = dtformat( dt, 'his' );
		Opt.sys_head.build_make = getOsInfo().name;
		// Opt.sys_head.distribute = 'tczn_charge';
		Opt.sys_head.build_model = getBrowerInfo();
		Opt.sys_head.build_release = getBrowerVersion();
		Opt.app_head.ssk = sessionStorage.getItem('ssk');
		Opt.app_head.uid = uid;
		Opt.app_head.lang = getLangCode();
		Opt.sys_head.chnl = sessionStorage.getItem('chnl');
        if(!Opt.sys_head.chnl){
            Opt.sys_head.chnl = 'android';
        }
        Opt.body = options.body;
        if (options.loading) {
            var myWindow = $("#globol_dialog").data('kendoDialog');
            if (myWindow) {
                if (!checkELement('#globol_dialog_loading')) {
                    $('#globol_dialog').append('<div class="k-loading-image loading" id="globol_dialog_loading"></div>');
                }
                $('#globol_dialog_loading').show();
            } else {
                // if(options.loading != true && options.loading != 1){
                //     $('#' + options.loadingid).append( '<div class="k-loading-image loading" id="' + options.loadingid + '_loading"></div>' );
                //     $('#' + options.loadingid + '_loading').show();
                // } else 
                if (app && app.pop_dlg_id) {
                    if (checkELement('#' + app.pop_dlg_id)) {
                        if (!checkELement('#' + app.pop_dlg_id + '_loading')) {
                            $('#' + app.pop_dlg_id).append('<div class="k-loading-image loading" id="' + app.pop_dlg_id + '_loading"></div>');
                        }
                        $('#' + app.pop_dlg_id + '_loading').show();
                    } else {
                        app.pop_dlg_id = undefined;
                        $('#loading').show();
                    }
                } else {
                    $('#loading').show();
                }
            }
        }
        if (!tout) {
            timeout = 15000;
        }
        var url = webServer + '/mobiinv/do' + '&req_seq=' + dt.getTime();
        if (options.txncode == '800290') {
            Opt.body.iid = sessionStorage.getItem('iid');
            // debugger;
            // url = '/t3/json/lang_cn.json';
            // type = 'GET';
        }
        if (options.txncode.substr(0, 1) == '3') {
            tout = 8000;
            if (options.txncode.substr(0, 4) == '3034'
                || options.txncode.substr(0, 4) == '3035') {
                tout = 20000;
            }
        }
        $.ajax({
            async: async,
            data: JSON.stringify(Opt),
            url:url,
            dataType: 'json',
            type: "POST",
            timeout: tout,
            success: function (rsp, status, xhr) {
                hide_loading(options);
                if (!rsp.body) {
                    rsp.body = {};
                }
                if (rsp.sys_head) {
                    if (rsp.sys_head.status == 'S'
                        || rsp.sys_head.ret_code == '000000') {
                        if (options.showAlert > 1) {
                            alertMsg(__tr('common.keys.success'), 'info');
                        }
                        if (options.succeed)
                            options.succeed(rsp, rsp.body);
                    } else {
                        if (options.showAlert > 0) {
                            //                            notification.show({ title: rsp.sys_head.ret_msg, message: fmtgmt(dt, "Y-M-d h:i:s") }, 'error');
                            alertMsg(rsp.sys_head.ret_msg, 'error');
                        } else if (options.showAlert < 0) {

                        }
                        if (rsp.sys_head.ret_code == 'SE0003'
                            || rsp.sys_head.ret_code == 'SE0002'
                            || rsp.sys_head.ret_code == '12345678') {
                            logout();
                        }
                        else {
                            if (options.failed) {
                                options.failed(rsp, rsp.body);
                            }
                        }
                    }
                }
            },
            error: function (xhr, status, thrown) {
                hide_loading(options);
                errorMsg(xhr, status);
                if (options.failed) {
                    options.failed(status);
                }
                // alertMsg(thrown, 'error');
                //   var dt = new Date();
                // Command: toastr['error'](thrown + fmtgmt(dt, "Y-M-d h:i:s"), '');
            },
            complete: function (xhr, status) {
                var dt = new Date();
            }
        });
    };
})(jQuery);

function asyncloadjs(id, newJS) {
    var oldjs = null;
    var t = null;
    var oldjs = document.getElementById(id);
    if (oldjs) oldjs.parentNode.removeChild(oldjs);
    var scriptObj = document.createElement("script");
    scriptObj.src = newJS;
    scriptObj.type = "text/javascript";
    scriptObj.id = id;
    document.getElementsByTagName("head")[0].appendChild(scriptObj);
}

function script_loadJS_file(id,file, cb)
{
	if(!app.loadjs){
		app.loadjs = {};
	}
	if( app.loadjs[id] ) {
		if( cb ){
			cb();
		}
		return;
	}

	$.getScript(path + file, function () {
		app.loadjs[id] = 1;
		if( cb ){
			cb();
		}
	});
}

// 空方法
function noFunc() { }

// 报错信息
function errorMsg(xhr) {
    var dt = new Date();
    if (xhr.status === 401) {
        Command: toastr['error']('访问被拒绝！' + fmtgmt(dt, "Y-M-d h:i:s"), '');
        // alertMsg('访问被拒绝！', 'error');
    } else if (xhr.status === 403) {
        Command: toastr['error']('403' + fmtgmt(dt, "Y-M-d h:i:s"), '');
        // router.navigate('/403');
    } else if (xhr.status === 405) {
        Command: toastr['error']('请求方法被禁用！' + fmtgmt(dt, "Y-M-d h:i:s"), '');
        // alertMsg('请求方法被禁用！', 'error');
    } else if (xhr.status === 500) {
        Command: toastr['error']('500' + fmtgmt(dt, "Y-M-d h:i:s"), '');
        // alertMsg('500', 'error');
        // router.navigate('/500');
    } else if (xhr.status === 502) {
        Command: toastr['error']('错误网关！' + fmtgmt(dt, "Y-M-d h:i:s"), '');
        // alertMsg('错误网关！', 'error');
    } else if (xhr.status === 503) {
        Command: toastr['error']('服务不可用！' + fmtgmt(dt, "Y-M-d h:i:s"), '');
        // alertMsg('服务不可用！', 'error');
    } else if (xhr.status === 504) {
        Command: toastr['error']('网关超时！' + fmtgmt(dt, "Y-M-d h:i:s"), '');
        // alertMsg('网关超时！', 'error');
    } else if (xhr.status === 505) {
        Command: toastr['error']('HTTP 版本不受支持！' + fmtgmt(dt, "Y-M-d h:i:s"), '');
        // alertMsg('HTTP 版本不受支持！', 'error');
    } else {
        return;
    }
}

// 提示框
function tipMsg(dom, msg, position) {
    $(dom).kendoTooltip({
        animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
        position: position,
        content: msg
    });
}
function promptMsg(title, placehold, confirmed) {
    title += '　　　　　　　　　　　　　　　　'
    kendo.prompt(title, placehold).then(function (data) {
        if (confirmed) {
            confirmed(data);
        }
    }, function () {
    })
}

// 弹出框
function popMsg(dom, title, msg, position) {
    $(dom).kendoPopover({
        animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
        position: position,
        header: title,
        body: msg
    });
}

// 通知框
function noticeMsg(msg, type, position, time, hided) {
    $('<div class="notice-box"></div>').kendoNotification({
        animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
        position: {
            pinned: false
        },
        show: function (e) {
            var el = e.element.parent(),
                cTop = Math.floor(($(window).height() - el.height()) / 2),
                cLeft = Math.floor(($(window).width() - el.width()) / 2);
            if (position === 'center') {
                el.css({ top: cTop, left: cLeft });
            } else if (position === 'top') {
                el.css({ top: 10, left: cLeft });
            } else if (position === 'left') {
                el.css({ top: cTop, left: 10 });
            } else if (position === 'right') {
                el.css({ top: cTop, right: 10 });
            } else if (position === 'bottom') {
                el.css({ left: cLeft, bottom: 10 });
            } else if (position === 'left top') {
                el.css({ top: 10, left: 10 });
            } else if (position === 'right top') {
                el.css({ top: 10, right: 10 });
            } else if (position === 'left bottom') {
                el.css({ left: 10, bottom: 10 });
            } else if (position === 'right bottom') {
                el.css({ right: 10, bottom: 10 });
            }
        },
        autoHideAfter: time,
        hide: function () {
            if (hided) {
                hided();
            }
        }
    }).data('kendoNotification').showText(msg, type);
}

function checkELement(id) {
    if ($(id).length > 0) {
        return true;
    }
    return false;
}

// 信息类型判断
function checkInfoType(type) {
    if (type === 'success') {
        return '<i class="fas fa-check-circle"></i>';
    } else if (type === 'info') {
        return '<i class="fas fa-info-circle"></i>';
    } else if (type === 'question') {
        return '<i class="fas fa-question-circle"></i>';
    } else if (type === 'warning') {
        return '<i class="fas fa-exclamation-circle"></i>';
    } else if (type === 'error') {
        return '<i class="fas fa-times-circle"></i>';
    } else {
        return '';
    }
}

// 警告框
function alertMsg(msg, type, closed) {
    var alertDialog = $('<div class="dialog-box"></div>').kendoDialog({
        animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
        closable: false,
        maxWidth: '30%',
        maxHeight: '30%',
        minWidth: 320,
        minHeight: 205,
        title: __tr_o("index_hide", "common.keys.info"),
        content: '<dl class="d-flex align-items-center m-0"><dt>' + checkInfoType(type) + '</dt><dd class="m-0">' + msg + '</dd></dl>',
        actions: [
            {
                text: __tr_o("index_hide", "common.keys.ok"),
                primary: true,
                action: function (e) {
                    if (closed) {
                        closed();
                    }
                    alertDialog.close();
                }
            }
        ],
        close: function () {
            alertDialog.destroy();
        }
    }).data('kendoDialog');
    alertDialog.open();
}

// 警告框小按钮
function alertMsgBtn(msg, type, closed) {
    var alertWindow = $('<div class="dialog-box"></div>').kendoWindow({
        actions: [],
        animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
        maxWidth: '30%',
        maxHeight: '30%',
        minWidth: 320,
        minHeight: 205,
        title: __tr_o("index_hide", "common.keys.info"),
        modal: true,
        pinned: true,
        resizable: false,
        close: function () {
            alertWindow.destroy();
        }
    }).data('kendoWindow');
    alertWindow.content('<dl class="d-flex align-items-center m-0"><dt>' + checkInfoType(type) + '</dt><dd class="m-0">' + msg + '</dd></dl>' + '<div class="k-window-buttongroup"><button class="k-button k-button-lg k-primary" type="button">' + __tr_o("index_hide", "common.keys.ok") + '</button></div>').center().open();
    alertWindow.wrapper.find('.k-window-buttongroup .k-button').click(function () {
        if (closed) {
            closed();
        }
        alertWindow.close();
    });
}

// 警告框无按钮
function alertMsgNoBtn(msg, type, closed) {
    var alertDialog = $('<div class="dialog-box"></div>').kendoDialog({
        animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
        maxWidth: '30%',
        maxHeight: '30%',
        minWidth: 320,
        minHeight: 170,
        title: __tr_o("index_hide", "common.keys.info"),
        content: '<dl class="d-flex align-items-center m-0"><dt>' + checkInfoType(type) + '</dt><dd class="m-0">' + msg + '</dd></dl>',
        open: function () {
            setTimeout(function () {
                if (closed) {
                    closed();
                }
                alertDialog.close();
            }, 2000);
        },
        close: function () {
            alertDialog.destroy();
        }
    }).data('kendoDialog');
    alertDialog.open();
}

// 确认框
function confirmMsg(title, msg, type, confirmed) {
    var confirmDialog = $('<div class="dialog-box"></div>').kendoDialog({
        animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
        closable: false,
        maxWidth: '30%',
        maxHeight: '30%',
        minWidth: 320,
        minHeight: 205,
        title: title,
        content: '<dl class="d-flex align-items-center m-0"><dt>' + checkInfoType(type) + '</dt><dd class="m-0">' + msg + '</dd></dl>',
        actions: [
            {
                text: __tr_o("index_hid", 'common.keys.ok'),
                primary: true,
                action: function (e) {
                    confirmed();
                }
            },
            {
                text: __tr_o("index_hid", 'common.keys.cancel'),
                action: function (e) {
                    confirmDialog.close();
                }
            }
        ],
        close: function () {
            confirmDialog.destroy();
        }
    }).data('kendoDialog');
    confirmDialog.open();
}

// 确认框小按钮
function confirmMsgBtn(title, msg, type, confirmed) {
    var confirmWindow = $('<div class="dialog-box"></div>').kendoWindow({
        actions: [],
        animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
        maxWidth: '30%',
        maxHeight: '30%',
        minWidth: 320,
        minHeight: 205,
        title: {
            text: title,
            encoded: false
        },
        modal: true,
        pinned: true,
        resizable: false,
        close: function () {
            confirmWindow.destroy();
        }
    }).data('kendoWindow');
    confirmWindow.content('<dl class="d-flex align-items-center m-0"><dt>' + checkInfoType(type) + '</dt><dd class="m-0">' + msg + '</dd></dl>' + '<div class="k-window-buttongroup"><button class="k-button k-button-lg k-primary" type="button">' + __tr_o("index_hide", "common.keys.ok") + '</button><button class="k-button k-button-lg" type="button">取 消</button></div>').center().open();
    confirmWindow.wrapper.find('.k-window-buttongroup .k-primary').click(function () {
        confirmed();
    });
    confirmWindow.wrapper.find('.k-window-buttongroup .k-button').click(function () {
        confirmWindow.close();
    });
}

// 弹出层
function divWindow(title, width, height, content) {
    var divWindow = $('<div class="window-box"></div>').kendoWindow({
        animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
        title: {
            text: title,
            encoded: false
        },
        width: width,
        height: height,
        modal: true,
        pinned: true,
        resizable: false,
        close: function () {
            divWindow.destroy();
        }
    }).data('kendoWindow');
    divWindow.content(content).center().open();
}

// 弹出页
function iframeWindow(title, width, height, url) {
    var iframeWindow = $('<div class="iframe-box"></div>').kendoWindow({
        actions: ['Pin', 'Refresh', 'Minimize', 'Maximize', 'Close'],
        animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
        title: {
            text: title,
            encoded: false
        },
        width: width,
        height: height,
        modal: true,
        pinned: true,
        iframe: true,
        content: url,
        close: function () {
            iframeWindow.destroy();
        }
    }).data('kendoWindow');
    iframeWindow.center().open();
}

// 大图预览
function showBigPic(url) {
    var picWindow = $('<div class="pic-box"></div>').kendoWindow({
        animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
        title: __tr_o("index_hide", 'common.keys.preview'),
        modal: true,
        pinned: true,
        resizable: false,
        close: function () {
            picWindow.destroy();
        }
    }).data('kendoWindow');
    picWindow.content('<div class="position-absolute w-100 h-100 d-flex justify-content-center align-items-center"><img src="' + url + '" style="max-width: 100%; max-height: 100%;"></div>').center().open().maximize();
}

/* 表单操作 ****************************************************************************/

// 条件搜索
function conditionSearch() {
    if ($('#grid').length > 0) {
        var dataSource = $('#grid').data('kendoGrid').dataSource;
        dataSource.read();
        dataSource.query({
            page: 1,
            pageSize: dataSource.pageSize()
        });
    }
    if ($('#listView').length > 0) {
        var dataSource = $('#listView').data('kendoListView').dataSource;
        dataSource.read();
        dataSource.query({
            page: 1,
            pageSize: dataSource.pageSize()
        });
    }
}

// 数字型范围
function numericRange(rangeStart, rangeEnd, format, decimals, step, min, max) {
    var start = rangeStart.kendoNumericTextBox({
        change: startChange,
        format: format,
        decimals: decimals,
        step: step,
        min: min,
        max: max
    }).data('kendoNumericTextBox'),
        end = rangeEnd.kendoNumericTextBox({
            change: endChange,
            format: format,
            decimals: decimals,
            step: step,
            min: min,
            max: max
        }).data('kendoNumericTextBox');
    start.max(end.value());
    end.min(start.value());
    function startChange() {
        var startNumeric = start.value(),
            endNumeric = end.value();
        if (startNumeric) {
            start.max(max);
            end.min(startNumeric);
        } else if (endNumeric) {
            start.max(endNumeric);
            end.min(min);
        } else {
            start.max(max);
            end.min(min);
        }
    }
    function endChange() {
        var endNumeric = end.value(),
            startNumeric = start.value();
        if (endNumeric) {
            start.max(endNumeric);
            end.min(min);
        } else if (startNumeric) {
            start.max(max);
            end.min(startNumeric);
        } else {
            start.max(max);
            end.min(min);
        }
    }
}

// 日期型范围
function dateRange(rangeStart, rangeEnd, type, days) {
    if (type === 'Year') {
        var start = rangeStart.kendoDatePicker({
            change: startChange,
            start: 'decade',
            depth: 'decade',
            format: 'yyyy',
            footer: '#= kendo.toString(data, "yyyy") #'
        }).data('kendoDatePicker'),
            end = rangeEnd.kendoDatePicker({
                change: endChange,
                start: 'decade',
                depth: 'decade',
                format: 'yyyy',
                footer: '#= kendo.toString(data, "yyyy") #'
            }).data('kendoDatePicker');
    } else if (type === 'Month') {
        var start = rangeStart.kendoDatePicker({
            change: startChange,
            start: 'year',
            depth: 'year',
            format: 'yyyy-MM',
            footer: '#= kendo.toString(data, "yyyy/MM") #'
        }).data('kendoDatePicker'),
            end = rangeEnd.kendoDatePicker({
                change: endChange,
                start: 'year',
                depth: 'year',
                format: 'yyyy-MM',
                footer: '#= kendo.toString(data, "yyyy/MM") #'
            }).data('kendoDatePicker');
    } else if (type === 'Date') {
        var start = rangeStart.kendoDatePicker({
            change: startChange,
            interval: 15,
            format: 'yyyy-MM-dd',
        }).data('kendoDatePicker'),
            end = rangeEnd.kendoDatePicker({
                change: endChange,
                interval: 15,
                format: 'yyyy-MM-dd',
            }).data('kendoDatePicker');
    } else if (type === 'Time') {
        var start = rangeStart.kendoTimePicker({
            change: startChange,
            format: 'HH:mm'
        }).data('kendoTimePicker'),
            end = rangeEnd.kendoTimePicker({
                change: endChange,
                format: 'HH:mm'
            }).data('kendoTimePicker');
    } else if (type === 'DateTime') {
        var start = rangeStart.kendoDateTimePicker({
            change: startChange,
            interval: 15,
            format: 'yyyy-MM-dd HH:mm',
        }).data('kendoDateTimePicker'),
            end = rangeEnd.kendoDateTimePicker({
                change: endChange,
                interval: 15,
                format: 'yyyy-MM-dd HH:mm',
            }).data('kendoDateTimePicker');
    } else {
        var start = rangeStart.kendoDatePicker({
            change: startChange,
            format: 'yyyy-MM-dd'
        }).data('kendoDatePicker'),
            end = rangeEnd.kendoDatePicker({
                change: endChange,
                format: 'yyyy-MM-dd'
            }).data('kendoDatePicker');
    }
    start.max(end.value());
    end.min(start.value());
    function startChange() {
        var startDate = start.value(),
            endDate = end.value();
        if (startDate) {
            startDate = new Date(startDate);
            startDate.setDate(startDate.getDate());
            end.min(startDate);
        } else if (endDate) {
            start.max(new Date(endDate));
            end.min(new Date('1900'));
        } else {
            start.max(new Date('2100'));
            end.min(new Date('1900'));
        }
    }
    function endChange() {
        var endDate = end.value(),
            startDate = start.value();
        if (endDate) {
            endDate = new Date(endDate);
            endDate.setDate(endDate.getDate());
            start.max(endDate);
        } else if (startDate) {
            end.min(new Date(startDate));
            start.max(new Date('2100'));
        } else {
            end.min(new Date('1900'));
            start.max(new Date('2100'));
        }
    }
    if (days > 0) {
        var dt = new Date();
        dt.setHours(23);
        dt.setMinutes(59);
        dt.setSeconds(59);
        end.value(dt);

        var dt2 = new Date(dt.getTime() - days * 60 * 60 * 24 * 1000);
        dt2.setHours(0);
        dt2.setMinutes(0);
        dt2.setSeconds(0);
        start.value(dt2);
    } else if (days < 0) {
        var dt = new Date();
        dt.setHours(23);
        dt.setMinutes(59);
        dt.setSeconds(59);
        start.value(dt);

        var dt2 = new Date(dt.getTime() - days * 60 * 60 * 24 * 1000);
        dt2.setHours(0);
        dt2.setMinutes(0);
        dt2.setSeconds(0);
        end.value(dt2);
    }
    return [start, end];
}
// 日期型范围
function getDateObj(id) {
    var datepicker = $(id).data("kendoDatePicker");
    var value = datepicker.value();
    return new Date(value);
}
function getDateGmt(id, kendo) {
    var datepicker = $(id).data(kendo);
    var value = datepicker.value();
    return Math.round(new Date(value).getTime() / 1000);
}

// 日期输入型范围
function dateInputRange(rangeStart, rangeEnd, type) {
    if (type === 'Year') {
        var start = rangeStart.kendoDateInput({
            change: startChange,
            format: 'yyyy'
        }).data('kendoDateInput'),
            end = rangeEnd.kendoDateInput({
                change: endChange,
                format: 'yyyy'
            }).data('kendoDateInput');
    } else if (type === 'Month') {
        var start = rangeStart.kendoDateInput({
            change: startChange,
            format: 'yyyy-MM'
        }).data('kendoDateInput'),
            end = rangeEnd.kendoDateInput({
                change: endChange,
                format: 'yyyy-MM'
            }).data('kendoDateInput');
    } else if (type === 'Time') {
        var start = rangeStart.kendoDateInput({
            change: startChange,
            format: 'HH:mm:ss'
        }).data('kendoDateInput'),
            end = rangeEnd.kendoDateInput({
                change: endChange,
                format: 'HH:mm:ss'
            }).data('kendoDateInput');
    } else if (type === 'DateTime') {
        var start = rangeStart.kendoDateInput({
            change: startChange,
            format: 'yyyy-MM-dd HH:mm'
        }).data('kendoDateInput'),
            end = rangeEnd.kendoDateInput({
                change: endChange,
                format: 'yyyy-MM-dd HH:mm'
            }).data('kendoDateInput');
    } else {
        var start = rangeStart.kendoDateInput({
            change: startChange,
            format: 'yyyy-MM-dd'
        }).data('kendoDateInput'),
            end = rangeEnd.kendoDateInput({
                change: endChange,
                format: 'yyyy-MM-dd'
            }).data('kendoDateInput');
    }
    start.max(end.value());
    end.min(start.value());
    function startChange() {
        var startDate = start.value(),
            endDate = end.value();
        if (startDate) {
            startDate = new Date(startDate);
            startDate.setDate(startDate.getDate());
            end.min(startDate);
        } else if (endDate) {
            start.max(new Date(endDate));
            end.min(new Date('1900'));
        } else {
            start.max(new Date('2100'));
            end.min(new Date('1900'));
        }
    }
    function endChange() {
        var endDate = end.value(),
            startDate = start.value();
        if (endDate) {
            endDate = new Date(endDate);
            endDate.setDate(endDate.getDate());
            start.max(endDate);
        } else if (startDate) {
            end.min(new Date(startDate));
            start.max(new Date('2100'));
        } else {
            end.min(new Date('1900'));
            start.max(new Date('2100'));
        }
    }
}

// 表单序列化 Json 对象
$.fn.serializeObject = function () {
    'use strict';
    var result = {};
    var extend = function (i, element) {
        var node = result[element.name];
        if ('undefined' !== typeof node && node !== null) {
            if ($.isArray(node)) {
                node.push(element.value);
            } else {
                result[element.name] = [node, element.value];
            }
        } else {
            result[element.name] = element.value;
        }
    };
    $.each(this.serializeArray(), extend);
    return result;
};

/* 数据操作 ****************************************************************************/

// 新增条目
function createItem(options, url, succeed) {
    cudItem(options, options.data, url, succeed);
}

// 删除条目
function destroyItem(options, url, succeed) {
    cudItem(options, $.extend({}, { 'id': options.data.id }, $('.condition').serializeObject()), url, succeed);
}

// 编辑条目
function updateItem(options, url, succeed) {
    cudItem(options, options.data, url, succeed);
}

// 增删改条目
function cudItem(options, data, url, succeed) {
    $('#loading').show();
    $.fn.ajaxPost({
        ajaxData: data,
        ajaxUrl: url,
        finished: function () {
            $('#loading').hide();
        },
        succeed: function (res) {
            options.success(res);
            if ($('#grid').length > 0) {
                refreshGrid();
            }
            if ($('#treeGrid').length > 0) {
                refreshTreeGrid();
            }
            if ($('#listView').length > 0) {
                refreshList();
            }
            if ($('#treeList').length > 0) {
                refreshTreeList();
            }
            if (succeed) {
                succeed(res);
            }
        },
        failed: function (res) {
            options.error(res);
        },
        isMsg: true
    });
}

// 自定义删除
function btnDestroy(e) {
    e.preventDefault();
    confirmMsg('删除确认', '你确定要删除这条数据吗？', 'question', function () {
        if ($('#grid').length > 0) {
            $('#grid').data('kendoGrid').removeRow($(e.target).closest('tr'));
        }
        if ($('#treeGrid').length > 0) {
            $('#treeGrid').data('kendoTreeList').removeRow($(e.target).closest('tr'));
        }
        if ($('#listView').length > 0) {
            $('#listView').data('kendoListView').remove($(e.target).closest('.k-listview-item'));
        }
        if ($('#treeList').length > 0) {
            $('#treeList').data('kendoTreeList').removeRow($(e.target).closest('tr'));
        }
    });
}

// 读取条目
function readItem(options, url, succeed) {
    $.fn.ajaxPost({
        ajaxData: $.extend({}, options.data, $('.condition').serializeObject()),
        ajaxUrl: url,
        succeed: function (res) {
            options.success(res);
            if (succeed) {
                succeed(res);
            }
        },
        failed: function (res) {
            options.error(res);
        }
    });
}

// 读取节点
function readNode(options, url, succeed) {
    $.fn.ajaxPost({
        ajaxUrl: url,
        succeed: function (res) {
            options.success(res);
            if (succeed) {
                succeed(res);
            }
        },
        failed: function (res) {
            options.error(res);
        }
    });
}

// 刷新表格
function refreshGrid() {
    $('#grid').data('kendoGrid').dataSource.read();
}

// 刷新树形表格
function refreshTreeGrid() {
    $('#treeGrid').data('kendoTreeList').dataSource.read();
}

// 刷新树形
function refreshTree() {
    $('#treeView').data('kendoTreeView').dataSource.read();
}

// 刷新列表
function refreshList() {
    $('#listView').data('kendoListView').dataSource.read();
}

// 刷新树形列表
function refreshTreeList() {
    $('#treeList').data('kendoTreeList').dataSource.read();
}


// 批量提交ID
function GridChecked(gid) {
    var ids = [];
    var grid = $(gid);
    if (grid.length > 0) {
        var child = $(gid).children(':input');
        $.each(child, function () {
            if ($(this).prop('checked') || $(this).prop('indeterminate')) {
                var uid = $(this).data('id');
                ids.push($(gid).data('kendoGrid').dataItem($(this).closest('li')).id);
            }
        });
    }
    return ids;
}

function TreeViewChecked(tid) {
    var ids = [];
    if ($(tid).length > 0) {
        $.each($(tid + ' :checkbox'), function () {
            if ($(this).prop('checked') || $(this).prop('indeterminate')) {
                ids.push($(tid).data('kendoTreeView').dataItem($(this).closest('li')).id);
            }
        });
    }
    return ids;
}

function ListViewChecked(lid) {
    var ids = [];
    if ($(lid).length > 0) {
        $.each($(lid + ' .ids'), function () {
            if ($(this).prop('checked')) {
                ids.push($(this).val());
            }
        });
    }
    return ids;
}

// 批量提交ID
function batchSubmitId() {
    var ids = [];
    if ($('#grid').length > 0) {
        ids = $('#grid').data('kendoGrid').selectedKeyNames();
    }
    if ($('#treeView').length > 0) {
        $.each($('#treeView :checkbox'), function () {
            if ($(this).prop('checked') || $(this).prop('indeterminate')) {
                ids.push($('#treeView').data('kendoTreeView').dataItem($(this).closest('li')).id);
            }
        });
    }
    if ($('#listView').length > 0) {
        $.each($('#listView .ids'), function () {
            if ($(this).prop('checked')) {
                ids.push($(this).val());
            }
        });
    }
    if (ids.length > 0) {
        $('#loading').show();
        $.fn.ajaxPost({
            ajaxData: {
                'ids': ids
            },
            ajaxUrl: url,
            finished: function () {
                $('#loading').hide();
            },
            succeed: function (res) {
                if ($('#grid').length > 0) {
                    refreshGrid();
                }
                if ($('#treeView').length > 0) {
                    refreshTree();
                }
                if ($('#listView').length > 0) {
                    refreshList();
                }
                if ($('#treeList').length > 0) {
                    refreshTreeList();
                }
                if (succeed) {
                    succeed(res);
                }
            },
            isMsg: true
        });
    } else {
        alertMsg('请先选择对象！', 'warning');
    }
}

// 批量提交数据
function batchSubmitData(url, succeed) {
    var models = [];
    if ($('#grid').length > 0) {
        $.each($('#grid').data('kendoGrid').selectedKeyNames(), function () {
            models.push($('#grid').data('kendoGrid').dataSource.get(this));
        });
    }
    if ($('#treeView').length > 0) {
        $.each($('#treeView :checkbox'), function () {
            if ($(this).prop('checked') || $(this).prop('indeterminate')) {
                models.push($('#treeView').data('kendoTreeView').dataItem($(this).closest('li')));
            }
        });
    }
    if ($('#listView').length > 0) {
        $.each($('#listView .ids'), function () {
            if ($(this).prop('checked')) {
                models.push($('#listView').data('kendoListView').dataItem($(this).closest('.listItem')));
            }
        });
    }
    if (models.length > 0) {
        $('#loading').show();
        $.fn.ajaxPost({
            ajaxData: {
                'models': models
            },
            ajaxUrl: url,
            finished: function () {
                $('#loading').hide();
            },
            succeed: function (res) {
                if ($('#grid').length > 0) {
                    refreshGrid();
                }
                if ($('#treeView').length > 0) {
                    refreshTree();
                }
                if ($('#listView').length > 0) {
                    refreshList();
                }
                if ($('#treeList').length > 0) {
                    refreshTreeList();
                }
                if (succeed) {
                    succeed(res);
                }
            },
            isMsg: true
        });
    } else {
        alertMsg('请先选择对象！', 'warning');
    }
}

// 按钮详情
function btnDetails(e) {
    e.preventDefault();
    divWindow('详情', '80%', '40%', kendo.template($('#detailsTemplate').html())(this.dataItem($(e.target).closest('tr'))));
}

// 链接详情
function linkDetails(dataItem) {
    $('.k-grid-content').on('click', 'a[data-uid=' + dataItem.uid + ']', function () {
        if ($('body > .k-overlay').length === 0) {
            divWindow('详情', '80%', '40%', kendo.template($('#detailsTemplate').html())(dataItem));
        }
    });
}

// 修改密码
function changePassword() {
    var changePasswordHtml =
        '<form>' +
        '<input name="userId" type="hidden">' +
        '<div class="form-group">' +
        '<div class="input-group">' +
        '<div class="input-group-prepend">' +
        '<span class="input-group-text"><i class="fa fa-key"></i></span>' +
        '</div>' +
        '<input class="form-control" name="oldPassword" type="password" placeholder="' + __tr_o('index_hide', 'usr.info.paswd_old') + '" required data-required-msg="' + __tr_o('index_hide', 'login.required.paswd_old') + '" pattern="[A-Za-z0-9]{6,20}" data-pattern-msg="' + __tr_o('index_hide', 'usr.info.paswd_pattern') + '">' +
        '<span class="k-invalid-msg" data-for="oldPassword"></span>' +
        '</div>' +
        '</div>' +
        '<div class="form-group">' +
        '<div class="input-group">' +
        '<div class="input-group-prepend">' +
        '<span class="input-group-text"><i class="fa fa-key"></i></span>' +
        '</div>' +
        '<input class="form-control" name="newPassword" type="password" placeholder="' + __tr_o('index_hide', 'usr.info.paswd_new') + '" required data-required-msg="' + __tr_o('index_hide', 'login.required.paswd_new') + '" pattern="[A-Za-z0-9]{6,20}" data-pattern-msg="' + __tr_o('index_hide', 'usr.info.paswd_pattern') + '">' +
        '<div class="input-group-append">' +
        '<button class="btn input-group-text" id="showNewPass" type="button"><i class="fa fa-eye-slash"></i></button>' +
        '</div>' +
        '<span class="k-invalid-msg" data-for="newPassword"></span>' +
        '</div>' +
        '<div id="newPassStrength"></div>' +
        '</div>' +
        '<div class="form-group">' +
        '<div class="input-group">' +
        '<div class="input-group-prepend">' +
        '<span class="input-group-text"><i class="fa fa-key"></i></span>' +
        '</div>' +
        '<input class="form-control" name="confirmPassword" type="password" placeholder="' + __tr_o('index_hide', 'usr.info.paswd2') + '" required data-required-msg="' + __tr_o('index_hide', 'login.required.paswd_new2') + '">' +
        '<span class="k-invalid-msg" data-for="confirmPassword"></span>' +
        '</div>' +
        '</div>' +
        '</form>',
        confirmDialog = $('<div class="dialog-box" id="changePasswordBox"></div>').kendoDialog({
            animation: { open: { effects: 'fade:in' }, close: { effects: 'fade:out' } },
            closable: false,
            width: '100%',
            maxWidth: 360,
            title: __tr_o('index_hide', 'usr.paswd.change'),
            content: changePasswordHtml,
            actions: [
                {
                    text: __tr_o('index_hide', 'common.keys.ok'),
                    primary: true,
                    action: function (e) {
                        var validatorChangePass = $('#changePasswordBox form').kendoValidator({
                            rules: {
                                // 区分密码
                                noMatchPassword: function (input) {
                                    if (!input.is('#changePasswordBox input[name="newPassword"]')) {
                                        return true;
                                    }
                                    return (input.val() !== $('#changePasswordBox input[name="oldPassword"]').val());
                                },
                                // 匹配密码
                                matchPassword: function (input) {
                                    if (!input.is('#changePasswordBox input[name="confirmPassword"]')) {
                                        return true;
                                    }
                                    return (input.val() === $('#changePasswordBox input[name="newPassword"]').val());
                                }
                            },
                            messages: {
                                noMatchPassword: __tr_o('index_hide', 'usr.paswd.same'),
                                matchPassword: __tr_o('index_hide', 'usr.paswd.notmatch')
                            }
                        }).data('kendoValidator');
                        if (validatorChangePass.validate()) {
                            var opt = {};
                            opt.uid = sessionStorage.getItem('uid');
                            opt.paswd = sha1($('#changePasswordBox input[name="oldPassword"]').val());
                            opt.new_pwd = sha1($('#changePasswordBox input[name="newPassword"]').val());
                            opt.lname = sessionStorage.getItem('name');
                            opt.mode = '01';

                            $.fn.invoke({
                                txncode: '100022',
                                loading: 1,
                                showAlert: 2,
                                body: opt,
                                succeed: function (rsp, body) {
                                    $('#changePasswordBox').data('kendoDialog').close();
                                },
                                failed: function (res) {
                                }
                            });
                        }
                        return false;
                    }
                },
                {
                    text: __tr_o('index_hide', 'common.keys.cancel'),
                    action: function (e) {
                        confirmDialog.close();
                    }
                }
            ],
            open: function () {
                // 获取用户 ID
                $('#changePasswordBox input[name="userId"]').val(sessionStorage.getItem('userId'));
                // 显示密码
                $('#showNewPass').unbind('click').click(function () {
                    if ($(this).find('.fa-eye-slash').length === 1) {
                        $('#changePasswordBox input[name="oldPassword"], #changePasswordBox input[name="newPassword"], #changePasswordBox input[name="confirmPassword"]').attr('type', 'text');
                        $('#showNewPass i').removeClass('fa-eye-slash').addClass('fa-eye');
                    } else {
                        $('#changePasswordBox input[name="oldPassword"], #changePasswordBox input[name="newPassword"], #changePasswordBox input[name="confirmPassword"]').attr('type', 'password');
                        $('#showNewPass i').removeClass('fa-eye').addClass('fa-eye-slash');
                    }
                });
                // 密码强度
                var newPassProgress = $('#newPassStrength').kendoProgressBar({
                    animation: {
                        duration: 200
                    },
                    min: 5,
                    max: 16,
                    change: function (e) {
                        if (e.value < 6) {
                            this.progressStatus.text(__tr_o('index_hide', 'usr.paswd.level'));
                        } else if (e.value <= 7) {
                            this.progressStatus.text(__tr_o('index_hide', 'usr.paswd.level_0'));
                            this.progressWrapper.removeClass('bg-danger bg-warning bg-success bg-info').addClass('bg-danger');
                        } else if (e.value <= 9) {
                            this.progressStatus.text(__tr_o('index_hide', 'usr.paswd.level_1'));
                            this.progressWrapper.removeClass('bg-danger bg-warning bg-success bg-info').addClass('bg-warning');
                        } else if (e.value <= 12) {
                            this.progressStatus.text(__tr_o('index_hide', 'usr.paswd.level_2'));
                            this.progressWrapper.removeClass('bg-danger bg-warning bg-success bg-info').addClass('bg-success');
                        } else {
                            this.progressStatus.text(__tr_o('index_hide', 'usr.paswd.level_3'));
                            this.progressWrapper.removeClass('bg-danger bg-warning bg-success bg-info').addClass('bg-info');
                        }
                    }
                }).data('kendoProgressBar');
                newPassProgress.progressStatus.text(__tr_o('index_hide', 'usr.paswd.level'));
                $('#changePasswordBox input[name="newPassword"]').keyup(function () {
                    newPassProgress.value(this.value.length);
                });
            },
            close: function () {
                confirmDialog.destroy();
            }
        }).data('kendoDialog');
    confirmDialog.open();
}

function linkTo(dirs, links, name, file) {
    var routePath = webType + '/' + dirs + links;   //  webType + '/views/' + 
    linkToShow(routePath, links, name, 0, file);
}
function onCurUserChange(node) {
	if(app.tabslast) {
        eval_func(app.tabslast + '_selusr', node );
	}
}
function eval_func(func_name, param) {
    str = 'if(typeof ' +func_name + ' === "function")' + func_name + '(param);'
    eval(str);
}

function linkToShow(routePath, routeFile, name, mode, file) {
    // 获取标识数据
    var flag = true;
    var fid;
    var tabName = tget(llang, name);
    if (routePath == undefined || $.trim(routePath).length == 0) { alert($(this).attr('id')); return false; }
    var dt = new Date();

    if (app.last_show == routeFile) {
        if (dt.getTime() - app.last_search < 200) {
            return;
        }
    }
    app.last_search = dt.getTime();
    app.last_show = routeFile;

    if ($(this).attr('atitle')) {
        routeFile = $(this).attr('atitle');
    }

    $('#page-container').append('<div class="tab-cont" id="container_' + file + '" file="' + file + '" name="' + name + '" style="background-color: #FFF;"></div>');
    var laystr = '<div id="htab_cont_' + file + '" class="home-container" name="' + routeFile + '" data-id="' + routePath + '" seamless></div>';

    var layout = new kendo.Layout(laystr, { wrap: false });
    $('#container_' + file).html(layout.render());

    var stab;
    if (app.tabsloaded) {
        var stab = '<span id="htab_tab_' + file + '" class="k-idx" file="' + file + '" llang="' + name + '">' + tabName + '</span><span data-type="remove" class="k-link k-close"><span class="k-icon k-i-x"></span></span>';
    } else {
        app.tabsloaded = file;
        var stab = '<span id="htab_tab_' + file + '" class="k-idx" file="' + file + '" llang="' + name + '">' + tabName + '</span>';
    }

    $('#htab_cont_' + file).html('<ul id="skeleton">' + new Array(6).join(skeleton) + '</ul>');
    $.get(path + routePath + '.html', function (temp) {
        $('#htab_cont_' + file).html('');
        if (routeFile == 'tabs') {
            temp = temp.replace(/tabs_f/g, 'tabs_f' + file)
        }
        $('#template').html(temp);
        layout.showIn('#htab_cont_' + file, new kendo.View(routeFile + 'Temp', { wrap: false }), 'fade');
        $.getScript(path + routePath + '.js', function () {
            $('#inProgress .progress-bar').removeClass('animated').addClass('w-100');
            $('#inProgress').fadeOut();
        });
    }).fail(function () {
        var file = '404';
        $.get('/site/views/404.html', function (temp) {
            $('#template').html(temp);
            layout.showIn('#htab_cont_' + file, new kendo.View(file + 'Temp', { wrap: false }), 'fade');
            $.getScript($('base').attr('type') + '/views/404.js', function () {
                $('#inProgress .progress-bar').removeClass('animated').addClass('w-100');
                $('#inProgress').fadeOut();
            });
        });
    });
}

//全屏
function showFullScreen() {
    var de = document.documentElement;
    if (de.requestFullscreen) {
        de.requestFullscreen();
    } else if (de.mozRequestFullScreen) {
        de.mozRequestFullScreen();
    } else if (de.webkitRequestFullScreen) {
        de.webkitRequestFullScreen();
    } else if (de.msRequestFullscreen) {
        de.msRequestFullscreen();
    } else {
        //alert('当前浏览器不支持全屏！')
    }
}

//取消全屏
 function exitFullScreen() {
    if (document.exitFullscreen) {
        document.exitFullscreen();
    } else if (document.mozCancelFullScreen) {
        document.mozCancelFullScreen();
    } else if (document.webkitExitFullscreen) {
        document.webkitRequestFullScreen()
    }
}

// 导航渲染
function renderNav(data) {
    var arr = [],
        nav = [],
        map = {};
    $.each(data, function (i, item) {
        var obj = {};
        obj.id = item.id;
        obj.name = item.name;
        obj.pId = item.parentId;
        txt = '';
        if (item.icon && item.icon !== '') {
            txt += item.icon;
        } else {
            txt = '<i class="';
            txt += 'fa fa-genderless';
            txt += '"></i>';
        }
        if (item.dot === 1) {
            txt += '<sup></sup>';
        }
        if (item.parentId === '0') {
            txt += '<abbr>';
        }
        txt += '<span llang="' + item.llang + '">' + item.text + '</span>';
        if (item.parentId === '0') {
            txt += '</abbr>';
        }
        obj.text = txt;
        obj.encoded = false;
        if (item.expanded === "1") {
            obj.expanded = false;
        }
        if (item.directory == undefined) {
            item.directory = ''
        };
        if (item.directory !== '' && item.location !== '') {
            if (item.flag == 'L') {
                if (!app.tabsloaded && !app.tabsloaded_it && parseInt(item.id, 16) < 16) {
                    app.tabsloaded_it = item;
                }
                if (!item.location || item.location == 'undefined') {
                    item.location = item.name;
                }
                obj.cssClass = 'links-' + item.location;
                obj.url = 'javascript:linkTo("' + item.directory + '", "' + item.location + '","' + item.llang + '", "' + item.name + '");';
            } else if (item.flag == 'M') {
                if (!item.location || item.location == 'undefined') {
                    item.location = item.name;
                }
                obj.cssClass = 'links-' + item.location;
                obj.url = 'javascript:linkTo("' + item.directory + '", "' + item.location + '","' + item.llang + '", "' + item.name + '");';
            } else {
            }
        }
        arr.push(obj);
    });
    $.each(arr, function (i, item) {
        map[item.id] = item;
    });
    nav = [];
    $.each(arr, function (i, item) {
        var parent = map[item.pId];
        if (parent) {
            (parent['items'] || (parent['items'] = [])).push(item);
        } else {
            if (item.name == 'service') {

            } else {// if(item.name != 'home'
                //&& item.name != 'track' ) {
                nav.push(item);
                // } else {
                // app.topmenu[item.name] = item;
            }
        }
    });
    // if( !app.tabsloaded && nav.length > 0 ) {
    //     eval( nav[0].url );
    // }

    if (!app.tabsloaded && app.tabsloaded_it) {
        var item = app.tabsloaded_it;
        linkHome(item.directory, item.name, item.llang, item.name);
    }

    renderNavDeep(nav, 1);
    return nav;
}

function renderNavDeep(nav, deep) {
    for (var i1 in nav) {
        item = nav[i1];
        item.deep = deep;
        if (item.items) {
            renderNavDeep(item.items, deep + 1);
        }
    }
}

function renderMenuDialog(id, data) {
    var arr = [],
        nav = [],
        map = {};
    $.each(data, function (i, item) {
        var obj = {};
        obj.id = item.id;
        obj.pId = item.parentId;
        obj.name = item.name;
        txt = '';
        if (item.dot === 1) {
            txt += '<sup></sup>';
        }
        if (item.parentId === '0') {
            txt += '<abbr>';
        }
        txt += '<span llang="' + item.llang + '">' + item.text + '</span>';
        if (item.parentId === '0') {
            txt += '</abbr>';
        }
        obj.text = txt;
        obj.encoded = false;
        if (item.expanded === "1") {
            obj.expanded = true;
        }
        if (item.directory && item.directory !== '' && item.location !== '') {
            obj.cssClass = 'links-' + item.location;
            obj.url = 'javascript:linkToDialog("' + id + '", "module/' + item.directory + '", "' + item.location + '","' + item.llang + '");';
        }
        arr.push(obj);
    });
    $.each(arr, function (i, item) {
        map[item.id] = item;
    });
    nav = [];
    $.each(arr, function (i, item) {
        var parent = map[item.pId];
        if (parent) {
            (parent['items'] || (parent['items'] = [])).push(item);
            parent.url = 'javascript:black';
        } else {
            nav.push(item);
        }
    });
    return nav;
}


function renderDialogNav(id, data) {
    var arr = [],
        nav = [],
        map = {};
    $.each(data, function (i, item) {
        var obj = {};
        obj.id = item.id;
        obj.pId = item.parentId;
        obj.name = item.name;
        txt = '';
        if (item.dot === 1) {
            txt += '<sup></sup>';
        }
        if (item.parentId === '0') {
            txt += '<abbr>';
        }
        txt += '<span llang="' + item.llang + '">' + item.text + '</span>';
        if (item.parentId === '0') {
            txt += '</abbr>';
        }
        obj.text = txt;
        obj.encoded = false;
        if (item.expanded === "1") {
            obj.expanded = true;
        }
        if (item.directory && item.directory !== '' && item.location !== '') {
            obj.cssClass = 'links-' + item.location;
            obj.url = 'javascript:linkToDialog("' + id + '", "' + item.directory + '", "' + item.location + '","' + item.llang + '");';
        }
        arr.push(obj);
    });
    $.each(arr, function (i, item) {
        map[item.id] = item;
    });
    nav = [];
    $.each(arr, function (i, item) {
        var parent = map[item.pId];
        if (parent) {
            (parent['items'] || (parent['items'] = [])).push(item);
            parent.url = 'javascript:black';
        } else {
            nav.push(item);
        }
    });
    return nav;
}

function renderMenuNav(id, data) {
    var arr = [],
        nav = [],
        map = {};
    $.each(data, function (i, item) {
        var obj = {};
        obj.id = item.id;
        obj.pId = item.parentId;
        obj.name = item.name;
        txt = '';
        if (item.dot === 1) {
            txt += '<sup></sup>';
        }
        if (item.parentId === '0') {
            txt += '<abbr>';
        }
        txt += '<span llang="' + item.llang + '">' + item.text + '</span>';
        if (item.parentId === '0') {
            txt += '</abbr>';
        }
        obj.text = txt;
        obj.encoded = false;
        if (item.expanded === "1") {
            obj.expanded = true;
        }
        if (item.directory && item.directory !== '' && item.location !== '') {
            obj.cssClass = 'links-' + item.location;
            obj.url = 'javascript:linkToWnd("' + id + '", "' + item.directory + '", "' + item.location + '","' + item.llang + '");';
        }
        arr.push(obj);
    });
    $.each(arr, function (i, item) {
        map[item.id] = item;
    });
    nav = [];
    $.each(arr, function (i, item) {
        var parent = map[item.pId];
        if (parent) {
            (parent['items'] || (parent['items'] = [])).push(item);
            parent.url = 'javascript:black';
        } else {
            nav.push(item);
        }
    });
    return nav;
}

function usrAssignDialog(func) {
    var myWindow = $("#usr_assign_dlg").data('kendoDialog');
    var assign = undefined;
    if (myWindow) {
        myWindow.destroy();
    }
    {
        $('#content-dlg').html('');
        $('#content-dlg').append('<div id="usr_assign_dlg" ><div class="k-space-right search-wrapper w-100"><input class="k-textbox w-90" id="usr_assign_dlg_filter" type="text"/></div><div id="usr_assign_dlg_tree" style="height:200px;margin-top:8px;overflow:auto"></div></div>')

        var w = app.ismobile ? '100%' : '400px';
        $("#usr_assign_dlg").kendoDialog({
            width: w,
            title: __tr_o('index_hide', 'common.keys.sale'),
            closable: true,
            modal: true,
            actions: [
                { text: __tr_o('index_hide', 'common.keys.cancel') },
                {
                    text: __tr_o('index_hide', 'common.keys.ok'),
                    primary: true,
                    action: function () {
                        if (!assign) {
                            alertMsg(__tr_o('index_hide', 'usr.alert.sel_asign_user'))
                            return false;
                        }
                        if (func) {
                            func(assign);
                        }
                    }
                }
            ]
        });

        var opt = {
            vid: '#usr_assign_dlg_tree',
            cbselect: function (node) {
                assign = {};
                assign.asignuid = node.id;
                assign.asigniid = node.iid;
                assign.asignrid = node.rid;
                assign.asignuname = node.uname;
            }
        }
        initGroup(opt);
        group_filter_change("#usr_assign_dlg_filter", '#usr_assign_dlg_tree');
        __trload();
    }
}

function usrAssignSaleDialog(func) {
    var myWindow = $("#usr_assign_dlg").data('kendoDialog');
    var assign = undefined;
    if (myWindow) {
        myWindow.destroy();
    }
    {
        $('#content-dlg').html('');
        $('#content-dlg').append('<div id="usr_assign_dlg" ><div class="k-space-right search-wrapper w-100"><input class="k-textbox w-90" id="usr_assign_dlg_filter" type="text"/></div><div id="usr_assign_dlg_tree" style="height:200px;margin-top:8px;overflow:auto"></div></div>')

        var w = app.ismobile ? '100%' : '400px';
        $("#usr_assign_dlg").kendoDialog({
            width: w,
            title: __tr_o('index_hide', 'common.keys.sale'),
            closable: true,
            modal: true,
            actions: [
                { text: __tr_o('index_hide', 'common.keys.cancel') },
                {
                    text: __tr_o('index_hide', 'common.keys.ok'),
                    primary: true,
                    action: function () {
                        if (!assign) {
                            alertMsg(__tr_o('index_hide', 'usr.alert.sel_asign_user'))
                            return false;
                        }
                        if (func) {
                            func(assign);
                        }
                    }
                }
            ]
        });

        initSaleTree('#usr_assign_dlg_tree', function (node) {
            assign = node;
        });
        usr_filter_change("#usr_assign_dlg_filter", '#usr_assign_dlg_tree');
        __trload();
    }
}

function usrAssignMchDialog(func) {
    var myWindow = $("#usr_assign_dlg").data('kendoDialog');
    var assign = undefined;
    if (myWindow) {
        myWindow.destroy();
    }
    {
        $('#content-dlg').html('');
        $('#content-dlg').append('<div id="usr_assign_dlg" ><div class="k-space-right search-wrapper w-100"><input class="k-textbox w-90" id="usr_assign_dlg_filter" type="text"/></div><div id="usr_assign_dlg_tree" style="height:200px;margin-top:8px;overflow:auto"></div></div>')

        var w = app.ismobile ? '100%' : '400px';
        $("#usr_assign_dlg").kendoDialog({
            width: w,
            title: __tr_o('index_hide', 'common.keys.sale'),
            closable: true,
            modal: true,
            actions: [
                { text: __tr_o('index_hide', 'common.keys.cancel') },
                {
                    text: __tr_o('index_hide', 'common.keys.ok'),
                    primary: true,
                    action: function () {
                        if (!assign) {
                            alertMsg(__tr_o('index_hide', 'usr.alert.sel_asign_user'))
                            return false;
                        }
                        if (func) {
                            func(assign);
                        }
                    }
                }
            ]
        });

        initMchTree('#usr_assign_dlg_tree', function (node) {
            assign = node;
        });
        usr_filter_change("#usr_assign_dlg_filter", '#usr_assign_dlg_tree');
        __trload();
    }
}

function groupAssignDialog(func) {
    var myWindow = $("#grp_assign_dlg").data('kendoDialog');
    app.assigngrp = undefined;
    if (myWindow) {
        myWindow.destroy();
    }
    {
        $('#content-dlg').html('');
        $('#content-dlg').append('<div id="grp_assign_dlg" ><div class="k-space-right search-wrapper w-100"><input class="k-textbox w-90" id="grp_assign_dlg_filter" type="text"/></div><div id="grp_assign_dlg_tree" style="height:200px;margin-top:8px;overflow:auto"></div></div>')

        var w = app.ismobile ? '100%' : '300px';
        $("#grp_assign_dlg").kendoDialog({
            width: w,
            title: __tr_o('index_hide', 'common.keys.sale'),
            closable: true,
            modal: true,
            actions: [
                { text: __tr_o('index_hide', 'common.keys.cancel') },
                {
                    text: __tr_o('index_hide', 'common.keys.ok'),
                    primary: true,
                    action: function () {
                        if (!app.assigngrp) {
                            alertMsg(__tr_o('index_hide', 'usr.alert.sel_asign_user'))
                            return false;
                        }
                        if (func) {
                            func(app.assigngrp);
                        }
                    }
                }
            ]
        });
        var tid = '#grp_assign_dlg_tree';
        $(tid).html('');
        $(tid).kendoTreeView({
            select: function (e) {
                var treeview = $(tid).data("kendoTreeView");
                var node = treeview.dataSource.getByUid(e.node.dataset.uid);
                app.assigngrp = node;
            }
        });

        var opt = {
            uid: app.CurUserID,
            iid: app.CurInstID,
            rid: app.CurRootID,
            getdef: 0
        };
        lapi.OnCommand(opt, '201041', true, 0, function (Data, body) {
            if (body.rows) {
                var data = [];
                var rows = {};
                for (i in body.rows) {
                    item = body.rows[i];
                    if (item._parentId) {
                        item.parent = item._parentId;
                    }
                    if (!item.grp_id) {
                        item.grp_id = item.id;
                    }
                    if (!item.text) {
                        item.text = item.grp_name;
                    }
                    if (item.parent == '#') {
                        item.parent = '0';
                    }
                    if (item.text == 'default') {
                        item.text = __tr_o('index_hide', 'device.group.default');
                    }
                    rows[item.grp_id] = item;
                }
                for (i in body.rows) {
                    item = body.rows[i];
                    if (item.parent == '0') {
                    } else {
                        if (!rows[item.parent].items) {
                            rows[item.parent].items = [];
                        }
                        if (!item.id) {
                            item.id = item.tid;
                        }
                        rows[item.parent].items.push(item);
                    }
                }
                for (i in body.rows) {
                    item = body.rows[i];
                    if (item.parent == '0') {
                        data.push(rows[item.grp_id]);
                    }
                }
                var treeview = $('#grp_assign_dlg_tree').data("kendoTreeView");
                var inlineDefault = new kendo.data.HierarchicalDataSource({
                    data: data
                });

                treeview.setDataSource(inlineDefault);
                treeview.expand(".k-item");
            }
        });
        __trload();
    }
}
function chgDevTypeDialog(func) {
    var myWindow = $("#chg_dev_type_dlg").data('kendoDialog');
    var assign = undefined;
    if (myWindow) {
        myWindow.destroy();
    }
    {
        $('#content-dlg').html('');
        $('#content-dlg').append('<div id="chg_dev_type_dlg" ><div class="k-space-right search-wrapper w-100"><input class="k-textbox w-90" id="chg_dev_type_dlg_filter" type="text"/></div><div id="chg_dev_type_dlg_tree" style="height:200px;margin-top:8px;overflow:auto"></div></div>')

        var w = app.ismobile ? '100%' : '300px';
        $("#chg_dev_type_dlg").kendoDialog({
            width: w,
            title: __tr_o('index_hide', 'device.info.setdtype'),
            closable: true,
            modal: true,
            actions: [
                { text: __tr_o('index_hide', 'common.keys.cancel') },
                {
                    text: __tr_o('index_hide', 'common.keys.ok'),
                    primary: true,
                    action: function () {
                        if (!assign) {
                            alertMsg(__tr_o('index_hide', 'usr.alert.sel_asign_user'))
                            return false;
                        }
                        if (func) {
                            func(assign);
                        }
                    }
                }
            ]
        });

        var tid = '#chg_dev_type_dlg_tree';
        $(tid).html('');
        $(tid).kendoTreeView({
            dataTextField: 'prod_name',
            select: function (e) {
                var treeview = $(tid).data("kendoTreeView");
                var node = treeview.dataSource.getByUid(e.node.dataset.uid);

                assign = node;
            }
        });
        usr_filter_change("#chg_dev_type_dlg_filter", '#chg_dev_type_dlg_tree');

        lapi.getProdList({ 'pfproduct': 1, iid: app.CurInstID }, true, false, function (Data, body) {
            var grid = $('#dev_list_dtype').data("kendoGrid");
            if (body.rows) {
                body.data = body.rows;
                body.rows = body.rows;
                body.total = body.rows.length;

                var treeview = $(tid).data("kendoTreeView");
                var inlineDefault = new kendo.data.HierarchicalDataSource({
                    data: body.rows
                });
                if (treeview) {
                    treeview.setDataSource(inlineDefault);
                    // var dataItem = treeview.dataItem(".k-item:first");
                    // treeview.expand(".k-item");
                }
            }
        });

        __trload();
    }
}

function showDialog(func, file, cb) {
    try {
        if (typeof eval(func) === "function") {
            func(function (opt) {

            });
        } else {
            $.getScript(path + file + '.js', function () {
            });
        }
    } catch (e) {
        $.getScript(path + file + '.js', function () {
        });
    }
}
function popCommonDialog(routePath, routeFile, name, w, h) {
    var myWindow = $("#globol_dialog").data('kendoDialog');
    var assign = undefined;
    if (myWindow) {
        myWindow.destroy();
    }
    $('#content-dlg').html('');
    $('#content-dlg').append('<div id="globol_dialog" style="overflow: hidden;" ></div>');

    if (!w) {
        w = app.ismobile ? '100%' : '600px';
    }
    if (!h) {
        h = app.conheight * 0.8 + 'px';
    } else if (h > app.conheight) {
        h = app.conheight;
    }

    app.global_dialog_commit = undefined;
    app.global_dialog = $("#globol_dialog").kendoDialog({
        width: w,
        height: h,
        title: name,
        closable: true,
        modal: true,
        content: "<div id='globol-dialog-context'></div>",
        actions: [
            { text: __tr_o('index_hide', 'common.keys.cancel') },
            {
                text: __tr_o('index_hide', 'common.keys.ok'),
                primary: true,
                action: function () {
                    if (app.global_dialog_commit) {
                        if (app.global_dialog_commit()) {
                            return false;
                        }
                    }
                    return false;
                }
            }
        ],
        close: function () {
        }
    });
    app.global_dialog = $("#globol_dialog").data('kendoDialog');

    linkToWnd('globol-dialog-context', routePath, routeFile);
}

function setDlgId(id, w, h) {
    app.pop_dlg_id = id;
    if (id) {
        app.dlgheight = h - 45;
        app.dlgwidth = w;
    } else {
        app.dlgheight = undefined;
        app.dlgwidth = undefined;
    }
}
function devinfoDialog(tid, tname) {
    var myWindow = $("#device_info_dlg").data('kendoDialog');
    var assign = undefined;
    if (myWindow) {
        myWindow.destroy();
    }
    ufapp.tid = tid;
    var title = tid;
    if (tname) {
        title += '-' + tname;
    }
    {
        $('#content-dlg').html('');
        $('#content-dlg').append('<div id="device_info_dlg" style="overflow:hidden" ><div class="card-header w-100" id="device_info_dlg_menu"></div><div class="top-container" adj="33" id="device_info_dlg_view" style="margin:0px;overflow-x:hidden;overflow-y:auto"></div></div>')

        var w = app.ismobile ? '100%' : app.conwidth * 0.8;
        var h = app.ismobile ? $(window).height() : app.conheight;
        if (!app.ismobile) {
            if (w > 800) {
                w = 800;
            }
            // if( h > 600 ){
            //     h = 600;
            // }
        }
        setDlgId("device_info_dlg", w, h);
        $("#device_info_dlg").kendoDialog({
            width: w,
            height: h,
            title: __tr_o('index_hide', 'menu.device.devmng') + title,
            closable: true,
            modal: true,
            close: function () {
                setDlgId(undefined);
            }
        });
        setContainerView();
    }
    $.fn.invoke({
        txncode: '800202',
        loading: 1,
        showAlert: 1,
        body: { chnl: 'web', node: 'submenu', path: 'device', deep: -1 },
        succeed: function (rsp, body) {
            var menu = [];
            if (!body.data) {
                body.data = [];
            }
            for (var it in body.data) {
                var item = body.data[it];
                if (item.llang) {
                    item.text = __tr2(item.llang, item.name);
                }

                item.encoded = false;
            }
            var data = renderMenuDialog('device_info_dlg_view', body.data);
            for (var it in data) {
                if (data[it].name == "devtop") {
                    if (data[it].items) {
                        for (var ij in data[it].items) {
                            menu.push(data[it].items[ij]);
                        }
                    }
                } else {
                    menu.push(data[it]);
                }
                // if(data[it].items){
                // 	data[it].child = data[it].items;
                // 	data[it].items = undefined;
                // 	data[it].url = 'javascript:alert("aa")';
                // }
            }
            app.global_dlg_menu = menu;
            $('#device_info_dlg_menu').kendoMenu({
                dataSource: menu,
                closeOnClick: true
            });
            if (menu.length > 0 && menu[0].url) {
                eval(menu[0].url);
            }
        },
        failed: function (res) {
        }
    });
}

function usrinfoDialog(uid, lname, uname, path, iid) {
    var mydialog = $("#usr_info_dlg").data('kendoDialog');
    var assign = undefined;
    if (mydialog) {
        mydialog.destroy();
    }
    ufapp.uid = uid;
    ufapp.iid = iid;
    var title = '';
    if (!uname) {
        uname = '';
    }
    if (lname)
        title += '-' + lname + '-' + uname;
    {
        $('#content-dlg').html('');
        $('#content-dlg').append('<div id="usr_info_dlg" style="overflow:hidden" ><div class="card-header w-100" id="usr_info_dlg_menu"></div><div class="top-container" adj="33" id="usr_info_dlg_view" style="margin:0px;overflow-x:hidden;overflow-y:auto"></div></div>')

        var w = app.ismobile ? '100%' : app.conwidth * 0.8;
        var h = app.ismobile ? $(window).height() : app.conheight;
        if (!app.ismobile) {
            if (w > 800) {
                w = 800;
            }
            // if( h > 500 ){
            //     h = 500;
            // }
        }
        setDlgId("usr_info_dlg", w, h);
        $("#usr_info_dlg").kendoDialog({
            width: w,
            height: h,
            title: __tr_o('index_hide', 'menu.usr.mng_usr') + title,
            closable: true,
            modal: true,
            close: function () {
                setDlgId(undefined);
            }
        });
        setContainerView();
    }
    if (!path) {
        path = 'usr';
    }
    $.fn.invoke({
        txncode: '800202',
        loading: 1,
        showAlert: 1,
        body: { chnl: 'web', node: 'submenu', path: path, deep: -1 },
        succeed: function (rsp, body) {
            var menu = [];
            if (!body.data) {
                body.data = [];
            }
            for (var it in body.data) {
                var item = body.data[it];
                if (item.llang) {
                    item.text = __tr2(item.llang, item.name);
                }
                item.encoded = false;
            }
            var data = renderMenuDialog('usr_info_dlg_view', body.data);
            for (var it in data) {
                if (data[it].name == "usrtop") {
                    if (data[it].items) {
                        for (var ij in data[it].items) {
                            menu.push(data[it].items[ij]);
                        }
                    }
                } else {
                    menu.push(data[it]);
                }
                // if(data[it].items){
                // 	data[it].child = data[it].items;
                // 	data[it].items = undefined;
                // 	data[it].url = 'javascript:alert("aa")';
                // }
            }
            $('#usr_info_dlg_menu').kendoMenu({
                dataSource: menu,
                closeOnClick: true
            });
            if (menu.length > 0 && menu[0].url) {
                eval(menu[0].url);
            }
        },
        failed: function (res) {
        }
    });
}

function usrMngDialog(roleid, uid, lname, uname, path) {
    var mydialog = $("#usr_info_dlg").data('kendoDialog');
    if (mydialog) {
        mydialog.destroy();
    }
    if (!roleid && !uid) {
        roleid = app.roleid;
        uid = app.CurUserID;
        uname = app.CurUser
    }
    ufapp.uid = uid;
    var title = '';
    if (!uname) {
        uname = '';
    }
    if (lname)
        title += '-' + lname + '-' + uname;
    {
        $('#content-dlg').html('');
        $('#content-dlg').append('<div id="usr_info_dlg" style="overflow:hidden" ><div class="card-header w-100" id="usr_info_dlg_menu"></div><div class="top-container" adj="33" id="usr_info_dlg_view" style="margin:0px;overflow-x:hidden;overflow-y:auto"></div></div>')

        var w = app.ismobile ? '100%' : app.conwidth * 0.8;
        var h = app.ismobile ? $(window).height() : app.conheight;
        if (!app.ismobile) {
            if (w > 800) {
                w = 800;
            }
            // if( h > 500 ){
            //     h = 500;
            // }
        }
        setDlgId("usr_info_dlg", w, h);
        $("#usr_info_dlg").kendoDialog({
            width: w,
            height: h,
            title: __tr_o('index_hide', 'menu.usr.mng_usr') + title,
            closable: true,
            modal: true,
            close: function () {
                setDlgId(undefined);
            }
        });
        setContainerView();
    }
    if (!path) {
        path = 'usr_mng';
    }
    $.fn.invoke({
        txncode: '800203',
        loading: 1,
        showAlert: 1,
        body: { chnl: 'web', node: 'submenu', path: path, deep: -1, roleid: roleid },
        succeed: function (rsp, body) {
            var menu = [];
            if (!body.data) {
                body.data = [];
            }
            for (var it in body.data) {
                var item = body.data[it];
                if (item.llang) {
                    item.text = __tr2(item.llang, item.name);
                }
                item.encoded = false;
            }
            var data = renderMenuDialog('usr_info_dlg_view', body.data);
            for (var it in data) {
                if (data[it].name == "usrtop") {
                    if (data[it].items) {
                        for (var ij in data[it].items) {
                            menu.push(data[it].items[ij]);
                        }
                    }
                } else {
                    menu.push(data[it]);
                }
                // if(data[it].items){
                // 	data[it].child = data[it].items;
                // 	data[it].items = undefined;
                // 	data[it].url = 'javascript:alert("aa")';
                // }
            }
            $('#usr_info_dlg_menu').kendoMenu({
                dataSource: menu,
                closeOnClick: true
            });
            if (menu.length > 0 && menu[0].url) {
                eval(menu[0].url);
            }
        },
        failed: function (res) {
        }
    });
}

function showUsrInfo(id, name, tp) {
    var mydialog = $("#usr_info_dlg").data('kendoDialog');
    if (mydialog) {
        mydialog.destroy();
    }
    ufapp.infuid = id;
    ufapp.inftp = tp;
    var title = name;

    $('#content-dlg').html('');
    $('#content-dlg').append('<div id="usr_info_dlg" style="overflow:auto" ></div>')

    var w = app.ismobile ? '100%' : app.conwidth * 0.8;
    var h = app.ismobile ? $(window).height() : app.conheight;
    if (!app.ismobile) {
        if (w > 800) {
            w = 800;
        }
    }

    setDlgId("usr_info_dlg", w, h);
    $("#usr_info_dlg").kendoDialog({
        width: w,
        height: h,
        title: title,
        closable: true,
        modal: true,
        close: function () {
            setDlgId(undefined);
        }
    });
    setContainerView();
    page_load_async('#usr_info_dlg', 'usr/mng/', 'mng_info');
}

function instAlertDialog(iid, iname, grp_id) {
    var did = "inst_alert_dlg";
    var myWindow = $('#' + did).data('kendoWindow');
    var title = iname;
    var assign = undefined;
    if (myWindow) {
        myWindow.destroy();
    }

    {
        var w = app.ismobile ? '100%' : (app.conwidth * 0.7) + 'px';
        var info = {
            actions: ["Close"],
            resizable: true,
            draggable: true,
            position: {
                top: '15px',
                left: app.ismobile ? '0%' : '15%'
            },
            width: w,
            height: (app.conheight) + 'px',
            title: title,
            closable: true,
            modal: false,
            close: function (e) {
                // app.container_home = null;
            },
            restore: function (e) {
                setContainerView();
            },
            resize: function (e) {
                setContainerView();
            },
            maximize: function (e) {
                setContainerView();
            },
            open: function (e) {
                // app.container_home = '#home_gis_detlwnd';
                page_load_async('#' + did, 'report/rptabe/', 'rpt_dev_alert');
                setContainerView();
            }
        };
        $('#page-container').append('<div class="pop_dlg" id="' + did + '" ></div>')
        $("#" + did).kendoWindow(info);
    }
}


// function that gathers IDs of checked nodes
function treeCheckedNodeIds(nodes, checkedNodes) {
    for (var i = 0; i < nodes.length; i++) {
        if (nodes[i].checked) {
            if (nodes[i].id) {
                checkedNodes.push(nodes[i].id);
            } else if (nodes[i].tid) {
                checkedNodes.push(nodes[i].tid);
            } else {
                checkedNodes.push(nodes[i].text);
            }
        }

        if (nodes[i].hasChildren) {
            treeCheckedNodeIds(nodes[i].children.view(), checkedNodes);
        }
    }
}

function flex2kendoTreeView(data, name, id, pid, expanded) {
    var arr = [],
        nav = [],
        map = {};
    $.each(data, function (i, item) {
        var obj = {};
        obj.id = item[id];
        obj.pId = item[pid];
        obj.name = item[name];
        obj.text = item[name];
        obj.encoded = false;
        if (item.expanded === "1" || expanded) {
            obj.expanded = true;
        }
        arr.push(obj);
    });
    $.each(arr, function (i, item) {
        map[item.id] = item;
    });
    nav = [];
    $.each(arr, function (i, item) {
        var parent = map[item.pId];
        if (parent) {
            (parent['items'] || (parent['items'] = [])).push(item);
        } else {
            nav.push(item);
        }
    });
    return nav;
}

function convert2kendoTreeView(obj) {
    var sel = true;
    for (var it in obj) {
        if (obj[it]['children']) {
            obj[it].state = { opened: true };
            obj[it].items = obj[it]['children'];
            obj[it]['children'] = undefined;
            convert2kendoTreeView(obj[it]['items']);
        } else {
            obj[it].state = { opened: false };
        }
        obj[it].text = obj[it].name;
        obj[it].state.selected = sel;
        sel = false;
    }

    return obj;
}
function convert2kendoTreeView2(obj, roles, pid) {
    var sel = false;
    for (var it in obj) {
        obj[it].text = '';
        if (obj[it].icon) {
            obj[it].text += obj[it].icon;
            obj[it].icon = '';
        }
        obj[it].text += __tr2(obj[it].llang, obj[it].name);
        if (obj[it].id) {
            obj[it].text += '(' + obj[it].id + ')';
        }
        if (!pid) {
            if (obj[it].parentId != '0') {
                obj[it].parent = obj[it].parentId;
            } else {
                obj[it].parent = '#';
            }
        } else {
            obj[it].parent = pid;
        }
        role_grp_roles[obj[it].id] = obj[it];

        sel = false;
        if (obj[it].items) {
            // obj[it].children = obj[it].items;
            // obj[it].items = undefined;
            convert2kendoTreeView2(obj[it].items, roles, obj[it].id);
        } else {
            if (roles.sel[obj[it].id]) {
                roles.roles.push(obj[it].id);
                sel = true;
                obj[it].checked = true;
            }
        }
        obj[it].state = { opened: true, checked: sel };
        // if( obj[it].flag != 'NA') {
        // 	obj[it].text += '<span class="pull-right">';
        // 	if(obj[it].txncode) {
        // 		var ar = obj[it].txncode.split(',');
        // 		for( var idx in ar ){
        // 			obj[it].text += '<button class="k-button txncode" id="' + ar[idx] +'" rid="' + obj[it].id +'" onclick="role_grp_click(this)">' + __trcmd(ar[idx]) + '</button>';
        // 		}
        // 	}
        // 	obj[it].text += '</span>';
        // }
    }

    return obj;
}

function getTreeViewSelectedIds(id) {
    var parentIds = [];
    var tree = $(id).data("kendoTreeView");
    for (i = 0; i < tree.items().length; i++) {
        var checkbox = $(tree.items()[i]).find(":checkbox");
        var isChecked = checkbox[0].checked || checkbox[0].indeterminate;
        if (isChecked) {
            var id = tree.dataItem($(tree.items()[i])).id;
            parentIds.push(id);
        }
    }
    return parentIds;
}

function rowStyle(row, index) {
    if (index % 2 > 0) {
        return {
            classes: ''
        };
    } else {
        return { classes: 'k-alt' };
    }
}
function tableDetailFormatter(defs, row) {
    var html = [];
    var val;
    $.each(defs, function (key, item) {
        if ((app.ismobile && item.showlevel > 0) || (item.showlevel > 1)) {
            var context;
            if (item.formatter) {
                val = item.formatter(row[item.field], row);
            } else {
                val = row[item.field];
            }
            if (item.showlevel > 0 && val && val != '-') {
                context = '<b>' + item.title + ':</b> ' + val + '<br/>';
                html.push(context);
            }
        }
    });
    return html.join('');
}
function tableColumns(defs, opt) {
    var columns = [{
        showlevel:0,
        template : function (row) {
            var val = '<table>';
            for (var i in defs) {
                if (defs[i].showlevel == 0) {
                    val += '<tr><td class="w-30">' + defs[i].title + "</td><td>";
                    if (defs[i].formatter) {
                        val += defs[i].formatter(row);
                    } else {
                        val += row[defs[i].field] ? row[defs[i].field] : '';
                    }
                    val += '</td></tr>'
                }
            }
            val += "</table>"
            return val;
        }
    }];
    if (opt) {
        opt.columns = columns
    }
    return columns;
}
// function gridSelectIds(gid){
//     var ids=[];
//     ids = $(gid).data('kendoGrid').selectedKeyNames();
//     return ids;
// }
function gridSelectData(gid) {
    var models = [];
    var grid = $(gid).data('kendoGrid');
    var sels = grid._selids;
    for (var it in sels) {
        if (sels[it]) {
            models.push(sels[it]);
        }
    }
    return models;
}

function gridInitCheck(name) {
    // 全选
    $(name + '_root .selectAll').click(function () {
        if ($(this).prop('checked')) {
            //$(name).data('kendoGrid').select($('.k-grid-content').find('tr'));
            $(name + '_root').find('.ids').prop('checked', true);
            $(this).prop('checked', true);
            var ggrid = $(name).data('kendoGrid');
            var ds = ggrid.dataSource;
            var data = ds.data();
            ggrid._selids = [];
            for (i = 0; i < data.length; i++) {
                ggrid._selids[data[i].uid] = data[i];
            }

        } else {
            $(name + '_root').find('.ids').prop('checked', false);
            $(this).prop('checked', false);
            $(name).data('kendoGrid').clearSelection();
            $(name).data('kendoGrid')._selids = {};
        }
    });
    // 单选
    $(name + '_root .k-grid-content').on('click', '.ids', function () {
        gridSelectHalf(name);
        var ggrid = $(name).data('kendoGrid');
        var ds = ggrid.dataSource;
        var val = $(this).val();
        var item = ds.getByUid(val);
        if (item) {
            if ($(this).prop('checked')) {
                ggrid._selids[val] = item;
            } else {
                $(this).parents('tr').removeClass('k-state-selected').removeAttr('aria-selected');
                ggrid._selids[val] = undefined;
            }
        }
    });
}

function grid_column_select(gid, defs) {
    var html = '<div id="grid_column_dlg_context" class="w-100 row no-gutters form-group">';
    var checked = '';
    for (var it in defs) {
        if (defs[it].field && defs[it].field != 'idx' && defs[it].field != 'check' && defs[it].field != '') {
            if (defs[it].showlevel <= 1) {
                checked = 'checked';
            }
            html += '<label class="k-checkbox-label w-50"><input class="k-checkbox" name="' + defs[it].field + '" type="checkbox"' + checked + '>' + defs[it].title + '</label>'
        }
    }
    html += '</div>';
    $('#content-dlg').html('');
    $('#content-dlg').append('<div id="grid_column_dlg" >' + html + '</div>')

    var w = app.ismobile ? '100%' : '500px';
    var divDialog = $("#grid_column_dlg").kendoDialog({
        width: w,
        title: '表格显示列',    //  <i class="k-icon k-i-columns"></i>
        closable: true,
        modal: true,
        minWidth: 320,
        minHeight: 160,
        actions: [
            { text: __tr_o('index_hide', 'common.keys.cancel') },
            {
                text: __tr_o('index_hide', 'common.keys.ok'),
                primary: true,
                action: function () {
                }
            }
        ],
        close: function () {
            divDialog.destroy();
        }
    }).data('kendoDialog');
}

// 半选
function gridSelectHalf(name) {
    if ($(name).find('.ids:checked').length < $(name).find('.ids').length && $(name).find('.ids:checked').length > 0) {
        $(name + '_root .selectAll').prop('checked', false).prop('indeterminate', true);
    } else if ($(name).find('.ids:checked').length === $(name).find('.ids').length) {
        $(name + '_root .selectAll').prop('indeterminate', false).prop('checked', true);
    } else {
        $(name + '_root .selectAll').prop('indeterminate', false).prop('checked', false);
    }
}

function initTable(name, defs, tb, onpchange, opt, tbcb) {
    var page_size;
    var gopt = {};
    var goptds = {};
    var ggrid;
    if (!opt) {
        opt = {};
    }
    if (!opt.height) {
        opt.height = app.conheight;
    }
    if (!opt.page_size) {
        page_size = 30;
    } else if (opt.page_size >= 1000) {
        opt.sidePagination = false;
    } else {
        page_size = opt.page_size;
    }
    if (opt.page_size == undefined) {
        opt.page_size = 30;
    }
    goptds = {
        batch: true,
        pageSize: opt.page_size,
        serverPaging: true,
        transport: {
            read: function (options) {
                var ggrid = $(name).data('kendoGrid');
                var ds = ggrid.dataSource;
                if (opt.checkbox) {
                    $(name + '_root .selectAll').find('.ids').prop('checked', false);
                    ggrid._selids = [];
                }
                if (options.data && options.data.cond_qry) {
                } else {
                    onpchange(options.data);
                }
                if (options.data.skip_query) {
                    options.success({ total: 0, data: [] });
                } else {
                    if (!options.data.pageSize || options.data.pageSize < 10) {
                        options.data.page_size = 30;
                    } else {
                        options.data.page_size = options.data.pageSize;
                    }
                    if (options.data.page) {
                        if (options.data.page <= 1) {
                            options.data.page_numer = 0;
                        } else {
                            options.data.page_numer = options.data.page - 1;
                        }
                    }
                    if (!options.data.page_numer) {
                        options.data.page_numer = 0;
                    }
                    options.data.page = undefined;
                    options.data.take = undefined;
                    options.data.skip = undefined;
                    options.data.pageSize = undefined;
                    if (options.data.page_numer == 0) {
                        options.data.get_total = 1;
                    } else {
                        options.data.get_total = 1;
                        options.data.total = ds.total();
                    }
                    if (options.data.skip_suffix) {
                    } else if (options.data.has_suffix) {
                        if (options.data.page_numer == 0) {
                            options.data.suffix = '00';
                        } else if (options.data.page_numer > opt.page_numer) {  //  next
                            var data = ds.data();
                            options.data.suffix = '02';
                            options.data.total = ds.total();
                            if (data.length > 0) {
                                for (var it in opt.qry_keys) {
                                    if (data[data.length - 1][it]) {
                                        options.data[opt.qry_keys[it]] = data[data.length - 1][it];
                                    }
                                }
                            }
                            options.data.page_numer = 0;
                        } else if (options.data.page_numer < opt.page_numer) {  //  prev
                            var data = ds.data();
                            options.data.suffix = '01';
                            options.data.total = ds.total();
                            if (data.length > 0) {
                                for (var it in opt.qry_keys) {
                                    if (data[0][it]) {
                                        options.data[opt.qry_keys[it]] = data[0][it];
                                    }
                                }
                            }
                            options.data.page_numer = 0;
                        } else {
                            var data = ds.data();
                            options.data.suffix = '03';
                            options.data.total = ds.total();
                            if (data.length > 0) {
                                for (var it in opt.qry_keys) {
                                    if (data[0][it]) {
                                        options.data[opt.qry_keys[it]] = data[0][it];
                                    }
                                }
                            }
                            options.data.page_numer = 0;
                        }
                    } else {
                        options.data.suffix = '00';
                    }
                    opt.page_numer = options.data.page_numer;
                    var txncode = options.data.txncode;
                    options.data.txncode = undefined;
                    $.fn.invoke({
                        txncode: txncode,
                        loading: 0,
                        showAlert: 0,
                        body: options.data,
                        succeed: function (rsp, body) {
                            if (opt.onload) {
                                opt.onload(body);
                            }
                            if (body && body.rows && body.rows.length) {//opt.suffix == '01' && 
                                if (body.rows[0].uid) {
                                    for (var idx in body.rows) {
                                        if (body.rows[idx].uid) {
                                            body.rows[idx].u_id = body.rows[idx].uid;
                                        }
                                    }
                                }
                                if (body.rows[0].id) {
                                    for (var idx in body.rows) {
                                        body.rows[idx].o_id = body.rows[idx].id;
                                    }
                                }
                                // var len = body.rows.length;
                                // var swap,idx;
                                // for( idx = 0; idx < len/2; idx++){
                                //     swap = body.rows[idx];
                                //     body.rows[idx] = body.rows[len-idx-1];
                                //     body.rows[len-idx-1] = swap;
                                // }
                            } else {
                                body.rows = [];
                            }
                            // if(!body.total){
                            //     body.total = body.rows.length;
                            // }
                            body.result = 'y';
                            body.data = body.rows;
                            body.rows = undefined;
                            options.success(body);
                        },
                        failed: function (res) {
                            options.error(res);
                        }
                    });
                }
            }
        },
        requestEnd: function (e, b) {
            if (e.type != "read") {
                // kendoConsole.log(kendo.format("Request end ({0})", e.type));
            }
        }
    }
    if (opt.aggregate) {
        goptds.aggregate = opt.aggregate;
    }
    goptds.schema = {
        data: 'data',
        total: function (response) {
            if (!response || !response.data) {
                return 0;
            }
            return (response.total) ? response.total : response.data.length;
        },
        pageSize: page_size,

    }
    if (opt.keyid) {
        goptds.schema.model = {
            id: opt.keyid
        }
    }

    gopt = {
        dataSource: goptds,
        sortable: false,
        resizable: true,
        navigatable: true,
        persistSelection: true,
        filterable: false,
        // scrollable: false,
        pageable: false,
        height: 300
    };
    tableColumns(defs, gopt);

    if (opt.sidePagination == 0) {
        gopt.pageable = false;
    } else {
        gopt.pageable = {
            refresh: true,
            pageSize: page_size,
            input: true,
            pageSizes: [30, 50, 100, 200, 300, 1000],
            buttonCount: 0
        }
    }
    if (opt.checkbox) {
        gopt.change = function (e) {
            var selectedRows = this.select();

            // $(name+'_root').find('.ids').prop('checked', false);
            if (selectedRows.find('.ids').prop('checked')) {
                selectedRows.find('.ids').prop('checked', false);
                for (var i = 0; i < selectedRows.length; i++) {
                    var dataItem = this.dataItem(selectedRows[i]);
                    $(name).data('kendoGrid')._selids[dataItem.uid] = undefined;
                }
            } else {
                selectedRows.find('.ids').prop('checked', true);
                for (var i = 0; i < selectedRows.length; i++) {
                    var dataItem = this.dataItem(selectedRows[i]);
                    $(name).data('kendoGrid')._selids[dataItem.uid] = dataItem;
                }
            }
            gridSelectHalf(name);
        }
        // gopt.selectable = 'multiple, row';
        gopt.selectable = 'row';
    } else {
        gopt.selectable = 'row';
    }
    if (opt.onload) {
        gopt.dataBound = function (e) {
            if (opt.onload) {
                opt.onload(e);
            }
        }
    }
    if (tb && tb != '') {
        gopt.toolbar = $(tb).html();
        $(tb).html('');
    }
    gopt.dataBound = function (parm) {
        //设置列宽自适应标题
        //if(!opt.skip_autocolumn) 
        {
            var grid = parm.sender;
            gridResizeColumn(name, grid, opt.autoclomn);
        }
    }

    var grid = $(name).kendoGrid(gopt).data('kendoGrid');
    gridResizeColumn(name, grid, opt.autoclomn);
    if (tbcb) {
        tbcb(name);
    }
}

function gridResizeColumn(name, grid, autoclumn) {
    var width = $(name + '_root').width();
    var w = 0, w2 = 0;
    var cnt = 0;
    if (app.pop_dlg_id && app.dlgwidth && $(name).attr('dlg') == '1') {
        width = app.dlgwidth;
    } else if (width < 0 || !width) {
        width = $(name).width();
        if (width < 0) {
            width = app.conwidth;
        }
    }
    // width -= 20;
    for (let index = 0; index < grid.columns.length; index++) {
        const element = grid.columns[index];
        if (!element.o_width) {
            grid.autoFitColumn(index);
            if (!grid.columns[index].hidden) {
                cnt++;
            }
        }
    }
    if (autoclumn > 0) {
        return;
    }
    for (let index = 0; index < grid.columns.length; index++) {
        const element = grid.columns[index];
        if (!element.hidden) {
            element.width = parseInt(element.width);
            w += element.width;
        }
    }
    if (w <= width) {
        w = (width - w) / cnt;
        for (let index = 0; index < grid.columns.length; index++) {
            const element = grid.columns[index];
            if (!element.hidden && !element.o_width) {
                grid.resizeColumn(element, element.width + w);
            }
        }
    } else if (w > width) {
        // cnt = 0;
        // for (let index = 0; index < grid.columns.length; index++) {
        //   const element = grid.columns[index];
        //   if(!element.hidden && !element.o_width && element.width > (width / 4)) {
        //     w2 += element.width - (width / 4);
        //     cnt ++;
        //   }
        // }
        // if( w2 > 0 && w <= width + w2 ) {
        //     w = ( w - width ) / cnt;
        //     for (let index = 0; index < grid.columns.length; index++) {
        //       const element = grid.columns[index];
        //       if(!element.hidden && !element.o_width && element.width > (width / 4)) {
        //         grid.resizeColumn(element, element.width - w);
        //       }
        //     }
        //     return;
        // } else {
        //     w = ( w - width ) / cnt;
        //     for (let index = 0; index < grid.columns.length; index++) {
        //       const element = grid.columns[index];
        //       if(!element.hidden && !element.o_width && element.width > (width / 4)) {
        //         grid.resizeColumn(element, element.width - w);
        //       }
        //     }
        // }

        // w = 0;
        // for (let index = 0; index < grid.columns.length; index++) {
        //   const element = grid.columns[index];
        //   if(!element.hidden) {
        //     w += element.width;
        //   }
        // }

        // w = (w - width) / width;
        // for (let index = 0; index < grid.columns.length; index++) {
        //   const element = grid.columns[index];
        //   if(!element.hidden && !element.o_width) {
        //     grid.resizeColumn(element, element.width - element.width*w);
        //   }
        // }

    }
}

function treeconvert2rows(id, obj, rows, idx) {
    var sel = false;
    if (!idx) {
        idx = 0;
    }
    for (var it in obj) {
        obj[it]['f' + idx] = __tr_o(id, obj[it].llang, obj[it].name);
        if (obj[it].items) {
            rows[obj[it].id] = obj[it];
            treeconvert2rows(id, obj[it].items, rows, idx + 1);
        } else {
            if (obj[it].id) {
                rows[obj[it].id] = obj[it];
            }
        }
    }

    return obj;
}
var exp_tree_defs = [{
    showlevel: 1,
    field: 'iid',
    title: '',
    fmtexport: function (row) {
        if (row['f0']) {
            return row['f0'];
        }
        return ' ';
    }
}, {
    showlevel: 1,
    field: 'iid',
    title: '',
    fmtexport: function (row) {
        if (row['f1']) {
            return row['f1'];
        }
        return ' ';
    }
}, {
    showlevel: 1,
    field: 'iid',
    title: '',
    fmtexport: function (row) {
        if (row['f2']) {
            return row['f2'];
        }
        return ' ';
    }
}, {
    showlevel: 1,
    field: 'iid',
    title: '',
    fmtexport: function (row) {
        if (row['f3']) {
            return row['f3'];
        }
        return ' ';
    }
}, {
    showlevel: 1,
    field: 'iid',
    title: '',
    fmtexport: function (row) {
        if (row['f4']) {
            return row['f4'];
        }
        return ' ';
    }
}, {
    showlevel: 1,
    field: 'iid',
    title: '',
    fmtexport: function (row) {
        if (row['f5']) {
            return row['f5'];
        }
        return ' ';
    }
}
]
function exportTable(opt, txncode, arr, name, unset) {
    opt.page_size = 50000;
    opt.page_numer = 0;

    if (!unset) {
        opt.suffix = '00';
    }

    $.fn.invoke({
        txncode: txncode,
        loading: 1,
        showAlert: 1,
        body: opt,
        succeed: function (rsp, body) {
            if (body && body.rows) {
                saveXlsxFile(name + formatgmt(opt.bgdt, "YMd") + '-' + formatgmt(opt.eddt, "YMd") + '.xlsx', arr, body.rows, name);
            }
        },
        failed: function (res) {
        }
    });
}
function exportList(opt, txncode, arr, name) {
    opt.page_size = 5000;
    opt.page_numer = 0;

    $.fn.invoke({
        txncode: txncode,
        loading: 1,
        showAlert: 1,
        body: opt,
        succeed: function (rsp, body) {
            if (body && body.rows) {
                saveXlsxFile(name + formatgmt(opt.bgdt, "YMd") + '-' + formatgmt(opt.eddt, "YMd") + '.xlsx', arr, body.rows, name);
            }
        },
        failed: function (res) {
        }
    });
}
function setQryField(opt, row, fld) {
    if (Array.isArray(fld)) {
        for (var it in fld) {
            opt[fld[it]] = row[fld[it]];
        }
    } else {
        if (!opt.pos) {
            opt.pos = row[fld];
        }
    }
}

function batDateVal(id, body) {
    var name;
    $(id + ' [data-role=datepicker]').each(function () {
        name = $(this).attr('name');
        if (name) {
            var kdt = $(id + ' [name=' + name + ']').data("kendoDatePicker");
            if (kdt) {
                var date = kdt.value();
                body[name] = Math.round(date.getTime() / 1000);
            }
        }
    });
}
function batComboVal(id, body) {
    var name;
    $(id + ' select').each(function () {
        name = $(this).attr('name');
        if (name) {
            var combobox = $(id + ' [name=' + name + ']').data("kendoComboBox");
            if (combobox) {
                body[name] = combobox.value();
            }
        }
    });
}
function batUpdComboVal(id, body) {
    var name;
    $(id + ' select').each(function () {
        name = $(this).attr('name');
        if (name && body[name]) {
            var combobox = $(id + ' [name=' + name + ']').data("kendoComboBox");
            if (combobox) {
                combobox.value(body[name]);
                combobox.trigger("change");
            } else {
                console.log(id + name);
            }
        }
    });
}
function batDropDownVal(id, body) {
    var name;
    $(id + ' select').each(function () {
        name = $(this).attr('name');
        if (name) {
            var combobox = $(id + ' [name=' + name + ']').data("kendoDropDownList");
            if (combobox) {
                body[name] = combobox.value();
            }
        }
    });
}
function batUpdDropDownVal(id, body) {
    var name;
    $(id + ' select').each(function () {
        name = $(this).attr('name');
        if (name && body[name]) {
            var combobox = $(id + ' [name=' + name + ']').data("kendoDropDownList");
            if (combobox) {
                combobox.value(body[name]);
                combobox.trigger("change");
            } else {
                console.log(id + name);
            }
        }
    });
}
function batUpdComboVal2(id, name, data, val) {
    var name;
    var idx = 0;
    for (var it in data) {
        if (data[it].id == val) {
            break;
        }
        idx++;
    }

    var combobox = $(id + ' [name=' + name + ']').data("kendoComboBox");
    if (combobox) {
        combobox.select(idx);
        combobox.trigger("change");
    }
}
function batResetVal(id) {
    var name;
    $(id).each(function () {
        name = $(this).attr('name');
        if (name != '') {
            $(this).val('');
        }
    });
}
function batResetCombo(id) {
    var name;
    $(id + ' select').each(function () {
        name = $(this).attr('name');
        if (name) {
            var combobox = $(id + ' [name=' + name + ']').data("kendoComboBox");
            if (combobox) {
                combobox.select(-1);
                combobox.trigger("change");
            } else {
                console.log(id + name);
            }
        }
    });
}

function batUpdGetVal(obj, val){
    var fmt = obj.attr('fmt');
    var prefix = obj.attr('prefix');
    var subfix = obj.attr('subfix');
    if( fmt == 'datetime' && obj.attr('dtfmt') != '' ){
        val = formatgmt(val, obj.attr('dtfmt'));
    } else if( fmt == 'dict' && obj.attr('dict') != '' ){
		val = __tr_o('index_hide', obj.attr('dtfmt') + val, val);
    } else if( fmt == 'multi' && obj.attr('dict') != '' ){
    }
    if(subfix && subfix != ''){
        val += __tr_o('index_hide', subfix, subfix);
    }
    return val;
}

function batUpdLabelVal(id, body) {
    var name;
    $(id).each(function () {
        name = $(this).attr('name');
        if (name && body[name] && $(this).attr('type') != 'file') {
            $(this).html( batUpdGetVal( $(this), body[name]) );
        }
    });
}
function batUpdVal(id, body) {
    var name;
    $(id).each(function () {
        name = $(this).attr('name');
        if (name && body[name] && $(this).attr('type') != 'file') {
            $(this).val( batUpdGetVal( $(this), body[name]) );
        }
    });
}

function batGetVal(id, body) {
    var name;
    $(id).each(function () {
        name = $(this).attr('name');
        if (name && $(this).val() != '') {
            body[name] = $(this).val();
        }
    });
}
function getAppList(force, cb) {
    if (force || !app.applist) {
        app.applist = {};
    }
    if (app.applist[app.CurInstID]) {
        if (cb) {
            cb(app.applist[app.CurInstID]);
        }
        return app.applist[app.CurInstID];
    }
    var opt = {
        chnl: 'sys',
        module: 'assign',
        xpath: 'prod',
        node: 'app',
        inst_id: app.CurInstID
    };
    $.fn.invoke({
        txncode: '101936',
        loading: 0,
        showAlert: 1,
        body: opt,
        succeed: function (rsp, body) {
            var rows = body.rows;
            app.applist[app.CurInstID] = {};
            for (var it in rows) {
                app.applist[app.CurInstID][rows[it].text] = rows[it];
            }
            if (cb) {
                cb(app.applist[app.CurInstID]);
            }
        },
        failed: function (res) {
        }
    });
    return null;
}

function getModuleComboboxData() {
    var ar = [];

    if (app.modlist) {
        return app.modlist;
    }
    var mod = tnode(llang, 'cmd.module');
    if (mod) {
        for (var it in mod) {
            ar.push({ id: it.substr(4), text: mod[it] });
        }
    }
    app.modlist = ar;
    return ar;
}

function setModuleCombox(id, dev_type) {
    var combobox = $(id).data('kendoComboBox');
    // if(combobox){
    //     combobox.setDataSource(getLangCombobox('cmd.module', 'module' + dev_type));
    //     combobox.select(-1);
    //     combobox.trigger("change");
    // } else {
    $(id).kendoComboBox({
        dataTextField: "text",
        dataValueField: "id",
        dataSource: getLangCombobox('cmd.module', 'module' + dev_type),
        index: 0
    });
    //    }
}

function setDevTypeCombox(id, prod, sel) {
    return setProdCombox(id, prod, sel);
}
function setProdCombox(id, prod, sel) {
    lapi.getProdList({ chnl: prod, inst_id: app.CurInstID }, 0, 1, function (rsp, body) {
        if (body && body.rows) {
            app.prodlist = {};
            app.prodlist['def'] = __tr_o('index_hide', 'common.keys.all');
            for (var it in body.rows) {
                app.prodlist[body.rows[it].prod_code] = body.rows[it].prod_name;
            }
            var combobox = $(id).data('kendoComboBox');
            if (combobox) {
                combobox.setDataSource(getComboboxData(app.prodlist, 'prodlist_' + app.CurInstID));
                combobox.select(-1);
                combobox.trigger("change");
            } else {
                $(id).kendoComboBox({
                    dataTextField: "text",
                    dataValueField: "id",
                    dataSource: getComboboxData(app.prodlist, 'prodlist_' + app.CurInstID),
                    index: 0
                });
            }
        }
    });

    return app.prodlist;
}

function getDistributeData() {
    var ar = [];

    lapi.OnCommand({ 'pfapp': 1 }, '101500', true, false, function (Data, body) {
        if (body) {
            app.applist = {};
            app.applist['def'] = __tr_o('index_hide', 'common.keys.default');
            for (var it in body.app) {
                app.applist[body.app[it].id] = body.app[it].text;
            }
        }
    });
}

function getLangCombobox(path, name) {
    var mod = tnode(llang, path);
    return getComboboxData(mod, name);
}


function getComboboxData(mod, name) {
    var ar = [];
    // if(name){
    //     if(app.combo[name]){
    //         return app.combo[name];
    //     }
    // }
    if (mod) {
        for (var it in mod) {
            ar.push({ id: it, text: mod[it] });
        }
    }
    // if(name){
    //     app.combo[name] = ar;
    // }
    return ar;
}

function show_asset_search_pop_devsearch(id) {
    var tips = $("#asset_search_temp").data("kendoPopover");
    var fid = 'asset_search_con';
    if (!tips) {
        var c = '<div id="' + fid + '" class="asset_search_temp row no-gutters"  >' + $('#asset_search_temp').html() + '</div>';
        $('#asset_search_temp').html('');
        tips = $('#asset_search_temp').kendoPopover({
            body: c,
            show: function () {
                var tips = $("#asset_search_temp").data("kendoPopover");
                if (tips && !tips.init) {
                }
            }
        }).data('kendoPopover');
    }
    if (tips) {
        tips.show($(id));

        var obj = $("#asset_search_temp");
        var treeview = $('#' + fid + ' [name=list]').data("kendoTreeView");
        if (!treeview) {
            //if (obj.attr('init') != '1')
            {
                obj.attr('init', '1');
                app.search_asset_opt.filter_grp = '#' + fid + ' [name=keywords_group]',
                app.search_asset_opt.filter_lst = '#' + fid + ' [name=keywords_list]',
                app.search_asset_opt.input= '#' + fid + ' [name=keywords_group]',
                app.search_asset_opt.vid= '#' + fid + ' [name=group]',
                app.search_asset_opt.lid= '#' + fid + ' [name=list]',
                app.search_asset_opt.btnrl= '#' + fid + ' [name=reload]',
                app.search_asset_opt.btnchk= '#' + fid + ' [name=check]',
                app.search_asset_opt.treetemp= '#index_grptreetemp',
                app.search_asset_opt.detltreetemp= '#index_grpdetltreetemp',
                app.search_asset_opt.checkChildren= false,
                app.search_asset_opt.all= 1
                initGroupSearch(app.search_asset_opt);
                group_filter_change("#sidebar1_search", '#track_group');
            }
        }
    }
}

function init_asset_search_filter_get(opt, obj) {
    opt.page_size = 10;
    lapi.OnCommand(opt, '200220', 0, 0, function (Data, body) {
        var data = [];
        if (!body.rows) {
            body.rows = [];
        }

        for (var it in body.rows) {
            body.rows[it].label = body.rows[it].text;
            if (body.rows[it].text != body.rows[it].value) {
                body.rows[it].text = body.rows[it].text + '(' + body.rows[it].value + ')';
            }
            body.rows[it].type = body.type;
            body.rows[it].query = body.rows[it].value;
        }
        init_asset_search_filter_updcombo(body.rows, obj);
    });
}

function init_asset_search_filter_getdevs(opt, obj) {
    lapi.OnCommand(opt, '200220', 0, 0, function (Data, body) {
        var data = [];
        if (!body.rows) {
            body.rows = [];
        }

        for (var it in body.rows) {
            body.rows[it].label = body.rows[it].text;
            if (body.rows[it].text != body.rows[it].value) {
                body.rows[it].text = body.rows[it].text + '(' + body.rows[it].value + ')';
            }
            body.rows[it].type = body.type;
            body.rows[it].query = body.rows[it].value;
        }
        // if (body.rows.length == 1) {
        //     var opt = {
        //         tid: body.rows[0].value,
        //         text: body.rows[0].text
        //     }
        //     if (cblistselect) {
        //         cblistselect(opt);
        //     }
        // } else {
            init_asset_search_filter_updcombo(body.rows, obj);
        // }
    });
}

function init_asset_search_filter_add_his(opt){
    if(!opt || !opt.text){
        return;
    }

    app.search_asset_opt.his[opt.text] = opt;
}

function init_asset_search_filter_updcombo(rows, obj, close) {
    var val = app.search_asset_opt.inp;
    app.search_asset_opt.data = rows;
    if( app.search_asset_opt.his ){
        if( val && val != ''  ) {
            for( var it in app.search_asset_opt.his ) {
                if( app.search_asset_opt.his[it].text.indexOf(val) >= 0 ) {
                    rows.push( app.search_asset_opt.his[it] );
                }
            }
        } else {
            for( var it in app.search_asset_opt.his ) {
                rows.push( app.search_asset_opt.his[it] );
            }
        }
    }
    var dataSource = new kendo.data.DataSource({
        data: rows
    });
    obj.select(-1);
    obj.setDataSource(dataSource);
    if(!close){
        obj.open();
    }
}

function init_asset_search_filter(e, id, obj) {
    var combo = $('#' + id + ' [name=combo]').data('kendoDropDownList');
    var tp;
    if(combo){
        tp = combo.value();
    } else {
        tp = '-1'
    }
    var val = e.filter.value;
    var opt = {
    };
    if (val.length >= 3) {
        if (tp == -1) {
            if (val.startsWith("8986")) {    //  ccid
                opt.iccid = val;
                init_asset_search_filter_get(opt, obj);
            } else if (isFilterZh(val)) {     //  有中文.车牌号
                opt.tid = val;
                init_asset_search_filter_get(opt, obj);
            } else if (isFilterPhone(val)) { //  手机号
                opt.name = val;
                opt.range = 'app';
                init_asset_search_filter_get(opt, obj);
            } else {    //  
                opt.tid = val;
                init_asset_search_filter_get(opt, obj);
            }
        } else if (tp == 0) {
            opt.name = val;
            opt.range = 'app';
            init_asset_search_filter_get(opt, obj);
        } else if (tp == 2) {
            opt.type = 'tname';
            opt.tname = val;
            init_asset_search_filter_get(opt, obj);
        } else {//	} if( tp == 2 || tp == 3 ) {
            opt.tid = val;
            init_asset_search_filter_get(opt, obj);
        }
    }
}
function init_asset_search_auto_check(val, id, opt) {
    var combo = $('#' + id + ' [name=combo]').data('kendoDropDownList');
    var tp;
    if(combo){
        tp = combo.value();
    } else {
        tp = '-1'
    }
    if (val.length >= 3) {
        if (tp == -1) {
            if (val.startsWith("8986")) {    //  ccid
                opt.type = 'iccid';
                opt.iccid = val;
            } else if (isFilterZh(val)) {     //  有中文.车牌号
                opt.type = 'tid';
                opt.tid = val;
            } else if (isFilterPhone(val)) { //  手机号
                opt.type = 'account';
                opt.lname = val;
                opt.range = 'app';
            } else {    //  
                opt.type = 'tid';
                opt.tid = val;
            }
        } else if (tp == 0) {
            opt.type = 'account';
            opt.lname = val;
            opt.range = 'app';
        } else if (tp == 2) {
            opt.type = 'tname';
            opt.tname = val;
        } else {//	} if( tp == 2 || tp == 3 ) {
            opt.type = 'tid';
            opt.tid = val;
        }
    }
    opt.query = val;
    return opt;
}

function init_asset_search_auto(id, opt) {
    var combo = $('#' + id + ' [name=combo]').data('kendoDropDownList');
    var tp;
    if(combo){
        tp = combo.value();
    } else {
        tp = '-1'
    }
    var val = opt.text;
    if (val.length >= 3) {
        if (tp == -1) {
            if (val.startsWith("8986")) {    //  ccid
                opt.type = 'iccid';
                opt.iccid = val;
            } else if (isFilterZh(val)) {     //  有中文.车牌号
                opt.type = 'tid';
                opt.tid = val;
            } else if (isFilterPhone(val)) { //  手机号
                opt.type = 'account';
                opt.lname = val;
                opt.range = 'app';
            } else {    //  
                opt.type = 'tid';
                opt.tid = val;
            }
        } else if (tp == 0) {
            opt.type = 'account';
            opt.lname = val;
            opt.range = 'app';
        } else if (tp == 2) {
            opt.type = 'tname';
            opt.tid = val;
        } else {//	} if( tp == 2 || tp == 3 ) {
            opt.type = 'tid';
            opt.tid = val;
        }
    }
    opt.query = val;
    return opt;
}

function init_asset_search(id, cblistselect, cbassetchk, cbenter) {
    if(!app.search_asset_opt.his) {
        app.search_asset_opt.his = {}
    }
    var data = [
        { text: __tr_o('track_hide', 'common.keys.auto'), value: "-1" },
        { text: __tr_o('track_hide', 'usr.info.lname'), value: "0" },
        { text: __tr_o('track_hide', 'device.info.devid'), value: "1" },
        { text: __tr_o('track_hide', 'device.info.dev_name'), value: "2" },
        { text: __tr_o('track_hide','device.info.iccid'), value: "3" }
    ];
    $('#' + id + ' [name=combo]').kendoDropDownList({
        dataTextField: "text",
        dataValueField: "value",
        dataSource: data,
        clearButton: false,
        index: 0
    });
    $('#' + id + ' [name=btn]').click(function () {
        show_asset_search_pop_devsearch('#' + id + ' [name=btn]', id + '_s')
        app.search_asset_opt.cblistselect = function(n){
            if(cblistselect){
                cblistselect(n);
                n.query = n.tid;
                init_asset_search_filter_add_his(n);
                init_asset_search_filter_updcombo([], search_combo, true);
            }
        };
        app.search_asset_opt.cbassetchk = cbassetchk;
    })

    var search_combo = $('#' + id + ' input[name=inp]').kendoComboBox({
        dataSource: [],
        dataValueField: 'value',
        dataTextField: 'text',
        height: 300,
        filter: 'contains',
        delay: 300,
        minLength: 4,
        clearButton: true,
        // template: '<i class="#: icon #"></i>#: text #<small>#: small #</small>',
        dataBound: function (e) {
        },
        filtering: function (e) {
            console.log('filtering')
            var val = e.filter.value;
            app.search_asset_opt.inp = val;
            if (val != '' && val.length >= 3) {
                init_asset_search_filter(e, id, search_combo);
            } else {
                init_asset_search_filter_updcombo([], search_combo);
                // if (cblistselect) {
                //     cblistselect({});
                // }
            }
        },
        change: function (e) {
            var value = new String(this.value());
            var sel = search_combo.select();
            var dataItem = search_combo.dataItem();
            // console.log('change:' + value + ' txt:' + this.text());
            if(value == '' && value.length < 3 ) {
                init_asset_search_filter_updcombo([], search_combo);
                return;
            }
            if( dataItem ) {
                if (dataItem.type == 'account') {
                    if( cbenter ){
                        var opt = {
                            type:'account',
                            lname: dataItem.query,
                            query:dataItem.query,
                            text: dataItem.lphone
                        }
                        init_asset_search_filter_add_his(opt);
                        if (cblistselect) {
                            cblistselect(opt);
                        }
                    } else {
                        init_asset_search_filter_getdevs({ lname: value }, search_combo);
                    }
                } else {
                    var opt = {
                        type:'tid',
                        tid: dataItem.query,
                        query:dataItem.query,
                        text: dataItem.tid
                    }
                    init_asset_search_filter_add_his(opt);
                    if (cblistselect) {
                        cblistselect(opt);
                    }
                }
            } else {
                // var opt = {
                //     text: $('#' + id + ' [name=inp_input]').val()
                // }
                // if (cblistselect) {
                //     cblistselect( init_asset_search_auto(id, opt) );
                // }
            }
        },
        select: function (e) {
            var value = this.value();
            console.log('select:' + value + ' txt:' + this.text());
            // var item = e.item;
            // var text = item.text();
            // console.log('select' + text);
        }
    }).data('kendoComboBox');
    $('#' + id + ' [name=refresh]').click(function () {
        var dataItem = search_combo.dataItem();
        if(dataItem){
            if (dataItem.type == 'account') {
                if( cbenter ){
                    var opt = {
                        type:'account',
                        lname: dataItem.query,
                        query:dataItem.query,
                        text: dataItem.lphone
                    }
                    init_asset_search_filter_add_his(opt);
                    if (cblistselect) {
                        cblistselect(opt);
                    }
                } else {
                    init_asset_search_filter_getdevs({ lname: value }, search_combo);
                }
            } else {
                var opt = {
                    type:'tid',
                    tid: dataItem.query,
                    query:dataItem.query,
                    text: dataItem.tid
                }
                init_asset_search_filter_add_his(opt);
                if (cblistselect) {
                    cblistselect(opt);
                }
            }
        } else {
            var opt = {
                text: $('#' + id + ' [name=inp_input]').val()
            }
            if (cblistselect) {
                cblistselect( init_asset_search_auto(id, opt) );
            }
        }
    })
    $('#' + id + ' [name=inp_input]').keydown(function (event) {
        if (event.keyCode == 13) {
            var val = $('#' + id + ' [name=inp_input]').val();
            debugger;
            var opt = {
                text: val
            }
            init_asset_search_filter_add_his(opt);
            if (cblistselect) {
                cblistselect( init_asset_search_auto(id, opt) );
            }
            // if (val == '' ) {
            //     var opt = {
            //         tid: '',
            //         text: ''
            //     }
            //     if (cblistselect) {
            //         cblistselect(opt);
            //     }
            // } else if( val.length >= 5 ){
            //     if (cbenter) {
            //         cbenter(val);
            //     } else {
            //         // var opt = {
            //         //     tid: val,
            //         //     text: val
            //         // }
            //         // if (cblistselect) {
            //         //     cblistselect(opt);
            //         // }
            //     }
            // }
        }
    });
    $('#' + id + ' [name=inp_input]').attr('placeholder', __tr_o('search_hide', 'common.tips.global_search'));
}


