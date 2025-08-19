
var ver_usrmsg = '1.0.0';
// 提醒初始化
function initNotice() {
    var noticeHTML =
        '<div id="noticeTabStrip">' +
            '<ul>' +
                '<li id="notificationTab"><i class="fas fa-volume-up"></i>报警</li>' +
                '<li id="updatingTab"><i class="fas fa-user-clock"></i>通知</li>' +
                '<li id="toDoTab"><i class="fas fa-calendar-check"></i>待办</li>' +
                '<span id="noticeTabLine"></span>' +
            '</ul>' +
            '<div>' +
                '<div class="d-flex" id="systemNotification"></div>' +
                '<div class="notice-tools">' +
                    '<a href="javascript:linkTo(\'/users/\', \'notice\');"><i class="fas fa-history"></i>查看历史</a>' +
                    '<a href="javascript:noticeReadAll(\'systemNotification\', \'notificationTab\');"><i class="fas fa-eye"></i>全部已读</a>' +
                '</div>' +
            '</div>' +
            '<div>' +
                '<div class="d-flex" id="userUpdating"></div>' +
                '<div class="notice-tools">' +
                    '<a href="javascript:linkTo(\'/users/\', \'notice\');"><i class="fas fa-history"></i>查看历史</a>' +
                    '<a href="javascript:noticeReadAll(\'userUpdating\', \'updatingTab\');"><i class="fas fa-eye"></i>全部已读</a>' +
                '</div>' +
            '</div>' +
            '<div>' +
                '<div class="d-flex" id="toDoItems"></div>' +
                '<div class="notice-tools">' +
                    '<a href="javascript:linkTo(\'/users/\', \'notice\');"><i class="fas fa-history"></i>查看历史</a>' +
                    '<a href="javascript:noticeReadAll(\'toDoItems\', \'toDoTab\');"><i class="fas fa-eye"></i>全部已读</a>' +
                '</div>' +
            '</div>' +
        '</div>';
    $('#noticeBox').html(noticeHTML);
    $('#noticeTabStrip').kendoTabStrip({
        animation: false,
        select: function (e) {
            var noticeType = $(e.contentElement).find('div').first().attr('id');
            if (noticeType === 'systemNotification') {
                getSystemNotification();
            } else if (noticeType === 'userUpdating') {
                getUserUpdating();
            } else if (noticeType === 'toDoItems') {
                getToDoItems();
            }
        }
    }).data('kendoTabStrip').select(0);
    $('#usrTree').html(noticeHTML);
}

// 提醒获取
function getNotice() {
    // $.fn.ajaxPost({
    //     ajaxUrl: noticeUrl,
    //     succeed: function (res) {
    //         $('#menuH, #menuV').find('.links-notice sup').remove();
    //         $('#noticeTabStrip').find('.k-tabstrip-items .badge').remove();
    //         var total = res.systemNotificationTotal + res.userUpdatingTotal + res.toDoItemsTotal;
    //         if (total > 0 && total < 100) {
    //             $('#menuH, #menuV').find('.links-notice > .k-link .fa-bell').after('<sup class="theme-m-bg">' + total + '</sup>');
    //         } else if (total >= 100) {
    //             $('#menuH, #menuV').find('.links-notice > .k-link .fa-bell').after('<sup class="theme-m-bg font-weight-bold">&middot;&middot;&middot;</sup>');
    //         }
    //         if (res.systemNotificationTotal > 0) {
    //             $('#notificationTab > .k-link').append('<span class="badge theme-l">' + res.systemNotificationTotal + '</span>');
    //         }
    //         if (res.userUpdatingTotal > 0) {
    //             $('#updatingTab > .k-link').append('<span class="badge theme-l">' + res.userUpdatingTotal + '</span>');
    //         }
    //         if (res.toDoItemsTotal > 0) {
    //             $('#toDoTab > .k-link').append('<span class="badge theme-l">' + res.toDoItemsTotal + '</span>');
    //         }
    //     }
    // });
}

