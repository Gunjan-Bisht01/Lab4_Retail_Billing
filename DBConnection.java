import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DBConnection {

    // Method 1: Connect Java with SQLite database
    public static Connection getConnection() {

        Connection connection = null;

        try {
            String url = "jdbc:sqlite:retail_billing.db";

            Class.forName("org.sqlite.JDBC");

            connection = DriverManager.getConnection(url);

            System.out.println("Database connected successfully!");

        } catch (Exception e) {
            System.out.println("Database connection failed!");
            System.out.println(e.getMessage());
        }

        return connection;
    }

    // Method 2: Display products from database
    public static void displayProducts() {

        String query = "SELECT * FROM products";

        try (
            Connection con = getConnection();
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query)
        ) {

            System.out.println("\nAVAILABLE PRODUCTS");
            System.out.println("------------------------------");

            while (rs.next()) {

                System.out.println(
                    "ID: " + rs.getInt("product_id") +
                    " | Name: " + rs.getString("product_name") +
                    " | Price: Rs. " + rs.getDouble("price") +
                    " | Stock: " + rs.getInt("stock")
                );

            }
        } catch (Exception e) {
            System.out.println("Error fetching products: " + e.getMessage());
        }
    }

    public static void updateStock(int productId, int quantity) {

    String query = "UPDATE products SET stock = stock - ? " +
                   "WHERE product_id = ? AND stock >= ?";

    try (
        Connection con = getConnection();
        java.sql.PreparedStatement ps = con.prepareStatement(query)
    ) {

        ps.setInt(1, quantity);
        ps.setInt(2, productId);
        ps.setInt(3, quantity);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("Stock updated in database.");
        } else {
            System.out.println("Stock update failed.");
        }

    } catch (Exception e) {
        System.out.println("Error updating stock: " + e.getMessage());
    }
}
    public static void saveCustomer(int customerId, String name, String category) {
    String query = "INSERT OR IGNORE INTO customers " +
                   "(customer_id, customer_name, category) VALUES (?, ?, ?)";

    try (
        Connection con = getConnection();
        java.sql.PreparedStatement ps = con.prepareStatement(query)
    ) {
        ps.setInt(1, customerId);
        ps.setString(2, name);
        ps.setString(3, category);
        ps.executeUpdate();

        System.out.println("Customer saved successfully!");

    } catch (Exception e) {
        System.out.println("Error saving customer: " + e.getMessage());
    }
}


public static void saveBill(int billId, int customerId,
                            double subtotal, double customerDiscount,
                            double couponDiscount, double finalAmount) {

    String query = "INSERT INTO bills " +
                   "(bill_id, customer_id, subtotal, customer_discount, " +
                   "coupon_discount, final_amount) VALUES (?, ?, ?, ?, ?, ?)";

    try (
        Connection con = getConnection();
        java.sql.PreparedStatement ps = con.prepareStatement(query)
    ) {
        ps.setInt(1, billId);
        ps.setInt(2, customerId);
        ps.setDouble(3, subtotal);
        ps.setDouble(4, customerDiscount);
        ps.setDouble(5, couponDiscount);
        ps.setDouble(6, finalAmount);

        ps.executeUpdate();

        System.out.println("Bill saved successfully!");

    } catch (Exception e) {
        System.out.println("Error saving bill: " + e.getMessage());
    }
}


public static void saveBillItem(int billId, int productId,
                                int quantity, double unitPrice) {

    String query = "INSERT INTO bill_items " +
                   "(bill_id, product_id, quantity, unit_price, line_total) " +
                   "VALUES (?, ?, ?, ?, ?)";

    try (
        Connection con = getConnection();
        java.sql.PreparedStatement ps = con.prepareStatement(query)
    ) {
        ps.setInt(1, billId);
        ps.setInt(2, productId);
        ps.setInt(3, quantity);
        ps.setDouble(4, unitPrice);
        ps.setDouble(5, quantity * unitPrice);

        ps.executeUpdate();

        System.out.println("Bill item saved successfully!");

    } catch (Exception e) {
        System.out.println("Error saving bill item: " + e.getMessage());
    }
}


public static void savePayment(int billId, String paymentMethod,
                               double paymentFee, double amountPaid,
                               String paymentStatus) {

    String query = "INSERT INTO payments " +
                   "(bill_id, payment_method, payment_fee, amount_paid, payment_status) " +
                   "VALUES (?, ?, ?, ?, ?)";

    try (
        Connection con = getConnection();
        java.sql.PreparedStatement ps = con.prepareStatement(query)
    ) {
        ps.setInt(1, billId);
        ps.setString(2, paymentMethod);
        ps.setDouble(3, paymentFee);
        ps.setDouble(4, amountPaid);
        ps.setString(5, paymentStatus);

        ps.executeUpdate();

        System.out.println("Payment saved successfully!");

    } catch (Exception e) {
        System.out.println("Error saving payment: " + e.getMessage());
    }
}

public static void displaySavedRecords() {

    String query = "SELECT * FROM bills";

    try (
        Connection con = getConnection();
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery(query)
    ) {

        System.out.println("\nSAVED BILLS");
        System.out.println("------------------------------");

        while (rs.next()) {
            System.out.println(
                "Bill ID: " + rs.getInt("bill_id") +
                " | Customer ID: " + rs.getInt("customer_id") +
                " | Final Amount: Rs. " + rs.getDouble("final_amount")
            );
        }

    } catch (Exception e) {
        System.out.println("Error displaying bills: " + e.getMessage());
    }
}

    // Main method: Test database connection and products
    public static void main(String[] args) {

        displaySavedRecords();

    }
}