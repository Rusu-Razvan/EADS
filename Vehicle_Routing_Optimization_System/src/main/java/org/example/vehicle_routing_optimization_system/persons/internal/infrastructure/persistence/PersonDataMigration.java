package org.example.vehicle_routing_optimization_system.persons.internal.infrastructure.persistence;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PersonDataMigration implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    public PersonDataMigration(JdbcTemplate jdbcTemplate, DataSource dataSource) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws SQLException {
        if (hasTable("customers")) {
            migrateProfiles("customers");
            makeLegacyPersonalColumnsNullable("customers");
            requireProfilePersonIds("customers");
            addUniqueConstraint("customers", "person_id", "uq_customers_person_id");
            addForeignKey("customers", "person_id", "fk_customers_person");
        }
        if (hasTable("drivers")) {
            migrateProfiles("drivers");
            makeLegacyPersonalColumnsNullable("drivers");
            requireProfilePersonIds("drivers");
            addUniqueConstraint("drivers", "person_id", "uq_drivers_person_id");
            addForeignKey("drivers", "person_id", "fk_drivers_person");
        }
        if (hasTable("users")) {
            migrateUsers();
            addUniqueConstraint("users", "person_id", "uq_users_person_id");
            addForeignKey("users", "person_id", "fk_users_person");
        }
    }

    private void migrateProfiles(String table) throws SQLException {
        boolean hasName = hasColumn(table, "name");
        boolean hasEmail = hasColumn(table, "email");
        boolean hasPhone = hasColumn(table, "phone");
        List<String> select = new ArrayList<>(List.of("id", "person_id"));
        if (hasName && hasEmail && hasPhone) {
            select.addAll(List.of("name", "email", "phone"));
        }

        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList("SELECT " + String.join(", ", select)
                        + " FROM " + table + " WHERE person_id IS NULL");
        if (!rows.isEmpty() && !(hasName && hasEmail && hasPhone)) {
            throw new IllegalStateException("Cannot migrate " + table
                    + ": profile rows have no person_id and legacy personal columns are missing.");
        }

        for (Map<String, Object> row : rows) {
            String name = (String) row.get("name");
            String email = (String) row.get("email");
            if (name == null || email == null) {
                throw new IllegalStateException("Cannot migrate " + table + " row "
                        + row.get("id") + ": name or email is null.");
            }
            Long personId = insertPerson(name, email, (String) row.get("phone"));
            jdbcTemplate.update("UPDATE " + table + " SET person_id = ? WHERE id = ?",
                    personId, row.get("id"));
        }
    }

    private void migrateUsers() throws SQLException {
        boolean hasCustomerId = hasTable("customers") && hasColumn("users", "customer_id");
        boolean hasDriverId = hasTable("drivers") && hasColumn("users", "driver_id");
        List<String> select = new ArrayList<>(List.of("id", "person_id", "role"));
        if (hasCustomerId) select.add("customer_id");
        if (hasDriverId) select.add("driver_id");

        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList("SELECT " + String.join(", ", select)
                        + " FROM users WHERE person_id IS NULL");
        for (Map<String, Object> row : rows) {
            Long customerPersonId = hasCustomerId
                    ? findProfilePersonId("customers", row.get("customer_id")) : null;
            Long driverPersonId = hasDriverId
                    ? findProfilePersonId("drivers", row.get("driver_id")) : null;
            Long personId;
            if (customerPersonId != null && driverPersonId != null
                    && !customerPersonId.equals(driverPersonId)) {
                String role = Objects.toString(row.get("role"), "");
                personId = switch (role) {
                    case "ROLE_CUSTOMER" -> customerPersonId;
                    case "ROLE_DRIVER" -> driverPersonId;
                    default -> throw new IllegalStateException("Cannot migrate user " + row.get("id")
                            + ": customer_id and driver_id refer to different people.");
                };
            } else {
                personId = customerPersonId != null ? customerPersonId : driverPersonId;
            }
            if (personId != null) {
                jdbcTemplate.update("UPDATE users SET person_id = ? WHERE id = ?",
                        personId, row.get("id"));
            }
        }
    }

    private Long findProfilePersonId(String table, Object profileId) {
        if (profileId == null) return null;
        List<Long> personIds = jdbcTemplate.query(
                "SELECT person_id FROM " + table + " WHERE id = ?",
                (resultSet, rowNumber) -> resultSet.getObject(1, Long.class),
                profileId);
        if (personIds.isEmpty()) {
            throw new IllegalStateException("Cannot migrate users: missing " + table
                    + " profile with id " + profileId + ".");
        }
        return personIds.getFirst();
    }

    private Long insertPerson(String name, String email, String phone) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO persons (name, email, phone) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, phone);
            return statement;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Person migration did not receive a generated person ID.");
        }
        return key.longValue();
    }

    private void makeLegacyPersonalColumnsNullable(String table) throws SQLException {
        for (String column : List.of("name", "email")) {
            if (hasColumn(table, column)) {
                jdbcTemplate.execute("ALTER TABLE " + table + " ALTER COLUMN " + column + " DROP NOT NULL");
            }
        }
    }

    private void requireProfilePersonIds(String table) {
        Long missing = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE person_id IS NULL", Long.class);
        if (missing != null && missing > 0) {
            throw new IllegalStateException(table + " contains profiles without person_id after migration.");
        }
        jdbcTemplate.execute("ALTER TABLE " + table + " ALTER COLUMN person_id SET NOT NULL");
    }

    private void addUniqueConstraint(String table, String column, String constraintName) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();
            for (String tableName : List.of(table, table.toUpperCase())) {
                try (ResultSet indexes = metadata.getIndexInfo(
                        connection.getCatalog(), connection.getSchema(), tableName, true, false)) {
                    while (indexes.next()) {
                        if (column.equalsIgnoreCase(indexes.getString("COLUMN_NAME"))
                                && !indexes.getBoolean("NON_UNIQUE")) {
                            return;
                        }
                    }
                }
            }
        }
        jdbcTemplate.execute("ALTER TABLE " + table + " ADD CONSTRAINT " + constraintName
                + " UNIQUE (" + column + ")");
    }

    private void addForeignKey(String table, String column, String constraintName) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();
            for (String tableName : List.of(table, table.toUpperCase())) {
                try (ResultSet keys = metadata.getImportedKeys(
                        connection.getCatalog(), connection.getSchema(), tableName)) {
                    while (keys.next()) {
                        if (column.equalsIgnoreCase(keys.getString("FKCOLUMN_NAME"))
                                && "persons".equalsIgnoreCase(keys.getString("PKTABLE_NAME"))) {
                            return;
                        }
                    }
                }
            }
        }
        jdbcTemplate.execute("ALTER TABLE " + table + " ADD CONSTRAINT " + constraintName
                + " FOREIGN KEY (" + column + ") REFERENCES persons(id)");
    }

    private boolean hasColumn(String table, String column) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();
            for (String tableName : List.of(table, table.toUpperCase())) {
                try (ResultSet columns = metadata.getColumns(
                        connection.getCatalog(), connection.getSchema(), tableName, null)) {
                    while (columns.next()) {
                        if (column.equalsIgnoreCase(columns.getString("COLUMN_NAME"))) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean hasTable(String table) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();
            try (ResultSet tables = metadata.getTables(
                    connection.getCatalog(), connection.getSchema(), null, new String[]{"TABLE"})) {
                while (tables.next()) {
                    if (table.equalsIgnoreCase(tables.getString("TABLE_NAME"))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
