package com.canteen.repository;

import com.canteen.model.Order;
import com.canteen.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Get ek particular user ke ek status wala order
    Optional<Order> findByUserAndStatus(User user, String status);

    // Get saare orders ek user ke, latest pehle
    List<Order> findByUserOrderByCreatedAtDesc(User user);
}

