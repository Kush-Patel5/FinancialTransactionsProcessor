import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;
import java.io.File;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class processing {
    public static ArrayList<String[]> transactionsInput() {
        File transactionLogFile = new File("transactionLog.csv");
        try (Scanner logInput = new Scanner(transactionLogFile)) {
            ArrayList<String[]> transactionLog = new ArrayList<String[]>();
            String[] transaction;
            while (logInput.hasNextLine()) {
                transaction = new String[5];
                String[] transactionLine = logInput.nextLine().split(",");
                for (int transactionColumn = 1; transactionColumn < 6; transactionColumn++) {
                    transaction[transactionColumn - 1] = transactionLine[transactionColumn].toString();
                }
                transactionLog.add(transaction);
            }
            
            logInput.close();
            return transactionLog;
        }
        catch (Exception FileNotFoundException) {
            ArrayList<String[]> errorMessage = new ArrayList<String[]>();
            String[] errorMessageArray = {"Unsucessful"};
            errorMessage.add(errorMessageArray);

            return errorMessage;
        }
    }

    public static void newAccount(String firstname, String lastname) {
        String url = "jdbc:postgresql://localhost:5432/financialsystem";
        String username = "";
        String password = "";
        try {
            Connection conn = DriverManager.getConnection(url, username, password);

            Random rand = new Random();
            String accountnumber = String.valueOf(rand.nextInt(10000, 100000));
            PreparedStatement queryStatement = conn.prepareStatement("SELECT COUNT(*) FROM accounts WHERE accountnumber=?");
            queryStatement.setString(1, accountnumber);
            ResultSet queryResult = queryStatement.executeQuery();
            queryResult.next();
            int duplicateNum = queryResult.getInt(1);
            while (duplicateNum != 0) {
                accountnumber = String.valueOf(rand.nextInt(10000, 100000));
                queryStatement = conn.prepareStatement("SELECT COUNT(*) FROM accounts WHERE accountnumber=?");
                queryStatement.setString(1, accountnumber);
                queryResult = queryStatement.executeQuery();
                queryResult.next();
                duplicateNum = queryResult.getInt(1);
            }

            queryStatement = conn.prepareStatement("INSERT INTO accounts VALUES (?,0,?,?)");
            queryStatement.setString(1, accountnumber);
            queryStatement.setString(2, firstname);
            queryStatement.setString(3, lastname);
            queryStatement.executeUpdate();

            conn.close();
        } 
        catch (Exception e) {
            System.out.printf("Could not complete request.\n");
        }
    }

    public static void updateBalance(String accountnumber, String TransType, String Amount) {
        try {
            String url = "jdbc:postgresql://localhost:5432/financialsystem";
            String username = "";
            String password = "";
            Connection conn = DriverManager.getConnection(url, username, password);
            PreparedStatement queryStatement = conn.prepareStatement("SELECT balance FROM accounts WHERE accountnumber=?");
            queryStatement.setString(1, accountnumber);
            ResultSet queryResult = queryStatement.executeQuery();
            queryResult.next();
            BigDecimal balance = queryResult.getBigDecimal(1);
            BigDecimal AmountBigDecimal = new BigDecimal(Amount);
            if (TransType.compareTo("Credit") == 0) {
                balance = balance.add(AmountBigDecimal);
            }
            else {
                balance = balance.subtract(AmountBigDecimal);
            }
            System.out.printf("%.14s\n", balance.toString());
            queryStatement = conn.prepareStatement("UPDATE accounts SET balance=? WHERE accountnumber=?");
            queryStatement.setBigDecimal(1, balance);
            queryStatement.setString(2, accountnumber);
            queryStatement.executeUpdate();

            conn.close();
        } 
        catch (Exception e) {
            System.out.print(e + "\n");
            System.out.printf("Could not complete request.\n");
        }
    }
}