// 新提醒数量计算
function getNoticeNum() {
    var noticeNum = 0;
    $.each($('#noticeTabStrip').find('.k-tabstrip-items .badge'), function () {
        noticeNum += Number($(this).text());
    });
    if ($('#menuH, #menuV').find('.links-notice sup').length === 0) {
        $('#menuH, #menuV').find('.links-notice > .k-link .fa-bell').after('<sup class="theme-m-bg"></sup>');
    }
    if (noticeNum > 0 && noticeNum < 100) {
        $('#menuH, #menuV').find('.links-notice sup').removeClass('font-weight-bold').text(noticeNum);
    } else if (noticeNum >= 100) {
        $('#menuH, #menuV').find('.links-notice sup').addClass('font-weight-bold').text('&middot;&middot;&middot;');
    } else {
        $('#menuH, #menuV').find('.links-notice sup').remove();
    }
}

// 系统通知获取
function getSystemNotification() {
    // if ($('#systemNotification').data('kendoListView')) {
    //     $('#systemNotification').data('kendoListView').dataSource.read();
    // } else {
    //     $('#systemNotification').kendoListView({
    //         bordered: false,
    //         borders: 'horizontal',
    //         dataSource: {
    //             transport: {
    //                 read: function (options) {
    //                     $.fn.ajaxPost({
    //                         ajaxData: {
    //                             type: 'systemNotification'
    //                         },
    //                         ajaxUrl: systemNotificationUrl,
    //                         succeed: function (res) {
    //                             $('#notificationTab').find('.badge').remove();
    //                             options.success(res);
    //                             // if (res.systemNotification.length > 0) {
    //                             //     $('#notificationTab > .k-link').append('<span class="badge theme-l">' + res.systemNotification.length + '</span>');
    //                             //     getNoticeNum();
    //                             // } else {
    //                             //     $('#systemNotification').html('<div class="blank">暂时没有新的系统通知~</div>');
    //                             // }
    //                             $('#systemNotification').html('<div class="blank">暂时没有新的系统通知~</div>');
    //                         },
    //                         failed: function (res) {
    //                             options.error(res);
    //                         }
    //                     });
    //                 }
    //             },
    //             schema: {
    //                 total: function (res) {
    //                     return res.systemNotification.length;
    //                 },
    //                 data: 'systemNotification',
    //                 model: {
    //                     id: 'id',
    //                     fields: {
    //                         avatar: { type: 'string' },
    //                         title: { type: 'string' },
    //                         content: { type: 'string' },
    //                         time: { type: 'string' },
    //                         unread: { type: 'boolean' }
    //                     }
    //                 }
    //             },
    //             pageSize: 6
    //         },
    //         height: 500,
    //         scrollable: 'endless',
    //         selectable: true,
    //         template:
    //             '<div class="k-listview-item media">' +
    //                 '<figure class="theme-m-bg">' +
    //                     '<i class="fab fa-#= avatar #"></i>' +
    //                 '</figure>' +
    //                 '<div class="media-body# if (unread) { # unread# } #">' +
    //                     '<h5>#= title #</h5>' +
    //                     '<p>#= content #</p>' +
    //                     '<time>#= time #</time>' +
    //                 '</div>' +
    //             '</div>',
    //         change: function (e) {
    //             // 系统通知已读
    //             if ($(e.sender.select()).find('.media-body').hasClass('unread')) {
    //                 $.fn.ajaxPost({
    //                     ajaxData: {
    //                         id: e.sender.dataItem(e.sender.select()).id,
    //                         type: 'systemNotification'
    //                     },
    //                     ajaxUrl: noticeReadUrl,
    //                     succeed: function () {
    //                         $(e.sender.select()).find('.media-body').removeClass('unread').find('.theme-m').removeClass('theme-m');
    //                         var badgeDom = $('#notificationTab').find('.badge');
    //                         if (badgeDom.text() === '1') {
    //                             badgeDom.remove();
    //                         } else {
    //                             badgeDom.text(Number(badgeDom.text()) - 1);
    //                         }
    //                         getNoticeNum();
    //                     },
    //                     failed: function () {
    //                         alertMsg('标记已读出错！', 'error');
    //                     }
    //                 });
    //             }
    //         }
    //     });
    // }
}

