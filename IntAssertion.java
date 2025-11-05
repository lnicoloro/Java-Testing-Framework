public class IntAssertion {
    // takes primitve int NOT Integer Object
    private final int i;
    public IntAssertion(int i) {
        this.i = i;
    }

    public IntAssertion isEqualTo(int i2) {
        if (i != i2) {throw new RuntimeException("Int: " + i + " is not equal to int: " + i2);}
        return this;
    }

    public IntAssertion isLessThan(int i2) {
        if (i >= i2) {throw new RuntimeException("Int " + i + " is not less than " + i2);}
        return this;
    }

    public IntAssertion isGreaterThan(int i2) {
        if (i <= i2) {throw new RuntimeException("Int " + i + " is not greater than " + i2);}
        return this;
    }
}