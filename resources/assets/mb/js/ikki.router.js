/*!
 * Kendo UI Admin v1.0.0 by IKKI & Amikoko - https://ikki2000.github.io/
 * Copyright 2018-2021 IKKI Studio
 * Released under the MIT License - https://ikki2000.gitee.io/kendoui-admin-site/LICENSE
 */

/* JS for Router | Written by IKKI | 2018-02-03 */

// // 路由创建
var ver_router = '1.0.1';
var router_init = 0;
var skeleton = '<li class="media"><figure></figure><div class="media-body"><h5></h5><p></p><p></p><p></p></div></li>';

// 路由创建
var router = new kendo.Router({
	   change: function (e) {
		   $('#container').html('<ul id="skeleton">' + new Array(6).join(skeleton) + '</ul>');
		   $('#inProgress').css('display', 'flex');
		   $('#inProgress .progress-bar').removeClass('w-100').addClass('animated');
		//    showPath(e.url.split('/')[e.url.split('/').length - 1]);
	   },
	   routeMissing: function () {
		   error404();
	   }
   }),
   layout = new kendo.Layout('<div id="container"></div>', { wrap: false });

// 路由初始化
router.bind('init', function () {
   $('#section').prepend(layout.render());
});

// 路由路径
router.route('(/:lv1)(/:lv2)(/:lv3)(/:lv4)(/:lv5)', function (lv1, lv2, lv3, lv4, lv5, params) {
	var dt = new Date();
   var lvs = [lv1, lv2, lv3, lv4, lv5],
	   routePath = webType,
	   routeFile = '';
   $.each(lvs, function (i, lv) {
	   if (lv) {
		   routePath += '/' + lv;
		   routeFile = lv;
	   }
   });
   $.get(path + routePath + '.html?dt=' + dt.getTime(), function (temp) {
	   $('#container').html('');
	   $('#template').html(temp);
	   layout.showIn('#container', new kendo.View(routeFile + 'Temp', { wrap: false }), 'fade');
	   $.getScript(path + routePath + '.js?dt=' + dt.getTime(), function () {
		   $('#inProgress .progress-bar').removeClass('animated').addClass('w-100');
		   $('#inProgress').fadeOut();
	   });
   }).fail(function () {
	   error404();
   });
});


// 路由根目录
router.route('/', function () {
	// router.navigate('/mobile/home');
});

// 路由丢失
function error404() {
	debugger;
//    router.navigate('/404');
}

// 路由导航链接
function linkTo(dirs, links) {
   router.navigate(dirs + links);
}

// 路由启动
$(function () {
   router.start();
});

// 路由刷新
function refresh() {
    var dt = new Date();
   $('#container').html('<ul id="skeleton">' + new Array(6).join(skeleton) + '</ul>');
   $('#inProgress').css('display', 'flex');
   $('#inProgress .progress-bar').removeClass('w-100').addClass('animated');
   tokenAuth();
   $.get(path + webType + '/views' + location.hash.split('#')[1] + '.html?t='+dt.getTime(), function (temp) {
	   $('#container').html('');
	   $('#template').html(temp);
	   layout.showIn('#container', new kendo.View(location.hash.split('/')[location.hash.split('/').length - 1] + 'Temp', { wrap: false }), 'fade');
	   $.getScript(path + webType + '/views' + location.hash.split('#')[1] + '.js?t='+dt.getTime(), function () {
		   $('#inProgress .progress-bar').removeClass('animated').addClass('w-100');
		   $('#inProgress').fadeOut();
	   });
   });
}

function linkToMonitor(dirs, links, name, file) {
    showFullScreen();
    $('#home_monitor').css('display', 'block');
    linkToWnd('home_monitor', dirs, file );
}
function hideMonitor(dirs, links, name, file) {
    $('#home_monitor').css('display', 'none');
}

function linkToMod(dirs, links, name, file) {
    //var routePath = dirs + links;// webType + '/views/' + 
    var routePath = webType + '/' + dirs + links;   //  webType + '/views/' + 
    linkToModShow(routePath, links, name, 0, file);
}

function linkNewDialog(dirs, links, name, file) {
    //var routePath = dirs + links;// webType + '/views/' + 
    var routePath = webType + '/' + dirs + links;   //  webType + '/views/' + 
    popCommonDialog(routePath, links, name, 0, file);
}