// 个人动态获取
function getUserUpdating() {
    // if ($('#userUpdating').data('kendoListView')) {
    //     $('#userUpdating').data('kendoListView').dataSource.read();
    // } else {
    //     $('#userUpdating').kendoListView({
    //         bordered: false,
    //         borders: 'horizontal',
    //         dataSource: {
    //             transport: {
    //                 read: function (options) {
    //                     $.fn.ajaxPost({
    //                         ajaxData: {
    //                             type: 'userUpdating'
    //                         },
    //                         ajaxUrl: userUpdatingUrl,
    //                         succeed: function (res) {
    //                             $('#updatingTab').find('.badge').remove();
    //                             options.success(res);
    //                             // if (res.userUpdating.length > 0) {
    //                             //     $('#updatingTab > .k-link').append('<span class="badge theme-l">' + res.userUpdating.length + '</span>');
    //                             //     getNoticeNum();
    //                             // } else {
    //                             //     $('#userUpdating').html('<div class="blank">暂时没有新的个人动态~</div>');
    //                             // }
    //                             $('#userUpdating').html('<div class="blank">暂时没有新的个人动态~</div>');
    //                         },
    //                         failed: function (res) {
    //                             options.error(res);
    //                         }
    //                     });
    //                 }
    //             },
    //             schema: {
    //                 total: function (res) {
    //                     return res.userUpdating.length;
    //                 },
    //                 data: 'userUpdating',
    //                 model: {
    //                     id: 'id',
    //                     fields: {
    //                         avatar: { type: 'string' },
    //                         nickName: { type: 'string' },
    //                         title: { type: 'string' },
    //                         content: { type: 'string' },
    //                         time: { type: 'string' },
    //                         unread: { type: 'boolean' }
    //                     }
    //                 }
    //             },
    //             pageSize: 6
    //         },
    //         height: 500,
    //         scrollable: 'endless',
    //         selectable: true,
    //         template:
    //             '<div class="k-listview-item media">' +
    //                 '<img src="#= avatar #" alt="#= nickName #">' +
    //                 '<div class="media-body# if (unread) { # unread# } #">' +
    //                     '<h5>#= title #</h5>' +
    //                     '<p>#= content #</p>' +
    //                     '<time>#= time #</time>' +
    //                 '</div>' +
    //             '</div>',
    //         change: function (e) {
    //             // 个人动态已读
    //             if ($(e.sender.select()).find('.media-body').hasClass('unread')) {
    //                 $.fn.ajaxPost({
    //                     ajaxData: {
    //                         id: e.sender.dataItem(e.sender.select()).id,
    //                         type: 'userUpdating'
    //                     },
    //                     ajaxUrl: noticeReadUrl,
    //                     succeed: function () {
    //                         $(e.sender.select()).find('.media-body').removeClass('unread').find('.theme-m').removeClass('theme-m');
    //                         var badgeDom = $('#updatingTab').find('.badge');
    //                         if (badgeDom.text() === '1') {
    //                             badgeDom.remove();
    //                         } else {
    //                             badgeDom.text(Number(badgeDom.text()) - 1);
    //                         }
    //                         getNoticeNum();
    //                     },
    //                     failed: function () {
    //                         alertMsg('标记已读出错！', 'error');
    //                     }
    //                 });
    //             }
    //         }
    //     });
    // }
}

