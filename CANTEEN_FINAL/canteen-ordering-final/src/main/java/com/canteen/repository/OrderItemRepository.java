package com.canteen.repository;

import com.canteen.model.OrderItem;
import com.canteen.model.Order;
import com.canteen.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Get all items by order
    List<OrderItem> findByOrder(Order order);
    
    // Find order item by order and menu item
    Optional<OrderItem> findByOrderAndMenuItem(Order order, MenuItem menuItem);
}
