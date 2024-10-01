package pasteCode;

@SuppressWarnings("javadoc")
public class TypePrinter implements Runnable {
	  @Override
	  public void run() {
	    System.out.println(this.getClass().getTypeName());
	  }
	}

