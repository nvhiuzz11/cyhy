/*!
 * Kendo UI Admin v1.0.0 by IKKI & Amikoko - https://ikki2000.github.io/
 * Copyright 2018-2021 IKKI Studio
 * Released under the MIT License - https://ikki2000.gitee.io/kendoui-admin-site/LICENSE
 * Email: ikki2002@qq.com
 */

/* JS for All Pages | Written by IKKI | 2018-02-03 */

// 百度统计
var _hmt = _hmt || [];
var _seq = 0;
var llang = {};
var ver_ikki = '1.0.3';
var path = "https://www.topm2m.net/mb/",
    webType = "module",
    webServer = 'https://www.topm2m.net/',
    primaryColor,
    secondaryColor,
    tertiaryColor,
    chartTheme;
    
var app = {
    tabstrip: {},
    llanglistener:{},
    last_search: 0,
    topmenu: {},
    ismobile:1,
    iids:{},
    nav: {
        offset_x: 0
    },
    tabitem: {

    },
    tabs: {

    },
    lwnds:{

    },
    search_asset_opt :{
        grp :{

        },
        devs:{
            
        }
    },
    keys_search: [{ tid: '123456789', tname: '123456789' }],
    treeprj_show: 1,
    treeusr_show: 1,
    color: {
        info: '#e6f7ff',
        warn: '#fffbe6',
        suc: '#f6ffed',
        error: '#fff1f0'
    },
    resize: {},
    utree: {},
    tbidx: {},
    combo: {}
}
var ufapp = {
    tabs : null,
    seq:0,
    his : [],
    data: {},
    list :{},
    devs :{},
    curtid:{}
}
var mapp = {
    
}

var langdef = {
    ar:'js/global/kendo.ar-SA.js',
    de:'js/global/kendo.de-DE.js',
    en:'js/global/kendo.en-US.js',
    es:'js/global/kendo.es-ES.js',
    fr:'js/global/kendo.fr-FR.js',
    it:'js/global/kendo.it-IT.js',
    ja:'js/global/kendo.ja-JP.js',
    ko:'js/global/kendo.ko-KR.js',
    pt:'js/global/kendo.pt-PT.js',
    ru:'js/global/kendo.ru-RU.js',
    zh:'js/global/kendo.zh-CHS.js',
    cn:'js/global/kendo.zh-CHS.js',
    tw:'js/global/kendo.zh-CHT.js',
    hk:'js/global/kendo.zh-CHT.js'
}

var role_grp_roles = {}
$(function () {
    onIkkiResize();
});
// 配置接口路径
var apiPath = path;

// 主题
function changeTheme(theme, primary, secondary, chart) {
    $('#LessCommon, #LessMobile, #LessTheme').remove();
    if (chart === 'sass') {
        $('#css_themes').attr('href', 'css/themes/theme_' + theme + '.min.css');

        localStorage.setItem('colorName', theme);
        localStorage.setItem('primaryColor', primary);
        primaryColor = primary;
        localStorage.setItem('secondaryColor', secondary);
        secondaryColor = secondary;
        localStorage.setItem('chartTheme', chart);
        chartTheme = chart;

        var cc = ':root { --k-color-primary: '+primary+'; --k-color-secondary: '+secondary+'; }'
        $('#idx_css').html(cc);
    }
}

function getLLang() {
    return llang;
}

function getLangCode() {
    var lang = localStorage.getItem('lang_code');
    var l = new String(navigator.language);
    if (lang && lang != '') {
        return lang;
    }
    if (navigator.language === 'zh-HK') {
        lang = 'hk';
    } else if (navigator.language === 'zh-MO' || navigator.language === 'zh-TW') {
        lang = 'tw';
    } else if (l.indexOf('zh-') >= 0) {
        lang = 'cn';
        localStorage.setItem('culture', 'cn');
    } else if (l.indexOf('en-') >= 0) {
        lang = 'en';
    } else if (navigator.language === 'en-US' || navigator.language === 'ru-RU' || navigator.language === 'fr-FR' || navigator.language === 'de-DE' || navigator.language === 'it-IT' || navigator.language === 'pt-PT' || navigator.language === 'es-ES' || navigator.language === 'ar-SA' || navigator.language === 'ja-JP' || navigator.language === 'ko-KR') {
        var s = new String(navigator.language).split('-');
        if (s && s.length > 0) {
            lang = s[0];
        } else {
            lang = navigator.language;
        }
    } else {
        lang = 'en'
    }
    return lang;
}

