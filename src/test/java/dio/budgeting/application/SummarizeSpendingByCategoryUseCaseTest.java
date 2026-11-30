package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SummarizeSpendingByCategoryUseCaseTest {
    private final InMemoryTransactionRepository repository = new InMemoryTransactionRepository();
    private final SummarizeSpendingByCategoryUseCase useCase = new SummarizeSpendingByCategoryUseCase(repository);

    @Test
    void should_sumOnlyTheRequestedCategory() {
        repository.save(new Transaction("Mercado", 8000, Category.GROCERIES));
        repository.save(new Transaction("Feira", 4050, Category.GROCERIES));
        repository.save(new Transaction("Farmácia", 3000, Category.PHARMA));

        var summary = useCase.execute(Category.GROCERIES);

        assertEquals("GROCERIES", summary.category());
        assertEquals(2, summary.count());
        assertEquals(120.50, summary.total());
    }

    @Test
    void should_returnZero_when_categoryHasNoTransactions() {
        var summary = useCase.execute(Category.AUTO);

        assertEquals(0, summary.count());
        assertEquals(0.0, summary.total());
    }
}
