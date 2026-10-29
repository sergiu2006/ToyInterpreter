package interpreter.repository;

import interpreter.model.PrgState;
import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {
    private List<PrgState> repo;

    public Repository(PrgState prgState) {
        this.repo = new ArrayList<>();
        this.repo.add(prgState);
    }

    @Override
    public PrgState getCrtPrg() {
        return repo.get(0);
    }
}