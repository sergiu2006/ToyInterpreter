package interpreter.model.stmt;

import interpreter.model.PrgState;
import java.util.Optional;
public record CompStmt(IStmt first, IStmt second) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) {
        var exeStack = state.getExeStack();
        exeStack.push(second);
        exeStack.push(first);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "(" + first + "; " + second + ")";
    }
}