
var ver_treegroup = '1.0.0';
function resetGroup(o){
	var opt = {
		expand: function(e) {
			var treeview = $(o.vid).data("kendoTreeView");
			var node = treeview.dataSource.getByUid(e.node.dataset.uid);
			  if(node.init != 1) {
				  var opt = {};
				  opt.suffix = '01';
				  opt.uid = node.id;
				  $.fn.invoke({
					  txncode : '200108',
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
								  item.text = item.uname;
								  if(item.sum && item.tot)
									  item['text'] = item['uname'] + "(" + item.sum + '/' + item.tot + ')';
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
		  check: function(e) {
			  var treeview = $(o.vid).data("kendoTreeView");
			  var node = treeview.dataSource.getByUid(e.node.dataset.uid);
  
			  if(o.cbcheck) {
				  o.cbcheck(node);
			  }
		  },
		  select: function(e) {
			  var treeview = $(o.vid).data("kendoTreeView");
			  var node = treeview.dataSource.getByUid(e.node.dataset.uid);
  
			  o.groupTreeSel = node;
			  if(o.cbselect) {
				  o.cbselect(node);
			  }
		  }
	}
	$(o.vid).html('');
	if(o.cbcheck){
		opt.checkboxes = {
			checkChildren: o.checkChildren ? true:false
		}
	}
	$(o.vid).kendoTreeView(opt);
}



function initGroupSearch(o){
	resetGroup(o);
	loadGroupTree(o);

	var opt = {
		template: kendo.template($(o.detltreetemp).html()),
		select: function(e) {
			var treeview = $(o.lid).data("kendoTreeView");
			var node = treeview.dataSource.getByUid(e.node.dataset.uid);
			if( app.search_asset_opt.cblistselect ) {
				node.type = 'tid';
				app.search_asset_opt.cblistselect(node);
			}
			var tips = $("#asset_search_temp").data("kendoPopover");
			tips.hide();
		}
	}
	if(o.btnrl) {
		$(o.btnrl).click( function() {
			loadGroupTree(o);
		})
	}
	if(o.btnchk) {
		$(o.btnchk).click( function() {
			var tips = $("#asset_search_temp").data("kendoPopover");
			if(tips) {
				tips.hide();
			}
			if(app.search_asset_opt.cbassetchk){
				app.search_asset_opt.cbassetchk(app.search_asset_opt.sel_asset);
			}
		})
	}

	$(o.lid).kendoTreeView(opt);
	o.cbselect = function groupSearchSelect(node){
		app.search_asset_opt.sel_asset = node;
		if(!o.init){
			o.init = 1;
			return;
		}
		var code = '201033';
		var d = {
			rid : node.rid,
			uid : node.id,
			iid : node.iid,
			grp_id : node.role_grp
		};
		d.page_size=3000;
		d.pgno=0;
		d.suffix = '00';
	
		app.search_asset_opt.grp[node.iid] = node;
	
		lapi.OnCommand(d, code, 0, 0, function (Data, body) {
			if(body.rows && body.rows.length > 0) {
				var data = body.rows;
				var d = [];
				for(i in body.rows) {
					var a ={};
					app.search_asset_opt.devs[data[i].tid] = data[i];
					d.push({
						tid:data[i].tid,
						text:data[i].dev_name,
						label:(data[i].tid==data[i].dev_name ?data[i].tid : data[i].dev_name + '(' + data[i].tid + ')')
					});
				}
				
				var treeview = $(o.lid).data("kendoTreeView");
				var inlineDefault = new kendo.data.HierarchicalDataSource({
					data:d
				});
				if(treeview) {
					treeview.setDataSource(inlineDefault);
					treeview.expand(".k-item");
				}
			}
		}, function () {
		});
	};

	if(o.filter_grp && o.vid)
		group_filter_change(o.filter_grp, o.vid);

	if(o.filter_lst && o.lid)
		group_filter_change(o.filter_lst, o.lid);
}

function initGroup(o) {
	resetGroup(o);
	loadGroupTree(o);
}
function loadGroupTree(o){
	var code = '200108';
	var opt = {
		uid:app.CurUserID,
		iid:app.CurInstID,
		suffix:'00'
	};
	lapi.OnCommand(opt, code, false, false, function (rsp, body) {
		var rows = [];
		var d = [];
		var r = {items:[]};
		rows = data = body.rows;
		if(data) {
			$.each(data, function (i, item) {
				item.init = 1;
				item.uid = item.id;
				if(item.onl && item.tot && item.ofl)
					item['text'] = item['uname'] + "(" + item.sum + '/' + item.tot + ')';
				r.text = item['text'];
				r.id = item['id'];
				r.iid = item['iid'];
				r.rid = item['rid'];
				r.role_grp = item['role_grp'];
				r.uname = item['uname'];
				r.roleid = item['roleid'];
				r.usr_sub = item['usr_sub'];
				r.init = 1;
			});
		}
		d.push(r);
		if(body.rows[0].children)
			body.rows[0].items = body.rows[0].children;
		data = body.rows[0].items;
		if(data) {
			$.each(data, function (i, item) {
				var a ={};
				if(item.state == 'closed') {
					a.items = [{id:'load'+usr_tree_seq,text:'loading'}];
					app.iids[item.iid] = item.uname;
				}
				item.uid = undefined;
				item.text = item.uname;
				if(item.onl && item.tot && item.ofl)
					item['text'] = item['uname'] + "(" + item.ofl + '/' + item.tot + ')';
				a.text = item['text'];
				a.id = item['id'];
				a.iid = item['iid'];
				a.rid = item['rid'];
				a.role_grp = item['role_grp'];
				a.uname = item['uname'];
				a.roleid = item['roleid'];
				a.usr_sub = item['usr_sub'];
				r.items.push(a);
			});
		}
		// console.log( body.rows[0].items.length + ' :' + body.rows[0]);
		body.rows[0].init = 1;
		var treeview = $(o.vid).data("kendoTreeView");
		var inlineDefault = new kendo.data.HierarchicalDataSource({
			data:d
		});
		if(treeview) {
			treeview.setDataSource(inlineDefault);
			var dataItem = treeview.dataItem(".k-item:first");
			treeview.expand(".k-item");
				
			if(rows[0]) {
				if(o.cbselect) {
					o.cbselect(rows[0]);
				}
			}
		}
	} );
}

function treeGroupAdd(o){
	row = o.groupTreeSel;
	
	if(row && row.grp_name != 'default' && row.grp_id != '%'){
		promptMsg('请输入项目名称', "", function(r){
			if (r){
				var opt = {
					uid : app.CurUserID,
					iid : app.CurInstID,
					rid : app.CurRootID,
					remark : app.CurGrpMark,
					grp_name:r
				};
				if(row){
					if(parseInt(row.id) > 0){
						opt.parent = row.id;
						opt.remark = row.remark;
					} else {
						opt.parent = '0';
					}
				} else {
					opt.parent = '0';
	//				opt.remark = '';
				}
				lapi.devGroupAdd(opt, true, 2, function (Data, body) {
					loadGroupTree(o);
				});
				return true;
			}
		});
	} else {
		alertMsg('请先选择归属的项目', 'info');
		return;
	}
}

function treeGroupRoot(o){
	row = o.groupTreeSel;

	promptMsg('请输入项目名称', "", function(r){
		if (r) {
			var opt = {
				uid : app.CurUserID,
				iid : app.CurInstID,
				rid : app.CurRootID,
				grp_name:r
			};
			opt.parent = '0';
			lapi.devGroupAdd(opt, true, 2, function (Data, body) {
				loadGroupTree(o);
			});
			return true;
		}
	});
}


function treeGroupDel(o) {
	row = o.groupTreeSel;
	if(row && row.grp_name != 'default' && row.grp_id != '%'){
		confirmMsg('', '是否删除分组[' + row.text + ']?', 'info', function(){
			var opt = {
				iid : app.CurInstID,
				rid : app.CurRootID,
				uid : app.CurUserID,
				grp_id : row.id,
				remark : row.remark,
				parent : row.parent,
				inst_id:row.inst_id
			};
			lapi.devGroupDel(opt, true, 2, function (Data, body) {
				loadGroupTree(o);
			});
			return true;
		});
	}else{
		alertMsg('请先选择要删除的组', 'info');
	}
}

function treeProjExpand(){
	var tree=$('#maptree');  
	tree.jstree(true).open_all();
}

function treeProjCompress(){
	var tree=$('#maptree');  
	tree.jstree(true).close_all();
}

function treeGroupEdit(o) {
	row = o.groupTreeSel;
	if(row && row.grp_name != 'default' && row.grp_id != '%'){
		promptMsg('请输入新组名', "", function(r){
			if (r) {
				var opt = {
					uid : app.CurUserID,
					iid : app.CurInstID,
					rid : app.CurRootID,
					grp_id : row.id,
					remark : row.remark,
					grp_name:r
				};
				lapi.devGroupUpd(opt, true, 2, function (Data, body) {
					loadGroupTree(o);
				});
				return true;
			}
		});
	}else{
		alertMsg('请先选择要修改的组', 'info');
	}
	
}

function group_filter_change(inp, tid) {        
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