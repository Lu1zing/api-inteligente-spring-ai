package dio.budgeting.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransactionTest {

    @Test
    void should_createTransaction_when_dataIsValid() {
        var transaction = new Transaction("Mercado", 8000, Category.GROCERIES);

        assertEquals(8000, transaction.getAmount());
    }

    @Test
    void should_reject_when_descriptionIsBlank() {
        var exception = assertThrows(InvalidTransactionException.class,
                () -> new Transaction("  ", 8000, Category.GROCERIES));

        assertEquals("A descrição da transação é obrigatória.", exception.getMessage());
    }

    @Test
    void should_reject_when_amountIsNotPositive() {
        assertThrows(InvalidTransactionException.class, () -> new Transaction("Farmácia", 0, Category.PHARMA));
        assertThrows(InvalidTransactionException.class, () -> new Transaction("Farmácia", -100, Category.PHARMA));
    }

    @Test
    void should_reject_when_categoryIsMissing() {
        assertThrows(InvalidTransactionException.class, () -> new Transaction("Posto", 5000, null));
    }
}
