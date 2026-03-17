package com.financeapp.utils;

import com.financeapp.dao.AccountDao;
import com.financeapp.models.Account;

public class ProfileSetupUtil {

    /**
     * Creates default accounts based on the selected financial profile.
     */
    public static void setupProfile(AccountDao accountDao, int userId, String profile) {
        switch (profile) {
            case "Student":
                setupStudent(accountDao, userId);
                break;
            case "Businessman":
                setupBusinessman(accountDao, userId);
                break;
            case "IT Professional":
                setupITProfessional(accountDao, userId);
                break;
            case "Freelancer":
                setupFreelancer(accountDao, userId);
                break;
            case "Homemaker":
                setupHomemaker(accountDao, userId);
                break;
            default:
                setupDefault(accountDao, userId);
        }
    }

    private static void setupStudent(AccountDao dao, int userId) {
        dao.insert(new Account(userId, "Pocket Money Wallet", "Wallet", 0));
        dao.insert(new Account(userId, "Savings Account", "Savings", 0));
        dao.insert(new Account(userId, "Emergency Fund", "Savings", 0));
    }

    private static void setupBusinessman(AccountDao dao, int userId) {
        dao.insert(new Account(userId, "Business Current Account", "Current", 0));
        dao.insert(new Account(userId, "Cash Counter", "Wallet", 0));
        dao.insert(new Account(userId, "Business Savings", "Savings", 0));
        dao.insert(new Account(userId, "Investment Account", "Investment", 0));
    }

    private static void setupITProfessional(AccountDao dao, int userId) {
        dao.insert(new Account(userId, "Salary Account", "Savings", 0));
        dao.insert(new Account(userId, "Savings Account", "Savings", 0));
        dao.insert(new Account(userId, "Investment Account", "Investment", 0));
        dao.insert(new Account(userId, "Credit Card", "Credit", 0));
    }

    private static void setupFreelancer(AccountDao dao, int userId) {
        dao.insert(new Account(userId, "Main Wallet", "Wallet", 0));
        dao.insert(new Account(userId, "Project Account", "Current", 0));
        dao.insert(new Account(userId, "Savings Account", "Savings", 0));
    }

    private static void setupHomemaker(AccountDao dao, int userId) {
        dao.insert(new Account(userId, "Household Wallet", "Wallet", 0));
        dao.insert(new Account(userId, "Savings Account", "Savings", 0));
        dao.insert(new Account(userId, "Emergency Fund", "Savings", 0));
    }

    private static void setupDefault(AccountDao dao, int userId) {
        dao.insert(new Account(userId, "Main Wallet", "Wallet", 0));
        dao.insert(new Account(userId, "Savings Account", "Savings", 0));
    }

    /**
     * Returns expense categories based on profile.
     */
    public static String[] getCategoriesForProfile(String profile) {
        switch (profile) {
            case "Student":
                return new String[]{"Food", "Transport", "Books", "Tuition", "Entertainment",
                        "Clothing", "Medical", "Miscellaneous"};
            case "Businessman":
                return new String[]{"Inventory", "Supplier Payment", "Staff Salary", "Rent",
                        "Utilities", "Marketing", "Transport", "Food", "Miscellaneous"};
            case "IT Professional":
                return new String[]{"Food", "Transport", "Rent", "EMI", "Insurance",
                        "Subscriptions", "Entertainment", "Shopping", "Medical", "Miscellaneous"};
            case "Freelancer":
                return new String[]{"Project Tools", "Internet", "Food", "Transport", "Marketing",
                        "Coworking Space", "Medical", "Miscellaneous"};
            case "Homemaker":
                return new String[]{"Groceries", "Utilities", "Education", "Medical",
                        "Clothing", "Entertainment", "Transport", "Miscellaneous"};
            default:
                return new String[]{"Food", "Transport", "Rent", "Medical", "Shopping", "Entertainment", "Miscellaneous"};
        }
    }
}
