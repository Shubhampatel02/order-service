package com.example.order.service;

import org.springframework.stereotype.Service;

import com.example.order.client.ProductClient;
import com.example.order.client.UserClient;
import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.dto.ProductResponse;
import com.example.order.dto.UserResponse;
import com.example.order.entity.Order;
import com.example.order.repository.OrderRepository;

@Service
public class OrderServiceImpl implements OrderService {

	private final OrderRepository orderRepository;
    private final UserClient userClient;
    private final ProductClient productClient;

    public OrderServiceImpl(OrderRepository orderRepository,
                            UserClient userClient,
                            ProductClient productClient) {
        this.orderRepository = orderRepository;
        this.userClient = userClient;
        this.productClient = productClient;
    }

    @Override
    public OrderResponse createOrder(OrderRequest request) {

        // 1️⃣ Validate user
        UserResponse user = userClient.getUserById(request.getUserId());
        System.out.println(user);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        System.out.println(request.getProductId());
        // 2️⃣ Validate product
        ProductResponse product = productClient.getProductById(request.getProductId());
        System.out.println(product);
        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        // 3️⃣ Calculate price
        double totalPrice = product.getPrice() * request.getQuantity();

        // 4️⃣ Reduce stock
        productClient.reduceStock(product.getId(), request.getQuantity());

        // 5️⃣ Save order
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(totalPrice);
        order.setStatus("CREATED");

        Order savedOrder = orderRepository.save(order);

        return mapToResponse(savedOrder);
    }

    private OrderResponse mapToResponse(Order order) {

        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setUserId(order.getUserId());
        response.setProductId(order.getProductId());
        response.setQuantity(order.getQuantity());
        response.setTotalPrice(order.getTotalPrice());
        response.setStatus(order.getStatus());

        return response;
    }
    @Override
    public OrderResponse getOrderById(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return mapToResponse(order);
    }

    @Override
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

   
}