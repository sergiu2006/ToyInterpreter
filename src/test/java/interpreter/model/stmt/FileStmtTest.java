package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
class FileStmtTest {

    @TempDir
    Path dir;

    private PrgState state;
    private ValueExp file;

    @BeforeEach
    void setup() throws Exception {
        Path f = dir.resolve("numbers.in");
        Files.writeString(f, "7\n");
        file = new ValueExp(new StringValue(f.toString()));
        state = PrgState.of(new NopStmt());
        new VarDeclStmt("x", new IntType()).execute(state);
    }

    @Test
    void openReadCloseLifecycleWorks() throws MyException {
        new OpenRFileStmt(file).execute(state);
        assertTrue(state.getFileTable().isDefined(new StringValue(file.val().toString().replace("\"", ""))));

        new ReadFileStmt(file, "x").execute(state);
        assertEquals(new IntValue(7), state.getSymTable().lookup("x"));

        // La final de fișier (EOF), readFile pune 0
        new ReadFileStmt(file, "x").execute(state);
        assertEquals(new IntValue(0), state.getSymTable().lookup("x"));

        new CloseRFileStmt(file).execute(state);
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void openRFileErrorCasesThrowStatementException() throws MyException {
        // Expresia nu e string
        assertThrows(StatementException.class,
                () -> new OpenRFileStmt(new ValueExp(new IntValue(5))).execute(state));

        // Fișierul nu există pe disc
        ValueExp missingFile = new ValueExp(new StringValue(dir.resolve("inexistent.in").toString()));
        assertThrows(StatementException.class,
                () -> new OpenRFileStmt(missingFile).execute(state));

        // Fișierul este deja deschis
        new OpenRFileStmt(file).execute(state);
        assertThrows(StatementException.class,
                () -> new OpenRFileStmt(file).execute(state));
    }

    @Test
    void readFileErrorCasesThrowStatementException() throws Exception {
        // Fișierul nu este deschis
        assertThrows(StatementException.class,
                () -> new ReadFileStmt(file, "x").execute(state));

        new OpenRFileStmt(file).execute(state);

        // Variabila nu este declarată
        assertThrows(StatementException.class,
                () -> new ReadFileStmt(file, "nedeclarata").execute(state));

        // Variabila nu este de tip int
        new VarDeclStmt("s", new StringType()).execute(state);
        assertThrows(StatementException.class,
                () -> new ReadFileStmt(file, "s").execute(state));

        // Linie care nu este un întreg valid
        Path badFile = dir.resolve("bad.in");
        Files.writeString(badFile, "nu_e_numar\n");
        ValueExp badExp = new ValueExp(new StringValue(badFile.toString()));
        new OpenRFileStmt(badExp).execute(state);
        assertThrows(StatementException.class,
                () -> new ReadFileStmt(badExp, "x").execute(state));
    }

    @Test
    void closeRFileErrorCasesThrowStatementException() {
        // Expresia nu e string
        assertThrows(StatementException.class,
                () -> new CloseRFileStmt(new ValueExp(new IntValue(1))).execute(state));

        // Fișierul nu este deschis
        assertThrows(StatementException.class,
                () -> new CloseRFileStmt(file).execute(state));
    }
    @AfterEach
    void tearDown() throws Exception {
        if (state != null && state.getFileTable() != null) {
            for (var reader : state.getFileTable().toMap().values()) {
                reader.close();
            }
        }
    }
}