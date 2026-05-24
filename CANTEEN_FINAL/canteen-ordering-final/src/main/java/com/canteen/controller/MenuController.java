package com.canteen.controller;

import com.canteen.model.MenuItem;
import com.canteen.model.Order;
import com.canteen.model.OrderItem;
import com.canteen.model.User;
import com.canteen.repository.MenuItemRepository;
import com.canteen.repository.OrderRepository;
import com.canteen.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class MenuController {

    private final MenuItemRepository menuRepo;
    private final OrderRepository orderRepo;
    private final UserRepository userRepo;

    public MenuController(MenuItemRepository menuRepo, OrderRepository orderRepo, UserRepository userRepo) {
        this.menuRepo = menuRepo; this.orderRepo = orderRepo; this.userRepo = userRepo;
    }

    @GetMapping("/menu")
    public String menu(Model model, Principal principal) {
        List<MenuItem> items = menuRepo.findAll();
        System.out.println("Found " + items.size() + " menu items");
        // Known name → filename mapping to ensure distinct icons
        Map<String, String> nameToFile = Map.of(
            "veg sandwich", "veg-sandwich.svg",
            "paneer roll", "paneer-roll.svg",
            "samosa", "samosa.svg",
            "tea", "tea.svg",
            "coffee", "coffee.svg",
            "burger", "burger.svg",
            "pizza slice", "pizza-slice.svg",
            "cold drink", "cold-drink.svg"
        );

        for (MenuItem item : items) {
            // Normalize/repair only when URL is missing/placeholder/relative; otherwise trust DB value
            String nameKey = item.getName() == null ? "" : item.getName().toLowerCase().trim();
            String mapped = nameToFile.get(nameKey);

            String url = item.getImageUrl();
            boolean missing = (url == null || url.trim().isEmpty());
            boolean looksPlaceholder = (!missing) && (url.contains("300x200?text=") || url.contains("placeholder") || url.contains("dummyimage"));
            boolean notAbsoluteOrRoot = (!missing) && !(url.startsWith("http://") || url.startsWith("https://") || url.startsWith("/"));

            if (missing || looksPlaceholder || notAbsoluteOrRoot) {
                String slug = nameKey.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
                String filename = mapped != null ? mapped : (slug.isEmpty() ? "veg-sandwich.svg" : slug + ".svg");
                item.setImageUrl("/images/food/" + filename);
            }

            System.out.println("Item: " + item.getName() + ", Image URL: " + item.getImageUrl());
        }
        model.addAttribute("items", items);
        model.addAttribute("username", principal.getName());
        return "menu";
    }

    @PostMapping("/order/create")
    public String createOrder(Principal principal, @RequestParam String customerName, @RequestParam Long[] itemId, @RequestParam int[] qty) {
        User user = userRepo.findByUsername(principal.getName()).orElse(null);
        Order order = new Order(customerName);
        order.setUser(user);
        for(int i=0;i<itemId.length;i++) {
            if(qty[i]<=0) continue;
            Optional<MenuItem> m = menuRepo.findById(itemId[i]);
            if(m.isPresent()) {
                OrderItem oi = new OrderItem();
                oi.setMenuItem(m.get());
                oi.setQuantity(qty[i]);
                oi.setOrder(order);
                order.getItems().add(oi);
            }
        }
        orderRepo.save(order);
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    public String orders(Model model, Principal principal) {
        User user = userRepo.findByUsername(principal.getName()).orElse(null);
        List<Order> orders = orderRepo.findByUserOrderByCreatedAtDesc(user);
        model.addAttribute("orders", orders);
        return "orders";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, Principal principal) {
        Order o = orderRepo.findById(id).orElse(null);
        if(o!=null && o.getStatus().equals("PLACED") && o.getUser()!=null && o.getUser().getUsername().equals(principal.getName())) {
            orderRepo.delete(o);
        }
        return "redirect:/orders";
    }

    @GetMapping("/test-images")
    public String testImages() {
        return "forward:/test-images.html";
    }
}
