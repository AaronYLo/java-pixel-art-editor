import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Color;

import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;

import java.awt.event.MouseMotionListener;
import java.awt.event.MouseMotionAdapter;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

//saving
import java.io.File;
import java.io.FileWriter;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.io.FileInputStream;
import java.io.ObjectInputStream;

import java.util.ArrayList;

//to png
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Screen extends JPanel implements MouseListener, MouseMotionListener, KeyListener {

	private Square[][] pixelGrid;
	private int numGridRows,numGridColumns;
	
	private Color currentColor, secondaryColor;
	private int mouseState; // 0 - drawing, 1 - erasing, 2 - filling, 3 - picking, 4 - drawLine, 5 - Rectangle tool
	private int numSideButtons;
	
	private int lineToolStartX, lineToolStartY;
	private int lineToolEndX, lineToolEndY;
	
	private int rectToolStartX, rectToolStartY;
	
	private int currentColorSlider;
	private int colorPickerX,colorPickerY;
	
	private boolean showingGrid;
	
	private BufferedImage myImage;
	
	public Screen() {
		
		numGridColumns = 100;
		numGridRows = 100;
		mouseState = 0;
		currentColorSlider = 10;
		colorPickerX = 0;
		colorPickerY = 0;
		//currentColor = Color.getHSBColor((float)(currentColorSlider / 360.0),(float)(colorPickerX / 360.0), (float)(colorPickerY / 65.0));
		currentColor = new Color(0,0,0);
		secondaryColor = new Color(255,255,255);
		showingGrid = true;
		
		myImage = new BufferedImage(numGridColumns,numGridRows,BufferedImage.TYPE_INT_RGB);
		
		pixelGrid = new Square[numGridRows][numGridColumns];
		for (int i = 0; i < pixelGrid.length; i++) {
			for (int j = 0; j < pixelGrid[i].length; j++) {
				pixelGrid[i][j] = new Square(i*Square.getSize()+100,j*Square.getSize()+30);
			}
		}
		
		lineToolStartX = 0;
		lineToolStartY = 0;
		lineToolEndX = 0;
		lineToolEndY = 0;
		
		numSideButtons = 0;
		
		addMouseListener(this);
		addKeyListener(this);
		addMouseMotionListener(this);
		setFocusable(true);
		
	}
	
	@Override
	public Dimension getPreferredSize() {
		return new Dimension(800,600);
	}
	
	@Override
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		
		for (Square[] i : pixelGrid) {
			for (Square pixel : i) {
				pixel.drawMe(g,showingGrid);
			}
		}
		g.setColor(Color.black);
		g.drawLine(101,30+Square.getSize()*pixelGrid.length,100+Square.getSize()*pixelGrid[0].length,30+Square.getSize()*pixelGrid.length);
		g.drawLine(100+Square.getSize()*pixelGrid[0].length,31,100+Square.getSize()*pixelGrid[0].length,30+Square.getSize()*pixelGrid.length);
		
	/*	//color picker
		for (int i = 0; i < numColors / 3; i++) {
			for (int j = 0; j < 3; j++) {
				g.setColor(new Color((int)(510 / (1+Math.pow(2,Math.pow(i*3+j-10,2)/30))),(int)(510 / (1+Math.pow(2,Math.pow(i*3+j-20,2)/30))),(int)(510 / (1+Math.pow(2,Math.pow(i*3+j-30,2)/30)))));
				g.fillRect(j*25+20,i*25+30,20,20);
			}
		}*/
		
		g.setColor(Color.black);
		g.drawString("Current Color:",20,20);
		g.setColor(currentColor);
		g.fillRect(120,5,15,15);
		
		g.setColor(Color.black);
		g.drawRect(150,5,160,20);
		g.drawString("Clear (delete)",160,20);
		
		//erase
		drawToolbarButtons(g,0,1,"Erase (E)",5);
		
		//fill
		drawToolbarButtons(g,1,2,"Fill (F)",0);
		
		//pick
		drawToolbarButtons(g,2,3,"Pick (CTRL)",15);
		
		//draw Rectangle
		drawToolbarButtons(g,3,4,"Rectangle (R)",20);
		
		
		g.setColor(Color.black);
		g.drawRect(680,100,110,25);
		g.drawString("Export Map",690,120);
		
		g.setColor(Color.black);
		g.drawRect(680,130,110,25);
		g.drawString("Save",690,150);
		
		g.setColor(Color.black);
		g.drawRect(680,160,110,25);
		g.drawString("Load Save",690,180);
		
		g.setColor(Color.black);
		g.drawRect(680,195,110,25);
		g.drawString("Show Grid",690,215);
		
		g.setColor(Color.black);
		g.drawRect(675,95,125,95);
		g.drawString("(X) to Swap", 5,510);
		
		g.setColor(Color.gray);
		g.fillRect(5,515,90,80);
		g.setColor(secondaryColor);
		g.fillRect(35,540,50,50);
		g.setColor(Color.black);
		g.drawRect(35,540,50,50);
		g.setColor(currentColor);
		g.fillRect(15,520,50,50);
		g.setColor(Color.black);
		g.drawRect(15,520,50,50);
		g.drawRect(5,515,90,80);
		
		g.setColor(new Color(0,255,0));
		g.fillRect(100,500,25,25);
		
		g.setColor(new Color(255,255,0));
		g.fillRect(130,500,25,25);
		
		g.setColor(new Color(128, 72, 0));
		g.fillRect(160,500,25,25);
		
		g.setColor(new Color(0, 72, 255));
		g.fillRect(100,530,25,25);
		
		g.setColor(new Color(255,0,0));
		g.fillRect(130,530,25,25);
		
		g.setColor(new Color(72, 128, 0));
		g.fillRect(160,530,25,25);
		
		g.setColor(new Color(128, 128, 128));
		g.fillRect(190,530,25,25);
		
		g.setColor(new Color(0,0,0));
		g.fillRect(190,500,25,25);
		
	}
	
	private void drawToolbarButtons(Graphics g, int position, int mode, String message, int textOffset) {
		g.setColor(Color.black);
		g.drawRect(5,30+position*35,90, 30);
		if (mouseState == mode) {
			g.setColor(Color.gray);
		}
		else {
			g.setColor(Color.white);
		}
		g.fillRect(7,32+position*35,86, 26);
		if (mouseState == mode) {
			g.setColor(Color.white);
		}
		else {
			g.setColor(Color.black);
		}
		g.drawString(message,30-textOffset,50+position*35);
		
		numSideButtons = position;
	}
	
	public void mousePressed(MouseEvent e) {
		if (e.getX() > 100 && e.getY() > 500) {
			if (e.getX() > 100 && e.getX() < 125 && e.getY() > 500 && e.getY() < 525) {
				currentColor = new Color(0,255,0);
			}
			else if (e.getX() > 130 && e.getX() < 155 && e.getY() > 500 && e.getY() < 525) {
				currentColor = new Color(255,255,0);
			}
			else if (e.getX() > 160 && e.getX() < 185 && e.getY() > 500 && e.getY() < 525) {
				currentColor = new Color(128, 72, 0);
			}
			else if (e.getX() > 190 && e.getX() < 215 && e.getY() > 500 && e.getY() < 525) {
				currentColor = new Color(0,0,0);
			}
			else if (e.getX() > 100 && e.getX() < 125 && e.getY() > 530 && e.getY() < 555) {
				currentColor = new Color(0, 72, 255);
			}
			else if (e.getX() > 130 && e.getX() < 155 && e.getY() > 530 && e.getY() < 555) {
				currentColor = new Color(255,0,0);
			}
			else if (e.getX() > 160 && e.getX() < 185 && e.getY() > 530 && e.getY() < 555) {
				currentColor = new Color(72, 128, 0);
			}
			else if (e.getX() > 190 && e.getX() < 215 && e.getY() > 530 && e.getY() < 555) {
				currentColor = new Color(128, 128, 128);
			}
		}
		
		if (e.getX() > 680 && e.getX() < 790 && e.getY() > 100 && e.getY() < 125) {
			printMap();
		}
		
		if (e.getX() > 680 && e.getX() < 790 && e.getY() > 130 && e.getY() < 155) {
			saveForLater();
		}
		
		if (e.getX() > 680 && e.getX() < 790 && e.getY() > 160 && e.getY() < 185) {
			loadSave();
		}
		
		if (e.getX() > 680 && e.getX() < 790 && e.getY() > 195 && e.getY() < 220) {
			showingGrid = !showingGrid;
		}
		
		//set color for pixel
		if (e.getX() > 100 && e.getX() < (numGridColumns) * Square.getSize() + 100 && e.getY() > 30 && e.getY() < (numGridRows) * Square.getSize() + 30) {
			if (mouseState == 1) {
				pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].setColor(255,255,255);
			}
			else if (mouseState == 2) {
				if (!currentColor.equals(pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].getColor())) {
//					System.out.println((int)(510 / (1+Math.pow(2,Math.pow(currentColor-10,2)/30))) + " " + (int)(510 / (1+Math.pow(2,Math.pow(currentColor-20,2)/30))) + " " + (int)(510 / (1+Math.pow(2,Math.pow(currentColor-30,2)/30))));
//					System.out.println(pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].getColor()[0] + " " + pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].getColor()[1] + " " + pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].getColor()[2]);
					fillArea((e.getX()-100)/Square.getSize(),(e.getY()-30)/Square.getSize(),currentColor,pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].getColor(),0);
				}
			}
			else if (mouseState == 3) {
				currentColor = pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].getColor();
				currentColorSlider = (int)(currentColor.RGBtoHSB(currentColor.getRed(),currentColor.getGreen(),currentColor.getBlue(),null)[0]*360);
				colorPickerX = (int)(Color.RGBtoHSB(currentColor.getRed(),currentColor.getGreen(),currentColor.getBlue(),null)[1]*360);
				colorPickerY = (int)(Color.RGBtoHSB(currentColor.getRed(),currentColor.getGreen(),currentColor.getBlue(),null)[2]*65);
				mouseState = 0;
			}
			else if (mouseState == 4) {
				rectToolStartX = (e.getX()-100)/Square.getSize();
				rectToolStartY = (e.getY()-30)/Square.getSize();
			}
			else {
				pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].setColor(currentColor);
			}
		}
		
		//clear
		if (e.getX() > 150 && e.getX() < 310 && e.getY() > 5 && e.getY() < 25) {
			for (Square[] s : pixelGrid) {
				for (Square pixel : s) {
					pixel.setColor(255,255,255);
				}
			}
		}
		
		//side buttons
		for (int i = 0; i <= numSideButtons; i++) {
			if (e.getX() > 5 && e.getX() < 95 && e.getY() > 30 + i*35 && e.getY() < 65 + i*35) {
				if (mouseState == i + 1) {
					mouseState = 0;
				}
				else {
					mouseState = i+1;
				}
			}
		}
		
		repaint();
	}
	
	public void mouseReleased(MouseEvent e) {
		if (e.getX() > 100 && e.getX() < (numGridColumns) * Square.getSize() + 100 && e.getY() > 30 && e.getY() < (numGridRows) * Square.getSize() + 30) {
			if (mouseState == 4) {
				finalizeTemp();
			}
		}
		repaint();
	}

    public void mouseEntered(MouseEvent e) {}

    public void mouseExited(MouseEvent e) {}

    public void mouseClicked(MouseEvent e) {}
    
    public void mouseMoved(MouseEvent e) {}

    public void mouseDragged(MouseEvent e) {
		if (e.getX() > 680 && e.getX() < 790 && e.getY() > 100 && e.getY() < 125) {
			printMap();
		}
		
		if (e.getX() > 680 && e.getX() < 790 && e.getY() > 130 && e.getY() < 155) {
			saveForLater();
		}
		
		if (e.getX() > 680 && e.getX() < 790 && e.getY() > 160 && e.getY() < 185) {
			loadSave();
		}
    
    	if (e.getX() > 100 && e.getX() < (numGridColumns) * Square.getSize() + 100 && e.getY() > 30 && e.getY() < (numGridRows) * Square.getSize() + 30) {
			if (mouseState == 1) {
				pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].setColor(255,255,255);
			}
			else if (mouseState == 2) {
				if (!currentColor.equals(pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].getColor())) {
					fillArea((e.getX()-100)/Square.getSize(),(e.getY()-30)/Square.getSize(),currentColor,pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].getColor(),0);
				}
			}
			else if (mouseState == 4) {
				traceRect((e.getX()-100)/Square.getSize(),(e.getY()-30)/Square.getSize());
			}
			else {
				pixelGrid[(e.getX()-100)/Square.getSize()][(e.getY()-30)/Square.getSize()].setColor(currentColor);
			}
		}
		repaint();
    }
    
    private void traceRect(int x, int y) {
		clearTemp();
		
    	for (int i = Math.min(rectToolStartX,x); i <= Math.max(rectToolStartX,x); i++) {
    		pixelGrid[i][rectToolStartY].setTemp(currentColor);
    		pixelGrid[i][rectToolStartY].showTemp();
    		pixelGrid[i][y].setTemp(currentColor);
    		pixelGrid[i][y].showTemp();
    	}
    	
    	for (int i = Math.min(rectToolStartY,y); i <= Math.max(rectToolStartY,y); i++) {
    		pixelGrid[rectToolStartX][i].setTemp(currentColor);
    		pixelGrid[rectToolStartX][i].showTemp();
    		pixelGrid[x][i].setTemp(currentColor);
    		pixelGrid[x][i].showTemp();
    	}
    }
    
    private void finalizeTemp() {
    	for (int i = 0; i < pixelGrid.length; i++) {
    		for (int j = 0; j < pixelGrid[i].length; j++) {
    			pixelGrid[i][j].finish();
    		}
    	}
    }
    
    private void clearTemp() {
    	for (int i = 0; i < pixelGrid.length; i++) {
    		for (int j = 0; j < pixelGrid[i].length; j++) {
    			pixelGrid[i][j].hideTemp();
    		}
    	}
    }
    
    private void fillArea(int x, int y, Color replacingColor, Color baseColor, int iterations) {
    	if (iterations < numGridRows * numGridColumns) {
    		pixelGrid[x][y].setColor(replacingColor);
			if (x+1 < pixelGrid[0].length && baseColor.equals(pixelGrid[x+1][y].getColor())) {
				fillArea(x+1,y,replacingColor,baseColor,iterations+1);
			}
			if (x-1 >= 0 && baseColor.equals(pixelGrid[x-1][y].getColor())) {
				fillArea(x-1,y,replacingColor,baseColor,iterations+1);
			}
			if (y+1 < pixelGrid.length && baseColor.equals(pixelGrid[x][y+1].getColor())) {
				fillArea(x,y+1,replacingColor,baseColor,iterations+1);
			}
			if (y - 1 >= 0 && baseColor.equals(pixelGrid[x][y-1].getColor())) {
				fillArea(x,y-1,replacingColor,baseColor,iterations+1);
			}
    	}
    }
	
	public void keyPressed(KeyEvent e) {
		//System.out.println("type:     "+(int)e.getKeyCode());
		
		if (e.getKeyCode() == 8) { //clear
			for (Square[] s : pixelGrid) {
				for (Square pixel : s) {
					pixel.setColor(255,255,255);
				}
			}
		}
		else if (e.getKeyCode() == 69) { //erase
			if (mouseState == 1) {
				mouseState = 0;
			}
			else {
				mouseState = 1;
			}
		}
		else if (e.getKeyCode() == 70) { //fill
			if (mouseState == 2) {
				mouseState = 0;
			}
			else {
				mouseState = 2;
			}
		}
		else if (e.getKeyCode() == 17) { //picker
			if (mouseState == 3) {
				mouseState = 0;
			}
			else {
				mouseState = 3;
			}
		}
		else if (e.getKeyCode() == 82) {//rectangle
			if (mouseState == 4) {
				mouseState = 0;
			}
			else {
				mouseState = 4;
			}
		}
		else if (e.getKeyCode() == 88) {// swap primary/secondary colors
			int temp = currentColor.getRGB();
			currentColor = new Color(secondaryColor.getRGB());
			secondaryColor = new Color(temp);
			currentColorSlider = (int)(currentColor.RGBtoHSB(currentColor.getRed(),currentColor.getGreen(),currentColor.getBlue(),null)[0]*360);
			colorPickerX = (int)(Color.RGBtoHSB(currentColor.getRed(),currentColor.getGreen(),currentColor.getBlue(),null)[1]*360);
			colorPickerY = (int)(Color.RGBtoHSB(currentColor.getRed(),currentColor.getGreen(),currentColor.getBlue(),null)[2]*65);
		}
		else if (e.getKeyCode() == 80) {
		}
		
		repaint();
    }
    
    public void keyReleased(KeyEvent key) {}
    
    public void keyTyped(KeyEvent e) {}
    
    public void printMap() {
    	try {
            FileWriter writer = new FileWriter(new File("MapExportFile.txt"));
            
            for (int i = 0; i < pixelGrid.length; i++) {
				for (int j = 0; j < pixelGrid[i].length; j++) {
					int value = 0;
					if (pixelGrid[j][i].getColor().equals(new Color(0,255,0))) {
						value = 1;
					}
					else if (pixelGrid[j][i].getColor().equals(new Color(255,255,0))) {
						value = 2;
					}
					else if (pixelGrid[j][i].getColor().equals(new Color(128, 72, 0))) {
						value = 3;
					}
					else if (pixelGrid[j][i].getColor().equals(new Color(0, 72, 255))) {
						value = 4;
					}
					else if (pixelGrid[j][i].getColor().equals(new Color(255, 0, 0))) {
						value = 5;
					}
					else if (pixelGrid[j][i].getColor().equals(new Color(72, 128, 0))) {
						value = 6;
					}
					else if (pixelGrid[j][i].getColor().equals(new Color(128, 128, 128))) {
						value = 7;
					}
					else if (pixelGrid[j][i].getColor().equals(new Color(0, 0, 0))) {
						value = 8;
					}
					writer.write(value + " ");
					if (j == pixelGrid[j].length-1) {
						writer.write("\n");
					}
				}
			}
            
            writer.flush();
            writer.close(); //Make sure to close when done reading
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void saveForLater() {
    	ArrayList<Integer> al = new ArrayList<Integer>();
    	
    	for (int i = 0; i < pixelGrid.length; i++) {
    		for (int j = 0; j < pixelGrid[i].length; j++) {
    			al.add(pixelGrid[i][j].getColor().getRGB());
    		}
    	}
    	
    	try {
    		FileOutputStream fos= new FileOutputStream("saveFile");
			ObjectOutputStream oos= new ObjectOutputStream(fos);
			oos.writeObject(al);
			oos.close();
			fos.close();
    	}
    	catch(Exception e){
            System.out.println("Error: " + e);
        }
    }
    
    private void loadSave() {
    	ArrayList<Integer> al = new ArrayList<Integer>();
        try
        {
            FileInputStream fis = new FileInputStream("saveFile");
            ObjectInputStream ois = new ObjectInputStream(fis);
            al = (ArrayList<Integer>) ois.readObject();
            ois.close();
            fis.close();
        } catch(Exception e){
            System.out.println("Error: " + e);
        }
        
        for (int i = 0; i < pixelGrid.length; i++) {
        	for (int j = 0; j < pixelGrid[i].length; j++) {
        		pixelGrid[i][j].setColor(new Color(al.get(i*pixelGrid[i].length+j)));
        	}
        }
    }
}