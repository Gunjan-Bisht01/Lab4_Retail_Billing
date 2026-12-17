import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;



class Product {
    int id;
    String name;
    double price;
    int stock;

    Product(int id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    void display() {
        System.out.println(id + "  " + name + "  Rs." + price + "  Stock: " + stock);
    }
}

class Cart {
    Product[] products = new Product[3];
    int[] quantities = new int[3];
    int count = 0;

    int find(Product p) {
        for (int i = 0; i < count; i++)
            if (products[i].id == p.id) return i;
        return -1;
    }

    boolean add(Product p, int qty) {
        if (qty <= 0 || qty > p.stock) return false;
        int index = find(p);
        if (index >= 0) {
            if (quantities[index] + qty > p.stock) return false;
            quantities[index] += qty;
        } else {
            if (count == 3) return false;
            products[count] = p;
            quantities[count] = qty;
            count++;
        }
        return true;
    }

    boolean remove(int id) {
        int index = -1;
        for (int i = 0; i < count; i++)
            if (products[i].id == id) index = i;
        if (index == -1) return false;

        for (int i = index; i < count - 1; i++) {
            products[i] = products[i + 1];
            quantities[i] = quantities[i + 1];
        }
        count--;
        return true;
    }

    double subtotal() {
        double total = 0;
        for (int i = 0; i < count; i++)
            total += products[i].price * quantities[i];
        return total;
    }

    boolean isEmpty() {
        return count == 0;
    }

    void display() {
        if (isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }
        System.out.println("\nCurrent Bill");
        for (int i = 0; i < count; i++)
            System.out.printf("%s  %d x %.2f = %.2f%n",
                    products[i].name, quantities[i], products[i].price,
                    quantities[i] * products[i].price);
        System.out.printf("Subtotal: Rs. %.2f%n", subtotal());
    }

    void clear() {
        count = 0;
    }
}

abstract class Customer {
    int customerId;
    String name;

    Customer(int customerId, String name) {
        this.customerId = customerId;
        this.name = name;
    }

    abstract double discountRate();
}

class RegularCustomer extends Customer {
    RegularCustomer(int id, String name) {
        super(id, name);
    }

    @Override
    double discountRate() {
        return 0.05;
    }
}

 class PremiumCustomer extends Customer {
    PremiumCustomer(int id, String name) {
        super(id, name);
    }

    @Override
    double discountRate() {
        return 0.15;
    }
}

class Discount {
    double apply(double amount, double rate) {
        return amount * rate;
    }

    double apply(double amount, double rate, boolean coupon) {
        double afterCustomerDiscount = amount - apply(amount, rate);
        return coupon ? afterCustomerDiscount * 0.05 : 0;
    }
}

interface Receipt {
    void generateReceipt();
}
abstract class Payment implements Receipt {
double amount;

Payment (double amount){
    this.amount = amount;
    }

    abstract double calculateFee();

    void paymentStatus() {
        System.out.println("Payment processed.");
    }
}

class UPIPayment extends Payment {
    UPIPayment(double amount) {
        super(amount);+
    }

    @Override
    double calculateFee() {
        return 0;
    }

    @Override
    public void generateReceipt() {
        System.out.println("Payment: UPI (simulated successful)");
    }
}

class CardPayment extends Payment {
    CardPayment(double amount) {
        super(amount);
    }

    @Override
    double calculateFee() {
        return amount * 0.02;
    }

    @Override
    public void generateReceipt() {
        System.out.println("Payment: Credit Card (simulated successful)");
    }
}

class CashPayment extends Payment {
    CashPayment(double amount) {
        super(amount);
    }

    @Override
    double calculateFee() {
        return 50;
    }

    @Override
    public void generateReceipt() {
        System.out.println("Payment: Cash on Delivery (collection pending)");
    }
}

class Bill {
    int billId;
    Customer customer;
    Cart cart;
    boolean couponApplied = false;
    Discount discount = new Discount();

    Bill(int billId, Customer customer) {
        this.billId = billId;
        this.customer = customer;
        this.cart = new Cart();
    }

    double customerDiscount() {
        return discount.apply(cart.subtotal(), customer.discountRate());
    }

    double couponDiscount() {
        if (!couponApplied) return 0;
        return discount.apply(cart.subtotal(), customer.discountRate(), true);
    }

    double discountedAmount() {
        return cart.subtotal() - customerDiscount() - couponDiscount();
    }

