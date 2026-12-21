package org.sku.jdbc;

import java.sql.*;
import java.util.Properties;
import java.util.logging.Logger;

public class SkuDriver implements Driver {

    private static final String URL_PREFIX = "jdbc:skudb://";

    static {
        try {
            DriverManager.registerDriver(new SkuDriver());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to register SkuDriver", e);
        }
    }

    @Override
    public Connection connect(String s, Properties properties) throws SQLException {
        if(!acceptsURL(s)) {
            return null;
        }

        String hostPort = s.substring(URL_PREFIX.length());
        String host = "localhost";
        int port = 6767;

        if(!hostPort.isEmpty()) {
            int slashIdx = hostPort.indexOf('/');
            if (slashIdx != -1) {
                hostPort = hostPort.substring(0, slashIdx);
            }

            String[] parts = hostPort.split(":");
            host = parts[0];
            if (parts.length > 1) {
                try {
                    port = Integer.parseInt(parts[1]);
                } catch (NumberFormatException e) {
                    throw new SQLException("Invalid port in URL: " + s, e);
                }
            }
        }

        return new SkuConnection(host, port);

    }

    @Override
    public boolean acceptsURL(String s) throws SQLException {
        return s != null && s.startsWith(URL_PREFIX);
    }

    @Override
    public DriverPropertyInfo[] getPropertyInfo(String s, Properties properties) throws SQLException {
        return new DriverPropertyInfo[0];
    }

    @Override
    public int getMajorVersion() {
        return 1;
    }

    @Override
    public int getMinorVersion() {
        return 0;
    }

    @Override
    public boolean jdbcCompliant() {
        return false;
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        throw new SQLFeatureNotSupportedException();
    }
}
