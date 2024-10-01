package playground;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

@SuppressWarnings("javadoc")
public class Playground {
	/**
	 * CONVENIENCE METHODS
	 */
	public static void printHash(Object obj) {
		System.out.printf("Hash: %x, Obj: %s\n", System.identityHashCode(obj), obj);
	}
	
	public static void printClass(Object obj) {
		System.out.printf("Class: %s, Type: %s\n", obj.getClass(), obj.getClass().getTypeName());
	}
	
	/**
	 * HASHCODE TESTING
	 */
	public static void testHashCode() {
		int arr[] = new int[] {1, 2, 3};

		//		Throw error! Cannot use methods on primitive types!
		//		for (int i : arr) {
		//			System.out.println(i.hashCode());
		//		}

		for (Integer i : arr) {
			/** Overrides Object.hashCode(), returns value of Integer, not addr **/
			printHash(i);
		}
	}
	
	public static void testStringHashCode() {
		String a = "abc";
		String b = a;
		String c = new String(a);
		
		/** 
		 * These are hashes generated from the string "abc"
		 */
		System.out.println("\n--HashCode--");
		System.out.printf("Hash: %x\n", a.hashCode());
		System.out.printf("Hash: %x\n", b.hashCode());
		System.out.printf("Hash: %x\n", c.hashCode());
		
		/**
		 * This is the hashcode for objects before it is overriden
		 */
		System.out.println("\n--Identity HashCode--");
		System.out.printf("IdHash: %x\n", System.identityHashCode(a));
		System.out.printf("IdHash: %x\n", System.identityHashCode(b));
		System.out.printf("IdHash: %x\n", System.identityHashCode(c));
	}
	
	public static void testStringBuilderHashCode() {
		StringBuilder a = new StringBuilder("abc");
		StringBuilder b = a;
		StringBuilder c = new StringBuilder(a);
		
		System.out.println("\n--HashCode--");
		System.out.printf("Hash: %x\n", a.hashCode());
		System.out.printf("Hash: %x\n", b.hashCode());
		System.out.printf("Hash: %x\n", c.hashCode());
		
		System.out.println("\n--Identity HashCode--");
		System.out.printf("IdHash: %x\n", System.identityHashCode(a));
		System.out.printf("IdHash: %x\n", System.identityHashCode(b));
		System.out.printf("IdHash: %x\n", System.identityHashCode(c));
	}
	
	/** 
	 * MUTABILITY TESTING
	 */
	public static String mutateString(String s, String add) {
		return s.concat(add);
	}

	/** Returns a reference to the StringBuilder Object **/
	public static StringBuilder mutateStringBuilder(StringBuilder s, String add) {
		return s.append(add);
	}

	public static void testMutability() {
		String immutable = "foo";
		StringBuilder mutable = new StringBuilder("baz");

		System.out.println("\n--Testing Word Change--");
		System.out.printf("Retval: %s\nImmutable: %s\n",
				mutateString(immutable, "bar"),
				immutable);
		System.out.printf("Retval: %s\nImmutable: %s\n",
				mutateStringBuilder(mutable, "buzz"),
				mutable);

		System.out.println("\n--Testing Memory Location Change--");
		/** Different memory locations because new String object is created **/
		printHash(mutateString(immutable, "bar"));
		printHash(immutable);

		/** We don't get to see the change because it happens behind the scenes, but we reference the same object **/
		printHash(mutateStringBuilder(mutable, "buzz"));
		printHash(mutateStringBuilder(mutable, "EXTRA LONG STRING TO INCREASE BUFFER!!!!!!!!"));
		System.out.println(mutable);
	}
	
	public static void testImmutablePut() {
		/** Cannot instantiate List because it is an interface; Has unimplemented methods **/
		// List<Integer> list = new List<>();
		ArrayList<String> ogList = new ArrayList<>(List.of("Hello", "World", "!"));
		HashMap<Integer, ArrayList<String>> map = new HashMap<>();
		
		printHash(map);
		
		System.out.println("\n--Listing Initial Array--");
		System.out.println(ogList);
		for (String s : ogList) {
			printHash(s);
		}
		
		map.put(1, ogList);
		map.put(2, ogList);
		
		System.out.println("\n--Listing Updated Arrays--");
		printHash(ogList);
		printHash(map.get(1));
		printHash(map.get(2));
		printHash(map);
		
		System.out.println("\n--Adding New String--");
		map.get(1).add("World");
		map.get(2).add("World");
		
		// New keyword, creates new instance! 
		map.get(2).add(new String("World"));
		
		System.out.println(map.get(1));
		System.out.println(map.get(2));
		
		for (String s : ogList) {
			printHash(s);
		}
	}
	
