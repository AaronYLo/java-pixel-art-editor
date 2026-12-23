import java.awt.Graphics;
import java.awt.Color;

public class Square {
	private int red,green,blue;
	private Color color;
	
	private Color temp;
	private boolean usingTemp;
	
	private int x,y;

	private static int size;
	
	static {
		size = 4;
	}
	
	public Square(int x, int y) {
		this.x = x;
		this.y = y;
		red = 255;
		green = 255;
		blue = 255;
		color = new Color(red,green,blue);
		temp = new Color(255,255,255);
		usingTemp = false;
	}
	
	public void drawMe(Graphics g, boolean showingGrid) {
		if (usingTemp) {
			g.setColor(temp);
		}
		else {
			g.setColor(color);
		}
		g.fillRect(x,y,size,size);
		if (showingGrid) {
			g.setColor(Color.black);
			g.drawRect(x,y,size,size);
		}
	}
	
	public static int getSize() {
		return size;
	}
	
	public void setColor(int red, int green, int blue) {
		this.red = red;
		this.green = green;
		this.blue = blue;
		color = new Color(red,green,blue);
	}
	
	public void setColor(Color c) {
		color = c;
	}
	
	public Color getColor() {
		return color;
	}
	
	public void setTemp(Color c) {
		temp = new Color(c.getRed(),c.getGreen(),c.getBlue(),200);
	}
	
	public void showTemp() {
		usingTemp = true;
	}
	
	public void hideTemp() {
		usingTemp = false;
	}
	
	public void finish() {
		if (usingTemp) {
			color = new Color(temp.getRed(), temp.getGreen(),temp.getBlue());
			usingTemp = false;
		}
	}
}