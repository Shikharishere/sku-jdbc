package org.sku.jdbc;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SkuWireClient implements Closeable {

    public static final byte MSG_QUERY = 0x01;
    public static final byte MSG_PING = 0x02;
    public static final byte MSG_DISCONNECT = 0x03;

    public static final byte RES_OK = 0x00;
    public static final byte RES_ERROR = 0x01;

    private final Socket socket;
    private final DataInputStream in;
    private final DataOutputStream out;

    public SkuWireClient(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.socket.setTcpNoDelay(true); // for low-latency queries
        this.in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        this.out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
    }

    /**
     *  Synchronized because a single TCP sockets cannot interleave frames
     *  if mulitple threads share one Connection
     * */
    public synchronized SkuResponse sendRequest(byte msgTye, String payload) throws IOException {
        byte[] payloadBytes = (payload == null) ? new byte[0] : payload.getBytes(StandardCharsets.UTF_8);

        // 1. Write request envelope: [1-byte type][4-byte BE length][payload]
        out.writeByte(msgTye);
        out.writeInt(payloadBytes.length);
        if (payloadBytes.length > 0) {
            out.write(payloadBytes);
        }
        out.flush();

        // 2. Read response envelope: [1-byte type][4-byte BE bodyLen][payload][body]
        byte status = in.readByte();
        int bodyLen = in.readInt();
        byte[] body = new byte[bodyLen];
        in.readFully(body);

        // 3. Parse body
        DataInputStream bodyIn = new DataInputStream(new ByteArrayInputStream(body));

        if (status == RES_ERROR) {
            String errorMsg = readLengthPrefixedString(bodyIn);
            return new SkuResponse(false, 0, errorMsg, Collections.emptyList());
        }

        if (status != RES_OK) {
            throw new IOException("Unknown reponse from the skuDB server: " + status);
        }

        int rowsAffected = bodyIn.readInt();
        String message = readLengthPrefixedString(bodyIn);
        int rowCount = bodyIn.readInt();

        List<SkuRow> rows = new ArrayList<>(rowCount);

        for(int i = 0; i < rowCount; i++) {
            int id =  bodyIn.readInt();
            String username = readLengthPrefixedString(bodyIn);
            String email = readLengthPrefixedString(bodyIn);
            rows.add(new SkuRow(id, username, email));
        }

        return new SkuResponse(true, rowsAffected, message, rows);
    }

    private String readLengthPrefixedString(DataInputStream in) throws IOException{
        int len = in.readInt();
        byte[] bytes = new byte[len];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public boolean isClosed() {
        return socket.isClosed();
    }


    @Override
    public void close() throws IOException {
        if(!socket.isClosed()) {
            try {
                sendRequest(MSG_DISCONNECT, "");
            } catch (IOException ignored) {
                // graceful disconnect before closing the socket
            } finally {
                socket.close();
            }
        }
    }
}
