package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefTypeTest {

    @Test
    void refVariableGetsDefaultNullValue() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);

        assertEquals(new RefValue(0, new IntType()), state.getSymTable().lookup("v"));
    }

    @Test
    void nestedRefTypesCompareRecursively() {
        var refInt = new RefType(new IntType());
        var refRefInt1 = new RefType(new RefType(new IntType()));
        var refRefInt2 = new RefType(new RefType(new IntType()));

        assertEquals(refRefInt1, refRefInt2);
        assertNotEquals(refInt, refRefInt1);
        assertEquals(refRefInt1, refRefInt1.defaultValue().getType());
    }
}