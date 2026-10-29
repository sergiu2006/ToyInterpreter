package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ADTTest {
    private IStack<Integer> stack;
    private IDictionary<String, Integer> dictionary;
    private IList<Integer> list;

    @BeforeEach
    void setUp() {
        stack = new MyStack<>();
        dictionary = new MyDictionary<>();
        list = new MyList<>();
    }

    //teste pt stak
    @Test
    void stackLifoOrder() throws ADTException {
        stack.push(1);
        stack.push(2);
        assertEquals(2, stack.pop());
        assertEquals(1, stack.pop());
    }

    @Test
    void popFromEmptyStackThrowsException() {
        ADTException ex = assertThrows(ADTException.class, () -> stack.pop());
        assertEquals("pop from an empty stack", ex.getMessage());
    }

    // teste dictionar
    @Test
    void dictionaryPutLookupUpdate() throws ADTException {
        dictionary.put("a", 10);
        assertTrue(dictionary.isDefined("a"));
        assertEquals(10, dictionary.lookup("a"));

        dictionary.update("a", 20);
        assertEquals(20, dictionary.lookup("a"));
    }

    @Test
    void lookupMissingKeyThrowsException() {
        assertThrows(ADTException.class, () -> dictionary.lookup("missing"));
    }

    // teste list
    @Test
    void listAddGetSize() throws ADTException {
        list.add(100);
        list.add(200);
        assertEquals(2, list.size());
        assertEquals(100, list.get(0));
        assertEquals(200, list.get(1));
    }

    @Test
    void listOutOfBoundsThrowsException() {
        assertThrows(ADTException.class, () -> list.get(5));
    }
}