package interpreter.model.stmt;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.BoolType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

public record IfStmt(IExp cond, IStmt thenS, IStmt elseS) implements IStmt {
    @Override
    public PrgState execute(PrgState state) throws StatementException {
        IValue condVal;
        try {
            condVal = cond.eval(state.getSymTable(), state.getHeap());
        } catch (Exception e) {
            throw new StatementException(e.getMessage());
        }

        if (!condVal.getType().equals(new BoolType())) {
            throw new StatementException("conditional expression is not a boolean");
        }

        boolean boolVal = ((BoolValue) condVal).val();
        if (boolVal) {
            state.getExeStack().push(thenS);
        } else {
            state.getExeStack().push(elseS);
        }
        return state;
    }

    @Override
    public String toString() {
        return "(if " + cond + " then " + thenS + " else " + elseS + ")";
    }
}