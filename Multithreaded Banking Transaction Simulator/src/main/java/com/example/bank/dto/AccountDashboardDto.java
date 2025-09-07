package com.example.bank.dto;

import com.example.bank.model.Account;

public class AccountDashboardDto {
	private String accountNumber;
	private double balance;
	private String holderName;
	private String email;
	private String aadhaar;
	private String pan;


	public AccountDashboardDto(Account account) {
		this.accountNumber = account.getAccountNumber();
		this.balance = account.getBalance();
		this.holderName = account.getUser().getName();
		this.email = account.getUser().getEmail();
		this.aadhaar = account.getUser().getAadhaar();
		this.pan = account.getUser().getPan();
	}


	public String getAccountNumber() {
		return accountNumber;
	}


	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}


	public double getBalance() {
		return balance;
	}


	public void setBalance(double balance) {
		this.balance = balance;
	}


	public String getHolderName() {
		return holderName;
	}


	public void setHolderName(String holderName) {
		this.holderName = holderName;
	}


	public String getEmail() {
		return email;
	}


	public void setEmail(String email) {
		this.email = email;
	}


	public String getAadhaar() {
		return aadhaar;
	}


	public void setAadhaar(String aadhaar) {
		this.aadhaar = aadhaar;
	}


	public String getPan() {
		return pan;
	}


	public void setPan(String pan) {
		this.pan = pan;
	}


}