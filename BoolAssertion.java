public class BoolAssertion {
    // takes primitive boolean NOT Object Boolean
    private final boolean bool;
    public BoolAssertion (boolean b) {
        this.bool = b;
    }

    public BoolAssertion isEqualTo(boolean b2) {
        if (bool != b2) {throw new RuntimeException("Booleans are not equal");}
        return this;
    }

    public BoolAssertion isTrue() {
        if (!bool) {throw new RuntimeException("Boolean is false");}
        return this;
    }

    public BoolAssertion isFalse() {
        if (bool) {throw new RuntimeException("Boolean is true");}
        return this;
    }
}