package com.example.tshirts.util;

import com.example.tshirts.exception.BadRequestException;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

public class CsvParser {

    public record Row(String color, int cottonPart, int quantity) {
    }

    public static List<Row> parse(InputStream is, Charset charset) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, charset))) {
            String header = br.readLine();
            if (header == null) throw new BadRequestException("Empty file");
            String[] h = header.split(",");
            if (h.length < 3 || !"color".equalsIgnoreCase(h[0].trim())
                    || !"cottonPart".equalsIgnoreCase(h[1].trim())
                    || !"quantity".equalsIgnoreCase(h[2].trim())) {
                throw new BadRequestException("Invalid CSV header. Expected: color,cottonPart,quantity");
            }
            List<Row> rows = new ArrayList<>();
            String line;
            int lineNo = 1;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 3) {
                    throw new BadRequestException("Invalid format at line " + lineNo);
                }
                String color = parts[0].trim();
                int cotton = parseInt(parts[1].trim(), "cottonPart", lineNo);
                int qty = parseInt(parts[2].trim(), "quantity", lineNo);
                if (cotton < 0 || cotton > 100)
                    throw new BadRequestException("cottonPart out of range (line " + lineNo + ")");
                if (qty <= 0) throw new BadRequestException("quantity must be > 0 (line " + lineNo + ")");
                if (color.isEmpty()) throw new BadRequestException("color is empty (line " + lineNo + ")");
                rows.add(new Row(color, cotton, qty));
            }
            if (rows.isEmpty()) throw new BadRequestException("No data to load");
            return rows;
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("Error reading CSV: " + e.getMessage());
        }
    }

    private static int parseInt(String s, String field, int lineNo) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new BadRequestException("Field " + field + " is not a number (line " + lineNo + ")");
        }
    }
}