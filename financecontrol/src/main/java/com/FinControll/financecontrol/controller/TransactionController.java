package com.FinControll.financecontrol.controller;

import com.FinControll.financecontrol.dto.CategorySummaryResponseDTO;
import com.FinControll.financecontrol.dto.MonthlySummaryResponseDTO;
import com.FinControll.financecontrol.dto.SavingSuggestionResponseDTO;
import com.FinControll.financecontrol.dto.SpendingAlertResponseDTO;
import com.FinControll.financecontrol.dto.TransactionRequestDTO;
import com.FinControll.financecontrol.dto.TransactionResponseDTO;
import com.FinControll.financecontrol.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@Tag(name = "Transactions", description = "Gerenciamento e análises de transações")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar transação", description = "Cadastra uma nova transação financeira para o usuário autenticado")
    public TransactionResponseDTO create(Authentication authentication,
                                         @Valid @RequestBody TransactionRequestDTO request) {
        return transactionService.create(authentication.getName(), request);
    }

    @GetMapping
    @Operation(summary = "Listar todas as transações do usuário autenticado", description = "Retorna todas as transações do usuário logado")
    public List<TransactionResponseDTO> findAll(Authentication authentication) {
        return transactionService.findAll(authentication.getName());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar transação por ID", description = "Retorna uma transação do usuário autenticado pelo identificador")
    public TransactionResponseDTO findById(Authentication authentication,
                                           @PathVariable Long id) {
        return transactionService.findById(authentication.getName(), id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar transação", description = "Atualiza os dados de uma transação do usuário autenticado")
    public TransactionResponseDTO update(Authentication authentication,
                                         @PathVariable Long id,
                                         @Valid @RequestBody TransactionRequestDTO request) {
        return transactionService.update(authentication.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir transação", description = "Remove uma transação do usuário autenticado")
    public void delete(Authentication authentication,
                       @PathVariable Long id) {
        transactionService.delete(authentication.getName(), id);
    }

    @GetMapping("/me")
    @Operation(summary = "Listar minhas transações", description = "Retorna todas as transações do usuário autenticado")
    public List<TransactionResponseDTO> findMyTransactions(Authentication authentication) {
        return transactionService.findMyTransactions(authentication.getName());
    }

    @GetMapping("/me/filter")
    @Operation(summary = "Filtrar minhas transações por mês e ano", description = "Retorna transações do usuário autenticado filtradas por período")
    public List<TransactionResponseDTO> findMyTransactionsByMonth(Authentication authentication,
                                                                  @RequestParam int month,
                                                                  @RequestParam int year) {
        return transactionService.findMyTransactionsByMonth(authentication.getName(), month, year);
    }

    @GetMapping("/me/summary")
    @Operation(summary = "Obter meu resumo mensal", description = "Retorna o resumo mensal do usuário autenticado")
    public MonthlySummaryResponseDTO getMyMonthlySummary(Authentication authentication,
                                                         @RequestParam int month,
                                                         @RequestParam int year) {
        return transactionService.getMyMonthlySummary(authentication.getName(), month, year);
    }

    @GetMapping("/me/category-summary")
    @Operation(summary = "Obter meu resumo por categoria", description = "Retorna o total agrupado por categoria no mês informado para o usuário autenticado")
    public List<CategorySummaryResponseDTO> getMyCategorySummary(Authentication authentication,
                                                                 @RequestParam int month,
                                                                 @RequestParam int year) {
        return transactionService.getMyCategorySummary(authentication.getName(), month, year);
    }

    @GetMapping("/me/spending-alerts")
    @Operation(summary = "Obter meus alertas de gasto acima da média", description = "Compara os gastos do usuário autenticado com a média dos últimos 3 meses")
    public List<SpendingAlertResponseDTO> getMySpendingAlerts(Authentication authentication,
                                                              @RequestParam int month,
                                                              @RequestParam int year) {
        return transactionService.getMySpendingAlerts(authentication.getName(), month, year);
    }

    @GetMapping("/me/saving-suggestions")
    @Operation(summary = "Obter minhas sugestões automáticas de economia", description = "Retorna sugestões de economia com base nas categorias de maior gasto do usuário autenticado")
    public List<SavingSuggestionResponseDTO> getMySavingSuggestions(Authentication authentication,
                                                                    @RequestParam int month,
                                                                    @RequestParam int year) {
        return transactionService.getMySavingSuggestions(authentication.getName(), month, year);
    }
}