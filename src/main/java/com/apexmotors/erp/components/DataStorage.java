package com.apexmotors.erp.components;

import com.apexmotors.erp.exceptions.StorageCapacityExceededError;
import com.apexmotors.erp.models.*;
import org.yaml.snakeyaml.Yaml;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.*;
import java.util.*;
import java.util.logging.Logger;

public class DataStorage {
    private static final Logger logger = Logger.getLogger("erp_analytics.storage");
    private final Map<String, Object> dbConfig;
    private final double capacityLimitMb;
    private Connection conn;

    public DataStorage(Map<String, Object> dbConfig, double capacityLimitMb) {
        this.dbConfig = dbConfig;
        this.capacityLimitMb = capacityLimitMb;
        this.conn = connect();
        createTables();
    }

    public static DataStorage getStorage(String configPath, String baseDir) {
        Map<String, Object> dbCfg;
        double limitMb;
        Yaml yaml = new Yaml();
        try (InputStream inputStream = new FileInputStream(baseDir + "/" + configPath)) {
            Map<String, Object> config = yaml.load(inputStream);
            dbCfg = (Map<String, Object>) config.get("database");
            Map<String, Object> storageCfg = (Map<String, Object>) config.get("storage");
            limitMb = storageCfg != null && storageCfg.containsKey("capacity_limit_mb") 
                    ? ((Number) storageCfg.get("capacity_limit_mb")).doubleValue() : 100.0;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config for storage: " + e.getMessage(), e);
        }
        return new DataStorage(dbCfg, limitMb);
    }

    public String getDbName() {
        return (String) dbConfig.get("name");
    }

    private Connection connect() {
        try {
            String url = String.format("jdbc:mysql://%s:%s/%s?createDatabaseIfNotExist=true", 
                dbConfig.get("host"), dbConfig.get("port"), dbConfig.get("name"));
            return DriverManager.getConnection(url, (String) dbConfig.get("username"), (String) dbConfig.get("password"));
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to database", e);
        }
    }

    private void createTables() {
        String[] ddl = {
            "CREATE TABLE IF NOT EXISTS financial_records (transaction_id VARCHAR(50) PRIMARY KEY, date DATE NOT NULL, amount DOUBLE NOT NULL, currency VARCHAR(10) NOT NULL, category VARCHAR(50) NOT NULL, department VARCHAR(100) NOT NULL, description VARCHAR(500))",
            "CREATE TABLE IF NOT EXISTS employee_records (employee_id VARCHAR(50) PRIMARY KEY, username VARCHAR(150) NOT NULL, department VARCHAR(100) NOT NULL, role VARCHAR(150) NOT NULL, salary DOUBLE NOT NULL, join_date DATE NOT NULL, status VARCHAR(20) NOT NULL, is_active TINYINT(1) NOT NULL DEFAULT 1)",
            "CREATE TABLE IF NOT EXISTS inventory_records (item_id VARCHAR(50) PRIMARY KEY, name VARCHAR(200) NOT NULL, category VARCHAR(80) NOT NULL, quantity INT NOT NULL, unit_cost DOUBLE NOT NULL, reorder_level INT NOT NULL, last_updated DATE NOT NULL)",
            "CREATE TABLE IF NOT EXISTS customer_records (customer_id VARCHAR(50) NOT NULL, name VARCHAR(200) NOT NULL, email VARCHAR(255), segment VARCHAR(50), interaction_date DATE NOT NULL, interaction_type VARCHAR(50), value_score DOUBLE, PRIMARY KEY (customer_id, interaction_date))",
            "CREATE TABLE IF NOT EXISTS sales_records (sale_id VARCHAR(50) PRIMARY KEY, date DATE NOT NULL, product_id VARCHAR(50) NOT NULL, product_name VARCHAR(200) NOT NULL, quantity INT NOT NULL, unit_price DOUBLE NOT NULL, total_amount DOUBLE NOT NULL, customer_id VARCHAR(50), salesperson_id VARCHAR(50), region VARCHAR(80))"
        };
        try (Statement stmt = conn.createStatement()) {
            for (String sql : ddl) stmt.execute(sql);
        } catch (SQLException e) {
            logger.severe("Failed to create tables: " + e.getMessage());
        }
    }

