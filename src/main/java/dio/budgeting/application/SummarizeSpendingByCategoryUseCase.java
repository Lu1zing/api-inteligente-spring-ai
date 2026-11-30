package dio.budgeting.application;

import dio.budgeting.application.output.SpendingSummaryOutput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class SummarizeSpendingByCategoryUseCase {
    private final TransactionRepository transactionRepository;

    public SummarizeSpendingByCategoryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "summarize-spending-by-category",
            description = "Informa quantas transações existem e o total gasto (em reais) em uma categoria")
    public SpendingSummaryOutput execute(@ToolParam(description = "Categoria de uma transação") Category category) {
        var transactions = transactionRepository.findAllByCategory(category);
        long totalInCents = transactions.stream().mapToLong(Transaction::getAmount).sum();

        return new SpendingSummaryOutput(category.name(), transactions.size(), TransactionOutput.toReais(totalInCents));
    }
}
