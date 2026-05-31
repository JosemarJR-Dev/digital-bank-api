package com.example.digitalbank.transfer.controller;

import com.example.digitalbank.transfer.dto.TransferRequest;
import com.example.digitalbank.transfer.dto.TransferResponse;
import com.example.digitalbank.transfer.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @Operation(summary = "Realizar transferência entre contas")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse transfer(@Valid @RequestBody TransferRequest request) {
        return transferService.transfer(request);
    }

    @Operation(summary = "Listar transferências")
    @GetMapping
    public List<TransferResponse> findAll() {
        return transferService.findAll();
    }

    @Operation(summary = "Buscar transferência por ID")
    @GetMapping("/{id}")
    public TransferResponse findById(@PathVariable Long id) {
        return transferService.findById(id);
    }
}
