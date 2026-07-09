package coolbox.app.demo.turso;

import coolbox.app.demo.connection.TursoConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("Starting Turso DB schema diagnostic...");
        try {
            Connection conn = TursoConnection.getInstance().getConexion();
            if (conn == null) {
                System.err.println("Failed to obtain connection!");
                return;
            }
            System.out.println("Successfully connected to Turso DB!");
            
            String[] tables = {"products", "sales", "sale_items", "users"};
            for (String table : tables) {
                System.out.println("\nTable: " + table);
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT * FROM " + table + " LIMIT 1")) {
                    ResultSetMetaData md = rs.getMetaData();
                    int count = md.getColumnCount();
                    for (int i = 1; i <= count; i++) {
                        System.out.printf("  Column: %-20s Type: %-15s\n", md.getColumnName(i), md.getColumnTypeName(i));
                    }
                } catch (Exception e) {
                    System.err.println("Error querying table " + table + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
