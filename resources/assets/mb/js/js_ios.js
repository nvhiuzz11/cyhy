
function navite_showLoading(){
    window.webkit.messageHandlers.ShowLoading.postMessage("这是js传递到ios的数据");
}

function navite_hideLoading(){

}

function navite_closeWnd(){

}

function navite_getSwap(){

}

function navite_sendBle(msg){
    window.webkit.messageHandlers.ShowLoading.postMessage(msg);

}