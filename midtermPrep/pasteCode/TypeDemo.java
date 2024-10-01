package pasteCode;

import playground.Procrastination;
import playground.Procrastination.NestedClass;
import playground.Procrastination.StaticNestedClass;

@SuppressWarnings("javadoc")
public class TypeDemo extends TypePrinter {
	public class InnerClass extends TypePrinter {
		@Override
		public void run() {
			super.run();
		}
	}

	public void printInstance() {
		super.run();
	}

	public void printNested() {
		Runnable nested = new InnerClass();
		nested.run();
	}

	public void printAnonymous() {
		Runnable anon = new InnerClass() {
			@Override
			public void run() {
				super.run();
			}
		};
		anon.run();
	}

	public void printLambda() {
		Runnable lambda = () -> {
			super.run();
		};
		lambda.run();
	}

	public static void printStatic() {
		Runnable printer = new TypePrinter() {
			@Override
			public void run() {
				super.run();
			}
		};
		System.out.println(printer.getClass());
		printer.run();
	}
	
	public static void main(String[] args) {
//		NestedClass a = zzz.new NestedClass();
//		StaticNestedClass b = new Procrastination.StaticNestedClass();
		TypeDemo d = new TypeDemo();
		InnerClass di = d.new InnerClass();
		
		d.printInstance();
		d.printNested();
		d.printAnonymous();
		d.printLambda();
		TypeDemo.printStatic();
	}
}