    private void checkCapacity() {
        String sql = "SELECT ROUND(SUM(data_length + index_length) / (1024 * 1024), 2) AS size_mb FROM information_schema.tables WHERE table_schema = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, (String) dbConfig.get("name"));
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    double sizeMb = rs.getDouble("size_mb");
                    if (sizeMb >= capacityLimitMb) {
                        throw new StorageCapacityExceededError(sizeMb, capacityLimitMb);
                    }
                }
            }
        } catch (SQLException e) {
            logger.warning("Failed to check capacity: " + e.getMessage());
        }
    }

    public void save(List<InternalRecord> records) {
        checkCapacity();
        try {
            conn.setAutoCommit(false);
            PreparedStatement finStmt = conn.prepareStatement("REPLACE INTO financial_records VALUES (?,?,?,?,?,?,?)");
            PreparedStatement empStmt = conn.prepareStatement("REPLACE INTO employee_records VALUES (?,?,?,?,?,?,?,?)");
            PreparedStatement invStmt = conn.prepareStatement("REPLACE INTO inventory_records VALUES (?,?,?,?,?,?,?)");
            PreparedStatement crmStmt = conn.prepareStatement("REPLACE INTO customer_records VALUES (?,?,?,?,?,?,?)");
            PreparedStatement salStmt = conn.prepareStatement("REPLACE INTO sales_records VALUES (?,?,?,?,?,?,?,?,?,?)");

            for (InternalRecord r : records) {
                if (r instanceof FinancialRecord f) {
                    finStmt.setString(1, f.transactionId()); finStmt.setObject(2, f.date()); finStmt.setDouble(3, f.amount()); finStmt.setString(4, f.currency()); finStmt.setString(5, f.category()); finStmt.setString(6, f.department()); finStmt.setString(7, f.description()); finStmt.executeUpdate();
                } else if (r instanceof EmployeeRecord e) {
                    empStmt.setString(1, e.employeeId()); empStmt.setString(2, e.username()); empStmt.setString(3, e.department()); empStmt.setString(4, e.role()); empStmt.setDouble(5, e.salary()); empStmt.setObject(6, e.joinDate()); empStmt.setString(7, e.status()); empStmt.setInt(8, e.isActive() ? 1 : 0); empStmt.executeUpdate();
                } else if (r instanceof InventoryRecord i) {
                    invStmt.setString(1, i.itemId()); invStmt.setString(2, i.name()); invStmt.setString(3, i.category()); invStmt.setInt(4, i.quantity()); invStmt.setDouble(5, i.unitCost()); invStmt.setInt(6, i.reorderLevel()); invStmt.setObject(7, i.lastUpdated()); invStmt.executeUpdate();
                } else if (r instanceof CustomerRecord c) {
                    crmStmt.setString(1, c.customerId()); crmStmt.setString(2, c.name()); crmStmt.setString(3, c.email()); crmStmt.setString(4, c.segment()); crmStmt.setObject(5, c.interactionDate()); crmStmt.setString(6, c.interactionType()); crmStmt.setDouble(7, c.valueScore()); crmStmt.executeUpdate();
                } else if (r instanceof SalesRecord s) {
                    salStmt.setString(1, s.saleId()); salStmt.setObject(2, s.date()); salStmt.setString(3, s.productId()); salStmt.setString(4, s.productName()); salStmt.setInt(5, s.quantity()); salStmt.setDouble(6, s.unitPrice()); salStmt.setDouble(7, s.totalAmount()); salStmt.setString(8, s.customerId()); salStmt.setString(9, s.salespersonId()); salStmt.setString(10, s.region()); salStmt.executeUpdate();
                }
            }
            conn.commit();
            logger.info(String.format("Saved %d records to database.", records.size()));
        } catch (SQLException e) {
            logger.severe("Failed to save records: " + e.getMessage());
            try { conn.rollback(); } catch (SQLException ex) {}
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) {}
        }
    }

    public List<Map<String, Object>> query(String sql) {
        List<Map<String, Object>> results = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= colCount; i++) {
                    row.put(meta.getColumnLabel(i), rs.getObject(i));
                }
                results.add(row);
            }
        } catch (SQLException e) {
            logger.warning("Query failed: " + sql + " | Error: " + e.getMessage());
        }
        return results;
    }

    public void executeUpdate(String sql) {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            logger.warning("Execute update failed: " + sql + " | Error: " + e.getMessage());
        }
    }

    public void close() {
        try { if (conn != null && !conn.isClosed()) conn.close(); } catch (SQLException e) {}
    }
}
