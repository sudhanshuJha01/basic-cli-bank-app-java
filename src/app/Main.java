package app;

import domain.Account;
import domain.Transaction;
import service.BankService;
import service.impl.BankServiceImpl;

import java.util.List;
import java.util.Scanner;

public class Main {
    static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BankService bankService = new BankServiceImpl();
        boolean running = true;
        System.out.println("Welcome to the console");
        while (running) {
            System.out.println(
                    """
                            1) Open Account
                            2) Deposit
                            3) Withdraw
                            4) Transfer
                            5) Account Statement
                            6) List Accounts
                            7) Search Accounts by Customer Name
                            0) Exit
                            \s"""
            );
            System.out.print("Choose: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> openAccount(scanner , bankService);
                case "2" -> deposit(scanner , bankService);
                case "3" -> withdraw(scanner , bankService);
                case "4" -> transfer(scanner , bankService);
                case "5" -> statement(scanner , bankService);
                case "6" -> listAccount(scanner , bankService);
                case "7" -> searchAccount(scanner , bankService);
                case "0" -> running = false;
            }

        }
    }

    private static void openAccount(Scanner scanner , BankService bankService) {
        System.out.println("Customer name : ");
        String name = scanner.nextLine().trim();
        System.out.println("Customer email : ");
        String email = scanner.nextLine().trim();
        System.out.println("""
                Press 0 for SAVING
                Press 1 for CURRENT
                """);
        String accountTypeOption = scanner.nextLine().trim();
        String accountType;
        if(accountTypeOption.equals("0")){
            accountType="SAVING";
        }else if(accountTypeOption.equals("1")){
            accountType="CURRENT";
        }else{
            System.out.println("Invalid Account Type");
            return;
        }
        System.out.println("Initial Deposit (optional, blank for 0) : ");
        String initialDepositStr = scanner.nextLine().trim();
        double initialDeposit = Double.valueOf(initialDepositStr);
        String accountNumber = bankService.openAccount(name , email , accountType);
        if(initialDeposit>0) bankService.deposit(accountNumber , initialDeposit , "Intial Deposit");
        System.out.println("Account opened : " + accountNumber);
    }

    private static void deposit(Scanner scanner , BankService bankService) {
        System.out.println("Account Number: ");
        String accountNumber = scanner.nextLine().trim();
        System.out.println("Amount : ");
        Double amount =Double.valueOf(scanner.nextLine().trim());
        bankService.deposit(accountNumber , amount , "Deposit");
        System.out.println("Deposited");

    }

    private static void withdraw(Scanner scanner , BankService bankService) {
        System.out.println("Account Number :");
        String account = scanner.nextLine().trim();
        System.out.println("Withdraw Ammount");
        double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.withdraw(account , amount , "Withdrawn amount");
        System.out.println("Withdrawan");
    }

    private static void transfer(Scanner scanner , BankService bankService) {
        System.out.println("Sender Account Number : ");
        String senderAccountNumber = scanner.nextLine().trim();
        System.out.println("Receiver Account Number : ");
        String receiverAccountNumber = scanner.nextLine().trim();
        System.out.println("amount to be send : ");
        double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.transfer(senderAccountNumber , receiverAccountNumber , amount , "sending money");
        System.out.println("sent : ");
    }

    private static void statement(Scanner scanner , BankService bankService) {
        System.out.println("Account Number :" );
        String accountNumber = scanner.nextLine().trim();
        List<Transaction> transactionList = bankService.getStatement(accountNumber);
        transactionList.forEach(t->
                        System.out.println(t.getTimestamp() + " | " + t.getType() + " | " + t.getAmount() + " | " + t.getNote())
                );


    }

    private static void listAccount(Scanner scanner , BankService bankService) {
        bankService.listAccount().forEach(a->{
            System.out.println(a.getAccountNumber() + " | " + a.getAccountType() + " | "+ a.getBalance());
        });
    }

    private static void searchAccount(Scanner scanner , BankService bankService) {
        System.out.println("Coustomer Name contains : ");
        String query = scanner.nextLine().trim();
        bankService.searchAccountByCustomerName(query).forEach(account ->
                System.out.println(account.getAccountNumber() +" | " + account.getAccountType() +" | " + account.getBalance()));
    }


}
