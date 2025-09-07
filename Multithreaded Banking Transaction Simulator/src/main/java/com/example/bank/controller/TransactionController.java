package com.example.bank.controller;

import com.example.bank.dto.DepositRequest;
import com.example.bank.dto.TransferRequest;
import com.example.bank.dto.WithdrawRequest;
import com.example.bank.service.TransactionService;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
	private final TransactionService transactionService;

	public TransactionController(TransactionService transactionService) {
		this.transactionService = transactionService;
	}

	@PostMapping("/deposit")
	public String deposit(@RequestBody DepositRequest req) {
		transactionService.deposit(req.getAccountId(), req.getAmount());
		return "Deposit submitted.";
	}

	@PostMapping("/withdraw")
	public ResponseEntity<?> withdraw(@RequestBody WithdrawRequest req) {
	    try {
	        Future<String> result = transactionService.withdraw(req.getAccountId(), req.getAmount());
	        return ResponseEntity.ok(result.get()); // waits for actual result
	    } catch (ExecutionException e) {
	        return ResponseEntity.badRequest().body(e.getCause().getMessage());
	    } catch (Exception e) {
	        return ResponseEntity.internalServerError().body(e.getMessage());
	    }
	}


	@PostMapping("/transfer")
	public ResponseEntity<String> transfer(@RequestBody TransferRequest req) {
	    try {
	        Future<String> result = transactionService.transfer(req.getFromId(), req.getToId(), req.getAmount());
	        return ResponseEntity.ok(result.get()); // waits for completion
	    } catch (ExecutionException e) {
	        return ResponseEntity.badRequest().body(e.getCause().getMessage()); // shows "Insufficient balance"
	    } catch (Exception e) {
	        return ResponseEntity.internalServerError().body("Transfer failed: " + e.getMessage());
	    }
	}

}