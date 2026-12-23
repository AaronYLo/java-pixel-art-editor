import javax.swing.JFrame;


public class Runner {
  
	public static void main(String[] args) {


		JFrame frame = new JFrame("Pixel Art");

		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		//Create panel and add it to the frame
		Screen bt = new Screen();
		
		frame.add(bt);
		frame.pack();
		frame.setVisible(true);
    }
}