import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestDB {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/canteen_db";
        String user = "root";
        String password = "123456";

        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement();
            
            System.out.println("=== CATEGORIES ===");
            ResultSet rsCat = stmt.executeQuery("SELECT * FROM categories");
            int catCount = 0;
            while (rsCat.next()) {
                System.out.println("ID: " + rsCat.getInt("id") + ", Name: " + rsCat.getString("name"));
                catCount++;
            }
            System.out.println("Total Categories: " + catCount);
            
            System.out.println("\n=== PRODUCTS ===");
            ResultSet rsProd = stmt.executeQuery("SELECT * FROM products");
            int prodCount = 0;
            while (rsProd.next()) {
                System.out.println("ID: " + rsProd.getInt("id") + ", Name: " + rsProd.getString("name") + ", CatID: " + rsProd.getInt("category_id"));
                prodCount++;
            }
            System.out.println("Total Products: " + prodCount);
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