function getLang() {
    var lang = 'en-US';
    // 语言
    if (navigator.language === 'zh-CN' || navigator.language === 'zh-SG') {
        lang = 'zh-CN';
    } else if (navigator.language === 'zh-HK') {
        lang = 'zh-HK';
    } else if (navigator.language === 'zh-MO' || navigator.language === 'zh-TW') {
        lang = 'zh-TW';
    } else if (navigator.language === 'en-US' || navigator.language === 'ru-RU' || navigator.language === 'fr-FR' || navigator.language === 'de-DE' || navigator.language === 'it-IT' || navigator.language === 'pt-PT' || navigator.language === 'es-ES' || navigator.language === 'ar-SA' || navigator.language === 'ja-JP' || navigator.language === 'ko-KR') {
        lang = navigator.language;
    }

    return lang;
}

// 语言
function changeLang(lang) {
    debugger;
    $.getScript('js/global/kendo.' + lang + '.js', function () {
        $('html').attr('lang', lang);
        kendo.culture(lang);
        localStorage.setItem('culture', lang);
        var lst = new String(lang);
        if( lst.length > 1 ) {
            localStorage.setItem('lang_code', lst[0]);
        }
        refresh();
    });

    loadLLang();
}

function reloadAbleJSFn(id,newJS)
{
    var oldjs = null; 
    var t = null; 
    var oldjs = document.getElementById(id); 
    if(oldjs) oldjs.parentNode.removeChild(oldjs); 
    var scriptObj = document.createElement("script"); 
    scriptObj.src = newJS; 
    scriptObj.type = "text/javascript"; 
    scriptObj.id = id; 
    document.getElementsByTagName("head")[0].appendChild(scriptObj);
}

function regLangload(id, func){
	app.llanglistener[id] = func;
}

function loadLangNode(opt, func) {
    if(!opt) {
        return;
    }
    if(!opt.lang) {
        opt.lang = getLangCode();
    }
    if(!opt.chnl){
        opt.chnl = 'web'
    }

    if(langdef[opt.lang] ){
        reloadAbleJSFn('IKKI', langdef[opt.lang] );
    }

    $.fn.invoke({
        txncode : '800290',
        async : false,
        loading : 0,
        showAlert : 0,
        body : opt,
        succeed: function (rsp,body) {
            if(body.lang) {
                llang = body.lang;
                __trloadforce();
            }
            if(func){
                func();
            }
            app.llangloaded = 1;
            for( var it in app.llanglistener){
                app.llanglistener[it]();
            }
            app.llanglistener = {}
        },
        failed: function (res) {
            if( res == 'success' ) {
                return;
            }
            $.fn.invoke({
                txncode : '800290',
                async : false,
                loading : 0,
                showAlert : 0,
                body : opt,
                succeed: function (rsp,body) {
                    if(body.lang){
                        llang = body.lang;
                        __trloadforce();
                    }
                    if(func){
                        func();
                    }
                    app.llangloaded = 1;
                    for( var it in app.llanglistener){
                        app.llanglistener[it]();
                    }
                    app.llanglistener = {}
                },
                failed: function (res) {
                    if( res == 'success' ) {
                        return;
                    }
                }
            });
        }
    });
}