    void preview() {
        cart.display();
        System.out.printf("Customer discount (%.0f%%): Rs. %.2f%n",
                customer.discountRate() * 100, customerDiscount());
        System.out.printf("Coupon discount: Rs. %.2f%n", couponDiscount());
        System.out.printf("Discounted amount: Rs. %.2f%n", discountedAmount());
    }

    void finalizeBill(Payment payment, Product[] catalogue) {
        // Recheck stock before deducting it.
        for (int i = 0; i < cart.count; i++) {
            if (cart.quantities[i] > cart.products[i].stock) {
                System.out.println("Stock changed. Checkout rejected.");
                return;
            }
        }

        for (int i = 0; i < cart.count; i++) {

    DBConnection.updateStock(
        cart.products[i].id,
        cart.quantities[i]
    );

    cart.products[i].stock -= cart.quantities[i];
}
// Save customer details in database
String category;

if (customer instanceof PremiumCustomer) {
    category = "Premium";
} else {
    category = "Regular";
}

DBConnection.saveCustomer(
    customer.customerId,
    customer.name,
    category
);


// Save bill details in database
double finalAmount = discountedAmount() + payment.calculateFee();

DBConnection.saveBill(
    billId,
    customer.customerId,
    cart.subtotal(),
    customerDiscount(),
    couponDiscount(),
    finalAmount
);


// Save purchased product details
for (int i = 0; i < cart.count; i++) {

    DBConnection.saveBillItem(
        billId,
        cart.products[i].id,
        cart.quantities[i],
        cart.products[i].price
    );
}


// Identify payment method and status
String paymentMethod;
String paymentStatus;

if (payment instanceof UPIPayment) {
    paymentMethod = "UPI";
    paymentStatus = "SUCCESS";
}
else if (payment instanceof CardPayment) {
    paymentMethod = "Credit Card";
    paymentStatus = "SUCCESS";
}
else {
    paymentMethod = "Cash on Delivery";
    paymentStatus = "PENDING";
}


// Save payment details
DBConnection.savePayment(
    billId,
    paymentMethod,
    payment.calculateFee(),
    finalAmount,
    paymentStatus
);

        System.out.println("\n========== FINAL INVOICE ==========");
        System.out.println("Bill ID: " + billId + "   Customer: " +
                customer.name + (customer instanceof PremiumCustomer ? " (Premium)" : " (Regular)"));
        for (int i = 0; i < cart.count; i++)
            System.out.printf("%s  %d x %.2f = %.2f%n",
                    cart.products[i].name, cart.quantities[i],
                    cart.products[i].price,
                    cart.quantities[i] * cart.products[i].price);
        System.out.printf("Subtotal: %.2f%n", cart.subtotal());
        System.out.printf("Customer discount (%.0f%%): %.2f%n",
                customer.discountRate() * 100, customerDiscount());
        System.out.printf("Coupon discount (5%%): %.2f%n", couponDiscount());
        System.out.printf("Discounted amount: %.2f%n", discountedAmount());
        System.out.printf("Payment fee: %.2f%n", payment.calculateFee());
        System.out.printf("Final payable: %.2f%n",
                discountedAmount() + payment.calculateFee());
        payment.generateReceipt();

        System.out.println("Remaining stock:");
        for (Product p : catalogue)
            System.out.println(p.name + ": " + p.stock);
        System.out.println("Bill closed. Returning to main menu...");
    }
}

public class lab4 {
    static Scanner sc = new Scanner(System.in);
    static Product[] catalogue = new Product[3];
    static int nextBillId = 1001;
    static int nextCustomerId = 1;

    static void loadProducts() {

    String query = "SELECT * FROM products";

    try (
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(query);
        ResultSet rs = ps.executeQuery()
    ) {

        int i = 0;

        while (rs.next() && i < catalogue.length) {

            int id = rs.getInt("product_id");
            String name = rs.getString("product_name");
            double price = rs.getDouble("price");
            int stock = rs.getInt("stock");

            catalogue[i] = new Product(id, name, price, stock);

            i++;
        }

        System.out.println("Products loaded from database successfully!");

    } catch (Exception e) {

        System.out.println("Error loading products: " + e.getMessage());
    }
}

    static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                int value = Integer.parseInt(sc.nextLine());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    static void showProducts() {
        System.out.println("\nAvailable Products");
        for (Product p : catalogue) p.display();
    }

