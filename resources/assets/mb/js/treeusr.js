
var ver_treeusr = '1.0.0';
var onUserTreeSel = null;
var onLoadRoot = null;
var showAlluser = true;
var usr_tree_seq = 0;

function showUsrTree(){
	var role = sessionStorage.getItem('roleid');
	//	hide usr
	if(role.indexOf('R133') >= 0 || role.indexOf('R02') >= 0){
		return false;
	} else {
		return true;
	}
}
function setHomeUserSelCb(cb) {
	onUserTreeSel = cb;
}
function setUserSelCb(cb) {
	onUserTreeSel = cb;
}
function onUsrTreeSelect(node, cbselect){
	if(cbselect) {
		cbselect(node);
	} else {// if(onUserTreeSel) {
		app.CurUserID = node.id;
		app.CurInstID = node.iid;
		app.CurRootID = node.rid;
		app.CurInstMrk = node.grp_id;
		app.CurUser = node.uname;
		app.CurUserNode = node;
		app.roleid = node.roleid;
		if( node.sum == node.tot ){
			$('#h-dev-sum').html(node.tot);
		} else {
			$('#h-dev-sum').html(node.sum + '/' + node.tot);
		}
		$('#h-dev-inf').html(node.ofl);
		$('#lname').html(node.uname);
		onCurUserChange(node);
	}
}

function initUserTreeView(vid, cbselect){
	$(vid).html('');
	$(vid).kendoTreeView({
		expand: function(e) {
		  var treeview = $(vid).data("kendoTreeView");
		  var node = treeview.dataSource.getByUid(e.node.dataset.uid);
			if(node.init != 1) {
				var opt = {};
				opt.suffix = '01';
				opt.uid = node.id;
				$.fn.invoke({
					txncode : '200104',
					async : true,
					loading : 0,
					showAlert : 0,
					body : opt,
					succeed: function (rsp,body) {
					node.init = 1;
					if(node.items.length > 0) {
						var bar = treeview.findByUid(node.items[0].uid);
						if(bar)	treeview.remove(bar);
					}
					if(body.rows) {
						data = body.rows;
						$.each(data, function (i, item) {
							item.uid = item.id;
							if(item.state == 'closed') {
								item.items = [{id:'load'+usr_tree_seq,text:'loading'}];
							}
							if(item.onl && item.tot && item.ofl)
								item['text'] = item['text'] + "("  + item.ofl + '/' + item.tot + ')';	//	+ item.onl + '/'
							if(!app.iids[item.iid])
								app.iids[item.iid] = item.uname;
						});
						treeview.append(data, treeview.findByUid(node.uid));
					}
				},
				failed: function (res) {
				}
				});
			}
		},
		select: function(e) {
			var treeview = $(vid).data("kendoTreeView");
			var node = treeview.dataSource.getByUid(e.node.dataset.uid);

			onUsrTreeSelect(node,cbselect);
		}
	});
}

function initUserTree(vid, cbselect){
	initUserTreeView(vid, cbselect);
	loadUserTree(vid, cbselect);
}

