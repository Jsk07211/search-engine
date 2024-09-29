package playground;

@SuppressWarnings("javadoc")
public class Student extends Person {
	private String schoolName;

	public Student(String name, String schoolName) {
		super(name);
		this.schoolName = schoolName;
	}

	@Override
	public void goWork() {
		System.out.println("Studying at " + this.schoolName);
	}
}
