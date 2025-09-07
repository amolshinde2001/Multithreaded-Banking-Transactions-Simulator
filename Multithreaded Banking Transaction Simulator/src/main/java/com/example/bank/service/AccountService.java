package com.example.bank.service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import com.example.bank.dto.AccountDashboardDto;
import com.example.bank.dto.AccountOpeningRequest;
import com.example.bank.dto.AccountResponseDto;
import com.example.bank.dto.TransactionDTO;
import com.example.bank.exception.ResourceNotFoundException;
import com.example.bank.model.Account;
import com.example.bank.model.Transaction;
import com.example.bank.model.User;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;
import com.example.bank.repository.UserRepository;
import jakarta.transaction.Transactional;

@Service
public class AccountService {

	private final AccountRepository accountRepository;
	private final UserRepository userRepository;
	private final TransactionRepository transactionRepository;

	public AccountService(AccountRepository accountRepository, UserRepository userRepository, TransactionRepository transactionRepository) {
		this.accountRepository = accountRepository;
		this.userRepository = userRepository;
		this.transactionRepository = transactionRepository;
	}

	@Transactional
	public Account openAccountWithDetails(AccountOpeningRequest request) {
		if(request.getName() == null || request.getEmail() == null || request.getAadhaar() == null || request.getPan() == null) {
			throw new IllegalArgumentException("All fields (name, email, Aadhaar, PAN) are required.");
		}

		User existingUser = userRepository.findByEmail(request.getEmail());
		if(existingUser != null && existingUser.getAccounts() != null && !existingUser.getAccounts().isEmpty()) {
			throw new IllegalStateException("This user already has an account.");
		}

		User user = existingUser != null ? existingUser : new User();
		if(existingUser == null) {
			user.setName(request.getName());
			user.setEmail(request.getEmail());
			user.setPassword(request.getPassword());
			user.setAadhaar(request.getAadhaar());
			user.setPan(request.getPan());
			user = userRepository.save(user);
		}

		Account account = new Account();
		account.setAccountNumber(generateAccountNumber());
		account.setBalance(request.getInitialDeposit());
		account.setUser(user);
		account = accountRepository.save(account);

		if(request.getInitialDeposit() > 0) {
			Transaction transaction = new Transaction(account, "DEPOSIT", request.getInitialDeposit());
			transactionRepository.save(transaction);
		}

		return account;
	}

	public List<AccountDashboardDto> getUserAccountsDashboard(Long userId) {
		User user = userRepository.findById(userId).orElseThrow();
		return user.getAccounts().stream()
				.map(AccountDashboardDto::new)
				.collect(Collectors.toList());
	}
	
	public AccountResponseDto getAccountById(Long accountId) {
	    return accountRepository.findById(accountId)
	            .map(account -> new AccountResponseDto(
	                    account.getId(),
	                    account.getAccountNumber(),
	                    account.getBalance(),
	                    account.getUser().getName(),
	                    account.getUser().getEmail()
	            ))
	            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
	}

	public List<AccountResponseDto> getAllAccounts() {
	    return accountRepository.findAll().stream()
	            .map(account -> new AccountResponseDto(
	                    account.getId(),
	                    account.getAccountNumber(),
	                    account.getBalance(),
	                    account.getUser().getName(),
	                    account.getUser().getEmail()
	            ))
	            .collect(Collectors.toList());
	}

	private String generateAccountNumber() {
		return "ACC" + System.currentTimeMillis();
	}
	
	//Check Balance
	public Double checkBalance(Long accountId) {
	    System.out.println(Thread.currentThread().getName() 
	        + " - Fetching BALANCE for accountId " + accountId);

	    Account account = accountRepository.findById(accountId)
	            .orElseThrow(() -> new RuntimeException("Account not found with ID: " + accountId));

	    System.out.println(Thread.currentThread().getName() 
	        + " - Completed BALANCE fetch for accountId " + accountId);

	    return account.getBalance();
	}

    //Transaction History
	public List<TransactionDTO> getTransactionHistory(Long accountId) {
	    System.out.println(Thread.currentThread().getName() + 
	        " - Fetching TRANSACTION HISTORY for accountId " + accountId);

	    List<Transaction> transactions = transactionRepository.findByAccount_Id(accountId);

	    System.out.println("=== DB Results ===");
	    transactions.forEach(tx -> System.out.println(
	            "TX => id=" + tx.getId() +
	            ", type=" + tx.getType() +
	            ", amount=" + tx.getAmount() +
	            ", timestamp=" + tx.getTimestamp()
	    ));

	    System.out.println(Thread.currentThread().getName() + 
	        " - Completed TRANSACTION HISTORY fetch for accountId " + accountId);

	    return transactions.stream()
	            .map(tx -> new TransactionDTO(tx.getType(), tx.getAmount(), tx.getTimestamp()))
	            .toList();
	}


}