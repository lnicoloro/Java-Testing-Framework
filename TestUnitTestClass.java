import java.util.*;

public class TestUnitTestClass {

    public static ArrayList<String> order = new ArrayList<>();

    @BeforeClass
    public static void setupAll() {
        order.add("BC");
    }

    @AfterClass
    public static void tearDownAll() {
        order.add("AC");
    }

    @Before
    public void setup() {
        order.add("B");
    }

    @After
    public void cleanup() {
        order.add("A");
    }

    @Test
    public void passingTest() {
        Assertion.assertThat(5).isGreaterThan(3);
    }

    @Test
    public void failingTest() {
        Assertion.assertThat(3).isGreaterThan(5);
    }



    public static void main(String[] args) {
        // stored the results of each method annotated with @Test
        ArrayList<String> tests = new ArrayList<>();
        Map<String, Throwable> results = Unit.testClass("TestUnitTestClass");
        for (String test : results.keySet()) {
            Throwable t = results.get(test);
            if (t == null)
                tests.add("P");
            else
                tests.add("F");
        }
        // since tests stored in map not gaurenteed to be in order
        assert tests.size() == 2;
        assert (tests.contains("P") && tests.contains("F"));

        // comapres expected order of annotated methods with result from the testing class
        ArrayList<String> correctOrder = new ArrayList<>();
        correctOrder.add("BC"); correctOrder.add("B"); correctOrder.add("A"); correctOrder.add("B"); correctOrder.add("A"); correctOrder.add("AC");
        assert TestUnitTestClass.order.equals(correctOrder);

        
    }
}
