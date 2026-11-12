package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.StringType;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StringTypeTest {

    @Test
    void stringVariableGetsEmptyStringAsDefaultValue() throws MyException {
        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                new NopStmt()
        );

        new VarDeclStmt("s", new StringType()).execute(state);

        assertTrue(state.getSymTable().isDefined("s"));
        assertEquals(new StringValue(""), state.getSymTable().lookup("s"));
    }

    @Test
    void equalStringValuesHaveSameHashCode() {
        StringValue v1 = new StringValue("test.in");
        StringValue v2 = new StringValue("test.in");
        StringValue v3 = new StringValue("other.in");

        assertEquals(v1, v2);
        assertEquals(v1.hashCode(), v2.hashCode());
        assertNotEquals(v1, v3);
    }

    @Test
    void toStringFormatsWithQuotes() {
        assertEquals("\"hello\"", new StringValue("hello").toString());
        assertEquals("string", new StringType().toString());
    }
}