package interpreter.model.stmt;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

public record VarDeclStmt(String name, IType type) implements IStmt {
    @Override
    public PrgState execute(PrgState state) throws StatementException {
        var symTable = state.getSymTable();
        if (symTable.isDefined(name)) {
            throw new StatementException("variable " + name + " already declared");
        }
        IValue defaultValue = type.defaultValue();
        symTable.put(name, defaultValue);
        return state;
    }

    @Override
    public String toString() {
        return type + " " + name;
    }
}