package controller;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.RefValue;
import java.util.List;
import java.util.Map;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {

    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws MyException {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep(); // display off
        return state;
    }

    @Test
    void example2PrintsEighteen() throws MyException {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void oneStepOnEmptyStackThrows() {
        PrgState state = PrgState.of(Examples.EX1);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        Controller controller = new Controller(repo, false);

        while (!state.getExeStack().isEmpty()) {
            try {
                state.getExeStack().pop();
            } catch (Exception ignored) {
            }
        }

        assertThrows(MyException.class, () -> controller.oneStep(state));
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
    void example5PrintsFive() throws MyException {
        PrgState s = run(Examples.EX5);

        assertEquals(1, s.getOut().size());
        assertEquals(new IntValue(5), s.getOut().get(0));
    }

    @Test
    void example6AllocatesNestedReferencesAndPrintsThem() throws MyException {
        PrgState s = run(Examples.EX6);

        var expectedV = new RefValue(1, new IntType());
        var expectedA = new RefValue(2, new RefType(new IntType()));

        assertEquals(List.of(expectedV, expectedA), s.getOut().toList());
        assertEquals(expectedV, s.getSymTable().lookup("v"));
        assertEquals(expectedA, s.getSymTable().lookup("a"));
        assertEquals(Map.of(1, new IntValue(20), 2, expectedV), s.getHeap().getContent());
    }

    @Test
    void example7ReadsDirectAndNestedHeapValues() throws MyException {
        PrgState s = run(Examples.EX7);

        assertEquals(List.of(new IntValue(20), new IntValue(25)), s.getOut().toList());
    }

    @Test
    void example8UpdatesHeapInPlace() throws MyException {
        PrgState s = run(Examples.EX8);

        assertEquals(List.of(new IntValue(20), new IntValue(35)), s.getOut().toList());
        assertEquals(Map.of(1, new IntValue(30)), s.getHeap().getContent());
    }

    @Test
    void example9KeepsIndirectlyReachableLocationAndPrintsTwenty() throws MyException {
        PrgState s = run(Examples.EX9);

        assertEquals(List.of(new IntValue(20)), s.getOut().toList());
        assertEquals(3, s.getHeap().getContent().size());
        assertEquals(new IntValue(20), s.getHeap().get(1));
    }

    @Test
    void example10CountsDownFromFourToZero() throws MyException {
        PrgState s = run(Examples.EX10);

        assertEquals(List.of(
                new IntValue(4),
                new IntValue(3),
                new IntValue(2),
                new IntValue(1),
                new IntValue(0)
        ), s.getOut().toList());
    }
}