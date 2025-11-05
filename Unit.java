import java.util.*;
import java.lang.reflect.*;
import java.lang.annotation.Annotation;

public class Unit {
    public static Map<String, Throwable> testClass(String name) {
	    Map<String, Throwable> output = new HashMap<>();
        try {
            Class<?> c = Class.forName(name);
            List<Method> before_class = new ArrayList<>();
            List<Method> before = new ArrayList<>();
            List<Method> after_class = new ArrayList<>();
            List<Method> after = new ArrayList<>();
            List<Method> test = new ArrayList<>();

            for (Method m : c.getDeclaredMethods()) {
                // check if too many annotations declared in method
                int num_annotations = 0;
                Annotation[] all_annotations = m.getDeclaredAnnotations();
                for (Annotation a : all_annotations) {
                    Class type = a.annotationType();
                    if (type == BeforeClass.class || type == Before.class || type == AfterClass.class || type == After.class || type == Test.class) {
                        num_annotations++;
                    }
                }
                if (num_annotations > 1) {throw new RuntimeException("Method has multiple annotations.");}
    
                if (m.isAnnotationPresent(BeforeClass.class)) {before_class.add(m);}
                if (m.isAnnotationPresent(Before.class)) {before.add(m);}
                if (m.isAnnotationPresent(AfterClass.class)) {after_class.add(m);}
                if (m.isAnnotationPresent(After.class)) {after.add(m);}
                if (m.isAnnotationPresent(Test.class)) {test.add(m);}
            }

            // Sorts method lists into alpha order
            Comparator<Method> compare = Comparator.comparing(Method::getName);
            before_class.sort(compare);
            before.sort(compare);
            after_class.sort(compare);
            after.sort(compare);
            test.sort(compare);

            // @BeforeClass first
            for (Method m : before_class) {
                if (!Modifier.isStatic(m.getModifiers())) {throw new RuntimeException("BeforeClass method not static");}
                m.invoke(null);
            }

            // If @Test methods exist then @Before, @Test, and lastly @After
            if (!test.isEmpty()) {
                Object o = c.getConstructor().newInstance();

                for (Method testMethod : test) {
                    for (Method beforeMethod : before) {beforeMethod.invoke(o);}
                    try {
                        testMethod.invoke(o);
                        output.put(testMethod.getName(), null);
                    } catch(InvocationTargetException e) {
                        output.put(testMethod.getName(), e.getTargetException());
                    }
                    for (Method afterMethod : after) {afterMethod.invoke(o);}
                }
            }

            // @AfterClass last
            for (Method m : after_class) {
                if (!Modifier.isStatic(m.getModifiers())) {throw new RuntimeException("AfterClass method not static");}
                m.invoke(null);
            }

        } catch(Throwable t) {
            throw new RuntimeException(t);
        }

        return output;
    }

    public static Map<String, Object[]> quickCheckClass(String name) {
	    Map<String, Object[]> output = new HashMap<>();

        try {
            Class<?> c = Class.forName(name);
            Object instance = c.getConstructor().newInstance();

            List<Method> properties = new ArrayList<>();
            for (Method m : c.getDeclaredMethods()) {
                if (m.isAnnotationPresent(Property.class)) {properties.add(m);}
            }
            // sorts properties into alpha order
            properties.sort(Comparator.comparing(Method::getName));

            for (Method prop : properties) {
                Object[] failureArgs = runProperty(c, instance, prop);
                output.put(prop.getName(), failureArgs);
            }

        } catch (Throwable t) {
            throw new RuntimeException(t);
        }

        return output;
    }


