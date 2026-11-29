package com.campusloop.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ListingController {
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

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

    @PostMapping("/api/listings")
    @ResponseStatus(HttpStatus.CREATED)
    public void createListing(@RequestBody CreateListingRequest request) throws SQLException {
        String title = request.title() == null ? "" : request.title().strip();
        String condition = request.itemCondition() == null ? "" : request.itemCondition().strip();
        BigDecimal price = request.price();

        if (title.isEmpty() || title.codePointCount(0, title.length()) > 120) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Title must be between 1 and 120 characters.");
        }

        if (condition.isEmpty() || condition.codePointCount(0, condition.length()) > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Item condition must be between 1 and 30 characters.");
        }

        if (price == null || price.signum() < 0
                || price.compareTo(MAX_PRICE) > 0 || price.stripTrailingZeros().scale() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Price must be between 0 and 99999999.99 with at most two decimal places.");
        }

        String sql = "INSERT INTO listings (title, price, item_condition) VALUES (?, ?, ?)";

        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, title);
            statement.setBigDecimal(2, price);
            statement.setString(3, condition);
            statement.executeUpdate();
        }
    }

    public record CreateListingRequest(String title, BigDecimal price, String itemCondition) {}

    public record Listing(long id, String title, BigDecimal price, String itemCondition) {}
}
