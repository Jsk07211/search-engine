package playground;

import java.util.List;

@SuppressWarnings("javadoc")
public class Playground {
	/**
	 * CONVENIENCE METHODS
	 */
	public static void printHash(Object obj) {
		System.out.printf("Hash: %x\n", obj.hashCode());
	}
	
	public static void printClass(Object obj) {
		System.out.printf("Class: %s, Type: %s\n", obj.getClass(), obj);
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
	
	/**
	 * CASTING TESTING
	 */
	public static void testClasses() {
		System.out.println("\nCreating Objects...\n");
		
		// Person has an abstract method, must implement before it can be declared
		// This is now an anonymous class, not Person!
		Person a = new Person("A") {
			@Override
			public void goWork() {
				System.out.println("I'm unemployed...");
			}
		};
		
		Student b = new Student("B", "USF");
		Child c = new Child("C", "PAP", 10);
		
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

	public static void main(String[] args) {
//		testHashCode();
//		testMutability();
		testClasses();
//		testUpcasting();
//		testDowncasting();
	}
}
