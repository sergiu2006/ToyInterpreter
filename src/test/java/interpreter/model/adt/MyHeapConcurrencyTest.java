package interpreter.model.adt;

import interpreter.exceptions.MyException;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapConcurrencyTest {

    @Test
    void concurrentAllocationsGetDistinctAddresses() {
        IHeap heap = new MyHeap();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i ->
                    executor.submit(() -> heap.allocate(new IntValue(i))));
        } // try-with-resources așteaptă automat terminarea tuturor celor 10.000 de task-uri

        assertEquals(10_000, heap.getContent().size());
    }

    @Test
    void dictionaryCopyIsIndependentFromOriginal() throws MyException {
        IDictionary<String, IntValue> original = new MyDictionary<>();
        original.put("v", new IntValue(10));

        IDictionary<String, IntValue> copy = original.copy();
        copy.update("v", new IntValue(32));

        assertEquals(new IntValue(10), original.lookup("v"));
        assertEquals(new IntValue(32), copy.lookup("v"));
    }
}