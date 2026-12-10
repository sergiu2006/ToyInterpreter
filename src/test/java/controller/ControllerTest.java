package controller;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {

    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep(); // display off
        return state;
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void oneStepOnEmptyStackThrows() {
        PrgState state = PrgState.of(Examples.EX1);

        while (!state.getExeStack().isEmpty()) {
            try {
                state.getExeStack().pop();
            } catch (Exception ignored) {
            }
        }

        assertThrows(MyException.class, state::oneStep);
    }

    @Test
    void logFileContainsTheFiveSectionsInOrder() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:");
        int b = log.indexOf("SymTable:");
        int c = log.indexOf("Out:");
        int d = log.indexOf("FileTable:");
        int e = log.indexOf("Heap:");
        assertTrue(0 <= a && a < b && b < c && c < d && d < e);
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");

        PrgState s = run(Examples.fileExample(in.toString()));

        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(50), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void fileExampleWithEmptyFilePrintsZeros() throws Exception {
        Path empty = dir.resolve("empty.in");
        Files.writeString(empty, "");

        PrgState s = run(Examples.fileExample(empty.toString()));

        assertEquals(new IntValue(0), s.getOut().get(0));
        assertEquals(new IntValue(0), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void example5PrintsFive() throws Exception {
        PrgState s = run(Examples.EX5);

        assertEquals(1, s.getOut().size());
        assertEquals(new IntValue(5), s.getOut().get(0));
    }

    @Test
    void example6AllocatesNestedReferencesAndPrintsThem() throws Exception {
        PrgState s = run(Examples.EX6);

        var expectedV = new RefValue(1, new IntType());
        var expectedA = new RefValue(2, new RefType(new IntType()));

        assertEquals(List.of(expectedV, expectedA), s.getOut().toList());
        assertEquals(expectedV, s.getSymTable().lookup("v"));
        assertEquals(expectedA, s.getSymTable().lookup("a"));
        assertEquals(Map.of(1, new IntValue(20), 2, expectedV), s.getHeap().getContent());
    }

    @Test
    void example7ReadsDirectAndNestedHeapValues() throws Exception {
        PrgState s = run(Examples.EX7);

        assertEquals(List.of(new IntValue(20), new IntValue(25)), s.getOut().toList());
    }

    @Test
    void example8UpdatesHeapInPlace() throws Exception {
        PrgState s = run(Examples.EX8);

        assertEquals(List.of(new IntValue(20), new IntValue(35)), s.getOut().toList());
        assertEquals(Map.of(1, new IntValue(30)), s.getHeap().getContent());
    }

    @Test
    void example9KeepsIndirectlyReachableLocationAndPrintsTwenty() throws Exception {
        PrgState s = run(Examples.EX9);

        assertEquals(List.of(new IntValue(20)), s.getOut().toList());
        assertEquals(3, s.getHeap().getContent().size());
        assertEquals(new IntValue(20), s.getHeap().get(1));
    }

    @Test
    void example10CountsDownFromFourToZero() throws Exception {
        PrgState s = run(Examples.EX10);

        assertEquals(List.of(
                new IntValue(4),
                new IntValue(3),
                new IntValue(2),
                new IntValue(1),
                new IntValue(0)
        ), s.getOut().toList());
    }

    @Test
    void removeCompletedPrgKeepsOnlyRunningStates() throws MyException {
        PrgState running = PrgState.of(new NopStmt());
        PrgState finished = PrgState.of(new NopStmt());
        finished.oneStep();

        Controller ctrl = new Controller(new Repository(running, dir.resolve("log.txt").toString()), false);
        List<PrgState> active = ctrl.removeCompletedPrg(List.of(running, finished));

        assertEquals(1, active.size());
        assertSame(running, active.getFirst());
    }

    @Test
    void garbageCollectorKeepsLocationReachableOnlyFromChildSymTable() throws Exception {
        IStmt program = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(99))),
                        new CompStmt(new ForkStmt(new CompStmt(new NopStmt(),
                                new PrintStmt(new ReadHeapExp(new VarExp("v"))))),
                                new NewStmt("v", new ValueExp(new IntValue(1))))));

        PrgState finalState = run(program);
        assertEquals(List.of(new IntValue(99)), finalState.getOut().toList());
    }

    @Test
    void example11ExecutesParentAndChildConcurrently() throws Exception {
        PrgState finalState = run(Examples.EX11);

        assertEquals(Map.of(1, new IntValue(30)), finalState.getHeap().getContent());

        List<IValue> out = finalState.getOut().toList();
        assertEquals(4, out.size());
        assertTrue(out.containsAll(List.of(new IntValue(10), new IntValue(30), new IntValue(32))));
        assertEquals(2, out.stream().filter(v -> v.equals(new IntValue(30))).count());
    }
}