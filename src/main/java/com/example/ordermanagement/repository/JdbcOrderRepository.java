package com.example.ordermanagement.repository;

import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.OrderStatus;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JdbcOrderRepository implements OrderRepository {

    private static final RowMapper<Order> ORDER_ROW_MAPPER = new OrderRowMapper();

    private final JdbcTemplate jdbcTemplate;

    public JdbcOrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Order save(Order order) {
        if (order.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement preparedStatement = connection.prepareStatement(
                        "INSERT INTO orders (customer_id, product_name, quantity, unit_price, total_price, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS
                );
                setStatementParameters(preparedStatement, order);
                return preparedStatement;
            }, keyHolder);

            Number generatedKey = keyHolder.getKey();
            if (generatedKey != null) {
                order.setId(generatedKey.longValue());
            }
            return order;
        }

        jdbcTemplate.update(
                "UPDATE orders SET customer_id = ?, product_name = ?, quantity = ?, unit_price = ?, total_price = ?, status = ?, created_at = ?, updated_at = ? WHERE id = ?",
                order.getCustomerId(),
                order.getProductName(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalPrice(),
                order.getStatus().name(),
                Timestamp.from(order.getCreatedAt()),
                Timestamp.from(order.getUpdatedAt()),
                order.getId()
        );
        return order;
    }

    @Override
    public Optional<Order> findById(Long id) {
        List<Order> result = jdbcTemplate.query(
                "SELECT id, customer_id, product_name, quantity, unit_price, total_price, status, created_at, updated_at FROM orders WHERE id = ?",
                ORDER_ROW_MAPPER,
                id
        );
        return result.stream().findFirst();
    }

    @Override
    public List<Order> findAll() {
        return jdbcTemplate.query(
                "SELECT id, customer_id, product_name, quantity, unit_price, total_price, status, created_at, updated_at FROM orders ORDER BY id",
                ORDER_ROW_MAPPER
        );
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM orders WHERE id = ?", id);
    }

    @Override
    public boolean existsById(Long id) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE id = ?",
                Integer.class,
                id
        );
        return count != null && count > 0;
    }

    private void setStatementParameters(PreparedStatement preparedStatement, Order order) throws SQLException {
        preparedStatement.setString(1, order.getCustomerId());
        preparedStatement.setString(2, order.getProductName());
        preparedStatement.setInt(3, order.getQuantity());
        preparedStatement.setBigDecimal(4, order.getUnitPrice());
        preparedStatement.setBigDecimal(5, order.getTotalPrice());
        preparedStatement.setString(6, order.getStatus().name());
        preparedStatement.setTimestamp(7, Timestamp.from(order.getCreatedAt()));
        preparedStatement.setTimestamp(8, Timestamp.from(order.getUpdatedAt()));
    }

    private static final class OrderRowMapper implements RowMapper<Order> {
        @Override
        public Order mapRow(ResultSet rs, int rowNum) throws SQLException {
            Order order = new Order();
            order.setId(rs.getLong("id"));
            order.setCustomerId(rs.getString("customer_id"));
            order.setProductName(rs.getString("product_name"));
            order.setQuantity(rs.getInt("quantity"));
            order.setUnitPrice(rs.getBigDecimal("unit_price"));
            order.setTotalPrice(rs.getBigDecimal("total_price"));
            order.setStatus(OrderStatus.valueOf(rs.getString("status")));
            Timestamp createdAt = rs.getTimestamp("created_at");
            Timestamp updatedAt = rs.getTimestamp("updated_at");
            order.setCreatedAt(createdAt != null ? createdAt.toInstant() : Instant.EPOCH);
            order.setUpdatedAt(updatedAt != null ? updatedAt.toInstant() : Instant.EPOCH);
            return order;
        }
    }
}
