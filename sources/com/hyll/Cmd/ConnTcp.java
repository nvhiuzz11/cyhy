package com.hyll.Cmd;

import android.os.Message;
import android.util.Log;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Server;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsMsg;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Locale;

/* loaded from: classes2.dex */
public class ConnTcp {
    public static int putRequest(CmdRequest cmdRequest) {
        new TcpThread(cmdRequest, null).start();
        return 0;
    }

    public static int putRequest(CmdRequest cmdRequest, SendJson sendJson) {
        new TcpThread(cmdRequest, sendJson).start();
        return 0;
    }

    public static class TcpThread extends Thread {
        private String _recv;
        private CmdRequest _req;
        public SendJson _rsp;
        private Socket client;
        private InputStream sockInStream;
        private PrintWriter sockOutStream;

        public TcpThread(CmdRequest cmdRequest, SendJson sendJson) {
            this._req = cmdRequest;
            this._rsp = sendJson;
        }

        public void response(int i, String str) {
            this._req._code = str;
            if (this._req._h != null) {
                Message message = new Message();
                message.obj = this._req;
                message.arg1 = i;
                this._req._h.sendMessage(message);
            }
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() throws InterruptedException, IOException {
            if (this._req != null) {
                send();
                return;
            }
            try {
                Thread.sleep(100L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        public void send() throws IOException {
            Server.checkDomain();
            int iExecute = execute();
            if (iExecute == -4) {
                UtilsMsg.process(this._req, null, 1, ErrorCode.EX_NETWORK_CONNECT);
                return;
            }
            if (iExecute == -3) {
                UtilsMsg.process(this._req, null, 1, ErrorCode.EX_NETWORK_CLIENT);
                return;
            }
            if (iExecute == -2) {
                UtilsMsg.process(this._req, null, 1, ErrorCode.EX_NETWORK_READ_FAILED);
            } else if (iExecute == -1) {
                UtilsMsg.process(this._req, null, 1, ErrorCode.EX_NETWORK_READ_TIMEOUT);
            } else {
                if (iExecute != 1) {
                    return;
                }
                UtilsMsg.process(this._req, null, 1, ErrorCode.EX_NETWORK_READ_TIMEOUT);
            }
        }

        public int execute() throws IOException {
            int iConnect = connect();
            if (iConnect != 0) {
                return iConnect;
            }
            sendMsg();
            if (!this.client.isConnected()) {
                return -3;
            }
            try {
                return readMsg();
            } catch (OutOfMemoryError e) {
                e.printStackTrace();
                return iConnect;
            }
        }

        public int connect() throws IOException {
            ControllerHelper.addLoadingText("lang.tips.conn_tcp");
            try {
                InetSocketAddress inetSocketAddress = new InetSocketAddress(InetAddress.getByName(this._req._domain), this._req._port);
                Socket socket = new Socket();
                this.client = socket;
                socket.connect(inetSocketAddress, 3000);
                this.sockOutStream = new PrintWriter(this.client.getOutputStream(), true);
                this.sockInStream = this.client.getInputStream();
                this.client.setSoTimeout(this._req._timeout);
                Log.i("lzhTcp", "connect success");
                ControllerHelper.addLoadingText("lang.tips.request");
                return 0;
            } catch (Exception e) {
                boolean z = e instanceof UnknownHostException;
                e.printStackTrace();
                if (this._req._domain2.isEmpty()) {
                    if (this._req._ip.isEmpty()) {
                        return -4;
                    }
                    CmdRequest cmdRequest = this._req;
                    cmdRequest._domain2 = cmdRequest._ip;
                }
                try {
                    InetSocketAddress inetSocketAddress2 = new InetSocketAddress(InetAddress.getByName(this._req._domain2), this._req._port);
                    Socket socket2 = new Socket();
                    this.client = socket2;
                    socket2.connect(inetSocketAddress2, 3000);
                    this.sockOutStream = new PrintWriter(this.client.getOutputStream(), true);
                    this.sockInStream = this.client.getInputStream();
                    this.client.setSoTimeout(this._req._timeout);
                    Log.i("lzhTcp", "connect success");
                    ControllerHelper.addLoadingText("lang.tips.request");
                    return 0;
                } catch (Exception e2) {
                    e2.printStackTrace();
                    if (this._req._domain3.isEmpty()) {
                        return -4;
                    }
                    try {
                        InetSocketAddress inetSocketAddress3 = new InetSocketAddress(InetAddress.getByName(this._req._domain3), this._req._port);
                        Socket socket3 = new Socket();
                        this.client = socket3;
                        socket3.connect(inetSocketAddress3, 3000);
                        this.sockOutStream = new PrintWriter(this.client.getOutputStream(), true);
                        this.sockInStream = this.client.getInputStream();
                        this.client.setSoTimeout(this._req._timeout);
                        Log.i("lzhTcp", "connect success");
                        ControllerHelper.addLoadingText("lang.tips.request");
                        return 0;
                    } catch (Exception e3) {
                        e3.printStackTrace();
                        if (this._req._ip.isEmpty()) {
                            return -4;
                        }
                        try {
                            InetSocketAddress inetSocketAddress4 = new InetSocketAddress(InetAddress.getByName(this._req._ip), this._req._port);
                            Socket socket4 = new Socket();
                            this.client = socket4;
                            socket4.connect(inetSocketAddress4, 3000);
                            this.sockOutStream = new PrintWriter(this.client.getOutputStream(), true);
                            this.sockInStream = this.client.getInputStream();
                            this.client.setSoTimeout(this._req._timeout);
                            Log.i("lzhTcp", "connect success");
                            ControllerHelper.addLoadingText("lang.tips.request");
                            return 0;
                        } catch (Exception e4) {
                            e4.printStackTrace();
                            Log.i("lzhTcp", "connect faild");
                            return -4;
                        }
                    }
                }
            }
        }

        public boolean sendMsg() {
            CmdRequest cmdRequest = this._req;
            if (cmdRequest == null) {
                return false;
            }
            this.sockOutStream.print(String.format(Locale.getDefault(), "%08d", Integer.valueOf(cmdRequest._req.getBytes().length)));
            this.sockOutStream.print(cmdRequest._req);
            this.sockOutStream.flush();
            ControllerHelper.addLoadingText("lang.tips.wait_srv");
            if (UtilsApp.gsAppCfg().get("application.config.showcommit").equals("1") && cmdRequest._trcd.substring(0, 4).equals("3031") && cmdRequest._mode != 1) {
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.ConnTcp.TcpThread.1
                    @Override // java.lang.Runnable
                    public void run() {
                        CmdHelper.ctrlAction(null, "actions.device.commit", -1, "");
                    }
                });
            }
            return true;
        }

        public int readMsg() throws IOException, NumberFormatException {
            int i;
            byte[] bArr = new byte[1048576];
            byte[] bArr2 = new byte[512];
            ControllerHelper.addLoadingText("lang.tips.response");
            try {
                int i2 = this.sockInStream.read(bArr2, 0, 8);
                if (i2 == 8) {
                    int i3 = Integer.parseInt(new String(bArr2, 0, 8));
                    int i4 = 0;
                    while (i3 > 0) {
                        if (i3 > 512) {
                            i = this.sockInStream.read(bArr2, 0, 512);
                        } else {
                            i = this.sockInStream.read(bArr2, 0, i3);
                        }
                        System.arraycopy(bArr2, 0, bArr, i4, i);
                        i4 += i;
                        i3 -= i;
                    }
                    Log.i("lzhTcp", "readMsg :" + i3);
                    close();
                    ControllerHelper.addLoadingText("lang.tips.set");
                    this._recv = new String(bArr, 0, i4);
                    ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.ConnTcp.TcpThread.2
                        @Override // java.lang.Runnable
                        public void run() {
                            Log.e("SendJson rsp", System.currentTimeMillis() + " " + TcpThread.this._req._trcd);
                            UtilsMsg.process(TcpThread.this._req, TcpThread.this._rsp, 0, TcpThread.this._recv);
                        }
                    });
                } else if (i2 < 0) {
                    if (this.sockInStream.available() > 0) {
                        Log.i("lzhTcp", "readMsg close 1");
                        return -2;
                    }
                    Log.i("lzhTcp", "readMsg close ");
                    return -2;
                }
                return 0;
            } catch (SocketException unused) {
                Log.i("lzhTcp", "readMsg SocketException ");
                return -1;
            } catch (SocketTimeoutException unused2) {
                Log.i("lzhTcp", "readMsg timeout ");
                return 1;
            } catch (Exception e) {
                Log.i("lzhTcp", "readMsg timeout " + e.toString());
                return -1;
            }
        }

        public void close() throws IOException {
            try {
                this.client.close();
            } catch (Exception unused) {
            }
        }
    }
}
