package com.session20_bai3.service;

import com.session20_bai3.dto.OrderSummaryDTO;
import com.session20_bai3.entity.AppUser;
import com.session20_bai3.entity.OrderItem;
import com.session20_bai3.entity.OrderStatus;
import com.session20_bai3.entity.PurchaseOrder;
import com.session20_bai3.repository.AppUserRepository;
import com.session20_bai3.repository.PurchaseOrderRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final AppUserRepository appUserRepository;

    public OrderService(PurchaseOrderRepository purchaseOrderRepository, AppUserRepository appUserRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.appUserRepository = appUserRepository;
    }

    public OrderSummaryDTO getMySummary() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<PurchaseOrder> orders = purchaseOrderRepository.findAllByUserId(user.getId());

        List<PurchaseOrder> completedOrders = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .collect(Collectors.toList());

        double totalSpent = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        List<String> purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .map(OrderItem::getProduct)
                .map(product -> product.getName())
                .distinct()
                .collect(Collectors.toList());

        return new OrderSummaryDTO(totalSpent, purchasedItems);
    }
}
