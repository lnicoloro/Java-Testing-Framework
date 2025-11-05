public class ObjectAssertion<T extends ObjectAssertion<T>> {
    protected final Object obj;
    // constructor that takes o from Assertion.java
    public ObjectAssertion(Object o) {
        this.obj = o;
    }

    public T isNotNull() {
        if (obj == null) {throw new RuntimeException("Object is null");}
        return (T) this;
    }

    public T isNull() {
        if (obj != null) {throw new RuntimeException("Object is NOT null");}
        return (T) this;
    }

    public T isEqualTo(Object o2) {
        if (!obj.equals(o2)) {throw new RuntimeException("Objects are NOT equal");}
        return (T) this;
    }

    public T isNotEqualTo(Object o2) {
        if (obj.equals(o2)) {throw new RuntimeException("Objects are equal");}
        return (T) this;
    }

    public T isInstanceOf(Class<?> c) {
        if (!c.isInstance(obj)) {throw new RuntimeException("Expected: " + c.getName() + ". Object is: " + obj.getClass().getName());}
        return (T) this;
    }

}