package com.tcc.microsservicos.orderservice.repository;

import com.tcc.microsservicos.orderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserId(Long userId); // MUDANÇA PRINCIPAL AQUI
}