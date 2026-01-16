import java.sql.*;

public class TwoTables {
    private static final String DB_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASS = "";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            executeScript(conn, "/schema.sql");
            executeScript(conn, "/data.sql");

            String query = """
                    SELECT o.product_name
                    FROM ORDERS o
                    JOIN CUSTOMERS c ON o.customer_id = c.id
                    WHERE LOWER(c.name) = 'alexey'
                    """;

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {

                System.out.println("Товары, купленные пользователями с именем 'alexey' (любой регистр):");
                while (rs.next()) {
                    System.out.println("- " + rs.getString("product_name"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void executeScript(Connection conn, String scriptPath) throws SQLException {
        StringBuilder script = new StringBuilder();
        try (var reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(TwoTables.class.getResourceAsStream(scriptPath)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                script.append(line).append("\n");
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка чтения скрипта: " + scriptPath, e);
        }

        try (Statement stmt = conn.createStatement()) {
            for (String sql : script.toString().split(";")) {
                sql = sql.trim();
                if (!sql.isEmpty()) {
                    stmt.execute(sql);
                }
            }
        }
    }
}