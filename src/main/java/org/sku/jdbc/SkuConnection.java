package org.sku.jdbc;

import java.io.IOException;
import java.sql.*;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;

public class SkuConnection implements Connection {

    private final SkuWireClient client;
    private boolean closed = false;

    public SkuConnection(String host, int port) throws SQLException {
        try {
            this.client = new SkuWireClient(host, port);

            // verify by sending a ping
            SkuResponse ping = this.client.sendRequest(SkuWireClient.MSG_PING, "");
            if(!ping.ok()) {
                this.client.close();
                throw new SQLException("Handshake PING failed: " + ping.message());
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to connect to skuDB at " + host + ":" + port, e);
        }
    }

    SkuResponse executeRawQuery(String query) throws SQLException {
        checkOpen();
        try {
            SkuResponse response = client.sendRequest(SkuWireClient.MSG_QUERY, query);
            if(!response.ok()) {
                throw new SQLException(response.message());
            }
            return response;
        } catch (IOException e) {
            throw new SQLException("Communication error with skuDB server", e);
        }
    }

    private void checkOpen() throws SQLException {
        if (closed) {
            throw new SQLException("Connection is closed.");
        }
    }

    @Override
    public Statement createStatement() throws SQLException {
        checkOpen();
        return new SkuStatement(this);
    }

    @Override
    public boolean isValid(int i) throws SQLException {
        if (closed) return false;
        try {
            SkuResponse ping = this.client.sendRequest(SkuWireClient.MSG_PING, "");
            return ping.ok();
        } catch (IOException e)  {
            return false;
        }
    }

    @Override
    public void close() throws SQLException {
        if(!closed) {
            closed = true;
            try {
                this.client.close();
            } catch (IOException e) {
                throw new SQLException("Error closing skuDB connection", e);
            }
        }
    }

    @Override
    public boolean isClosed() throws SQLException {
        return closed || this.client.isClosed();
    }

    @Override
    public void setAutoCommit(boolean b) throws SQLException {
        checkOpen();
        if(!b) {
            throw new SQLFeatureNotSupportedException("Transactions (autoCommit=false) are not yet supported in skuDB");
        }
    }

    @Override
    public boolean getAutoCommit() throws SQLException {
        checkOpen();
        return true; // skuDB flushes every wire immediately
    }
    @Override public void commit() throws SQLException { checkOpen(); }
    @Override public void rollback() throws SQLException { throw new SQLFeatureNotSupportedException("Rollback not supported"); }
    @Override public boolean isReadOnly() { return false; }
    @Override public void setReadOnly(boolean readOnly) {}
    @Override public String getCatalog() { return null; }
    @Override public void setCatalog(String catalog) {}
    @Override public int getTransactionIsolation() { return Connection.TRANSACTION_NONE; }
    @Override public void setTransactionIsolation(int level) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public SQLWarning getWarnings() { return null; }
    @Override public void clearWarnings() {}

    // Unsupported JDBC features (standard stub pattern for custom drivers)
    @Override public PreparedStatement prepareStatement(String sql) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public CallableStatement prepareCall(String sql) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public String nativeSQL(String sql) { return sql; }
    @Override public DatabaseMetaData getMetaData() throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public Statement createStatement(int t, int c) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public PreparedStatement prepareStatement(String sql, int t, int c) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public CallableStatement prepareCall(String sql, int t, int c) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public Map<String, Class<?>> getTypeMap() throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public void setTypeMap(Map<String, Class<?>> map) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public void setHoldability(int holdability) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public int getHoldability() { return ResultSet.CLOSE_CURSORS_AT_COMMIT; }
    @Override public Savepoint setSavepoint() throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public Savepoint setSavepoint(String name) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public void rollback(Savepoint savepoint) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public void releaseSavepoint(Savepoint savepoint) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public Statement createStatement(int t, int c, int h) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public PreparedStatement prepareStatement(String sql, int t, int c, int h) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public CallableStatement prepareCall(String sql, int t, int c, int h) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public PreparedStatement prepareStatement(String sql, int autoGeneratedKeys) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public PreparedStatement prepareStatement(String sql, int[] columnIndexes) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public PreparedStatement prepareStatement(String sql, String[] columnNames) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public Clob createClob() throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public Blob createBlob() throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public NClob createNClob() throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public SQLXML createSQLXML() throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public void setClientInfo(String name, String value) {}
    @Override public void setClientInfo(Properties properties) {}
    @Override public String getClientInfo(String name) { return null; }
    @Override public Properties getClientInfo() { return new Properties(); }
    @Override public Array createArrayOf(String typeName, Object[] elements) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public Struct createStruct(String typeName, Object[] attributes) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public void setSchema(String schema) {}
    @Override public String getSchema() { return null; }
    @Override public void abort(Executor executor) throws SQLException { close(); }
    @Override public void setNetworkTimeout(Executor executor, int milliseconds) throws SQLException { throw new SQLFeatureNotSupportedException(); }
    @Override public int getNetworkTimeout() { return 0; }
    @Override public <T> T unwrap(Class<T> iface) throws SQLException { throw new SQLException("Not a wrapper"); }
    @Override public boolean isWrapperFor(Class<?> iface) { return false; }
}