// 待办事项获取
function getToDoItems() {
    // if ($('#toDoItems').data('kendoListView')) {
    //     $('#toDoItems').data('kendoListView').dataSource.read();
    // } else {
    //     $('#toDoItems').kendoListView({
    //         bordered: false,
    //         borders: 'horizontal',
    //         dataSource: {
    //             transport: {
    //                 read: function (options) {
    //                     $.fn.ajaxPost({
    //                         ajaxData: {
    //                             type: 'toDoItems'
    //                         },
    //                         ajaxUrl: toDoItemsUrl,
    //                         succeed: function (res) {
    //                             $('#toDoTab').find('.badge').remove();
    //                             options.success(res);
    //                             // if (res.toDoItems.length > 0) {
    //                             //     $('#toDoTab > .k-link').append('<span class="badge theme-l">' + res.toDoItems.length + '</span>');
    //                             //     getNoticeNum();
    //                             // } else {
    //                             //     $('#toDoItems').html('<div class="blank">暂时没有新的待办事项~</div>');
    //                             // }
    //                             $('#toDoItems').html('<div class="blank">暂时没有新的待办事项~</div>');
    //                         },
    //                         failed: function (res) {
    //                             options.error(res);
    //                         }
    //                     });
    //                 }
    //             },
    //             schema: {
    //                 total: function (res) {
    //                     return res.toDoItems.length;
    //                 },
    //                 data: 'toDoItems',
    //                 model: {
    //                     id: 'id',
    //                     fields: {
    //                         state: { type: 'string' },
    //                         stateType: { type: 'string' },
    //                         title: { type: 'string' },
    //                         content: { type: 'string' },
    //                         time: { type: 'string' },
    //                         unread: { type: 'boolean' }
    //                     }
    //                 }
    //             },
    //             pageSize: 6
    //         },
    //         height: 500,
    //         scrollable: 'endless',
    //         selectable: true,
    //         template:
    //             '<div class="k-listview-item media">' +
    //                 '<div class="media-body# if (unread) { # unread# } #">' +
    //                     '<h5><em class="k-tooltip-# if (stateType === \'1\') { #success# } else if (stateType === \'2\') { #info# } else if (stateType === \'3\') { #warning# } else if (stateType === \'4\') { #error# } else { #normal# } #">#= state #</em>#= title #</h5>' +
    //                     '<p>#= content #</p>' +
    //                     '<time>#= time #</time>' +
    //                 '</div>' +
    //             '</div>',
    //         change: function (e) {
    //             // 待办事项已读
    //             if ($(e.sender.select()).find('.media-body').hasClass('unread')) {
    //                 $.fn.ajaxPost({
    //                     ajaxData: {
    //                         id: e.sender.dataItem(e.sender.select()).id,
    //                         type: 'toDoItems'
    //                     },
    //                     ajaxUrl: noticeReadUrl,
    //                     succeed: function () {
    //                         $(e.sender.select()).find('.media-body').removeClass('unread').find('.theme-m').removeClass('theme-m');
    //                         var badgeDom = $('#toDoTab').find('.badge');
    //                         if (badgeDom.text() === '1') {
    //                             badgeDom.remove();
    //                         } else {
    //                             badgeDom.text(Number(badgeDom.text()) - 1);
    //                         }
    //                         getNoticeNum();
    //                     },
    //                     failed: function () {
    //                         alertMsg('标记已读出错！', 'error');
    //                     }
    //                 });
    //             }
    //         }
    //     });
    // }
}

// 提醒全部已读
function noticeReadAll(type, tab) {
    $.fn.ajaxPost({
        ajaxData: {
            type: type
        },
        ajaxUrl: noticeReadAllUrl,
        succeed: function () {
            $('#' + type).find('.media-body').removeClass('unread').find('.theme-m').removeClass('theme-m');
            $('#' + tab).find('.badge').remove();
            getNoticeNum();
        },
        failed: function () {
            alertMsg('标记全部已读出错！', 'error');
        }
    });
}



// // 提醒初始化
// function initNotice(vid)
// {
// 	$.fn.invoke({
// 		txncode : '800202',
// 		loading : 1,
// 		showAlert : 1,
// 		body : { chnl:'web', node:'menu',path:'usr.umsg',deep:1 },
// 		succeed: function (rsp,body) {
// 			if(!body.data) {
// 				body.data = [];
// 			}
//             var txt;
// 			for( var it in body.data ) {
//                 var item = body.data[it];
//                 item.text = item.icon;
//                 item.text += '<span llang="' + item.llang + '">' + tget(llang, item.llang) + '</span>';
//                 item.encoded = false;
// 			}
//             showNotice(vid, body.data);
//             __trload();
// 		},
// 		failed: function (res) {
// 		}
//     });
// }
// function showNotice(vid, data) {
//     var act = ' class="k-state-active"';
//     var noticeHTML =
//         '<div id="' + vid + '_tabstrip" class="home-container" adj="0">' +
//             '<ul>' ;
//     for(var it in data) {
//         item = data[it];
//         noticeHTML += '<li vid="' + vid + '_' + item.name + '_tab" ' + act + '>' + item.text + '</li>'
//         act = '';
//     }
//     noticeHTML += '<span id="noticeTabLine"></span>' +
//             '</ul>';

//     for(var it in data) {
//         item = data[it];
//         noticeHTML += '<div>'+
//             '<div class="d-flex list-table" adj="75"'+
//             ' id="' + vid + '_' + item.name + '"'+
//             ' dir="' + item.directory + '"'+
//             ' file="' + item.location + '"'+
//             '></div>' +
//             '<div class="notice-tools">' +
//                 '<a href="javascript:linkTo(\'/usr/\', \'usrmsg\');"><i class="fas fa-history"></i>查看历史</a>' +
//                 '<a href="javascript:noticeReadAll(\'systemNotification\', \'notificationTab\');"><i class="fas fa-eye"></i>全部已读</a>' +
//             '</div>' +
//         '</div>'
//     }

