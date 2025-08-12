package com.example.tshirts.service;

import com.example.tshirts.dto.TShirtDto;
import com.example.tshirts.exception.NotEnoughTShirtsException;
import com.example.tshirts.repository.TShirtRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(TShirtService.class)
class TShirtServiceTest {

    @Autowired
    TShirtService service;

    @Autowired
    TShirtRepository repo;

    @Test
    void incomeAndCount() {
        service.income("red", 50, 10);
        service.income("red", 50, 5);
        service.income("blue", 80, 7);

        long totalRed = service.count("red", "equal", 50, null, null);
        assertEquals(15, totalRed);

        long moreCotton = service.count(null, "moreThan", 60, null, null);
        assertEquals(7, moreCotton);

        long range = service.count(null, null, null, 40, 60);
        assertEquals(15, range);
    }

    @Test
    void outcomeOkAndFail() {
        service.income("black", 30, 3);
        TShirtDto after = service.outcome("black", 30, 2);
        assertEquals(1, after.getQuantity());

        assertThrows(NotEnoughTShirtsException.class, () ->
                service.outcome("black", 30, 5));
    }
}
