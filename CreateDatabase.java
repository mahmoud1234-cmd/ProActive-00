public class CreateDatabase {
    public static void main(String[] args) throws Exception {
        Class.forName("org.postgresql.Driver");
        java.sql.Connection c = java.sql.DriverManager.getConnection("jdbc:postgresql://localhost:5432/postgres", "postgres", "postgres");
        try (java.sql.Statement s = c.createStatement()) {
            s.executeUpdate("CREATE DATABASE \"postgres-demo\"");
        }
        c.close();
    }
}