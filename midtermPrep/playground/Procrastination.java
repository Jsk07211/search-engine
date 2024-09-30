package playground;

/**
 * Contains tests for nested classes, lambda expressions and pipelines because I hate them
 */

@SuppressWarnings("javadoc")
public class Procrastination {
	/**
	 * Inner nested class
	 * Expected: Procrastination$nestedClass
	 * Got: playground.Procrastination$NestedClass
	 */
	public class NestedClass implements HelpMe {
		@Override
		public void thisClass() {	
			System.out.println(this.getClass().getTypeName());
		}
	}
	
	/**
	 * Static inner nested class
	 * Expected: Procrastination$staticNestedClass
	 * Got: playground.Procrastination$StaticNestedClass
	 */
	public static class StaticNestedClass implements HelpMe {
		@Override
		public void thisClass() {
			System.out.println(this.getClass().getTypeName());
		}
	}
	
	public void initNestedClass() {
		/**
		 * Using the shortcut! Long version:
		 * NestedClass a = this.new NestedClass();
		 */
		NestedClass a = new NestedClass();
		a.thisClass();
	}
	
	public void initStaticNestedClass() {
		/**
		 * Using the shortcut! Long version:
		 * StaticNestedClass b = new Procrastination.StaticNestedClass();
		 */
		StaticNestedClass b = new StaticNestedClass();
		b.thisClass();
	}
	
	public static void main(String[] args) {
		/**
		 * No shortcuts since we are initializing them outside the scope (I think)
		 */
		Procrastination zzz = new Procrastination();
		NestedClass a = zzz.new NestedClass();
		StaticNestedClass b = new Procrastination.StaticNestedClass();
		/**
		 * Anonymous nested class (this.new HelpMe())
		 * Expected: Procrastination$1
		 * Got: playground.Procrastination$1
		 */
		HelpMe c = new HelpMe() {
			@Override
			public void thisClass() {
				System.out.println(this.getClass().getTypeName());
			}
		};
		
		/**
		 * Expected: Procrastation
		 * Got: playground.Procrastination
		 */
		HelpMe d = () -> {
			/**
			 * Main is static, "this" keyword cannot be used -> throws error
			 * 
			 */
			System.out.println(Procrastination.class.getTypeName());
		};
		
		/**
		 * Expected: Procrastination$Lambda<smth>
		 * Got: playground.Procrastination$$Lambda/0x0000007001001438
		 */
		HelpMe e = () -> {
			/**
			 * Main is static, "this" keyword cannot be used -> throws error
			 * 
			 */
			System.out.println(Procrastination.class.getTypeName());
		};
		
		a.thisClass();	// Inner class
		b.thisClass();	// Static inner class
		c.thisClass();	// Anon nested
		d.thisClass();	// Lambda function refers to "this" outside of function
		System.out.println(e.getClass().getTypeName()); // Actual typeName of lambda function
	}
}
