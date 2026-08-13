import dao.MedicineDAO;
import model.Medicine;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {

    static Scanner scanner =
            new Scanner(System.in);

    static MedicineDAO medicineDAO =
            new MedicineDAO();


    public static void main(String[] args) {

        while (true) {

            displayMenu();

            int choice =
                    readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    addMedicine();
                    break;

                case 2:
                    purchaseStock();
                    break;

                case 3:
                    sellMedicine();
                    break;

                case 4:
                    searchMedicine();
                    break;

                case 5:
                    expiryMenu();
                    break;

                case 6:
                    medicineDAO.viewAllMedicines();
                    break;

                case 7:
                    updateMedicine();
                    break;

                case 8:
                    deleteMedicine();
                    break;

                case 0:

                    System.out.println();
                    System.out.println(
                            "Thank you for using "
                            + "Medical Store Management System."
                    );

                    scanner.close();

                    return;

                default:

                    System.out.println(
                            "Invalid choice."
                    );
            }

            System.out.println();
            System.out.println(
                    "Press Enter to continue..."
            );

            scanner.nextLine();
        }
    }


    // =====================================================
    // MENU
    // =====================================================

    static void displayMenu() {

        System.out.println();
        System.out.println(
                "=============================================="
        );

        System.out.println(
                "       MEDICAL STORE MANAGEMENT SYSTEM"
        );

        System.out.println(
                "=============================================="
        );

        System.out.println(
                "1. Add New Medicine"
        );

        System.out.println(
                "2. Purchase / Add Stock"
        );

        System.out.println(
                "3. Sell Medicine"
        );

        System.out.println(
                "4. Search Medicine & Stock"
        );

        System.out.println(
                "5. Search Expiry"
        );

        System.out.println(
                "6. View All Medicines"
        );

        System.out.println(
                "7. Update Medicine"
        );

        System.out.println(
                "8. Delete Medicine"
        );

        System.out.println(
                "0. Exit"
        );

        System.out.println(
                "=============================================="
        );
    }


    // =====================================================
    // ADD MEDICINE
    // =====================================================

    static void addMedicine() {

        System.out.println();
        System.out.println(
                "========== ADD NEW MEDICINE =========="
        );

        System.out.print(
                "Medicine name: "
        );

        String name =
                scanner.nextLine();

        System.out.print(
                "Category: "
        );

        String category =
                scanner.nextLine();

        System.out.print(
                "Batch number: "
        );

        String batch =
                scanner.nextLine();

        double purchasePrice =
                readDouble(
                        "Purchase price (INR): "
                );

        double sellingPrice =
                readDouble(
                        "Selling price (INR): "
                );

        int stock =
                readInt(
                        "Initial stock: "
                );

        LocalDate expiryDate =
                readDate(
                        "Expiry date (YYYY-MM-DD): "
                );

        if (purchasePrice < 0 ||
                sellingPrice < 0 ||
                stock < 0) {

            System.out.println(
                    "Price and stock cannot be negative."
            );

            return;
        }

        Medicine medicine =
                new Medicine(
                        name,
                        category,
                        batch,
                        purchasePrice,
                        sellingPrice,
                        stock,
                        expiryDate
                );

        boolean success =
                medicineDAO.addMedicine(
                        medicine
                );

        if (success) {

            System.out.println(
                    "Medicine added successfully."
            );

        } else {

            System.out.println(
                    "Failed to add medicine."
            );
        }
    }


    // =====================================================
    // PURCHASE / ADD STOCK
    // =====================================================

    static void purchaseStock() {

        System.out.println();
        System.out.println(
                "========== PURCHASE / ADD STOCK =========="
        );

        int medicineId =
                readInt(
                        "Enter medicine ID: "
                );

        int quantity =
                readInt(
                        "Enter purchased quantity: "
                );

        if (quantity <= 0) {

            System.out.println(
                    "Quantity must be greater than 0."
            );

            return;
        }

        boolean success =
                medicineDAO.purchaseStock(
                        medicineId,
                        quantity
                );

        if (success) {

            Medicine medicine =
                    medicineDAO.getMedicineById(
                            medicineId
                    );

            System.out.println();
            System.out.println(
                    "Stock purchased successfully."
            );

            System.out.println(
                    "New stock: "
                            + medicine.getStock()
            );

        } else {

            System.out.println(
                    "Medicine not found."
            );
        }
    }


    // =====================================================
    // SELL MEDICINE
    // =====================================================

    static void sellMedicine() {

        System.out.println();
        System.out.println(
                "========== SELL MEDICINE =========="
        );

        int medicineId =
                readInt(
                        "Enter medicine ID: "
                );

        int quantity =
                readInt(
                        "Enter quantity sold: "
                );

        if (quantity <= 0) {

            System.out.println(
                    "Quantity must be greater than 0."
            );

            return;
        }

        boolean success =
                medicineDAO.sellMedicine(
                        medicineId,
                        quantity
                );

        if (success) {

            Medicine medicine =
                    medicineDAO.getMedicineById(
                            medicineId
                    );

            System.out.println();
            System.out.println(
                    "Medicine sold successfully."
            );

            System.out.println(
                    "Remaining stock: "
                            + medicine.getStock()
            );

        } else {

            System.out.println(
                    "Sale failed."
            );
        }
    }


    // =====================================================
    // SEARCH MEDICINE
    // =====================================================

    static void searchMedicine() {

        System.out.println();
        System.out.println(
                "========== SEARCH MEDICINE =========="
        );

        System.out.print(
                "Enter medicine name: "
        );

        String name =
                scanner.nextLine();

        medicineDAO.searchMedicine(name);
    }


    // =====================================================
    // EXPIRY MENU
    // =====================================================

    static void expiryMenu() {

        System.out.println();
        System.out.println(
                "========== EXPIRY MANAGEMENT =========="
        );

        System.out.println(
                "1. Search Near-Expiry Medicines"
        );

        System.out.println(
                "2. Search Expired Medicines"
        );

        int choice =
                readInt(
                        "Enter choice: "
                );

        switch (choice) {

            case 1:

                int days =
                        readInt(
                                "Enter number of days: "
                        );

                if (days < 0) {

                    System.out.println(
                            "Days cannot be negative."
                    );

                    return;
                }

                medicineDAO.searchNearExpiry(
                        days
                );

                break;

            case 2:

                medicineDAO.searchExpiredMedicines();

                break;

            default:

                System.out.println(
                        "Invalid choice."
                );
        }
    }


    // =====================================================
    // UPDATE MEDICINE
    // =====================================================

    static void updateMedicine() {

        System.out.println();
        System.out.println(
                "========== UPDATE MEDICINE =========="
        );

        int medicineId =
                readInt(
                        "Enter medicine ID: "
                );

        Medicine existing =
                medicineDAO.getMedicineById(
                        medicineId
                );

        if (existing == null) {

            System.out.println(
                    "Medicine not found."
            );

            return;
        }

        System.out.println();
        System.out.println(
                "Current medicine details:"
        );

        System.out.println(
                "Name: "
                        + existing.getMedicineName()
        );

        System.out.println(
                "Category: "
                        + existing.getCategory()
        );

        System.out.println(
                "Batch: "
                        + existing.getBatchNo()
        );

        System.out.println(
                "Purchase Price: "
                        + existing.getPurchasePrice()
                        + " INR"
        );

        System.out.println(
                "Selling Price: "
                        + existing.getSellingPrice()
                        + " INR"
        );

        System.out.println(
                "Stock: "
                        + existing.getStock()
        );

        System.out.println(
                "Expiry: "
                        + existing.getExpiryDate()
        );

        System.out.println();

        System.out.print(
                "New medicine name: "
        );

        String name =
                scanner.nextLine();

        System.out.print(
                "New category: "
        );

        String category =
                scanner.nextLine();

        System.out.print(
                "New batch number: "
        );

        String batch =
                scanner.nextLine();

        double purchasePrice =
                readDouble(
                        "New purchase price (INR): "
                );

        double sellingPrice =
                readDouble(
                        "New selling price (INR): "
                );

        int stock =
                readInt(
                        "New stock: "
                );

        LocalDate expiry =
                readDate(
                        "New expiry date (YYYY-MM-DD): "
                );

        Medicine medicine =
                new Medicine(
                        name,
                        category,
                        batch,
                        purchasePrice,
                        sellingPrice,
                        stock,
                        expiry
                );

        medicine.setMedicineId(
                medicineId
        );

        boolean success =
                medicineDAO.updateMedicine(
                        medicine
                );

        if (success) {

            System.out.println(
                    "Medicine updated successfully."
            );

        } else {

            System.out.println(
                    "Update failed."
            );
        }
    }


    // =====================================================
    // DELETE MEDICINE
    // =====================================================

    static void deleteMedicine() {

        System.out.println();
        System.out.println(
                "========== DELETE MEDICINE =========="
        );

        int medicineId =
                readInt(
                        "Enter medicine ID: "
                );

        Medicine medicine =
                medicineDAO.getMedicineById(
                        medicineId
                );

        if (medicine == null) {

            System.out.println(
                    "Medicine not found."
            );

            return;
        }

        System.out.println(
                "Medicine: "
                        + medicine.getMedicineName()
        );

        System.out.print(
                "Are you sure? (yes/no): "
        );

        String confirmation =
                scanner.nextLine();

        if (!confirmation.equalsIgnoreCase("yes")) {

            System.out.println(
                    "Delete cancelled."
            );

            return;
        }

        boolean success =
                medicineDAO.deleteMedicine(
                        medicineId
                );

        if (success) {

            System.out.println(
                    "Medicine deleted successfully."
            );

        } else {

            System.out.println(
                    "Delete failed."
            );
        }
    }


    // =====================================================
    // READ INTEGER
    // =====================================================

    static int readInt(String message) {

        while (true) {

            try {

                System.out.print(message);

                int value =
                        Integer.parseInt(
                                scanner.nextLine()
                        );

                return value;

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number."
                );
            }
        }
    }


    // =====================================================
    // READ DOUBLE
    // =====================================================

    static double readDouble(String message) {

        while (true) {

            try {

                System.out.print(message);

                double value =
                        Double.parseDouble(
                                scanner.nextLine()
                        );

                return value;

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid amount."
                );
            }
        }
    }


    // =====================================================
    // READ DATE
    // =====================================================

    static LocalDate readDate(String message) {

        while (true) {

            try {

                System.out.print(message);

                return LocalDate.parse(
                        scanner.nextLine()
                );

            } catch (DateTimeParseException e) {

                System.out.println(
                        "Invalid date."
                );

                System.out.println(
                        "Use format: YYYY-MM-DD"
                );
            }
        }
    }
}