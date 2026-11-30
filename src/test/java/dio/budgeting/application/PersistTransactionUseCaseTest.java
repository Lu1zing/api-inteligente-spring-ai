package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.InvalidTransactionException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistTransactionUseCaseTest {
    private final InMemoryTransactionRepository repository = new InMemoryTransactionRepository();
    private final PersistTransactionUseCase useCase = new PersistTransactionUseCase(repository);

    @Test
    void should_returnValueInReais_when_amountIsInCents() {
        var output = useCase.execute(new PersistTransactionInput("Mercado", 8050, Category.GROCERIES));

        assertEquals(80.50, output.value());
        assertEquals("GROCERIES", output.category());
    }

    @Test
    void should_notPersist_when_transactionIsInvalid() {
        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(new PersistTransactionInput("Mercado", 0, Category.GROCERIES)));

        assertTrue(repository.findAllByCategory(Category.GROCERIES).isEmpty());
    }
}