function __trloadforce() {
    $("[llang]").each(function () {
        var tr = __tri($(this).attr("llang"));
        if (tr != '' && tr != $(this).attr("llang")) {
            $(this).attr('llset', '1');
            switch (this.tagName.toLowerCase()) {
                case "input":
                    $(this).val(tr);
                    break;
                default: {
                    $(this).html(tr);
                }
            }
        } else {
            // console.log($(this).attr("llang"));
        }
    });
    $("[data-title]").each(function () {
        $(this).html(__tri($(this).attr("data-title")));
    }
    );
    $("[placeholder1]").each(function () {
        $(this).attr('placeholder', __tri($(this).attr("placeholder1")));
    }
    );
    $("[ldata-required-msg]").each(function () {
        $(this).attr('data-required-msg', __tri($(this).attr("ldata-required-msg")));
    }
    );
    $("[ldata-pattern-msg]").each(function () {
        $(this).attr('data-pattern-msg', __tri($(this).attr("ldata-pattern-msg")));
    }
    );
}

function __trload() {
    $("[llang]").each(function () {
        if ($(this).attr('llset') != '1') {
            var tr = __tri($(this).attr("llang"));
            if (tr != '' && tr != $(this).attr("llang")) {
                $(this).attr('llset', '1');
                switch (this.tagName.toLowerCase()) {
                    case "input":
                        $(this).val(tr);
                        break;
                    default: {
                        $(this).html(tr);
                    }
                }
            } else {
                // console.log($(this).attr("llang"));
            }
        }
    });
    $("[placeholder1]").each(function () {
        if ($(this).attr('llset') != '1') {
            var tr = __tri($(this).attr("placeholder1"));
            if (tr != '' && tr != $(this).attr("placeholder1")) {
                $(this).attr('llset', '1');
                $(this).attr('placeholder', tr);
            }
        }
    }
    );
}

function translate() {
    $("[llang]").each(function () {
        switch (this.tagName.toLowerCase()) {
            case "input":
                $(this).val(__tri($(this).attr("llang")));
                break;
            default: {
                $(this).html(__tri($(this).attr("llang")));
            }
        }
    });
    $("[placeholder1]").each(function () {
        $(this).attr('placeholder', __tri($(this).attr("placeholder1")));
    }
    );
}

function __tr_o(id, src, val) {
    var str = tget(llang, src);
    if (str != '') {
        if ($('#' + id).attr(src) != 1) {
            $('#' + id).attr(src, 1);
            $('#' + id).append('<span llang="' + src + '" style="display:none">' + str + '</span>');
        }
    }
    if (str == '' && val != undefined) {
        str = val;
    }
    return (str == '' ? src : str);
}

function __tri(src) {
    var str = tget(llang, src);
    return (str == '' ? src : str);
}

function __tr(src) {
    var str = tget(llang, src);
    if (str == '') {
        str = src;
    } else {
    }
    return '<span llang=' + src + '>' + str + '</span>'
    // return ( str == '' ? src : str );
}
function __tr2(src, val) {
    var str = tget(llang, src);
    // return ( str == '' ? val : str );
    if (str == '') {
        str = val;
    } else {
    }
    return '<span llang=' + src + '>' + str + '</span>'
}
function __str(val) {
    return (!val) ? '' : val;
}
function __trdict(path, val, id) {
    var str = tget(llang, path + val);
    var node = tnode(llang, path);
    if (!str) str = tget(llang, path + 'def');
    if (!str) str = tget(llang, 'common.keys.unknown');
    if (id) {
        for (it in node) {
            if ($('#' + id).attr(path + it) != 1) {
                $('#' + id).attr(path + it, 1);
                $('#' + id).append('<span llang="' + path + it + '">' + node[it] + '</span>');
            }
        }
    }
    return '<span llang=' + path + val + '>' + str + '</span>'
}