	public static void testMutablePut() {
		/** Cannot instantiate List because it is an interface; Has unimplemented methods **/
		// List<Integer> list = new List<>();
		ArrayList<StringBuilder> ogList = new ArrayList<>(List.of(
				new StringBuilder("Hello"),
				new StringBuilder("World"),
				new StringBuilder("!")));
		HashMap<Integer, ArrayList<StringBuilder>> map = new HashMap<>();
		
		printHash(map);
		
		System.out.println("\n--Listing Initial Array--");
		System.out.println(ogList);
		for (StringBuilder s : ogList) {
			printHash(s);
		}
		
		map.put(1, ogList);
		map.put(2, ogList);
		
		System.out.println("\n--Listing Updated Arrays--");
		printHash(ogList);
		printHash(map.get(1));
		printHash(map.get(2));
		printHash(map);
		
		System.out.println("\n--Adding New String--");
		StringBuilder hello = new StringBuilder("Hello");
		map.get(2).add(hello);
		
		// References the same hello object, uses same underlying object!
		map.get(1).add(hello);
		
		System.out.println(map.get(1));
		System.out.println(map.get(2));
		
		for (StringBuilder s : ogList) {
			printHash(s);
		}
	}
	
	/**
	 * CASTING TESTING
	 */
	public static void testClasses() {
		System.out.println("\nCreating Objects...\n");
		
		// Person has an abstract method, cannot be initialized with new keyword
		// This is now an anonymous class, not Person! We are **UPCASTING**
		// This also means that this function is a subclass of Person
		Person a = new Person("A") {
			@Override
			public void goWork() {
				System.out.println("I'm unemployed...");
			}
		};
		
		Student b = new Student("B", "USF");
		Child c = new Child("C", "PAP", 10);
		
		/** Throws class cast exceptions **/
//		 Child d = (Child)b;
		
		List<Person> pList = List.of(a, b, c);
		
		for (Person p : pList) {
			printClass(p);
			
			/**
			 * Reference type: Person
			 * Object type: Person/Student/Child - Implementation is taken from the relevant object type
			 */
			p.goWork();
		}
		
	}
	
	public static void testUpcasting() {
		System.out.println("\nCreating Objects...\n");
		
		Person d = new Child("D", "APP", 100);
		Student e = new Child("E", "BPA", 1000);
		
		List<Person> pList = List.of(d, e);
		
		for (Person p : pList) {
			printClass(p);
		}
	}
	
	public static void testDowncasting() {
		System.out.println("\nCreating Objects...\n");
		
		Child original = new Child("OG", "FMSP", 999);
		
		Student f = original;
		Person g = original;
		Object h = original;
		
		List<Object> pList = List.of(f, g, h);
		
		for (Object p : pList) {
			printClass(p);
		}
		
		System.out.println("\nCasting to Child...\n");
		/** Can be casted down because they all point to an underlying Child object **/
		Child i = (Child)f;
		Child j = (Child)g;
		Child k = (Child)h;
		
		/** Class Cast Exception Error -- UNCAUGHT/RUNTIME ERRROR
		 * It still remembers that l is type Student and cannot be casted down!
		 * If the underlying reference cannot be casted to a given class, it will throw this error 
	     * Aka the underlying reference does not extend/implement desired class/interface, cannot cast!
		 */
//		Student l = new Student("HELP", "USF");
//		Child m = (Child)l;
		
		// List<Child> cList = List.of(i, j, k, m);
		List<Child> cList = List.of(i, j, k);
		
		for (Child c : cList) {
			printClass(c);
			c.goWork();
		}
	}
	
	/**
	 * ENCAPSULATION TESTING
	 */
	public static void testEncapsulation() {
		Encapsulate e = new Encapsulate();
		e.add("test", Set.of(1, 2, 3));
		var map = e.viewMap();
		
		// Nested Collections break encapsulation
		System.out.println(map.get("test"));
		map.get("test").add(4);
		System.out.println(map.get("test"));
	}

	public static void main(String[] args) {
//		testHashCode();
//		testStringHashCode();
//		testStringBuilderHashCode();
//		testMutability();
//		testImmutablePut();
//		testMutablePut();
//		testClasses();
//		testUpcasting();
//		testDowncasting();
//		testEncapsulation();
		
		BigInteger four = BigInteger.valueOf(4);
		BigInteger five = BigInteger.valueOf(5);
		BigInteger five2 = BigInteger.valueOf(5);
		
		printHash(four);
		printHash(five);
		printHash(five2);
		
	}
}