//     noticeHTML += '</div>';
//     $('#' + vid).html(noticeHTML);
//     $('#' + vid + '_tabstrip').kendoTabStrip({
//         animation: false,
//         select: function (e) {
//             var obj = $(e.contentElement).find('div').first();
// 			//showTabStripItem(obj, obj.attr('id'), obj.attr('dir'), obj.attr('file'))
//         }
//     }).data('kendoTabStrip');
// }


// // 提醒获取
// function getNotice() {
//     $.fn.ajaxPost( {
//         ajaxUrl: noticeUrl,
//         succeed: function (res) {
//             $('#menuH, #menuV').find('.links-notice sup').remove();
//             $('#noticeTabStrip').find('.k-tabstrip-items .badge').remove();
//             var total = res.systemNotificationTotal + res.userUpdatingTotal + res.toDoItemsTotal;
//             if (total > 0 && total < 100) {
//                 $('#menuH, #menuV').find('.links-notice > .k-link .fa-bell').after('<sup class="theme-m-bg">' + total + '</sup>');
//             } else if (total >= 100) {
//                 $('#menuH, #menuV').find('.links-notice > .k-link .fa-bell').after('<sup class="theme-m-bg font-weight-bold">&middot;&middot;&middot;</sup>');
//             }
//             if (res.systemNotificationTotal > 0) {
//                 $('#notificationTab > .k-link').append('<span class="badge theme-l">' + res.systemNotificationTotal + '</span>');
//             }
//             if (res.userUpdatingTotal > 0) {
//                 $('#updatingTab > .k-link').append('<span class="badge theme-l">' + res.userUpdatingTotal + '</span>');
//             }
//             if (res.toDoItemsTotal > 0) {
//                 $('#toDoTab > .k-link').append('<span class="badge theme-l">' + res.toDoItemsTotal + '</span>');
//             }
//         }
//     });
// }

// // 新提醒数量计算
// function getNoticeNum() {
//     var noticeNum = 0;
//     $.each($('#noticeTabStrip').find('.k-tabstrip-items .badge'), function () {
//         noticeNum += Number($(this).text());
//     });
//     if ($('#menuH, #menuV').find('.links-notice sup').length === 0) {
//         $('#menuH, #menuV').find('.links-notice > .k-link .fa-bell').after('<sup class="theme-m-bg"></sup>');
//     }
//     if (noticeNum > 0 && noticeNum < 100) {
//         $('#menuH, #menuV').find('.links-notice sup').removeClass('font-weight-bold').text(noticeNum);
//     } else if (noticeNum >= 100) {
//         $('#menuH, #menuV').find('.links-notice sup').addClass('font-weight-bold').text('&middot;&middot;&middot;');
//     } else {
//         $('#menuH, #menuV').find('.links-notice sup').remove();
//     }
// }

