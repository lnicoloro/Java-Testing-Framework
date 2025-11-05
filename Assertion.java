public class Assertion {
    /* You'll need to change the return type of the assertThat methods */
    static ObjectAssertion assertThat(Object o) {
	    return new ObjectAssertion(o);
    }
    static StringAssertion assertThat(String s) {
	    return new StringAssertion(s);
    }
    static BoolAssertion assertThat(boolean b) {
	    return new BoolAssertion(b);
    }
    static IntAssertion assertThat(int i) {
	    return new IntAssertion(i);
    }
}