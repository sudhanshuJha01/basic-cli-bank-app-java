package service;

//why we create this interface => to achieve modularity.

import domain.Account;
import domain.Transaction;

import java.util.List;

public interface BankService {
    String openAccount(String name , String email , String accountType);

    List<Account> listAccount();

    void deposit(String accountNumber, Double amount, String deposit);

    void withdraw(String account, double amount , String note);

    void transfer(String senderAccountNumber , String receiverAccountNumber , double amount , String note);

    List<Transaction> getStatement(String accountNumber);

    List<Account> searchAccountByCustomerName(String query);
}
