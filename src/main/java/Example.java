import java.sql.*;

public class Example {
    public static void main(String[] args) {
        String url = "jdbc:skudb://localhost:6767";

        try (Connection c = DriverManager.getConnection(url);
             Statement s = c.createStatement()) {
            System.out.println("Connected to skuDB: " + c.isValid(2));

            try (ResultSet rs = s.executeQuery("select her")) {
                System.out.println("-------SELECT--------");
                while(rs.next()) {
                    System.out.printf("Row %d -> id=%d, username=%s, email=%s%n",
                            rs.getRow(),
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("email"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}