package service.impl;

import domain.Account;
import domain.Customer;
import domain.Transaction;
import domain.Type;
import exceptions.AccountNotFoundException;
import exceptions.InsufficinetFundException;
import exceptions.ValidationException;
import repository.AccountRepository;
import repository.CustomerRepo;
import repository.TransactionRepo;
import service.BankService;
import util.Validation;

import javax.smartcardio.ATR;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {

    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepo transactionRepo = new TransactionRepo();
    private final CustomerRepo customerRepo = new CustomerRepo();

    private final Validation<String> validateName = name->{
        if(name == null || name.isBlank()) throw new ValidationException("Name is required");
    };

    private final Validation<String> validationEmail = email->{
        if(email==null || email.isBlank()) throw  new ValidationException("Email is required");
    };

    @Override
    public String openAccount(String name, String email, String accountType) {
        validateName.validateString(name);
        validationEmail.validateString(email);
        String customerId = UUID.randomUUID().toString();

        //create Customer
        Customer c = new Customer(customerId , name ,email);
        customerRepo.save(c);


        String accountNumber = getAccountNumber();
        Account account = new Account(accountNumber , customerId , (double) 0, accountType);

        //SAVE
        accountRepository.save(account);


        return accountNumber;
    }

    @Override
    public List<Account> listAccount() {
        return accountRepository.findAll().stream()
                .sorted(Comparator.comparing(Account::getAccountNumber)).collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNumber, Double amount, String note) {
        Account account = accountRepository.findByNumber(accountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account Not Found"));
        account.setBalance(account.getBalance() + amount);
        Transaction transaction = new Transaction(UUID.randomUUID().toString() , Type.DEPOSIT, account.getAccountNumber(),amount , LocalDateTime.now(),note);
        transactionRepo.add(transaction);


    }

    @Override
    public void withdraw(String accountNumber, double amount , String note) {
        Account account = accountRepository.findByNumber(accountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account not found"));
        double currBalance =   account.getBalance();
        if(amount<0) {
            throw new ValidationException("Invalid amount");
        }
        if(amount>currBalance){
            throw new InsufficinetFundException("Insufficient balance");
        }
        account.setBalance(currBalance-amount);
        Transaction transaction = new Transaction(UUID.randomUUID().toString() , Type.WITHDRAW , account.getAccountNumber() , amount , LocalDateTime.now() , note);
        transactionRepo.add(transaction);

    }

    @Override
    public void transfer(String senderAccountNumber, String receiverAccountNumber, double amount , String note) {
        if(senderAccountNumber.equals(receiverAccountNumber)) throw new ValidationException("Cannot transfer to the own account");
        Account senderAccount = accountRepository.findByNumber(senderAccountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account Not Found"));
        Account receiverAccount = accountRepository.findByNumber(receiverAccountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account Not Found"));
        double currentBalanceOfSender = senderAccount.getBalance();
        double currentBalanceOfReceiver = receiverAccount.getBalance();
        if(amount<0){
            throw  new ValidationException("Invalid amount");
        }
        if(amount>currentBalanceOfSender){
            throw new InsufficinetFundException("Insufficient Balance");
        }
        //sender Transaction
        senderAccount.setBalance(currentBalanceOfSender-amount);
        Transaction senderTransaction = new Transaction(UUID.randomUUID().toString() , Type.TRANSFER_OUT , senderAccount.getAccountNumber() , amount , LocalDateTime.now() , note);
        transactionRepo.add(senderTransaction);

        //receiver Transactio
        receiverAccount.setBalance(currentBalanceOfReceiver + amount);
        Transaction receiverTransaction = new Transaction(UUID.randomUUID().toString() , Type.TRANSFER_IN , receiverAccount.getAccountNumber() , amount , LocalDateTime.now() , note);
        transactionRepo.add(receiverTransaction);
    }

    @Override
    public List<Transaction> getStatement(String accountNumber) {
        return transactionRepo.findByAccount(accountNumber).stream().sorted(Comparator.comparing(Transaction::getTimestamp))
                .collect(Collectors.toList());
    }

    @Override
    public List<Account> searchAccountByCustomerName(String query) {
       String q = (query==null)?"":query.toLowerCase();
       List<Account> result = new ArrayList<>();
       for(Customer c : customerRepo.findAll()){
           if(c.getName().toLowerCase().contains(q)){
               result.addAll(accountRepository.findByCustomerId(c.getId()));
           }
       }
       result.sort(Comparator.comparing(Account::getAccountNumber));
        return result;
    }

    private String getAccountNumber() {
        int size = accountRepository.findAll().size() + 1;
        return String.format("AC%06d" , size);
    }
}
