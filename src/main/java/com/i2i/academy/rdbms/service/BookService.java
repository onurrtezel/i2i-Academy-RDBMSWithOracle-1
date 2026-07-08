package com.i2i.academy.rdbms.service;

import com.i2i.academy.rdbms.dto.BookDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void importBooks(String rawDelimitedString) {
        // 1. Call PL/SQL function to get XML representation
        String xmlData = jdbcTemplate.execute((Connection conn) -> {
            try (CallableStatement stmt = conn.prepareCall("{ ? = call BOOK_OPERATIONS.parse_to_xml(?) }")) {
                stmt.registerOutParameter(1, Types.CLOB);
                stmt.setString(2, rawDelimitedString);
                stmt.execute();
                return stmt.getString(1);
            }
        });

        // 2. Call PL/SQL function to get JSON representation
        String jsonData = jdbcTemplate.execute((Connection conn) -> {
            try (CallableStatement stmt = conn.prepareCall("{ ? = call BOOK_OPERATIONS.parse_to_json(?) }")) {
                stmt.registerOutParameter(1, Types.CLOB);
                stmt.setString(2, rawDelimitedString);
                stmt.execute();
                return stmt.getString(1);
            }
        });

        // 3. Call PL/SQL procedure to insert both XML and JSON representations
        jdbcTemplate.execute((Connection conn) -> {
            try (CallableStatement stmt = conn.prepareCall("{ call BOOK_OPERATIONS.insert_books(?, ?) }")) {
                stmt.setString(1, xmlData);
                stmt.setString(2, jsonData);
                stmt.execute();
                return null;
            }
        });
    }

    public List<BookDTO> getAllBooks() {
        return jdbcTemplate.execute((Connection conn) -> {
            try (CallableStatement stmt = conn.prepareCall("{ call BOOK_OPERATIONS.fetch_books(?) }")) {
                stmt.registerOutParameter(1, oracle.jdbc.OracleTypes.CURSOR);
                stmt.execute();
                try (ResultSet rs = (ResultSet) stmt.getObject(1)) {
                    List<BookDTO> books = new ArrayList<>();
                    while (rs.next()) {
                        BookDTO book = new BookDTO(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("author_name"),
                            rs.getString("publisher_name")
                        );
                        books.add(book);
                    }
                    return books;
                }
            }
        });
    }
}