    static Product findProduct(int id) {
        for (Product p : catalogue)
            if (p.id == id) return p;
        return null;
    }

    static void billMenu(Bill bill) {
        while (true) {
            System.out.println("\n======= BILL MANAGEMENT MENU =======");
            System.out.println("1. View Available Products");
            System.out.println("2. Add Product to Bill");
            System.out.println("3. Remove Product from Bill");
            System.out.println("4. View Current Bill");
            System.out.println("5. Apply Promotional Coupon");
            System.out.println("6. Checkout and Make Payment");
            System.out.println("7. Cancel Bill");
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    showProducts();
                    break;
                case 2: {
                    showProducts();
                    int id = readInt("Enter product ID: ");
                    Product p = findProduct(id);
                    if (p == null) {
                        System.out.println("Invalid product ID.");
                        break;
                    }
                    int qty = readInt("Enter quantity: ");
                    if (bill.cart.add(p, qty))
                        System.out.println("Product added successfully.");
                    else
                        System.out.println("Cannot add product. Check quantity, stock or cart limit.");
                    break;
                }
                case 3: {
                    int id = readInt("Enter product ID to remove: ");
                    if (bill.cart.remove(id))
                        System.out.println("Product removed.");
                    else
                        System.out.println("Product not found in bill.");
                    break;
                }
                case 4:
                    bill.preview();
                    break;
                case 5:
                    if (bill.couponApplied)
                        System.out.println("Coupon already used.");
                    else {
                        bill.couponApplied = true;
                        System.out.println("Promotional coupon applied.");
                    }
                    break;
                case 6:
                    if (bill.cart.isEmpty()) {
                        System.out.println("Cannot checkout an empty bill.");
                        break;
                    }
                    bill.preview();
                    System.out.println("\n========== PAYMENT MENU ==========");
                    System.out.println("1. UPI");
                    System.out.println("2. Credit Card");
                    System.out.println("3. Cash on Delivery");
                    System.out.println("4. Return to Bill Menu");
                    int payChoice = readInt("Enter your choice: ");
                    Payment payment;
                    if (payChoice == 1)
                        payment = new UPIPayment(bill.discountedAmount());
                    else if (payChoice == 2)
                        payment = new CardPayment(bill.discountedAmount());
                    else if (payChoice == 3)
                        payment = new CashPayment(bill.discountedAmount());
                    else if (payChoice == 4)
                        break;
                    else {
                        System.out.println("Invalid payment choice.");
                        break;
                    }

                    System.out.printf("Payment fee: Rs. %.2f%n", payment.calculateFee());
                    System.out.printf("Final payable: Rs. %.2f%n",
                            bill.discountedAmount() + payment.calculateFee());
                    System.out.print("Confirm checkout (Y/N): ");
                    String confirm = sc.nextLine();
                    if (confirm.equalsIgnoreCase("Y")) {
                        bill.finalizeBill(payment, catalogue);
                        return;
                    } else {
                        System.out.println("Checkout cancelled. Stock unchanged.");
                    }
                    break;
                case 7:
                    System.out.println("Bill cancelled. Stock unchanged.");
                    return;
                default:
                    System.out.println("Invalid menu choice.");
            }
        }
    }

    public static void main(String[] args) {
        loadProducts();
        while (true) {
            System.out.println("\n========== RETAIL BILLING SYSTEM ==========");
            System.out.println("1. Create New Bill");
            System.out.println("2. Exit");
            int choice = readInt("Enter your choice: ");

            if (choice == 1) {
                System.out.print("Enter customer name: ");
                String name = sc.nextLine();
                int category = readInt("Customer category (1. Regular / 2. Premium): ");
                Customer customer;
                if (category == 1)
                    customer = new RegularCustomer(nextCustomerId++, name);
                else if (category == 2)
                    customer = new PremiumCustomer(nextCustomerId++, name);
                else {
                    System.out.println("Invalid customer category.");
                    continue;
                }

                Bill bill = new Bill(nextBillId++, customer);
                System.out.println("Bill created successfully! Bill ID: " + bill.billId);
                billMenu(bill);
            } else if (choice == 2) {
                System.out.println("Thank you for using Retail Billing System.");
                break;
            } else {
                System.out.println("Invalid menu choice.");
            }
        }
        sc.close();
    }
}
