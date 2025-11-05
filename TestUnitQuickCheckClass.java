import java.util.*;

public class TestUnitQuickCheckClass {

    // Property that always passes
    @Property
    public boolean absNonNeg(@IntRange(min=-5, max=5) Integer i) {
        return Math.abs(i) >= 0;
    }

    // Property that fails when i == 3
    @Property
    public boolean lessThanThree(@IntRange(min=0, max=5) Integer i) {
        return i < 3;
    }

    // Property using @StringSet that fails when "bad" is tested
    @Property
    public boolean goodStrings(@StringSet(strings={"ok", "fine", "bad"}) String s) {
        return !s.equals("bad");
    }

    // Property using @ListLength with inner annotation
    @Property
    public boolean listSizeCheck(@ListLength(min=0, max=2) List<@IntRange(min=1, max=2) Integer> lst) {
        // Fails if any element equals 2
        for (Integer i : lst)
            if (i == 2) return false;
        return true;
    }

    // Property using @ForAll
    @Property
    public boolean testGenerated(@ForAll(name="genNumbers", times=5) Object o) {
        List<Integer> l = (List<Integer>) o;
        // Fails if generated list is empty
        return !l.isEmpty();
    }

    int counter = 0;
    public Object genNumbers() {
        List<Integer> l = new ArrayList<>();
        if (counter % 2 == 0) l.add(42);
        counter++;
        return l;
    }

    public static void main(String[] args) {
        Map<String, Object[]> results = Unit.quickCheckClass("TestUnitQuickCheckClass");
        for (String prop : results.keySet()) {
            Object[] failArgs = results.get(prop);
            if (failArgs == null)
                System.out.println(prop + " All passed");
            else
                System.out.println(prop + " Failed on args: " + Arrays.toString(failArgs));
        }
    }
}
