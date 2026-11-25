package interpreter.model.exp;
import interpreter.exceptions.MyException;
import interpreter.model.adt.MyHeap;
import interpreter.exceptions.ExpressionException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArithExpTest {
    private IDictionary<String, IValue> symTable;

    @BeforeEach
    void setUp() {
        symTable = new MyDictionary<>();
    }

    private static IExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    @Test
    void testAddition() throws MyException {
        IExp e = new ArithExp(ArithOp.ADD, num(5), num(3));
        assertEquals(new IntValue(8), e.eval(symTable, new MyHeap()));
    }

    @Test
    void testSubtraction() throws MyException {
        IExp e = new ArithExp(ArithOp.SUB, num(10), num(4));
        assertEquals(new IntValue(6), e.eval(symTable, new MyHeap()));
    }

    @Test
    void testMultiplication() throws MyException {
        IExp e = new ArithExp(ArithOp.MUL, num(3), num(4));
        assertEquals(new IntValue(12), e.eval(symTable, new MyHeap()));
    }

    @Test
    void testDivision() throws MyException {
        IExp e = new ArithExp(ArithOp.DIV, num(20), num(5));
        assertEquals(new IntValue(4), e.eval(symTable, new MyHeap()));
    }

    @Test
    void respectsOperatorPrecedenceEncodedInTheTree() throws MyException {
        // 2 + 3 * 5 = 17
        IExp e = new ArithExp(ArithOp.ADD, num(2),
                new ArithExp(ArithOp.MUL, num(3), num(5)));
        assertEquals(new IntValue(17), e.eval(symTable, new MyHeap()));
    }

    @Test
    void divisionByZeroThrows() {
        IExp e = new ArithExp(ArithOp.DIV, num(1), num(0));
        ExpressionException ex = assertThrows(ExpressionException.class, () -> e.eval(symTable, new MyHeap()));
        assertEquals("division by zero", ex.getMessage());
    }

    @Test
    void nonIntegerOperandInFirstPositionThrows() {
        IExp e = new ArithExp(ArithOp.ADD, new ValueExp(new BoolValue(true)), num(2));
        assertThrows(ExpressionException.class, () -> e.eval(symTable, new MyHeap()));
    }

    @Test
    void nonIntegerOperandInSecondPositionThrows() {
        IExp e = new ArithExp(ArithOp.ADD, num(2), new ValueExp(new BoolValue(false)));
        assertThrows(ExpressionException.class, () -> e.eval(symTable, new MyHeap()));
    }
}