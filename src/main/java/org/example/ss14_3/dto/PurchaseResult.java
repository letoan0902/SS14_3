package org.example.ss14_3.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PurchaseResult {
    private boolean success;
    private String message;
    private String orderCode;
}