function linkToModShow(routePath, routeFile, name, mode, file) {
    // 获取标识数据
    var flag = true;
    var fid;
    var tabName = tget(llang, name);
    if (routePath == undefined || $.trim(routePath).length == 0) { alert($(this).attr('id')); return false; }
    var dt = new Date();

    if ($("#container_" + file).length > 0) {
        $('#page-container .tab-cont').each(function () {
            if ($(this).attr('file') == file) {
                $(this).show().siblings('.tab-cont').hide();
                return;
            }
        });
        return;
    }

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
    $.get(path + routePath + '.html?t='+dt.getTime(), function (temp) {
        $('#htab_cont_' + file).html('');
        if (routeFile == 'tabs') {
            temp = temp.replace(/tabs_f/g, 'tabs_f' + file)
        }
        $('#page-container .tab-cont').each(function () {
            if ($(this).attr('file') == file) {
                $(this).show().siblings('.tab-cont').hide();
            }
        });
        $('#template').html(temp);
        layout.showIn('#htab_cont_' + file, new kendo.View(routeFile + 'Temp', { wrap: false }), 'fade');
        $.getScript(path + routePath + '.js?t='+dt.getTime(), function () {
            $('#inProgress .progress-bar').removeClass('animated').addClass('w-100');
            $('#inProgress').fadeOut();
        });
    }).fail(function () {
        var file = '404';
        $.get('/site/views/404.html?t='+dt.getTime(), function (temp) {
            $('#template').html(temp);
            layout.showIn('#htab_cont_' + file, new kendo.View(file + 'Temp', { wrap: false }), 'fade');
            $.getScript($('base').attr('type') + '/views/404.js?t='+dt.getTime(), function () {
                $('#inProgress .progress-bar').removeClass('animated').addClass('w-100');
                $('#inProgress').fadeOut();
            });
        });
    });
}
function linkToWnd(vid, routePath, routeFile) {
    // 获取标识数据
    var flag = true;
    var fid;
    var dt = new Date();
    var wnd = '#' + vid + '_cxt';
    if (routePath == undefined || $.trim(routePath).length == 0) { alert($(this).attr('id')); return false; }
    var routePath = webType + '/' + routePath + routeFile;

    if (app.lwnds[vid]) {
        eval('if(typeof ' + routeFile + '_disappear' + '=== "function")' + routeFile + '_disappear()');
        app.lwnds[vid] = undefined;
    }

    var laystr = '<div id="' + vid + '_cxt" name="' + routeFile + '" data-id="' + routePath + '" class="home-container" style="width:100%" seamless></div>';

    var layout = new kendo.Layout(laystr, { wrap: false });
    $('#' + vid).html(layout.render());

    $(wnd).html('<ul id="skeleton">' + new Array(6).join(skeleton) + '</ul>');
    $.get(path + routePath + '.html?t='+dt.getTime(), function (temp) {
        $(wnd).html('');
        $('#template').html(temp);
        layout.showIn(wnd, new kendo.View(routeFile + 'Temp', { wrap: false }), 'fade');
        $.getScript(path + routePath + '.js?t='+dt.getTime(), function () {
            $('#inProgress .progress-bar').removeClass('animated').addClass('w-100');
            $('#inProgress').fadeOut();
        });
        app.lwnds[vid] = routeFile;
    }).fail(function () {
    });
}
function linkToDialog(vid, routePath, routeFile) {
    // 获取标识数据
    var flag = true;
    var fid;
    var dt = new Date();
    var wnd = '#' + vid + '_cxt';
    if (routePath == undefined || $.trim(routePath).length == 0) { alert($(this).attr('id')); return false; }
    var routePath = routePath + routeFile;

    if (app.lwnds[vid]) {
        eval('if(typeof ' + routeFile + '_disappear' + '=== "function")' + routeFile + '_disappear()');
        app.lwnds[vid] = undefined;
    }

    var laystr = '<div id="' + vid + '_cxt" name="' + routeFile + '" data-id="' + routePath + '" class="home-container" style="width:100%" seamless></div>';

    var layout = new kendo.Layout(laystr, { wrap: false });
    $('#' + vid).html(layout.render());

    $(wnd).html('<ul id="skeleton">' + new Array(6).join(skeleton) + '</ul>');
    $.get(path + routePath + '.html?t='+dt.getTime(), function (temp) {
        $(wnd).html('');
        $('#template').html(temp);
        layout.showIn(wnd, new kendo.View(routeFile + 'Temp', { wrap: false }), 'fade');
        $.getScript(path + routePath + '.js?t='+dt.getTime(), function () {
            $('#inProgress .progress-bar').removeClass('animated').addClass('w-100');
            $('#inProgress').fadeOut();
        });
        app.lwnds[vid] = routeFile;
    }).fail(function () {
    });
}

