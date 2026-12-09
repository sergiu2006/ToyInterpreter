package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {

    @Test
    void programStatesReceiveDistinctIds() {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        assertNotEquals(first.getId(), second.getId());
        assertTrue(first.toLogString().startsWith("Id: " + first.getId() + "\n"));
    }

    @Test
    void isNotCompletedReflectsWhetherExeStackHasStatements() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());

        state.oneStep();
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepOnEmptyStackThrowsStatementException() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep(); // golește stiva

        assertThrows(StatementException.class, state::oneStep);
    }
}