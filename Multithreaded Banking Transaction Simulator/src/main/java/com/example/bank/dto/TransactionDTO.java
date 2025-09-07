package com.example.bank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class TransactionDTO {
    private String type;
    private Double amount;
    private LocalDateTime timestamp;
}
