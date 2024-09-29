package playground;

@SuppressWarnings("javadoc")
public abstract class Person {
	private String name;
	
	public Person(String name) {
		this.name = name;
	}
	
	public abstract void goWork();
	
	public String getName() {
		return this.name;
	}
	
	@Override
	public String toString() {
		return this.getClass().getTypeName();
	}
}

