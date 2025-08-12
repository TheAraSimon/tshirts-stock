package com.example.tshirts.repository;

import com.example.tshirts.entity.TShirt;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TShirtRepository extends JpaRepository<TShirt, Long>, JpaSpecificationExecutor<TShirt> {
    Optional<TShirt> findByColorIgnoreCaseAndCottonPart(String color, Integer cottonPart);
}