function __trcmd(code) {
    var cmd = tnode(llang, 'cmd');
    for (var it in cmd) {
        if (cmd[it][code]) {
            return '<span llang="cmd.' + it + '.' + code + '">' + cmd[it][code] + '</span>'
        }
    }
    return '<span llang="cmd.' + it + '.' + code + '">' + code + '</span>'
}
function __trcmd_o(id, code) {
    var cmd = tnode(llang, 'cmd');
    var it
    for (it in cmd) {
        if (cmd[it][code]) {
            var src = 'cmd.' + it + '.' + code;
            if ($('#' + id).attr(src) != 1) {
                $('#' + id).attr(src, 1);
                $('#' + id).append('<span llang="' + src + '">' + cmd[it][code] + '</span>');
            }
            return cmd[it][code];
        }
    }
    var src = 'cmd.' + it + '.' + code;
    if ($('#' + id).attr(src) != 1) {
        $('#' + id).attr(src, 1);
        $('#' + id).append('<span llang="' + src + '">' + cmd[it][code] + '</span>');
    }
    return code;
}


function setListViewHeight(obj, sub) {
    var item = $(obj);
    var gadj = item.attr('adj');
    var id = item.attr('id');
    if (!gadj) gadj = 0;
    if (!sub) sub = 0;
    var adj = parseInt(gadj) + sub;
    var gridWidget = $('#' + id).data('kendoListView');
    if (gridWidget) {
        gridWidget.wrapper.height(app.conheight - adj);
        gridWidget.resize(true);
    }
}

function setTableHeight(obj, sub) {
    var item = $(obj);
    var gadj = item.attr('adj');
    var id = item.attr('id');
    if (!gadj) gadj = 0;
    if (!sub) sub = 0;
    var adj = parseInt(gadj) + sub;
    var gridWidget = $('#' + id).data('kendoGrid');
    if (gridWidget) {
        gridWidget.wrapper.height(app.conheight - adj);
        gridWidget.resize(true);
    }
}
function setContainerHeight(obj, sub) {
    var gadj = obj.attr('adj');
    if (!gadj) gadj = 0;
    if (!sub) sub = 0;
    var adj = parseInt(gadj) + sub;
    if (obj.attr('dlg-page') == '1' && app.dlgheight) {
        obj.height(app.dlgheight - adj);
    } else {
        obj.height(app.conheight - adj);
    }
    // obj.css('overflow', 'auto');
}

function setHomeContainerView() {
    var adj = 0;
    if (app.container_home) {
        wnd = $(app.container_home);
        adj += app.conheight - wnd.height();
    }

    $('.home-container').each(function () {
        setContainerHeight($(this), adj);
    });
}

function setContainerView(id) {
    $('.top-container').each(function () {
        setContainerHeight($(this), 40);
    });
}
function setDataCardView() {
    $('.page-table').each(function () {
        var id = $(this).attr('id');
        if (id && id.indexOf('table') >= 0) {
            setTableHeight(this, 0);
        }
    });
    $('.list-table').each(function () {
        setListViewHeight(this, 0);
    });
}

function onDoResize() {
    setHomeContainerView();
    setContainerView();
    setDataCardView();
}

function onIkkiResize() {
    app.height = Math.ceil($(window).height());
    app.width = Math.ceil($(window).width());
    if ($(window).width() < 768) {
        app.conheight = Math.ceil($(window).height() - 0);
        app.conwidth = Math.ceil($(window).width());
    } else {
        app.conheight = Math.ceil($(window).height() - 0);
        app.conwidth = Math.ceil($(window).width());
    }
    $('#content-main').css('height', app.conheight);
    $('#page-container').css('height', app.conheight);
    // $('.J_iframe').css('height', app.conheight );
    if (window.screen.height != $(document).height()) {
        $('#full-screen').css('display', 'none');
        $('#aside').width('');
    }

    // $("#path").width($(window).width() - $('#aside').width() - 450);
    onDoResize();
}

$(window).bind("load resize", function () {
    onIkkiResize();
});


