public class StringAssertion extends ObjectAssertion<StringAssertion> {
    private final String str;
    // constructor takes s form Assertion.java
    public StringAssertion(String s) {
        // super() creates ObjectAssertion with s
        // all the assertThat(obj) tests
        super(s);
        this.str = s;
    }

    public StringAssertion startsWith(String s2) {
        if (!str.startsWith(s2)) {throw new RuntimeException("String does not start with: " + s2);}
        return this;
    }

    public StringAssertion isEmpty() {
        if (!str.isEmpty()) {throw new RuntimeException("String is not empty");}
        return this;
    }

    public StringAssertion contains(String s2) {
        if (!str.contains(s2)) {throw new RuntimeException("String does not conatin: " + s2);}
        return this;
    }
}