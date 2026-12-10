package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {

    @Test
    void forkCreatesChildWithCopiedSymTableAndSharedStructures() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        new AssignStmt("v", new ValueExp(new IntValue(10))).execute(parent);

        IStmt childBody = new CompStmt(
                new AssignStmt("v", new ValueExp(new IntValue(32))),
                new PrintStmt(new VarExp("v"))
        );

        PrgState child = new ForkStmt(childBody).execute(parent).orElseThrow();


        assertNotEquals(parent.getId(), child.getId());

        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertSame(parent.getOut(), child.getOut());

        assertNotSame(parent.getSymTable(), child.getSymTable());
        assertEquals(new IntValue(10), child.getSymTable().lookup("v"));

        while (child.isNotCompleted()) {
            child.oneStep();
        }

        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(10), parent.getSymTable().lookup("v"));
        assertEquals(List.of(new IntValue(32)), parent.getOut().toList());
    }

    @Test
    void nestedForkCreatesGrandchildThread() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        IStmt nestedFork = new ForkStmt(new ForkStmt(new NopStmt()));

        PrgState child = nestedFork.execute(parent).orElseThrow();
        PrgState grandchild = child.oneStep().orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertNotEquals(child.getId(), grandchild.getId());
        assertSame(parent.getHeap(), grandchild.getHeap());
    }
}