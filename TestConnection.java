import java.sql.*;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:oracle:thin:@//localhost:1521/QuanLyHangHoa";
        String username = "QLHH";
        String password = "123456";
        
        System.out.println("🔍 Testing Oracle Database Connection...");
        System.out.println("URL: " + url);
        System.out.println("Username: " + username);
        System.out.println();
        
        try {
            // Load Oracle Driver
            Class.forName("oracle.jdbc.driver.OracleDriver");
            System.out.println("✅ Oracle JDBC Driver loaded successfully");
            
            // Establish connection
            System.out.println("⏳ Connecting to database...");
            Connection conn = DriverManager.getConnection(url, username, password);
            System.out.println("✅ CONNECTION SUCCESSFUL!");
            
            // Test query
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM v$version WHERE rownum = 1");
            if (rs.next()) {
                System.out.println("✅ Database Version: " + rs.getString(1));
            }
            
            conn.close();
            System.out.println("\n✅ All tests passed! Database is ready.");
            
        } catch (ClassNotFoundException e) {
            System.out.println("❌ ERROR: Oracle JDBC Driver not found");
            System.out.println("   Please add ojdbc11 to classpath");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("❌ CONNECTION FAILED!");
            System.out.println("   Error Code: " + e.getErrorCode());
            System.out.println("   Message: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("❌ Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
