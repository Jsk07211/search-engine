package playground;

@SuppressWarnings("javadoc")
public class Child extends Student {
	int speed; // Children run fast...

	public Child(String name, String schoolName, int speed) {
		super(name, schoolName);
		this.speed = speed;
	}

	@Override
	public void goWork() {
		System.out.println("Playing tag! <3");
	}
}
