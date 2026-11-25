package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {

    @Test
    void allocateAssignsSequentialAddressesStartingAtOne() throws ADTException {
        IHeap heap = new MyHeap();

        assertEquals(1, heap.allocate(new IntValue(10)));
        assertEquals(2, heap.allocate(new IntValue(20)));
        assertEquals(3, heap.allocate(new IntValue(30)));

        assertEquals(new IntValue(20), heap.get(2));
        heap.update(2, new IntValue(99));
        assertEquals(new IntValue(99), heap.get(2));
    }

    @Test
    void accessingOrUpdatingMissingAddressThrowsADTException() {
        IHeap heap = new MyHeap();
        heap.allocate(new IntValue(10));

        assertThrows(ADTException.class, () -> heap.get(0));
        assertThrows(ADTException.class, () -> heap.get(5));
        assertThrows(ADTException.class, () -> heap.update(5, new IntValue(1)));
    }

    @Test
    void setContentReplacesHeapEntries() {
        IHeap heap = new MyHeap();
        heap.allocate(new IntValue(10));
        heap.allocate(new IntValue(20));

        heap.setContent(Map.of(2, new IntValue(20)));

        assertFalse(heap.isDefined(1));
        assertTrue(heap.isDefined(2));
    }
}