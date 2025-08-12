package com.example.tshirts.controller;

import com.example.tshirts.dto.*;
import com.example.tshirts.service.TShirtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/tshirts")
@Tag(name = "TShirts", description = "T-shirt warehouse management")
public class TShirtController {

    private final TShirtService service;

    public TShirtController(TShirtService service) {
        this.service = service;
    }

    @Operation(summary = "Register incoming T-shirts")
    @PostMapping("/income")
    public TShirtDto income(@Valid @RequestBody IncomeOutcomeRequest req) {
        return service.income(req.getColor(), req.getCottonPart(), req.getQuantity());
    }

    @Operation(summary = "Register outgoing T-shirts")
    @PostMapping("/outcome")
    public TShirtDto outcome(@Valid @RequestBody IncomeOutcomeRequest req) {
        return service.outcome(req.getColor(), req.getCottonPart(), req.getQuantity());
    }

    @Operation(summary = "Get total T-shirt quantity by filters")
    @GetMapping
    public CountResponse count(
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) Integer cottonPart,
            @RequestParam(required = false) Integer cottonMin,
            @RequestParam(required = false) Integer cottonMax
    ) {
        long total = service.count(color, operator, cottonPart, cottonMin, cottonMax);
        return new CountResponse(total);
    }

    @Operation(summary = "Update T-shirt data by ID")
    @PutMapping("/{id}")
    public TShirtDto update(@PathVariable Long id, @Valid @RequestBody UpdateTShirtRequest req) {
        return service.update(id, req.getColor(), req.getCottonPart(), req.getQuantity());
    }

    @Operation(
            summary = "Batch CSV upload (color,cottonPart,quantity)",
            description = "All records are processed as incoming T-shirts"
    )
    @PostMapping(value = "/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String upload(@RequestParam("file") MultipartFile file) {
        int processed = service.uploadCsv(file);
        return "Processed=" + processed;
    }

    @Operation(summary = "List T-shirts with filter and sorting (extra)")
    @GetMapping("/list")
    public List<TShirtDto> list(
            @RequestParam(required = false) String color,
            @RequestParam(required = false) Integer cottonMin,
            @RequestParam(required = false) Integer cottonMax,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir
    ) {
        return service.list(color, cottonMin, cottonMax, sortBy, sortDir);
    }
}