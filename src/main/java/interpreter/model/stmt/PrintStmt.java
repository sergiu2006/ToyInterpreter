package interpreter.model.stmt;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;

public record PrintStmt(IExp exp) implements IStmt {
    @Override
    public PrgState execute(PrgState state) throws StatementException {
        IValue val;
        try {
            val = exp.eval(state.getSymTable(), state.getHeap());
        } catch (Exception e) {
            throw new StatementException(e.getMessage());
        }
        state.getOut().add(val);
        return state;
    }

    @Override
    public String toString() {
        return "print(" + exp + ")";
    }
}