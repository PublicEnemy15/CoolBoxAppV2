package coolbox.app.demo.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TursoConnection {

    // Instancia única (Singleton)
    private static TursoConnection instance;
    private Connection connection;

    private static final String URL_TURSO = "jdbc:dbeaver:libsql:https://coolboxdb-travline.aws-us-east-2.turso.io";
    private static final String TOKEN_TURSO = "eyJhbGciOiJFZERTQSIsInR5cCI6IkpXVCJ9.eyJhIjoicnciLCJleHAiOjE3ODQyMTM1NjYsImlhdCI6MTc4MzYwODc2NiwiaWQiOiIwMTllNjA4NS1lYTAxLTcxOTYtODk3OS05NmMwMjdlYzk1Y2MiLCJraWQiOiJsMlJCNnNZb0VwZ0w0eTE4UnFrRDBUbGlSbF90SF9ZbDhKb0JVM3BfckZnIiwicmlkIjoiODY1NTE3NzItZWQ2Yy00OWY0LWI4OTktNjk5YTg4YWQxZWYzIn0.hjZJdGk3uAjDkKy0D_SGeAHfCY3ZBDaHPSULb9LreTk2IIwjZl67w_f7_A0JMk-N2ioRECBiisSYRL8O4QcDDA";

    private TursoConnection() {
        try {
            Class.forName("org.jkiss.dbeaver.ext.libsql.JDBCDriver"); 
            
            this.connection = DriverManager.getConnection(URL_TURSO, null, TOKEN_TURSO);
            System.out.println("¡Conexión inicializada con Turso con éxito!");
            
        } catch (ClassNotFoundException e) {
            System.err.println("Error: Driver not found");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Connection error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static synchronized TursoConnection getInstance() {
        if (instance == null) {
            instance = new TursoConnection();
        }
        return instance;
    }

    public Connection getConexion() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL_TURSO, null, TOKEN_TURSO);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }
}