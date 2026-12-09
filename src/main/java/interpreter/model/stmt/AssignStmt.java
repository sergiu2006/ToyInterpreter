package interpreter.model.stmt;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import java.util.Optional;
public record AssignStmt(String id, IExp exp) implements IStmt {
    @Override
    public Optional<PrgState>execute(PrgState state) throws StatementException {
        var symTable = state.getSymTable();
        if (!symTable.isDefined(id)) {
            throw new StatementException("variable " + id + " was not declared");
        }
        try {
            IValue val = exp.eval(symTable,state.getHeap());
            IValue oldValue = symTable.lookup(id);

            if (!val.getType().equals(oldValue.getType())) {
                throw new StatementException("declared type of variable " + id + " and type of assigned expression do not match");
            }

            symTable.update(id, val);
        } catch (Exception e) {
            throw new StatementException(e.getMessage());
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return id + "=" + exp;
    }
}