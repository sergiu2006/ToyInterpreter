package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;
import interpreter.model.stmt.IStmt;
import interpreter.model.adt.IStack;
public class Controller {
    private IRepository repo;
    private boolean displayFlag = false;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public void setDisplayFlag(boolean value) {
        this.displayFlag = value;
    }
/*
    public PrgState oneStep(PrgState state) throws MyException {
        var stack = state.getExeStack();
        if (stack.isEmpty()) {
            throw new MyException("program state stack is empty");
        }
        var crtStmt = stack.pop();
        return crtStmt.execute(state);
    }
*/
/*
    public PrgState oneStep(PrgState state) throws MyException {
        IStack<IStmt> stk = state.getExeStack();
        if (stk.isEmpty()) {
            throw new MyException("PrgState stack is empty");
        }
        IStmt crtStmt = stk.pop();
        crtStmt.execute(state);
        return state;
    }*/
    public PrgState oneStep(PrgState state) throws MyException {
        state.oneStep();
        return state;
    }
    /*
    public void allStep() throws MyException {
        PrgState prg = repo.getCrtPrg();
        repo.logPrgStateExec();
        if (displayFlag) {
            display(prg);
        }
        while (!prg.getExeStack().isEmpty()) {
            oneStep(prg);
            repo.logPrgStateExec(); //starea inainte GC
            prg.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                    GarbageCollector.getAddrFromSymTable(prg.getSymTable().toMap().values()),
                    prg.getHeap().getContent()));
            repo.logPrgStateExec(); //starea dupa GC
            if (displayFlag) {
                display(prg);
            }
        }
    }*/
    public void allStep() throws MyException {
        PrgState prg = repo.getPrgList().getFirst();
        repo.logPrgStateExec(prg);
        if (displayFlag) {
            display(prg);
        }
        while (!prg.getExeStack().isEmpty()) {
            oneStep(prg);
            repo.logPrgStateExec(prg);
            prg.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                    GarbageCollector.getAddrFromSymTable(prg.getSymTable().toMap().values()),
                    prg.getHeap().getContent()));
            repo.logPrgStateExec(prg);
            if (displayFlag) {
                display(prg);
            }
        }
    }

    private void display(PrgState state) {
        System.out.println(state);
    }
}