function usr_filter_change(inp, tid) {        
	$(inp).keyup(function (e) {
		var filterText = $(this).val();

		if (filterText !== "") {
			$(tid + " .k-group .k-in").closest("li").hide();
			$(tid + " .k-group .k-group .k-in").closest("li").hide();
			// $(tid + " .k-group").closest("li").hide();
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

function loadUserTree(vid, cbselect){
	if( app.users ) {

	} else {
		var opt = {};
		opt.suffix = '00';
		if(!app.iids){
			app.iids = {};
		}
	
		$.fn.invoke({
			txncode : '200104',
			async : true,
			loading : 0,
			showAlert : 0,
			body : opt,
			succeed: function (rsp,body) {
			if(body.rows) {
				var rows = [];
				rows = data = body.rows;
				if(data) {
					$.each(data, function (i, item) {
						item.init = 1;
						item.uid = item.id;
						if(item.onl && item.tot && item.ofl)
							item['text'] = item['text'] + "(" + item.ofl + '/' + item.tot + ')';
					});
				}
				body.rows[0].items = body.rows[0].children;
				data = body.rows[0].items;
				if(data) {
					$.each(data, function (i, item) {
						if(item.state == 'closed') {
							item.items = [{id:'load'+usr_tree_seq,text:'loading'}];
							app.iids[item.iid] = item.uname;
						}
						if(item.onl && item.tot && item.ofl)
							item['text'] = item['text'] + "(" + item.ofl + '/' + item.tot + ')';
					});
				}
				
				body.rows[0].init = 1;
				// var treeview = $(vid).data("kendoTreeView");
				// treeview.destroy();
				// initTreeView(vid, cbselect);
				// treeview = $(vid).data("kendoTreeView");
				// treeview.append(body.rows);
				var treeview = $(vid).data("kendoTreeView");
				var inlineDefault = new kendo.data.HierarchicalDataSource({
					data: body.rows
				});
				if(treeview) {
					treeview.setDataSource(inlineDefault);
					var dataItem = treeview.dataItem(".k-item:first");
					treeview.expand(".k-item");
						
					if(rows[0]) {
						if(!cbselect){
							onUsrTreeSelect(rows[0]);
						} else {
							cbselect(rows[0]);
						}
						// app.CurUserID = rows[0].id;
						// app.CurInstID = rows[0].iid;
						// app.CurRootID = rows[0].rid;
						// app.CurInstMrk = rows[0].grp_id;
						// app.roleid = rows[0].roleid;
						// app.CurUser = rows[0].uname;
						// app.CurUserNode = rows[0];
					}
				}
			}
		},
		failed: function (res) {
		}
		});
	}
}



///////////////////////////////////////////////////////////////////////////
function onMchTreeSelect(node, cbselect){
	if(cbselect) {
		cbselect(node);
	} 
}

function initMchTreeView(vid, cbselect){
	$(vid).html('');
	$(vid).kendoTreeView({
		expand: function(e) {
		  var treeview = $(vid).data("kendoTreeView");
		  var node = treeview.dataSource.getByUid(e.node.dataset.uid);
			if(node.init != 1) {
				var opt = {};
				opt.suffix = '01';
				opt.uid = node.id;
				$.fn.invoke({
					txncode : '109328',
					async : true,
					loading : 0,
					showAlert : 0,
					body : opt,
					succeed: function (rsp,body) {
					node.init = 1;
					if(node.items.length > 0) {
						var bar = treeview.findByUid(node.items[0].uid);
						if(bar)	treeview.remove(bar);
					}
					if(body.rows) {
						data = body.rows;
						$.each(data, function (i, item) {
							if(item.state == 'closed') {
								item.items = [{id:'load'+usr_tree_seq,text:'loading'}];
							}
							if(item.onl && item.tot && item.ofl)
								item['text'] = item['text'] + "(" + item.ofl + '/' + item.tot + ')';
							if(!app.iids[item.iid])
								app.iids[item.iid] = item.uname;
						});
						treeview.append(data, treeview.findByUid(node.uid));
					}
				},
				failed: function (res) {
				}
				});
			}
		},
		select: function(e) {
			var treeview = $(vid).data("kendoTreeView");
			var node = treeview.dataSource.getByUid(e.node.dataset.uid);

			onMchTreeSelect(node,cbselect);
		}
	});
}

function initMchTree(vid, cbselect){
	initMchTreeView(vid, cbselect);
	loadMchUserTree(vid, cbselect);
}

function loadMchUserTree(vid, cbselect){
	var opt = {};
	opt.suffix = '00';
	if(!app.iids){
		app.iids = {};
	}

	$.fn.invoke({
        txncode : '109328',
        async : true,
		loading : 0,
		showAlert : 0,
		body : opt,
		succeed: function (rsp,body) {
		if(body.rows) {
			var rows = [];
			rows = data = body.rows;
			if(data) {
				$.each(data, function (i, item) {
				item.init = 1;
					if(item.onl && item.tot && item.ofl)
						item['text'] = item['text'] + "(" + item.ofl + '/' + item.tot + ')';
				});
			}
			body.rows[0].items = body.rows[0].children;
			data = body.rows[0].items;
			if(data) {
				$.each(data, function (i, item) {
					if(item.state == 'closed') {
						item.items = [{id:'load'+usr_tree_seq,text:'loading'}];
						app.iids[item.iid] = item.uname;
					}
					if(item.onl && item.tot && item.ofl)
						item['text'] = item['text'] + "(" + item.ofl + '/' + item.tot + ')';
				});
			}
			
			body.rows[0].init = 1;
			// var treeview = $(vid).data("kendoTreeView");
			// treeview.destroy();
			// initTreeView(vid, cbselect);
			// treeview = $(vid).data("kendoTreeView");
			// treeview.append(body.rows);
			var treeview = $(vid).data("kendoTreeView");
			var inlineDefault = new kendo.data.HierarchicalDataSource({
				data: body.rows
			});
			if(treeview){
				treeview.setDataSource(inlineDefault);
				var dataItem = treeview.dataItem(".k-item:first");
				treeview.expand(".k-item");
					
				if(!cbselect && rows[0]) {
					app.CurUserID = rows[0].id;
					app.CurInstID = rows[0].iid;
					app.CurRootID = rows[0].rid;
					app.CurInstMrk = rows[0].grp_id;
					app.roleid = rows[0].roleid;
					app.CurUser = rows[0].uname;
					app.CurUserNode = rows[0];
				}
			}
		}
	},
	failed: function (res) {
	}
	});
}




///////////////////////////////////////////////////////////////////////////
function onSaleTreeSelect(node, cbselect){
	if(cbselect) {
		cbselect(node);
	} 
}

function initSaleTreeView(vid, cbselect){
	$(vid).html('');
	$(vid).kendoTreeView({
		expand: function(e) {
		  var treeview = $(vid).data("kendoTreeView");
		  var node = treeview.dataSource.getByUid(e.node.dataset.uid);
			if(node.init != 1) {
				var opt = {};
				opt.suffix = '01';
				opt.uid = node.id;
				$.fn.invoke({
					txncode : '109228',
					async : true,
					loading : 0,
					showAlert : 0,
					body : opt,
					succeed: function (rsp,body) {
					node.init = 1;
					if(node.items.length > 0) {
						var bar = treeview.findByUid(node.items[0].uid);
						if(bar)	treeview.remove(bar);
					}
					if(body.rows) {
						data = body.rows;
						$.each(data, function (i, item) {
							if(item.state == 'closed') {
								item.items = [{id:'load'+usr_tree_seq,text:'loading'}];
							}
							if(item.onl && item.tot && item.ofl)
								item['text'] = item['text'] + "(" + item.ofl + '/' + item.tot + ')';
							if(!app.iids[item.iid])
								app.iids[item.iid] = item.uname;
						});
						treeview.append(data, treeview.findByUid(node.uid));
					}
				},
				failed: function (res) {
				}
				});
			}
		},
		select: function(e) {
			var treeview = $(vid).data("kendoTreeView");
			var node = treeview.dataSource.getByUid(e.node.dataset.uid);

			onSaleTreeSelect(node,cbselect);
		}
	});
}

function initSaleTree(vid, cbselect){
	initSaleTreeView(vid, cbselect);
	loadSaleUserTree(vid, cbselect);
}

function loadSaleUserTree(vid, cbselect){
	var opt = {};
	opt.suffix = '00';
	if(!app.iids){
		app.iids = {};
	}

	$.fn.invoke({
        txncode : '109228',
        async : true,
		loading : 0,
		showAlert : 0,
		body : opt,
		succeed: function (rsp,body) {
		if(body.rows) {
			var rows = [];
			rows = data = body.rows;
			if(data) {
				$.each(data, function (i, item) {
				item.init = 1;
					if(item.onl && item.tot && item.ofl)
						item['text'] = item['text'] + "(" + item.ofl + '/' + item.tot + ')';
				});
			}
			body.rows[0].items = body.rows[0].children;
			data = body.rows[0].items;
			if(data) {
				$.each(data, function (i, item) {
					if(item.state == 'closed') {
						item.items = [{id:'load'+usr_tree_seq,text:'loading'}];
						app.iids[item.iid] = item.uname;
					}
					if(item.onl && item.tot && item.ofl)
						item['text'] = item['text'] + "(" + item.ofl + '/' + item.tot + ')';
				});
			}
			
			body.rows[0].init = 1;
			// var treeview = $(vid).data("kendoTreeView");
			// treeview.destroy();
			// initTreeView(vid, cbselect);
			// treeview = $(vid).data("kendoTreeView");
			// treeview.append(body.rows);
			var treeview = $(vid).data("kendoTreeView");
			var inlineDefault = new kendo.data.HierarchicalDataSource({
				data: body.rows
			});
			if(treeview){
				treeview.setDataSource(inlineDefault);
				var dataItem = treeview.dataItem(".k-item:first");
				treeview.expand(".k-item");
					
				if(!cbselect && rows[0]) {
					app.CurUserID = rows[0].id;
					app.CurInstID = rows[0].iid;
					app.CurRootID = rows[0].rid;
					app.CurInstMrk = rows[0].grp_id;
					app.roleid = rows[0].roleid;
					app.CurUser = rows[0].uname;
					app.CurUserNode = rows[0];
				}
			}
		}
	},
	failed: function (res) {
	}
	});
}






