package com.canteen.controller;

import com.canteen.model.MenuItem;
import com.canteen.model.OrderItem;
import com.canteen.model.Order;
import com.canteen.model.User;
import com.canteen.repository.MenuItemRepository;
import com.canteen.repository.OrderItemRepository;
import com.canteen.repository.OrderRepository;
import com.canteen.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Add item to cart
     */
    @PostMapping("/add/{menuItemId}")
    public ResponseEntity<String> addToCart(@PathVariable Long menuItemId, 
                                          @RequestParam(defaultValue = "1") int quantity,
                                          Principal principal) {
        try {
            if (principal == null) {
                System.out.println("User not authenticated");
                return ResponseEntity.badRequest().body("User not authenticated");
            }

            System.out.println("Adding item " + menuItemId + " with quantity " + quantity + " for user " + principal.getName());

            // Fetch user from DB
            User user = userRepository.findByUsername(principal.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Check if user already has an active cart order
            Optional<Order> existingOrder = orderRepository.findByUserAndStatus(user, "CART");
            Order order;
            if (existingOrder.isPresent()) {
                order = existingOrder.get();
                System.out.println("Using existing cart order: " + order.getId());
            } else {
                order = new Order();
                order.setUser(user);
                order.setStatus("CART");
                order.setCustomerName(user.getUsername());
                order = orderRepository.save(order);
                System.out.println("Created new cart order: " + order.getId());
            }

            // Get menu item
            MenuItem menuItem = menuItemRepository.findById(menuItemId)
                    .orElseThrow(() -> new RuntimeException("Menu item not found"));

            // Check if item already exists in cart
            Optional<OrderItem> existingOrderItem = orderItemRepository.findByOrderAndMenuItem(order, menuItem);
            if (existingOrderItem.isPresent()) {
                OrderItem orderItem = existingOrderItem.get();
                orderItem.setQuantity(orderItem.getQuantity() + quantity);
                orderItemRepository.save(orderItem);
                System.out.println("Updated existing order item quantity to: " + orderItem.getQuantity());
            } else {
                // Create new order item
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setMenuItem(menuItem);
                orderItem.setQuantity(quantity);
                orderItemRepository.save(orderItem);
                System.out.println("Created new order item");
            }

            return ResponseEntity.ok("Item added to cart");
        } catch (Exception e) {
            System.err.println("Error adding to cart: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error adding item to cart");
        }
    }

    /**
     * Get cart items for current user
     */
    @GetMapping("/items")
    public ResponseEntity<List<OrderItem>> getCartItems(Principal principal) {
        try {
            if (principal == null) {
                System.out.println("Principal is null");
                return ResponseEntity.badRequest().body(null);
            }

            System.out.println("Getting cart items for user: " + principal.getName());
            User user = userRepository.findByUsername(principal.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Optional<Order> cartOrder = orderRepository.findByUserAndStatus(user, "CART");
            if (cartOrder.isPresent()) {
                List<OrderItem> cartItems = orderItemRepository.findByOrder(cartOrder.get());
                System.out.println("Found " + cartItems.size() + " cart items");
                return ResponseEntity.ok(cartItems);
            }

            System.out.println("No cart order found for user");
            return ResponseEntity.ok(List.of());
        } catch (Exception e) {
            System.err.println("Error getting cart items: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * Checkout cart - convert cart to order
     */
    @PostMapping("/checkout")
    public ResponseEntity<String> checkout(Principal principal) {
        if (principal == null) {
            return ResponseEntity.badRequest().body("User not authenticated");
        }

        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<Order> cartOrder = orderRepository.findByUserAndStatus(user, "CART");
        if (cartOrder.isEmpty()) {
            return ResponseEntity.badRequest().body("Cart is empty");
        }

        Order order = cartOrder.get();
        order.setStatus("PLACED");
        order.setCustomerName(user.getUsername()); // Ensure customer name is set
        orderRepository.save(order);

        return ResponseEntity.ok("Order placed successfully");
    }

    /**
     * Clear cart
     */
    @PostMapping("/clear")
    public ResponseEntity<String> clearCart(Principal principal) {
        if (principal == null) {
            return ResponseEntity.badRequest().body("User not authenticated");
        }

        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<Order> cartOrder = orderRepository.findByUserAndStatus(user, "CART");
        if (cartOrder.isPresent()) {
            orderRepository.delete(cartOrder.get());
        }

        return ResponseEntity.ok("Cart cleared");
    }
}