    // helper functions
    // glues all other helper functions together
    private static Object[] runProperty(Class<?> c, Object instance, Method prop) {
        try {
            Parameter[] params = prop.getParameters();
            List<List<Object>> allArgsLists = new ArrayList<>();

            for (Parameter p : params) {
                // helper method that gets all the values from the different annotation types
                List<Object> possibleValues = generateValuesForParameter(c, instance, p);
                allArgsLists.add(possibleValues);
            }

            // helper method to get the cartisian product of possible values
            List<Object[]> combinations = cartesianProduct(allArgsLists);

            // limit number of runs to 100
            int limit = (100 > combinations.size()) ? combinations.size() : 100;
            for (int i = 0; i < limit; i++) {
                Object[] args = combinations.get(i);
                try {
                    Object result = prop.invoke(instance, args);
                    if (result instanceof Boolean && !((Boolean) result))
                    return args;

                } catch (Throwable t) {
                    return args;
                }
            }

        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
        // if all pass
        return null;
    }

    // helper method to generate the possible values depending on the property arg type
    private static List<Object> generateValuesForParameter(Class<?> c, Object instance, Parameter p) throws Exception {
        Annotation[] anns = p.getAnnotations();
        if (anns.length != 1) {throw new RuntimeException("Parameter must have exactly one annotation");}
        Annotation a = anns[0];

        if (a instanceof IntRange) {
            IntRange ir = (IntRange) a;
            //TODO maybe move outside if statements
            List<Object> vals = new ArrayList<>();
            for (int i = ir.min(); i <= ir.max(); i++) {
                //vals.add(Interger.valueOf(i));
                vals.add(i);
            }
            return vals;
        }
        else if (a instanceof StringSet) {
            StringSet ss = (StringSet) a;
            List<Object> vals = new ArrayList<>();
            for (String str : ss.strings()) {vals.add(str);}
            return vals;
        }
        else if (a instanceof ForAll) {
            ForAll fa = (ForAll) a;
            Method generator = c.getDeclaredMethod(fa.name());
            List<Object> vals = new ArrayList<>();
            for (int i = 0; i < fa.times(); i++) {
                vals.add(generator.invoke(instance));
            }
            return vals;
        }
        else if (a instanceof ListLength) {
            ListLength ll = (ListLength) a;

            AnnotatedType annotatedType = p.getAnnotatedType();
            if (!(annotatedType instanceof AnnotatedParameterizedType)) {throw new RuntimeException("List must be parameterized");}
            AnnotatedParameterizedType apt = (AnnotatedParameterizedType) annotatedType;
            AnnotatedType innerType = apt.getAnnotatedActualTypeArguments()[0];

            // recursive helper function to generate all possible values
            List<Object> innerValues = generateValuesForListElement(c, instance, innerType);
            // helper function to generate all possible list lengths with possible values
            return generateAllLists(innerValues, ll.min(), ll.max());
        }
        throw new RuntimeException("Unsupported annotation: " + a);
    }

    // helper method for listlength annotation, similar to generateValuesForParameter() but recursive
    private static List<Object> generateValuesForListElement(Class<?> c, Object instance, AnnotatedType innerType) throws Exception {
        Annotation[] anns = innerType.getAnnotations();
        if (anns.length != 1) {throw new RuntimeException("Element of List must have one annotation");}
        Annotation a = anns[0];

        if (a instanceof IntRange) {
            IntRange ir = (IntRange) a;
            //TODO maybe move outside if statements
            List<Object> vals = new ArrayList<>();
            for (int i = ir.min(); i <= ir.max(); i++) {
                //vals.add(Interger.valueOf(i));
                vals.add(i);
            }
            return vals;
        }
        else if (a instanceof StringSet) {
            StringSet ss = (StringSet) a;
            List<Object> vals = new ArrayList<>();
            for (String str : ss.strings()) {vals.add(str);}
            return vals;
        }
        else if (a instanceof ForAll) {
            ForAll fa = (ForAll) a;
            Method generator = c.getDeclaredMethod(fa.name());
            List<Object> vals = new ArrayList<>();
            for (int i = 0; i < fa.times(); i++) {
                vals.add(generator.invoke(instance));
            }
            return vals;
        }
        else if (a instanceof ListLength) {
            ListLength ll = (ListLength) a;
            AnnotatedParameterizedType apt = (AnnotatedParameterizedType) innerType;
            AnnotatedType deeperType = apt.getAnnotatedActualTypeArguments()[0];
            List<Object> innerVals = generateValuesForListElement(c, instance, deeperType);
            return generateAllLists(innerVals, ll.min(), ll.max());
        }
        throw new RuntimeException("Unsupported annotation in List: " + a);
    }
    //helper method to create all lists for ll
    private static List<Object> generateAllLists(List<Object> elements, int min, int max) {
        List<Object> all = new ArrayList<>();
        for (int i = min; i <= max; i++) {
            buildLists(elements, new ArrayList<>(), i, all);
        }
        return all;
    }
    // helper method for generateAllLists
    private static void buildLists(List<Object> elements, List<Object> current, int remaining, List<Object> out) {
        if (remaining == 0) {
            out.add(new ArrayList<>(current));
            return;
        }
        for (Object e : elements) {
            current.add(e);
            buildLists(elements, current, remaining-1, out);
            current.remove(current.size()-1);
        }
    }

    // helper method to get cartesian product
    private static List<Object[]> cartesianProduct(List<List<Object>> lists) {
        List<Object[]> results = new ArrayList<>();
        cartesianHelper(lists, results, new Object[lists.size()], 0);
        return results;
    }
    // helper for cartesian for recursion
    private static void cartesianHelper(List<List<Object>> lists, List<Object[]> results, Object[] current, int index) {
        if (index == lists.size()) {
            results.add(current.clone());
            return;
        }
        for (Object val : lists.get(index)) {
            current[index] = val;
            cartesianHelper(lists, results, current, index + 1);
        }
    }
}