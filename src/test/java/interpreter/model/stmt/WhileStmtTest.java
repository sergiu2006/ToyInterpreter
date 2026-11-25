package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WhileStmtTest {

    private static PrgState runToCompletion(IStmt program) throws MyException {
        PrgState state = PrgState.of(program);
        while (!state.getExeStack().isEmpty()) {
            IStmt crt = state.getExeStack().pop();
            crt.execute(state);
        }
        return state;
    }

    private static IStmt countdownProgram(int startValue) {
        // int v; v = startValue; (while (v > 0) (print(v); v = v - 1))
        return new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(startValue))),
                        new WhileStmt(
                                new RelationalExp(Relop.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                new CompStmt(new PrintStmt(new VarExp("v")),
                                        new AssignStmt("v", new ArithExp(ArithOp.SUB,
                                                new VarExp("v"), new ValueExp(new IntValue(1))))))));
    }

    @Test
    void whileLoopWithInitiallyFalseConditionRunsZeroTimes() throws MyException {
        PrgState state = runToCompletion(countdownProgram(0));

        assertTrue(state.getOut().toList().isEmpty());
        assertEquals(new IntValue(0), state.getSymTable().lookup("v"));
    }

    @Test
    void whileLoopRunsOnce() throws MyException {
        PrgState state = runToCompletion(countdownProgram(1));

        assertEquals(List.of(new IntValue(1)), state.getOut().toList());
        assertEquals(new IntValue(0), state.getSymTable().lookup("v"));
    }

    @Test
    void whileLoopRunsMultipleTimes() throws MyException {
        PrgState state = runToCompletion(countdownProgram(3));

        assertEquals(List.of(new IntValue(3), new IntValue(2), new IntValue(1)), state.getOut().toList());
        assertEquals(new IntValue(0), state.getSymTable().lookup("v"));
    }

    @Test
    void whileWithNonBooleanConditionThrowsStatementException() {
        var loop = new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt());
        assertThrows(StatementException.class, () -> loop.execute(PrgState.of(new NopStmt())));
    }
}