function showUsrTree(uid, pid, pnav) {
    var role = sessionStorage.getItem('roleid');
    //	hide usr
    if (role.indexOf('R133') >= 0 || role.indexOf('R02') >= 0) {
        $(uid).css('display', 'none');
        $(uid).css('height', app.conheight + 'px');
        $(pid).css('left', '0px');
        if (pnav) {
            $(pnav).css('display', 'none');
            $(pnav).css('left', '-220px');
        }
    } else {
        $(uid).css('display', '');
        $(uid).css('height', app.conheight + 'px');
        $(pid).css('left', '220px');
        if (pnav) {
            $(pnav).css('display', '');
            $(pnav).css('left', '220px');
        }
    }
}

function usr_filter_change(inp, tid) {
    $(inp).keyup(function (e) {
        var filterText = $(this).val();

        if (filterText !== "") {
            $(tid + " .k-group .k-group .k-in").closest("li").hide();
            $(tid + " .k-group").closest("li").hide();
            $(tid + " .k-in:contains(" + filterText + ")").each(function () {
                $(this).parents("ul, li").each(function () {
                    var treeView = $(tid).data("kendoTreeView");
                    treeView.expand($(this).parents("li"));
                    $(this).show();
                });
            });
            $(tid + " .k-group .k-in:contains(" + filterText + ")").each(function () {
                $(this).parents("ul, li").each(function () {
                    $(this).show();
                });
            });
        }
        else {
            $(tid + " .k-group").find("li").show();
            var nodes = $(tid + " > .k-group > li");

            $.each(nodes, function (i, val) {
                if (nodes[i].getAttribute("data-expanded") == null) {
                    $(nodes[i]).find("li").hide();
                }
            });

        }
    });
}



function chkshowUsrTree() {
    var ctrl = sessionStorage.getItem('ctrlid');
    //	hide usr
    if (ctrl == '000800' || ctrl == '000080' || ctrl == '000008') {
        return 0;
    } else {
        return 1;
    }
}


var imgReady = (function () {
    var list = [], intervalId = null,

        // 用来执行队列  
        tick = function () {
            var i = 0;
            for (; i < list.length; i++) {
                list[i].end ? list.splice(i--, 1) : list[i]();
            };
            !list.length && stop();
        },

        // 停止所有定时器队列  
        stop = function () {
            clearInterval(intervalId);
            intervalId = null;
        };

    return function (url, ready, load, error) {
        var onready, width, height, newWidth, newHeight,
            img = new Image();

        img.src = url;

        // 如果图片被缓存，则直接返回缓存数据  
        if (img.complete) {
            ready.call(img);
            load && load.call(img);
            return;
        };

        width = img.width;
        height = img.height;

        // 加载错误后的事件  
        img.onerror = function () {
            error && error.call(img);
            onready.end = true;
            img = img.onload = img.onerror = null;
        };

        // 图片尺寸就绪  
        onready = function () {
            newWidth = img.width;
            newHeight = img.height;
            if (newWidth !== width || newHeight !== height ||
                // 如果图片已经在其他地方加载可使用面积检测  
                newWidth * newHeight > 1024
            ) {
                ready.call(img);
                onready.end = true;
            };
        };
        onready();

        // 完全加载完毕的事件  
        img.onload = function () {
            // onload在定时器时间差范围内可能比onready快  
            // 这里进行检查并保证onready优先执行  
            !onready.end && onready();

            load && load.call(img);

            // IE gif动画会循环执行onload，置空onload即可  
            img = img.onload = img.onerror = null;
        };

        // 加入队列中定期执行  
        if (!onready.end) {
            list.push(onready);
            // 无论何时只允许出现一个定时器，减少浏览器性能损耗  
            if (intervalId === null) intervalId = setInterval(tick, 40);
        };
    };
})();

function logout_confirm() {
    confirmMsg(__tr_o("index_hid", 'index.info.logout'), __tr_o('index_hide', 'index.alert.logout'), "question", logout);
}
// 退出登录
function logout() {
    var lang = getLangCode();
    sessionStorage.clear();
    if (lang) {
        sessionStorage.setItem('lang_code', lang);
    }
    location.href = path + 'login.html';
}