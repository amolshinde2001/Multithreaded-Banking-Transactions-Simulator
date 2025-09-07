package com.example.bank.dto;

public class AccountResponseDto {
    private Long id;
    private String accountNumber;
    private Double balance;
    private String userName;
    private String email;

    public AccountResponseDto(Long id, String accountNumber, Double balance, String userName, String email) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.userName = userName;
        this.email = email;
    }

    // getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public Double getBalance() { return balance; }
    public void setBalance(Double balance) { this.balance = balance; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
