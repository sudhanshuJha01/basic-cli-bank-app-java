package repository;

import domain.Transaction;

import java.util.*;

public class TransactionRepo {
    //key -> account number value -> all the transaction from this account number;

    private final Map<String , List<Transaction>> txByAccount= new HashMap<>();


    public void add(Transaction transaction) {
         List<Transaction> list = txByAccount.computeIfAbsent(transaction.getAccountNumber() , k->new ArrayList<>());
         list.add(transaction);
    }

    public List<Transaction> findByAccount(String accountNumber) {
        return  new ArrayList<>(txByAccount.getOrDefault(accountNumber , Collections.emptyList()));
    }
}
