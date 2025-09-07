package com.example.bank.controller;

import com.example.bank.dto.AccountOpeningRequest;
import com.example.bank.dto.AccountResponseDto;
import com.example.bank.dto.TransactionDTO;
import com.example.bank.dto.AccountDashboardDto;
import com.example.bank.model.Account;
import com.example.bank.service.AccountService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

	private final AccountService accountService;

	public AccountController(AccountService accountService) {
		this.accountService = accountService;
	}

	//Get account by ID
    @GetMapping("/{id}")
    public AccountResponseDto getAccountById(@PathVariable("id") Long id) {
        return accountService.getAccountById(id);
    }

    //Get all accounts
    @GetMapping
    public List<AccountResponseDto> getAllAccounts() {
        return accountService.getAllAccounts();
    }
	
    //open account
	@PostMapping("/open")
	public Account openAccount(@RequestBody AccountOpeningRequest request) {
		return accountService.openAccountWithDetails(request);
	}

	//dashboard
	@GetMapping("/dashboard")
	public List<AccountDashboardDto> dashboard(@RequestParam("userId") Long userId) {
		return accountService.getUserAccountsDashboard(userId);
	}
	
	//Check Balance by Account Number
	@GetMapping("/{accountId}/balance")
	public ResponseEntity<Double> checkBalance(@PathVariable("accountId") Long accountId) {
	    Double balance = accountService.checkBalance(accountId);
	    return ResponseEntity.ok(balance);
	}

    //Transaction History by Account Number
	@GetMapping("/{accountId}/transactions")
	public ResponseEntity<List<TransactionDTO>> getTransactionHistory(@PathVariable("accountId") Long accountId) {
	    List<TransactionDTO> transactions = accountService.getTransactionHistory(accountId);
	    return ResponseEntity.ok(transactions);
	}

}