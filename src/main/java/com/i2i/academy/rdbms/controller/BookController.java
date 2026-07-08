package com.i2i.academy.rdbms.controller;

import com.i2i.academy.rdbms.dto.BookDTO;
import com.i2i.academy.rdbms.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    @PostMapping("/import")
    public ResponseEntity<Map<String, String>> importBooks(@RequestBody String rawDelimitedString) {
        Map<String, String> response = new HashMap<>();
        try {
            bookService.importBooks(rawDelimitedString);
            response.put("status", "success");
            response.put("message", "Books successfully imported.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            response.put("status", "error");
            response.put("message", errorMsg);

            // Handle custom business validation rules (ORA-20101) as HTTP 400 Bad Request
            if (errorMsg != null && errorMsg.contains("ORA-20101")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            // Handle other database errors as HTTP 500 Internal Server Error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping
    public ResponseEntity<List<BookDTO>> getAllBooks() {
        List<BookDTO> books = bookService.getAllBooks();
        return ResponseEntity.ok(books);
    }
}
