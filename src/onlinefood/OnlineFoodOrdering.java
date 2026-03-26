package onlinefood;
import java.sql.*;
import java.util.*;

public class OnlineFoodOrdering {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("===== ONLINE FOOD ORDERING =====");
            System.out.println("1. User Login");
            System.out.println("2. User Registration");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> userMenu();
                case 2 -> registerUser();
                case 3 -> adminMenu();
                case 4 -> { System.out.println("Exiting..."); return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // USER
    static void registerUser() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Username: ");
            String username = sc.nextLine();
            System.out.print("Enter Password: ");
            String password = sc.nextLine();

            String sql = "INSERT INTO users (name, username, password) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.executeUpdate();
            System.out.println("User registered successfully!");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static int loginUser(String username, String password) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT user_id FROM users WHERE username=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("user_id");
            return -1;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return -1;
        }
    }

    static void userMenu() {
        System.out.print("Enter username: ");
        String username = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        int userId = loginUser(username, password);
        if (userId == -1) {
            System.out.println("Login failed!");
            return;
        }

        while (true) {
            System.out.println("----- USER PANEL -----");
            System.out.println("1. Browse Restaurants");
            System.out.println("2. View Orders");
            System.out.println("3. Give Review");
            System.out.println("4. Logout");
            System.out.print("Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> browseRestaurants(userId);
                case 2 -> viewOrders(userId);
                case 3 -> giveReview(userId);
                case 4 -> { System.out.println("Logging out..."); return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    //ADMIN
    static void adminMenu() {
        System.out.print("Enter Admin Password: ");
        String pass = sc.nextLine();
        if (!pass.equals("admin123")) { 
            System.out.println("Wrong password!");
            return;
        }

        while (true) {
            System.out.println("----- ADMIN PANEL -----");
            System.out.println("1. Add Restaurant");
            System.out.println("2. Add Menu Item");
            System.out.println("3. View Orders");
            System.out.println("4. Logout");
            System.out.print("Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> addRestaurant();
                case 2 -> addMenuItem();
                case 3 -> viewAllOrders();
                case 4 -> { System.out.println("Logging out..."); return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    //METHODS 
    static void addRestaurant() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Restaurant Name: ");
            String name = sc.nextLine();
            System.out.print("Location: ");
            String loc = sc.nextLine();

            String sql = "INSERT INTO restaurants (name, location) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, loc);
            ps.executeUpdate();
            System.out.println("Restaurant added!");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void addMenuItem() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Restaurant ID: ");
            int rid = sc.nextInt();
            sc.nextLine();
            System.out.print("Item Name: ");
            String name = sc.nextLine();
            System.out.print("Price: ");
            double price = sc.nextDouble();
            sc.nextLine();

            String sql = "INSERT INTO menu_items (restaurant_id, item_name, price) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, rid);
            ps.setString(2, name);
            ps.setDouble(3, price);
            ps.executeUpdate();
            System.out.println("Menu Item added!");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void browseRestaurants(int userId) {
        try (Connection con = DBConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM restaurants");
            while (rs.next()) {
                System.out.println(rs.getInt("restaurant_id") + ". " + rs.getString("name") + " (" + rs.getString("location") + ")");
            }

            System.out.print("Select Restaurant ID to view menu: ");
            int rid = sc.nextInt();
            sc.nextLine();

            rs = st.executeQuery("SELECT * FROM menu_items WHERE restaurant_id=" + rid);
            Map<Integer, Double> menuMap = new HashMap<>();
            while (rs.next()) {
                System.out.println(rs.getInt("item_id") + ". " + rs.getString("item_name") + " - ₹" + rs.getDouble("price"));
                menuMap.put(rs.getInt("item_id"), rs.getDouble("price"));
            }

            // Ordering
            Map<Integer, Integer> cart = new HashMap<>();
            while (true) {
                System.out.print("Enter Item ID to add to cart (0 to finish): ");
                int itemId = sc.nextInt();
                if (itemId == 0) break;
                System.out.print("Quantity: ");
                int qty = sc.nextInt();
                cart.put(itemId, cart.getOrDefault(itemId, 0) + qty);
            }

            // Calculate total
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                Double price = menuMap.get(entry.getKey());
                if (price != null) {
                } else {
                    System.out.println("Warning: Item ID " + entry.getKey() + " does not exist in menu.");
                }
            }

            // Save Order
            String sql = "INSERT INTO orders (user_id, restaurant_id, total_amount) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, userId);
            ps.setInt(2, rid);
            double total = 0;
			ps.setDouble(3, total);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            int orderId = 0;
            if (keys.next()) orderId = keys.getInt(1);

            // Save Order Items
            sql = "INSERT INTO order_items (order_id, item_id, quantity) VALUES (?, ?, ?)";
            ps = con.prepareStatement(sql);
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                ps.setInt(1, orderId);
                ps.setInt(2, entry.getKey());
                ps.setInt(3, entry.getValue());
                ps.executeUpdate();
            }

            System.out.println("Order placed successfully! Waiting for delivery.");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void viewOrders(int userId) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM orders WHERE user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                System.out.println("Order ID: " + rs.getInt("order_id") +
                                   ", Restaurant ID: " + rs.getInt("restaurant_id") +
                                   ", Amount: ₹" + rs.getDouble("total_amount") +
                                   ", Status: " + rs.getString("order_status") +
                                   ", Time: " + rs.getTimestamp("order_time"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void giveReview(int userId) {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Enter Restaurant ID to review: ");
            int rid = sc.nextInt();
            System.out.print("Rating (1-5): ");
            int rating = sc.nextInt();
            sc.nextLine();
            System.out.print("Comment: ");
            String comment = sc.nextLine();

            String sql = "INSERT INTO reviews (user_id, restaurant_id, rating, comment) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, rid);
            ps.setInt(3, rating);
            ps.setString(4, comment);
            ps.executeUpdate();
            System.out.println("Review submitted!");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void viewAllOrders() {
        try (Connection con = DBConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM orders");
            while (rs.next()) {
                System.out.println("Order ID: " + rs.getInt("order_id") +
                                   ", User ID: " + rs.getInt("user_id") +
                                   ", Restaurant ID: " + rs.getInt("restaurant_id") +
                                   ", Amount: ₹" + rs.getDouble("total_amount") +
                                   ", Status: " + rs.getString("order_status"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
