package interpreter.model.exp;
import interpreter.model.adt.MyHeap;
import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RelationalExpTest {

    private final MyDictionary<String, interpreter.model.value.IValue> emptySymTable = new MyDictionary<>();

    @Test
    void allRelationalOperatorsEvaluateCorrectly() throws MyException {
        IExp three = new ValueExp(new IntValue(3));
        IExp five = new ValueExp(new IntValue(5));
        IExp fiveAgain = new ValueExp(new IntValue(5));

        // LT (<)
        assertEquals(new BoolValue(true), new RelationalExp(Relop.LT, three, five).eval(emptySymTable, new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(Relop.LT, five, three).eval(emptySymTable, new MyHeap()));

        // LE (<=)
        assertEquals(new BoolValue(true), new RelationalExp(Relop.LE, five, fiveAgain).eval(emptySymTable, new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(Relop.LE, five, three).eval(emptySymTable, new MyHeap()));

        // EQ (==)
        assertEquals(new BoolValue(true), new RelationalExp(Relop.EQ, five, fiveAgain).eval(emptySymTable, new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(Relop.EQ, three, five).eval(emptySymTable, new MyHeap()));

        // NE (!=)
        assertEquals(new BoolValue(true), new RelationalExp(Relop.NE, three, five).eval(emptySymTable, new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(Relop.NE, five, fiveAgain).eval(emptySymTable, new MyHeap()));

        // GT (>)
        assertEquals(new BoolValue(true), new RelationalExp(Relop.GT, five, three).eval(emptySymTable, new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(Relop.GT, three, five).eval(emptySymTable, new MyHeap()));

        // GE (>=)
        assertEquals(new BoolValue(true), new RelationalExp(Relop.GE, five, fiveAgain).eval(emptySymTable, new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(Relop.GE, three, five).eval(emptySymTable, new MyHeap()));
    }

    @Test
    void nonIntegerOperandThrowsExpressionException() {
        IExp intExp = new ValueExp(new IntValue(5));
        IExp boolExp = new ValueExp(new BoolValue(true));
        IExp stringExp = new ValueExp(new StringValue("abc"));

        // Primul operand nu este int
        assertThrows(ExpressionException.class, () -> new RelationalExp(Relop.LT, boolExp, intExp).eval(emptySymTable, new MyHeap()));

        // Al doilea operand nu este int
        assertThrows(ExpressionException.class, () -> new RelationalExp(Relop.EQ, intExp, stringExp).eval(emptySymTable, new MyHeap()));
    }

    @Test
    void toStringFormatsInfix() {
        IExp exp = new RelationalExp(Relop.LT, new VarExp("a"), new VarExp("b"));
        assertEquals("(a < b)", exp.toString());
    }
}