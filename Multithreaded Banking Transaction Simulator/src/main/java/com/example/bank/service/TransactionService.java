package com.example.bank.service;

import com.example.bank.model.Account;
import com.example.bank.model.Transaction;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class TransactionService {
	private final AccountRepository accountRepository;
	private final TransactionRepository transactionRepository;
	private final ExecutorService executor = Executors.newFixedThreadPool(5);

	// Dedicated lock per accountId
	private final ConcurrentHashMap<Long, ReentrantLock> accountLocks = new ConcurrentHashMap<>();

	public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
		this.accountRepository = accountRepository;
		this.transactionRepository = transactionRepository;
	}

	private ReentrantLock getLock(Long accountId) {
		return accountLocks.computeIfAbsent(accountId, id -> new ReentrantLock());
	}

	public void deposit(Long accountId, double amount) {
		executor.submit(() -> {
			System.out.println(Thread.currentThread().getName() + " - Handling DEPOSIT for account " + accountId);

			ReentrantLock lock = getLock(accountId);
			lock.lock();
			try {
				Account account = accountRepository.findById(accountId).orElseThrow();
				account.setBalance(account.getBalance() + amount);

				accountRepository.save(account);
				transactionRepository.save(new Transaction(account, "DEPOSIT", amount));

				System.out.println(Thread.currentThread().getName() + " - Completed DEPOSIT for account " + accountId);
			} finally {
				lock.unlock();
			}
		});
	}


	public Future<String> withdraw(Long accountId, double amount) {
	    return executor.submit(() -> {
	        System.out.println(Thread.currentThread().getName() + " - Handling WITHDRAW for account " + accountId);

	        ReentrantLock lock = getLock(accountId);
	        lock.lock();
	        try {
	            Account account = accountRepository.findById(accountId).orElseThrow();

	            if (account.getBalance() < amount) {
	                System.out.println(Thread.currentThread().getName() + " - Insufficient balance for account " + accountId);
	                throw new RuntimeException("Insufficient balance");
	            }

	            account.setBalance(account.getBalance() - amount);
	            accountRepository.save(account);

	            transactionRepository.save(new Transaction(account, "WITHDRAW", amount));

	            System.out.println(Thread.currentThread().getName() + " - Completed WITHDRAW for account " + accountId);
	            return "Withdraw successful for account " + accountId;  // ✅ return a value
	        } finally {
	            lock.unlock();
	        }
	    });
	}

	public Future<String> transfer(Long fromId, Long toId, double amount) {
	    return executor.submit(() -> {
	        System.out.println(Thread.currentThread().getName() + 
	            " - Handling TRANSFER from " + fromId + " to " + toId);

	        //Prevent transfer to the same account
	        if (fromId.equals(toId)) {
	            System.out.println(Thread.currentThread().getName() + 
	                " - Transfer failed: Cannot transfer to the same account " + fromId);
	            throw new IllegalArgumentException("Transfer to the same account is not allowed");
	        }

	        ReentrantLock lock1 = getLock(Math.min(fromId, toId));
	        ReentrantLock lock2 = getLock(Math.max(fromId, toId));

	        lock1.lock();
	        lock2.lock();
	        try {
	            Account fromAccount = accountRepository.findById(fromId).orElseThrow();
	            Account toAccount = accountRepository.findById(toId).orElseThrow();

	            if (fromAccount.getBalance() < amount) {
	                System.out.println(Thread.currentThread().getName() + 
	                    " - Insufficient balance in account " + fromId);
	                throw new RuntimeException("Insufficient balance");
	            }

	            fromAccount.setBalance(fromAccount.getBalance() - amount);
	            toAccount.setBalance(toAccount.getBalance() + amount);

	            accountRepository.save(fromAccount);
	            accountRepository.save(toAccount);

	            transactionRepository.save(new Transaction(fromAccount, "TRANSFER_OUT", amount));
	            transactionRepository.save(new Transaction(toAccount, "TRANSFER_IN", amount));

	            System.out.println(Thread.currentThread().getName() + 
	                " - Completed TRANSFER from " + fromId + " to " + toId);
	            return "Transfer successful";
	        } finally {
	            lock2.unlock();
	            lock1.unlock();
	        }
	    });
	}

}
