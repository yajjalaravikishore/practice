package com.pharmacy.repository;

import com.pharmacy.entity.Cart;
import com.pharmacy.entity.Product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    List<Cart> findByPatient_Id(Long patientId);

    Optional<Cart> findByPatient_IdAndProduct_ProductId(Long patientId, Long productId);

    void deleteByPatient_Id(Long patientId);

    boolean existsByPatient_IdAndProduct_ProductId(Long patientId, Long productId);

    List<Cart> findByProduct_ProductId(Long productId);

	Optional<Cart> findByCartIdAndPatient_Id(Long cartId, Long patientId);
}