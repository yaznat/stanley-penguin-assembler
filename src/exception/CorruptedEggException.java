package exception;

public class CorruptedEggException extends RuntimeException {
    public CorruptedEggException() {
        super(
                "Corrupted Egg Error: corrupted or invalid egg file.");
    }
}
