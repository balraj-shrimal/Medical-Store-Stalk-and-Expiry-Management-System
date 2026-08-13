package dao;

import db.DBConnection;
import model.Medicine;

import java.sql.*;
import java.time.LocalDate;

public class MedicineDAO {

    // =====================================================
    // ADD NEW MEDICINE
    // =====================================================

    public boolean addMedicine(Medicine medicine) {

        String sql = """
                INSERT INTO medicines
                (
                    medicine_name,
                    category,
                    batch_no,
                    purchase_price,
                    selling_price,
                    stock,
                    expiry_date
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, medicine.getMedicineName());
            ps.setString(2, medicine.getCategory());
            ps.setString(3, medicine.getBatchNo());
            ps.setDouble(4, medicine.getPurchasePrice());
            ps.setDouble(5, medicine.getSellingPrice());
            ps.setInt(6, medicine.getStock());
            ps.setDate(
                    7,
                    Date.valueOf(medicine.getExpiryDate())
            );

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {

            System.out.println(
                    "Error adding medicine: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // VIEW ALL MEDICINES
    // =====================================================

    public void viewAllMedicines() {

        String sql = """
                SELECT *
                FROM medicines
                ORDER BY medicine_id
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            boolean found = false;

            System.out.println();
            System.out.println(
                    "================ ALL MEDICINES ================"
            );

            while (rs.next()) {

                found = true;

                displayMedicine(rs);
            }

            if (!found) {

                System.out.println(
                        "No medicines found."
                );
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error viewing medicines: "
                    + e.getMessage()
            );
        }
    }


    // =====================================================
    // GET MEDICINE BY ID
    // =====================================================

    public Medicine getMedicineById(int medicineId) {

        String sql = """
                SELECT *
                FROM medicines
                WHERE medicine_id = ?
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, medicineId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Medicine medicine = new Medicine();

                    medicine.setMedicineId(
                            rs.getInt("medicine_id")
                    );

                    medicine.setMedicineName(
                            rs.getString("medicine_name")
                    );

                    medicine.setCategory(
                            rs.getString("category")
                    );

                    medicine.setBatchNo(
                            rs.getString("batch_no")
                    );

                    medicine.setPurchasePrice(
                            rs.getDouble("purchase_price")
                    );

                    medicine.setSellingPrice(
                            rs.getDouble("selling_price")
                    );

                    medicine.setStock(
                            rs.getInt("stock")
                    );

                    medicine.setExpiryDate(
                            rs.getDate("expiry_date")
                                    .toLocalDate()
                    );

                    return medicine;
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error finding medicine: "
                    + e.getMessage()
            );
        }

        return null;
    }


    // =====================================================
    // UPDATE MEDICINE
    // =====================================================

    public boolean updateMedicine(Medicine medicine) {

        String sql = """
                UPDATE medicines
                SET
                    medicine_name = ?,
                    category = ?,
                    batch_no = ?,
                    purchase_price = ?,
                    selling_price = ?,
                    stock = ?,
                    expiry_date = ?
                WHERE medicine_id = ?
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, medicine.getMedicineName());
            ps.setString(2, medicine.getCategory());
            ps.setString(3, medicine.getBatchNo());
            ps.setDouble(4, medicine.getPurchasePrice());
            ps.setDouble(5, medicine.getSellingPrice());
            ps.setInt(6, medicine.getStock());
            ps.setDate(
                    7,
                    Date.valueOf(medicine.getExpiryDate())
            );
            ps.setInt(8, medicine.getMedicineId());

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {

            System.out.println(
                    "Error updating medicine: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // DELETE MEDICINE
    // =====================================================

    public boolean deleteMedicine(int medicineId) {

        String sql = """
                DELETE FROM medicines
                WHERE medicine_id = ?
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, medicineId);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {

            System.out.println(
                    "Error deleting medicine: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // PURCHASE / ADD STOCK
    // =====================================================

    public boolean purchaseStock(
            int medicineId,
            int quantity
    ) {

        String sql = """
                UPDATE medicines
                SET stock = stock + ?
                WHERE medicine_id = ?
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, quantity);
            ps.setInt(2, medicineId);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {

            System.out.println(
                    "Error adding stock: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // SELL MEDICINE / DECREASE STOCK
    // =====================================================

    public boolean sellMedicine(
            int medicineId,
            int quantity
    ) {

        // First check medicine
        Medicine medicine =
                getMedicineById(medicineId);

        if (medicine == null) {

            System.out.println(
                    "Medicine not found."
            );

            return false;
        }


        // Check expiry
        if (medicine.getExpiryDate()
                .isBefore(LocalDate.now())) {

            System.out.println(
                    "Cannot sell this medicine."
            );

            System.out.println(
                    "Medicine is already expired."
            );

            return false;
        }


        // Check stock
        if (medicine.getStock() < quantity) {

            System.out.println(
                    "Insufficient stock."
            );

            System.out.println(
                    "Available stock: "
                    + medicine.getStock()
            );

            return false;
        }


        String sql = """
                UPDATE medicines
                SET stock = stock - ?
                WHERE medicine_id = ?
                AND stock >= ?
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, quantity);
            ps.setInt(2, medicineId);
            ps.setInt(3, quantity);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {

            System.out.println(
                    "Error selling medicine: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // SEARCH MEDICINE
    // =====================================================

    public void searchMedicine(String name) {

        String sql = """
                SELECT *
                FROM medicines
                WHERE medicine_name LIKE ?
                ORDER BY medicine_name
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(
                    1,
                    "%" + name + "%"
            );

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                System.out.println();
                System.out.println(
                        "=============== SEARCH RESULT ==============="
                );

                while (rs.next()) {

                    found = true;

                    displayMedicine(rs);
                }

                if (!found) {

                    System.out.println(
                            "Medicine not found."
                    );
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error searching medicine: "
                    + e.getMessage()
            );
        }
    }


    // =====================================================
    // SEARCH NEAR EXPIRY
    // =====================================================

    public void searchNearExpiry(int days) {

        String sql = """
                SELECT *
                FROM medicines
                WHERE expiry_date >= CURDATE()
                AND expiry_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY)
                ORDER BY expiry_date ASC
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, days);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                System.out.println();
                System.out.println(
                        "========== NEAR EXPIRY MEDICINES =========="
                );

                System.out.println(
                        "Expiring within "
                                + days
                                + " days"
                );

                while (rs.next()) {

                    found = true;

                    displayMedicine(rs);
                }

                if (!found) {

                    System.out.println(
                            "No medicines found near expiry."
                    );
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error searching expiry: "
                    + e.getMessage()
            );
        }
    }


    // =====================================================
    // SEARCH EXPIRED MEDICINES
    // =====================================================

    public void searchExpiredMedicines() {

        String sql = """
                SELECT *
                FROM medicines
                WHERE expiry_date < CURDATE()
                ORDER BY expiry_date ASC
                """;

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            boolean found = false;

            System.out.println();
            System.out.println(
                    "========== EXPIRED MEDICINES =========="
            );

            while (rs.next()) {

                found = true;

                displayMedicine(rs);
            }

            if (!found) {

                System.out.println(
                        "No expired medicines."
                );
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error searching expired medicines: "
                            + e.getMessage()
            );
        }
    }


    // =====================================================
    // DISPLAY MEDICINE
    // =====================================================

    private void displayMedicine(ResultSet rs)
            throws SQLException {

        int stock =
                rs.getInt("stock");

        String stockStatus;

        if (stock == 0) {

            stockStatus = "OUT OF STOCK";

        } else if (stock <= 10) {

            stockStatus = "LOW STOCK";

        } else {

            stockStatus = "AVAILABLE";
        }

        System.out.println();
        System.out.println(
                "--------------------------------------------"
        );

        System.out.println(
                "Medicine ID      : "
                        + rs.getInt("medicine_id")
        );

        System.out.println(
                "Medicine Name    : "
                        + rs.getString("medicine_name")
        );

        System.out.println(
                "Category         : "
                        + rs.getString("category")
        );

        System.out.println(
                "Batch No         : "
                        + rs.getString("batch_no")
        );

        System.out.printf(
                "Purchase Price   : %.2f INR%n",
                rs.getDouble("purchase_price")
        );

        System.out.printf(
                "Selling Price    : %.2f INR%n",
                rs.getDouble("selling_price")
        );

        System.out.println(
                "Available Stock  : "
                        + stock
        );

        System.out.println(
                "Stock Status     : "
                        + stockStatus
        );

        System.out.println(
                "Expiry Date      : "
                        + rs.getDate("expiry_date")
        );

        System.out.println(
                "--------------------------------------------"
        );
    }
}