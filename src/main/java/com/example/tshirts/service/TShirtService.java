package com.example.tshirts.service;

import com.example.tshirts.dto.TShirtDto;
import com.example.tshirts.entity.TShirt;
import com.example.tshirts.exception.BadRequestException;
import com.example.tshirts.exception.NotEnoughTShirtsException;
import com.example.tshirts.repository.TShirtRepository;
import com.example.tshirts.repository.TShirtSpecs;
import com.example.tshirts.util.CsvParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TShirtService {
    private static final Logger log = LoggerFactory.getLogger(TShirtService.class);
    private final TShirtRepository repo;

    public TShirtService(TShirtRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public TShirtDto income(String color, int cottonPart, int quantity) {
        validateCotton(cottonPart);
        if (quantity <= 0) throw new BadRequestException("quantity must be > 0");
        TShirt tshirt = repo.findByColorIgnoreCaseAndCottonPart(color, cottonPart)
                .orElseGet(() -> new TShirt(color, cottonPart, 0));
        tshirt.setQuantity(tshirt.getQuantity() + quantity);
        TShirt saved = repo.save(tshirt);
        log.info("Incoming stock: color={}, cottonPart={}, +{}", saved.getColor(), saved.getCottonPart(), quantity);
        return toDto(saved);
    }

    @Transactional
    public TShirtDto outcome(String color, int cottonPart, int quantity) {
        validateCotton(cottonPart);
        if (quantity <= 0) throw new BadRequestException("quantity must be > 0");
        TShirt tshirt = repo.findByColorIgnoreCaseAndCottonPart(color, cottonPart)
                .orElseThrow(() -> new NotEnoughTShirtsException("No item found with the given parameters"));
        if (tshirt.getQuantity() < quantity) {
            throw new NotEnoughTShirtsException("Not enough T-shirts in stock. Available: " + tshirt.getQuantity());
        }
        tshirt.setQuantity(tshirt.getQuantity() - quantity);
        TShirt saved = repo.save(tshirt);
        log.info("Outgoing stock: color={}, cottonPart={}, -{}", saved.getColor(), saved.getCottonPart(), quantity);
        return toDto(saved);
    }

    @Transactional
    public TShirtDto update(Long id, String color, int cottonPart, int quantity) {
        validateCotton(cottonPart);
        if (quantity < 0) throw new BadRequestException("quantity must be >= 0");
        TShirt tshirt = repo.findById(id)
                .orElseThrow(() -> new BadRequestException("T-shirt with id=" + id + " not found"));
        tshirt.setColor(color);
        tshirt.setCottonPart(cottonPart);
        tshirt.setQuantity(quantity);
        try {
            TShirt saved = repo.save(tshirt);
            log.info("Updated: id={}, color={}, cotton={}, quantity={}",
                    saved.getId(), saved.getColor(), saved.getCottonPart(), saved.getQuantity());
            return toDto(saved);
        } catch (Exception e) {
            throw new BadRequestException("Conflict in values color+cottonPart. " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public long count(String color, String op, Integer cottonValue, Integer cottonMin, Integer cottonMax) {
        Specification<TShirt> spec = TShirtSpecs.colorEquals(color);
        boolean usedRange = (cottonMin != null || cottonMax != null);
        if (usedRange) {
            spec = spec.and(TShirtSpecs.cottonBetween(cottonMin, cottonMax));
        } else {
            if (op != null) {
                spec = switch (op) {
                    case "equal" -> spec.and(TShirtSpecs.cottonEqual(cottonValue));
                    case "moreThan" -> spec.and(TShirtSpecs.cottonMoreThan(cottonValue));
                    case "lessThan" -> spec.and(TShirtSpecs.cottonLessThan(cottonValue));
                    default -> throw new BadRequestException("Unsupported operator: " + op);
                };
            }
        }
        List<TShirt> list = repo.findAll(spec);
        long total = list.stream().mapToLong(TShirt::getQuantity).sum();
        log.info("Count request: color={}, op={}, cottonValue={}, range=[{},{}] -> total={}",
                color, op, cottonValue, cottonMin, cottonMax, total);
        return total;
    }

    @Transactional(readOnly = true)
    public List<TShirtDto> list(String color, Integer cottonMin, Integer cottonMax, String sortBy, String sortDir) {
        Specification<TShirt> spec = TShirtSpecs.colorEquals(color).and(TShirtSpecs.cottonBetween(cottonMin, cottonMax));
        Sort sort = Sort.unsorted();
        if (sortBy != null) {
            Sort.Direction dir = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
            if ("color".equalsIgnoreCase(sortBy)) sort = Sort.by(dir, "color");
            else if ("cottonPart".equalsIgnoreCase(sortBy)) sort = Sort.by(dir, "cottonPart");
            else sort = Sort.by(dir, "id");
        }
        return repo.findAll(spec, sort).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public int uploadCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BadRequestException("File not provided");
        try (InputStream is = file.getInputStream()) {
            List<CsvParser.Row> rows = CsvParser.parse(is, StandardCharsets.UTF_8);
            int processed = 0;
            for (CsvParser.Row r : rows) {
                income(r.color(), r.cottonPart(), r.quantity());
                processed++;
            }
            log.info("Batch CSV upload: {} records processed", processed);
            return processed;
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("Error while processing file: " + e.getMessage());
        }
    }

    private void validateCotton(int cottonPart) {
        if (cottonPart < 0 || cottonPart > 100) {
            throw new BadRequestException("cottonPart must be in range [0..100]");
        }
    }

    private TShirtDto toDto(TShirt t) {
        return new TShirtDto(t.getId(), t.getColor(), t.getCottonPart(), t.getQuantity());
    }
}