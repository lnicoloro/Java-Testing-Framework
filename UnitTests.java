import java.io.*;
import java.util.*;

public class UnitTests {

    public static void ObjectAssertionTest() {
        Foo o1 = new Foo();
        Bar o2 = new Bar();
        boolean thrown = false;

        Assertion.assertThat(o1).isNotNull();
        try {
            Assertion.assertThat(null).isNotNull();
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(null).isNull();
        try {
            Assertion.assertThat(o1).isNull();
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(o1).isEqualTo(o1);
        try {
            Assertion.assertThat(o1).isEqualTo(o2);
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(o1).isNotEqualTo(o2);
        try {
            Assertion.assertThat(o1).isNotEqualTo(o1);
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(o1).isInstanceOf(Foo.class);
        try {
            Assertion.assertThat(o1).isInstanceOf(Bar.class);
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
    }

    public static void StringAssertionSuperTest() {
        // Tests for when AssertString calls uses super()
        String str1 = "abc";
        String str2 = "xyz";
        boolean thrown = false;

        Assertion.assertThat(str1).isNotNull();
        try {
            Assertion.assertThat(null).isNotNull();
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(null).isNull();
        try {
            Assertion.assertThat(str1).isNull();
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(str1).isEqualTo(str1);
        try {
            Assertion.assertThat(str1).isEqualTo(str2);
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(str1).isNotEqualTo(str2);
        try {
            Assertion.assertThat(str1).isNotEqualTo(str1);
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(str1).isInstanceOf(String.class);
        try {
            Assertion.assertThat(str1).isInstanceOf(Bar.class);
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
    }

    public static void StringAssertionTest() {
        String str1 = "abc";
        String str2 = "";
        boolean thrown = false;

        Assertion.assertThat(str1).startsWith("ab");
        try {
            Assertion.assertThat(str1).startsWith("x");
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(str2).isEmpty();
        try {
            Assertion.assertThat(str1).isEmpty();
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(str1).contains("bc");
        try {
            Assertion.assertThat(str2).contains("x");
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
    }

    public static void BoolAssertionTest() {
        boolean t = true;
        boolean f = false;
        Boolean thrown = false;

        Assertion.assertThat(t).isEqualTo(t);
        try {
            Assertion.assertThat(t).isEqualTo(f);
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(t).isTrue();
        try {
            Assertion.assertThat(f).isTrue();
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(f).isFalse();
        try {
            Assertion.assertThat(t).isFalse();
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
    }

    public static void IntAssertionTest() {
        int i1 = 1;
        int i2 = 10;
        boolean thrown = false;

        Assertion.assertThat(i1).isEqualTo(i1);
        try {
            Assertion.assertThat(i1).isEqualTo(i2);
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(i1).isLessThan(i2);
        try {
            Assertion.assertThat(i2).isLessThan(i1);
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
        thrown = false;

        Assertion.assertThat(i2).isGreaterThan(i1);
        try {
            Assertion.assertThat(i1).isGreaterThan(i2);
        } catch (Exception e) {
            thrown = true;
        }
        assert thrown;
    }


    public static void main(String[] args) {
        ObjectAssertionTest();
        StringAssertionSuperTest();
        StringAssertionTest();
        BoolAssertionTest();
        IntAssertionTest();
    }
}

// used for ObjectAssertion
class Foo {}
class Bar {}