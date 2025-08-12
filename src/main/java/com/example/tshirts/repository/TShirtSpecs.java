package com.example.tshirts.repository;

import com.example.tshirts.entity.TShirt;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
public class TShirtSpecs {
    public static Specification<TShirt> colorEquals(String color) {
        return (root, q, cb) -> color == null ? cb.conjunction()
                : cb.equal(cb.lower(root.get("color")), color.toLowerCase().trim());
    }
    public static Specification<TShirt> cottonEqual(Integer v) {
        return (root, q, cb) -> v == null ? cb.conjunction() : cb.equal(root.get("cottonPart"), v);
    }
    public static Specification<TShirt> cottonMoreThan(Integer v) {
        return (root, q, cb) -> v == null ? cb.conjunction() : cb.greaterThan(root.get("cottonPart"), v);
    }
    public static Specification<TShirt> cottonLessThan(Integer v) {
        return (root, q, cb) -> v == null ? cb.conjunction() : cb.lessThan(root.get("cottonPart"), v);
    }
    public static Specification<TShirt> cottonBetween(Integer min, Integer max) {
        return (root, q, cb) -> {
            if (min == null && max == null) return cb.conjunction();
            if (min != null && max != null) return cb.between(root.get("cottonPart"), min, max);
            if (min != null) return cb.greaterThanOrEqualTo(root.get("cottonPart"), min);
            return cb.lessThanOrEqualTo(root.get("cottonPart"), max);
        };
    }
}
