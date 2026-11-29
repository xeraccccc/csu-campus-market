package com.campusloop.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ListingController {
    private final DataSource dataSource;

    public ListingController(DataSource dataSource) {
        
        this.dataSource = dataSource;
    }

    @GetMapping("/api/listings")
    public List<Listing> getListings() throws SQLException {
        String sql = "SELECT id, title, price, item_condition FROM listings ORDER BY id";
        List<Listing> listings = new ArrayList<>();

        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql);
             var rows = statement.executeQuery()) {
            while (rows.next()) {
                listings.add(new Listing(
                        rows.getLong("id"),
                        rows.getString("title"),
                        rows.getBigDecimal("price"),
                        rows.getString("item_condition")
                ));
            }
        }

        return listings;
    }

    public record Listing(long id, String title, BigDecimal price, String itemCondition) {}
}