// // 系统通知获取
// function getSystemNotification() {
//     if ($('#systemNotification').data('kendoListView')) {
//         $('#systemNotification').data('kendoListView').dataSource.read();
//     } else {
//         $('#systemNotification').kendoListView({
//             bordered: false,
//             borders: 'horizontal',
//             dataSource: {
//                 transport: {
//                     read: function (options) {
//                         $.fn.ajaxPost({
//                             ajaxData: {
//                                 type: 'systemNotification'
//                             },
//                             ajaxUrl: systemNotificationUrl,
//                             succeed: function (res) {
//                                 $('#notificationTab').find('.badge').remove();
//                                 options.success(res);
//                                 // if (res.systemNotification.length > 0) {
//                                 //     $('#notificationTab > .k-link').append('<span class="badge theme-l">' + res.systemNotification.length + '</span>');
//                                 //     getNoticeNum();
//                                 // } else {
//                                 //     $('#systemNotification').html('<div class="blank">暂时没有新的系统通知~</div>');
//                                 // }
//                                 $('#systemNotification').html('<div class="blank">暂时没有新的系统通知~</div>');
//                             },
//                             failed: function (res) {
//                                 options.error(res);
//                             }
//                         });
//                     }
//                 },
//                 schema: {
//                     total: function (res) {
//                         return res.systemNotification.length;
//                     },
//                     data: 'systemNotification',
//                     model: {
//                         id: 'id',
//                         fields: {
//                             avatar: { type: 'string' },
//                             title: { type: 'string' },
//                             content: { type: 'string' },
//                             time: { type: 'string' },
//                             unread: { type: 'boolean' }
//                         }
//                     }
//                 },
//                 pageSize: 6
//             },
//             height:app.conheight - 74,
//             scrollable: 'endless',
//             selectable: true,
//             template:
//                 '<div class="k-listview-item media">' +
//                     '<figure class="theme-m-bg">' +
//                         '<i class="fab fa-#= avatar #"></i>' +
//                     '</figure>' +
//                     '<div class="media-body# if (unread) { # unread# } #">' +
//                         '<h5>#= title #</h5>' +
//                         '<p>#= content #</p>' +
//                         '<time>#= time #</time>' +
//                     '</div>' +
//                 '</div>',
//             change: function (e) {
//                 // 系统通知已读
//                 if ($(e.sender.select()).find('.media-body').hasClass('unread')) {
//                     $.fn.ajaxPost({
//                         ajaxData: {
//                             id: e.sender.dataItem(e.sender.select()).id,
//                             type: 'systemNotification'
//                         },
//                         ajaxUrl: noticeReadUrl,
//                         succeed: function () {
//                             $(e.sender.select()).find('.media-body').removeClass('unread').find('.theme-m').removeClass('theme-m');
//                             var badgeDom = $('#notificationTab').find('.badge');
//                             if (badgeDom.text() === '1') {
//                                 badgeDom.remove();
//                             } else {
//                                 badgeDom.text(Number(badgeDom.text()) - 1);
//                             }
//                             getNoticeNum();
//                         },
//                         failed: function () {
//                             alertMsg('标记已读出错！', 'error');
//                         }
//                     });
//                 }
//             }
//         });
//     }
// }

// // 个人动态获取
// function getUserUpdating() {
//     if ($('#userUpdating').data('kendoListView')) {
//         $('#userUpdating').data('kendoListView').dataSource.read();
//     } else {
//         $('#userUpdating').kendoListView({
//             bordered: false,
//             borders: 'horizontal',
//             dataSource: {
//                 transport: {
//                     read: function (options) {
//                         $.fn.ajaxPost({
//                             ajaxData: {
//                                 type: 'userUpdating'
//                             },
//                             ajaxUrl: userUpdatingUrl,
//                             succeed: function (res) {
//                                 $('#updatingTab').find('.badge').remove();
//                                 options.success(res);
//                                 // if (res.userUpdating.length > 0) {
//                                 //     $('#updatingTab > .k-link').append('<span class="badge theme-l">' + res.userUpdating.length + '</span>');
//                                 //     getNoticeNum();
//                                 // } else {
//                                 //     $('#userUpdating').html('<div class="blank">暂时没有新的个人动态~</div>');
//                                 // }
//                                 $('#userUpdating').html('<div class="blank">暂时没有新的个人动态~</div>');
//                             },
//                             failed: function (res) {
//                                 options.error(res);
//                             }
//                         });
//                     }
//                 },
//                 schema: {
//                     total: function (res) {
//                         return res.userUpdating.length;
//                     },
//                     data: 'userUpdating',
//                     model: {
//                         id: 'id',
//                         fields: {
//                             avatar: { type: 'string' },
//                             nickName: { type: 'string' },
//                             title: { type: 'string' },
//                             content: { type: 'string' },
//                             time: { type: 'string' },
//                             unread: { type: 'boolean' }
//                         }
//                     }
//                 },
//                 pageSize: 6
//             },
//             height:app.conheight - 74,
//             scrollable: 'endless',
//             selectable: true,
//             template:
//                 '<div class="k-listview-item media">' +
//                     '<img src="#= avatar #" alt="#= nickName #">' +
//                     '<div class="media-body# if (unread) { # unread# } #">' +
//                         '<h5>#= title #</h5>' +
//                         '<p>#= content #</p>' +
//                         '<time>#= time #</time>' +
//                     '</div>' +
//                 '</div>',
//             change: function (e) {
//                 // 个人动态已读
//                 if ($(e.sender.select()).find('.media-body').hasClass('unread')) {
//                     $.fn.ajaxPost({
//                         ajaxData: {
//                             id: e.sender.dataItem(e.sender.select()).id,
//                             type: 'userUpdating'
//                         },
//                         ajaxUrl: noticeReadUrl,
//                         succeed: function () {
//                             $(e.sender.select()).find('.media-body').removeClass('unread').find('.theme-m').removeClass('theme-m');
//                             var badgeDom = $('#updatingTab').find('.badge');
//                             if (badgeDom.text() === '1') {
//                                 badgeDom.remove();
//                             } else {
//                                 badgeDom.text(Number(badgeDom.text()) - 1);
//                             }
//                             getNoticeNum();
//                         },
//                         failed: function () {
//                             alertMsg('标记已读出错！', 'error');
//                         }
//                     });
//                 }
//             }
//         });
//     }
// }

// // 待办事项获取
// function getToDoItems() {
//     if ($('#toDoItems').data('kendoListView')) {
//         $('#toDoItems').data('kendoListView').dataSource.read();
//     } else {
//         $('#toDoItems').kendoListView({
//             bordered: false,
//             borders: 'horizontal',
//             dataSource: {
//                 transport: {
//                     read: function (options) {
//                         $.fn.ajaxPost({
//                             ajaxData: {
//                                 type: 'toDoItems'
//                             },
//                             ajaxUrl: toDoItemsUrl,
//                             succeed: function (res) {
//                                 $('#toDoTab').find('.badge').remove();
//                                 options.success(res);
//                                 // if (res.toDoItems.length > 0) {
//                                 //     $('#toDoTab > .k-link').append('<span class="badge theme-l">' + res.toDoItems.length + '</span>');
//                                 //     getNoticeNum();
//                                 // } else {
//                                 //     $('#toDoItems').html('<div class="blank">暂时没有新的待办事项~</div>');
//                                 // }
//                                 $('#toDoItems').html('<div class="blank">暂时没有新的待办事项~</div>');
//                             },
//                             failed: function (res) {
//                                 options.error(res);
//                             }
//                         });
//                     }
//                 },
//                 schema: {
//                     total: function (res) {
//                         return res.toDoItems.length;
//                     },
//                     data: 'toDoItems',
//                     model: {
//                         id: 'id',
//                         fields: {
//                             state: { type: 'string' },
//                             stateType: { type: 'string' },
//                             title: { type: 'string' },
//                             content: { type: 'string' },
//                             time: { type: 'string' },
//                             unread: { type: 'boolean' }
//                         }
//                     }
//                 },
//                 pageSize: 6
//             },
//             height:app.conheight - 74,
//             scrollable: 'endless',
//             selectable: true,
//             template:
//                 '<div class="k-listview-item media">' +
//                     '<div class="media-body# if (unread) { # unread# } #">' +
//                         '<h5><em class="k-tooltip-# if (stateType === \'1\') { #success# } else if (stateType === \'2\') { #info# } else if (stateType === \'3\') { #warning# } else if (stateType === \'4\') { #error# } else { #normal# } #">#= state #</em>#= title #</h5>' +
//                         '<p>#= content #</p>' +
//                         '<time>#= time #</time>' +
//                     '</div>' +
//                 '</div>',
//             change: function (e) {
//                 // 待办事项已读
//                 if ($(e.sender.select()).find('.media-body').hasClass('unread')) {
//                     $.fn.ajaxPost({
//                         ajaxData: {
//                             id: e.sender.dataItem(e.sender.select()).id,
//                             type: 'toDoItems'
//                         },
//                         ajaxUrl: noticeReadUrl,
//                         succeed: function () {
//                             $(e.sender.select()).find('.media-body').removeClass('unread').find('.theme-m').removeClass('theme-m');
//                             var badgeDom = $('#toDoTab').find('.badge');
//                             if (badgeDom.text() === '1') {
//                                 badgeDom.remove();
//                             } else {
//                                 badgeDom.text(Number(badgeDom.text()) - 1);
//                             }
//                             getNoticeNum();
//                         },
//                         failed: function () {
//                             alertMsg('标记已读出错！', 'error');
//                         }
//                     });
//                 }
//             }
//         });
//     }
// }

// // 提醒全部已读
// function noticeReadAll(type, tab) {
//     $.fn.ajaxPost({
//         ajaxData: {
//             type: type
//         },
//         ajaxUrl: noticeReadAllUrl,
//         succeed: function () {
//             $('#' + type).find('.media-body').removeClass('unread').find('.theme-m').removeClass('theme-m');
//             $('#' + tab).find('.badge').remove();
//             getNoticeNum();
//         },
//         failed: function () {
//             alertMsg('标记全部已读出错！', 'error');
//         }
//     });
// }
