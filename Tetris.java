import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.*;
import java.io.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class Tetris{
  static Timer delayTimer;
  static boolean gameOver=false;//set false
  static boolean FunctionExe = false;
  static byte rotate=0;//0, 1, 2, 3
  static byte tetris[][]=new byte[25][20];
  static byte backtetris[][] = new byte[25][20];//backup of block[][]
  static int Highscore=0;static int Score;
  static byte block[][] = new byte[4][2];//stores coordinates of 4 blocks which are coming down
  static byte backblock[][] = new byte[4][2];//backup of block[][]
  static byte preview[][]=new byte[4][4];
  static byte RandomNum= (byte)(1+Math.random()*5), RandomNumFF;
  static byte leftright=(byte)(0.5+Math.random()), leftrightFF;
  static String message="";//find "changetrue false" for game over
  public static void main(String args[])throws IOException{
    //Display(0);//start
    //ReaderWriter(0);//Read
    Display(1);//Displaying initial screen for time(), then waiting for response
    preview();
    Display(1);
    SwingUtilities.invokeLater(() -> KeyFind());
    
  }
  public static void ReaderWriter(int request)throws IOException{
    if(request==0){//read
      FileReader fl = new FileReader("Batak32.txt");
      BufferedReader bR = new BufferedReader(fl);
      String text="";
      while((text=bR.readLine())!=null){
        if(text.equals("Tetris")){
          Highscore=Integer.parseInt(bR.readLine());
          break;
        }
      }
      fl.close();
    }else{
      String filePath = "Batak32.txt";
      try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
          StringBuilder content = new StringBuilder();
          String line;
          while ((line = reader.readLine()) != null) {
              content.append(line).append("\n");

              if (line.toLowerCase().contains("Tetris")) {
                  // Update the next line with the new high score
                  content.append(Highscore).append("\n");
              }
          }
          // Write the updated content back to the file
          try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
              writer.write(content.toString());
          }

      } catch (IOException e) {
          e.printStackTrace();
      }
    }
  }
  public static void Display(int request){    
    FunctionExe=true;
    if(request==0){
      byte Tmp[][]=new byte[25][20];
      System. out.print("\033c");
      System.out.flush();
      for(int i=0; i<25; i++){
        for(int j=0; j<20; j++)
            Tmp[i][j]=(byte)(Math.random()*6.0);
         }
      System.out.print("\n\n \t\t\t\t\t\t\t ████████╗███████╗████████╗██████╗ ██╗███████╗"+
      		       "\n \t\t\t\t\t\t\t╚══██╔══╝██╔════╝╚══██╔══╝██╔══██╗██║██╔════╝"+
      		       "\n \t\t\t\t\t\t\t   ██║   █████╗     ██║   ██████╔╝██║███████╗"+
      		       "\n \t\t\t\t\t\t\t   ██║   ██╔══╝     ██║   ██╔══██╗██║╚════██║"+
      		       "\n \t\t\t\t\t\t\t   ██║   ███████╗   ██║   ██║  ██║██║███████║"+
      		       "\n \t\t\t\t\t\t\t   ╚═╝   ╚══════╝   ╚═╝   ╚═╝  ╚═╝╚═╝╚════╝"+
      		       "\n \t\t\t\t\t\t\tV0.30\t\t\t\t\tBy Batak.32 \n");
      for(int i=0; i<26; i++){
        if(i==0)
          System.out.print("\n\t\t\t\t╔════════════════════════════════════════╗");
        else if(i!=0 && i!=25){
          System.out.print("\n\t\t\t\t║"); 
          int j=0;
          for(j=0; j<20 && i!=0 && i!=25; j++){
            if(Tmp[i][j]==0)//nothing
              System.out.print("\u001B[40m"+"  ");//black
            else if(Tmp[i][j]==1)//line
              System.out.print("\u001B[41m"+"  ");//red
            else if(Tmp[i][j]==2)//Tblock
              System.out.print("\u001B[44m"+"  ");//blue
            else if(Tmp[i][j]==3)//square
              System.out.print("\u001B[45m"+"  ");//purple
            else if(Tmp[i][j]==4)//Lblock
              System.out.print("\u001B[42m"+"  ");//green
            else if(Tmp[i][j]==5)//Zblock
              System.out.print("\u001B[46m"+"  ");//Cyan
            System.out.print("\u001B[0m");//default
            if(j==19)
              System.out.print("║");
            try {Thread.sleep(5);} catch (InterruptedException e) {e.printStackTrace();}
          }
          if(i==5)System.out.print("    𝐆 𝐄 𝐓  𝐑 𝐄 𝐀 𝐃 𝐘 ");//𝐀 𝐁 𝐂 𝐃 𝐄 𝐅 𝐆 𝐇 𝐈 𝐉 𝐊 𝐋 𝐌 𝐍 𝐎 𝐏 𝐐 𝐑 𝐒 𝐓 𝐔 𝐕 𝐖 𝐗 𝐘 𝐙
          if(i==20){printhelp(-1);}
        } 
        else
          System.out.print("\n\t\t\t\t╚════════════════════════════════════════╝");
          }
        try {Thread.sleep(100);} catch (InterruptedException e) {e.printStackTrace();}
        System.out.print("\033c");
        System.out.flush();
        
      for(int ke=24*20; ke>=0; ke=ke-3){
        System.out.print("\033c");
        System.out.flush();
        System.out.print("\n\n \t\t\t\t\t\t\t ████████╗███████╗████████╗██████╗ ██╗███████╗"+
        		 "\n \t\t\t\t\t\t\t╚══██╔══╝██╔════╝╚══██╔══╝██╔══██╗██║██╔════╝"+
        		 "\n \t\t\t\t\t\t\t   ██║   █████╗     ██║   ██████╔╝██║███████╗"+
        		 "\n \t\t\t\t\t\t\t   ██║   ██╔══╝     ██║   ██╔══██╗██║╚════██║"+
        		 "\n \t\t\t\t\t\t\t   ██║   ███████╗   ██║   ██║  ██║██║███████║"+
        		 "\n \t\t\t\t\t\t\t   ╚═╝   ╚══════╝   ╚═╝   ╚═╝  ╚═╝╚═╝╚════╝"+
        		 "\n \t\t\t\t\t\t\tV0.30\t\t\t\t\tBy Batak.32 \n");
        int kf=0;
        for(int i=0; i<26 ; i++){
          if(i==0)
            System.out.print("\n\t\t\t\t╔════════════════════════════════════════╗");
          else if(i!=0 && i!=25){
            System.out.print("\n\t\t\t\t║");
            int j=0;
            for(j=0; j<20 && i!=0 && i!=25 &&kf<ke; j++){
            if(Tmp[i][j]==0)//nothing
              System.out.print("\u001B[40m"+"  ");//black
            else if(Tmp[i][j]==1)//line
              System.out.print("\u001B[41m"+"  ");//red
            else if(Tmp[i][j]==2)//Tblock
              System.out.print("\u001B[44m"+"  ");//blue
            else if(Tmp[i][j]==3)//square
              System.out.print("\u001B[45m"+"  ");//purple
            else if(Tmp[i][j]==4)//Lblock
              System.out.print("\u001B[42m"+"  ");//green
            else if(Tmp[i][j]==5)//Zblock
              System.out.print("\u001B[46m"+"  ");//Cyan
            System.out.print("\u001B[0m");//default
            if(j==19)
              System.out.print("║");
             kf++;
            }
            if(j<19){
              while(j<19){
                System.out.print("  ");
                j++;
              }
          System.out.print("  ║");
            }
            if(i==5)System.out.print("    𝐆 𝐄 𝐓  𝐑 𝐄 𝐀 𝐃 𝐘 ");
            if(i==10)System.out.print("    𝐒 𝐓 𝐀 𝐑 𝐓 𝐈 𝐍 𝐆  𝐒 𝐎 𝐎 𝐍");
            if(i==20)System.out.print(" Caution: do not close java window otherwise program will shut down");
          }else
            System.out.print("\n\t\t\t\t╚════════════════════════════════════════╝");
        }try {Thread.sleep(65);} catch (InterruptedException e) {e.printStackTrace();}
        }
      } 
    else if(request==1){
      System.out.print("\033c");
        System.out.flush();
      System.out.print("\n\n \t\t\t\t\t\t\t ████████╗███████╗████████╗██████╗ ██╗███████╗"+
      			"\n \t\t\t\t\t\t\t╚══██╔══╝██╔════╝╚══██╔══╝██╔══██╗██║██╔════╝"+
      			"\n \t\t\t\t\t\t\t   ██║   █████╗     ██║   ██████╔╝██║███████╗"+
      			"\n \t\t\t\t\t\t\t   ██║   ██╔══╝     ██║   ██╔══██╗██║╚════██║"+
      			"\n \t\t\t\t\t\t\t   ██║   ███████╗   ██║   ██║  ██║██║███████║"+
      			"\n \t\t\t\t\t\t\t   ╚═╝   ╚══════╝   ╚═╝   ╚═╝  ╚═╝╚═╝╚════╝"+
      			"\n \t\t\t\t\t\t\tV0.30\t\t\t\t\tBy Batak.32 \n");
      for(int i=0; i<26; i++){
        if(i==0)
          System.out.print("\n\t\t\t\t╔════════════════════════════════════════╗╕");
        else if(i!=0 && i!=25){
          System.out.print("\n\t\t\t\t║");         
          int j=0;
          for(j=0; j<20; j++){
            if(tetris[i][j]==0)//nothing
              System.out.print("\u001B[40m"+"  ");//black
            else if(tetris[i][j]==1)//line
              System.out.print("\u001B[41m"+"  ");//red
            else if(tetris[i][j]==2)//Tblock
              System.out.print("\u001B[44m"+"  ");//blue
            else if(tetris[i][j]==3)//square
              System.out.print("\u001B[45m"+"  ");//purple
            else if(tetris[i][j]==4)//Lblock
              System.out.print("\u001B[42m"+"  ");//green
            else if(tetris[i][j]==5)//Zblock
              System.out.print("\u001B[46m"+"  ");//Cyan
            else if(tetris[i][j]==-1)//WHITE
              System.out.print("\u001B[47m"+"  ");
            System.out.print("\u001B[0m");//default 
          }
          System.out.print("║│");
          if(i==2)System.out.print("    ╒══════════════════════════════╕╕");
          else if(i==3)System.out.print("    │                              ││");
          else if(i==4)System.out.print("    │      𝐇 𝐈 𝐆 𝐇 𝐒 𝐂 𝐎 𝐑 𝐄       ││");
          else if(i==5)System.out.print("    │                              ││");
          else if(i==6)System.out.print("    │\u001B[31m      "+printhelp(Highscore)+"\u001B[0m    ││");
          else if(i==7)System.out.print("    ╞══════════════════════════════╡│");
          else if(i==8)System.out.print("    │                              ││");
          else if(i==9)System.out.print("    │          𝐒 𝐂 𝐎 𝐑 𝐄           ││");
          else if(i==10)System.out.print("    │                              ││");
          else if(i==11)System.out.print("    │\u001B[31m      "+printhelp(Score)+"\u001B[0m    ││");
          else if(i==12)System.out.print("    ╞══════════════════════════════╡╡");
          else if(i==13)System.out.print("    │                              ││");
          else if(i==14)System.out.print("    │      𝗡 𝗘 𝗫 𝗧  𝗕 𝗟 𝗢 𝗖 𝗞      ││");
          else if(i==15)System.out.print("    │                              ││");
          else if(i==16)System.out.print("    │                              ││");
          else if(i==17)System.out.print("    │           "+previewhelp(0, 0)+previewhelp(0, 1)+previewhelp(0, 2)+previewhelp(0, 3)+"           ││");
          else if(i==18)System.out.print("    │           "+previewhelp(1, 0)+previewhelp(1, 1)+previewhelp(1, 2)+previewhelp(1, 3)+"           ││");
          else if(i==19)System.out.print("    │           "+previewhelp(2, 0)+previewhelp(2, 1)+previewhelp(2, 2)+previewhelp(2, 3)+"           ││");
          else if(i==20)System.out.print("    │           "+previewhelp(3, 0)+previewhelp(3, 1)+previewhelp(3, 2)+previewhelp(3, 3)+"           ││");
          else if(i==21)System.out.print("    │                              ││");
          else if(i==22)System.out.print("    │                              ││");
          else if(i==23)System.out.print("    │                              ││");
          else if(i==24)System.out.print("    │                              ││");
      } 
      else
      System.out.print("\n\t\t\t\t╚════════════════════════════════════════╝╛    ╘══════════════════════════════╧╛\n");
    }
    }
    else if(request==2){
      Display(1);
      try {Thread.sleep(500);} catch (InterruptedException e) {e.printStackTrace();}
      System.out.println(
             " ░▒▓██████▓▒░ ░▒▓██████▓▒░░▒▓██████████████▓▒░░▒▓████████▓▒░"+
      			 "\n░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░       "+
      			 "\n░▒▓█▓▒░      ░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░       "+
      			 "\n░▒▓█▓▒▒▓███▓▒░▒▓████████▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓██████▓▒░  "+
      			 "\n░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░       "+
      			 "\n░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░       "+
      			 "\n ░▒▓██████▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓████████▓▒░");
      try {Thread.sleep(500);} catch (InterruptedException e) {e.printStackTrace();}
      Display(1);
      
      System.out.println(
      " ░▒▓██████▓▒░ ░▒▓██████▓▒░░▒▓██████████████▓▒░░▒▓████████▓▒░       ░▒▓██████▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓████████▓▒░▒▓███████▓▒░  "+
      "\n░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░             ░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░      ░▒▓█▓▒░░▒▓█▓▒░ "+
      "\n░▒▓█▓▒░      ░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░             ░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒▒▓█▓▒░░▒▓█▓▒░      ░▒▓█▓▒░░▒▓█▓▒░ "+
      "\n░▒▓█▓▒▒▓███▓▒░▒▓████████▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓██████▓▒░        ░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒▒▓█▓▒░░▒▓██████▓▒░ ░▒▓███████▓▒░  "+
      "\n░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░             ░▒▓█▓▒░░▒▓█▓▒░ ░▒▓█▓▓█▓▒░ ░▒▓█▓▒░      ░▒▓█▓▒░░▒▓█▓▒░ "+
      "\n░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░             ░▒▓█▓▒░░▒▓█▓▒░ ░▒▓█▓▓█▓▒░ ░▒▓█▓▒░      ░▒▓█▓▒░░▒▓█▓▒░ "+
      "\n ░▒▓██████▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓█▓▒░░▒▓█▓▒░░▒▓█▓▒░▒▓████████▓▒░       ░▒▓██████▓▒░   ░▒▓██▓▒░  ░▒▓████████▓▒░▒▓█▓▒░░▒▓█▓▒░ ");
      try {Thread.sleep(500);} catch (InterruptedException e) {e.printStackTrace();}
    }
    FunctionExe = false;
  }
  public static String printhelp(int request){//for printing in 7segment display
      if(request>-1){
      String r=""+request;
      while(r.length()<10)
      r="0"+r;//converts to 0000023 method
      String s="";
      for(int i=0; i<r.length(); i++){
        char c= r.charAt(i);
             if(c=='0')s=s+"🯰";
        else if(c=='1')s=s+"🯱";
        else if(c=='2')s=s+"🯲";
        else if(c=='3')s=s+"🯳";
        else if(c=='4')s=s+"🯴";
        else if(c=='5')s=s+"🯵";
        else if(c=='6')s=s+"🯶";
        else if(c=='7')s=s+"🯷";
        else if(c=='8')s=s+"🯸";
        else if(c=='9')s=s+"🯹";
        s=s+" ";
      }
      return s;
      }else if(request==-1){
        String warning="  Caution: do not close java window otherwise program will shut down";
        for(int i=0; i<warning.length(); i++){
        System.out.print(warning.charAt(i));
        try {Thread.sleep(10);} catch (InterruptedException e) {e.printStackTrace();}
      }
       
      return "";
      }
      else
      return "";
      
      }  
    public static void KeyFind(){
        JFrame frame = new JFrame();
	  frame.setVisible(true);
  	frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
  	frame.setSize(100, 100);
  	frame.setFocusable(true);
        frame.addKeyListener ( new KeyListener() {
	  @Override
		public void keyTyped(KeyEvent e) {
			
		}
		@Override
		public void keyPressed(KeyEvent e) {
			int keyCode = e.getKeyCode();
			switch (keyCode) {
			case KeyEvent.VK_UP:
				up();
				break;
			case KeyEvent.VK_DOWN:
          			down();
          			FunctionExe=false;      
				break;
			case KeyEvent.VK_RIGHT:
				right();
				break;
			case KeyEvent.VK_LEFT:
				left();
				break;
			default:  
        	}
		}
		@Override
		public void keyReleased(KeyEvent e) {
		}
        });
        
        int delayMilliseconds = 300; // 1 seconds
        delayTimer = new Timer();

        delayTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
              if (gameOver!=true && FunctionExe==false) {
                down();
            } else if(gameOver==true) {
                // Stop the timer when the game is over
                delayTimer.cancel();
                Display(2);Display(2);Display(2);Display(2);Display(2);
                frame.dispose();
            }
            }
        }, delayMilliseconds, delayMilliseconds);
  }
    private static void restartTimer() {
        // Cancel the current timer task and schedule a new one
        delayTimer.cancel();
        delayTimer = new Timer();
    }
    public static void preview(){
        if (RandomNum==1){//line horizontal
          block[0][0]=0; block[0][1]=8;//coordinates of 1st droping block
          block[1][0]=0; block[1][1]=9;
          block[2][0]=0; block[2][1]=10;
          block[3][0]=0; block[3][1]=11;
        }
        else if(RandomNum==2){//tblock upsidedoown
          block[0][0]=0; block[0][1]=8;//coordinates of 1st droping block
          block[1][0]=0; block[1][1]=9;
          block[2][0]=0; block[2][1]=10;
          block[3][0]=1; block[3][1]=9;
        }
        else if(RandomNum==3){//sqaure
          block[0][0]=0; block[0][1]=9;
          block[1][0]=0; block[1][1]=10;
          block[2][0]=1; block[2][1]=9;
          block[3][0]=1; block[3][1]=10;
        }
        else if(RandomNum==4){//Lblock
          if(leftright==0){//is left
            block[0][0]=0; block[0][1]=9;
            block[1][0]=1; block[1][1]=9;
            block[2][0]=2; block[2][1]=9;
            block[3][0]=2; block[3][1]=8;
          }
          else{//is right
            block[0][0]=0; block[0][1]=9;
            block[1][0]=1; block[1][1]=9;
            block[2][0]=2; block[2][1]=9;
            block[3][0]=2; block[3][1]=10;
          }
        }
        else if(RandomNum==5){//Zblock
          if(leftright==0){//is left
            block[0][0]=0; block[0][1]=8;
            block[1][0]=0; block[1][1]=9;
            block[2][0]=1; block[2][1]=9;
            block[3][0]=1; block[3][1]=10;
          }
          else{//is right
            block[0][0]=0; block[0][1]=10;
            block[1][0]=0; block[1][1]=9;
            block[2][0]=1; block[2][1]=9;
            block[3][0]=1; block[3][1]=8;
          }
          for(int j=0; j<20; j++){
            if(tetris[1][j]!=0||tetris[2][j]!=0)
            gameOver=true;
          }
        }
        for (int i = 0; i <4; i++) {
          int x = block[i][0]; // x coordinate
          int y = block[i][1]; // y coordinate
          tetris[x][y] = RandomNum;
        }
        for(int i=0; i<4; i++){
          for(int j=0; j<4; j++)
          preview[i][j]=0;
        }
      RandomNumFF =(byte)(1+Math.random()*5);//local
      leftrightFF=(byte)(0.5+Math.random());
      if(RandomNumFF==1){//line
        preview[2][0]=1;preview[2][1]=1;preview[2][2]=1;preview[2][3]=1;
      }else if(RandomNumFF==2){//Tblock
        preview[1][1]=2;preview[2][0]=2;preview[2][1]=2;preview[2][2]=2;
      }else if(RandomNumFF==3){//square
        preview[1][1]=3;preview[1][2]=3;preview[2][1]=3;preview[2][2]=3;
      }else if(RandomNumFF==4){
        if(leftrightFF==0){//left
        preview[1][2]=4;preview[2][2]=4;preview[3][1]=4;preview[3][2]=4;
        }else{
          preview[1][1]=4;preview[2][1]=4;preview[3][1]=4;preview[3][2]=4;
        }
      }else if(RandomNumFF==5){//zblock
        if(leftrightFF==0){//left
          preview[1][1]=5;preview[1][2]=5;preview[2][2]=5;preview[2][3]=5;
          }else{
            preview[1][1]=5;preview[1][2]=5;preview[2][1]=5;preview[2][0]=5;
          }
      }
      Score=Score+10;
      removeline();
      rotate=0;
    }
    public static String previewhelp(int i, int j){
      if(preview[i][j]==1)//red
      return "\u001B[41m  \u001B[0m";
      else if(preview[i][j]==2)//blue
      return "\u001B[44m  \u001B[0m";
      else if(preview[i][j]==3)//purple
      return "\u001B[45m  \u001B[0m";
      else if(preview[i][j]==4)//green
      return "\u001B[42m  \u001B[0m";
      else if(preview[i][j]==5)//cyan
      return "\u001B[46m  \u001B[0m";
      else
      return "  ";//black
    }
    public static void blocker(int i0, int j0, int i1, int j1, int i2, int j2, int i3, int j3){
      block[0][0]+=i0; block[0][1]+=j0;
      block[1][0]+=i1; block[1][1]+=j1;
      block[2][0]+=i2; block[2][1]+=j2;
      block[3][0]+=i3; block[3][1]+=j3;
    }
    public static void up(){
      backup(0);//backup statements    
      if(RandomNum==1){//line
        if(rotate%2==0){//horizontal to vertical
          try{
            uphelp(0);
            blocker(2, 2, 1, 1, 0, 0, -1, -1);
            uphelp(1);
          }catch(Exception e){
            backup(1);
            rotate--;
          }
        }
        else{//vertical to horizontal
          try{
            uphelp(0);
            blocker(-2, -2, -1, -1, 0, 0, 1, 1);
            uphelp(1);
          }catch(Exception e){
            rotate--;
            backup(1);
          }
        }
      }else if(RandomNum==2){//Tblock
        if(rotate%4==0){//down to right
          try{
            uphelp(0);
            blocker(1, 1, 0, 0, -1, -1, -1, 1);
            uphelp(1);
          }catch(Exception e){
            backup(1);
            rotate--;
          }
        }else if((rotate+3)%4==0){//right to up
          try{
            uphelp(0);
            blocker(-1, 1, 0, 0, 1, -1, -1, -1);
            uphelp(1);
          }catch(Exception e){
            backup(1);
            rotate--;
          }
        }else if((rotate+2)%4==0){//up to left
          try{
            uphelp(0);
            blocker(-1, -1, 0, 0, 1, 1, 1, -1);
            uphelp(1);
          }catch(Exception e){
            backup(1);
            rotate--;
          }
        }else if((rotate+1)%4==0){//letf to down
          try{
            uphelp(0);
            blocker(1, -1, 0, 0, -1, 1, 1, 1);
            uphelp(1);
          }catch(Exception e){
            backup(1);
            rotate--;
          }
        }
      }else if(RandomNum==3){//Square //nothing
      }else if(RandomNum==4){//Lblock
        if(leftright==0){//is left
          if(rotate%4==0){//left to down
            try{
              uphelp(0);
              blocker(1, -1, 0, 0, -1, 1, 0, 2);
              uphelp(1);
            }catch(Exception e){
              backup(1);
              rotate--;
            }
          }else if((rotate+3)%4==0){//down to right
            try{
              uphelp(0);
              blocker(1, 1, 0, 0, -1, -1, -2, 0);
              uphelp(1);
            }catch(Exception e){
              backup(1);
              rotate--;
            }
          }else if((rotate+2)%4==0){//right to up
            try{
              uphelp(0);
              blocker(-1, 1, 0, 0, 1, -1, 0, -2);
              uphelp(1);
            }catch(Exception e){
              backup(1);
              rotate--;
            }
          }else if((rotate+1)%4==0){//up to left
            try{
              uphelp(0);
              blocker(-1, -1, 0, 0, 1, 1, 2, 0);
              uphelp(1);
            }catch(Exception e){
              backup(1);
              rotate--;
            }
        }
      }else{
        if(rotate%4==0){//right to up
          try{
            uphelp(0);
            blocker(1, -1, 0, 0, -1, 1, -2, 0);
            uphelp(1);
          }catch(Exception e){
            backup(1);
            rotate--;
          }
        }else if((rotate+3)%4==0){//up to left
          try{
            uphelp(0);
            blocker(1, 1, 0, 0, -1, -1, 0, -2);
            uphelp(1);
          }catch(Exception e){
            backup(1);
            rotate--;
          }
        }else if((rotate+2)%4==0){//left to down
          try{
            uphelp(0);
            blocker(-1, 1, 0, 0, 1, -1, 2, 0);
            uphelp(1);
          }catch(Exception e){
            backup(1);
            rotate--;
          }
        }else if((rotate+1)%4==0){//down to right
          try{
            uphelp(0);
            blocker(-1, -1, 0, 0, 1, 1, 0, 2);
            uphelp(1);
          }catch(Exception e){
            backup(1);
            rotate--;
          }
      }
      }
      }else if(RandomNum==5){//Zblock
      if(leftright==0){//is left
        if(rotate%2==0){//left to down
          try{
            uphelp(0);
            blocker(2, 1, 0, 1, 0, 0, 0, 0);
            uphelp(1);
          }catch(Exception e){
            backup(1);
            rotate--;
          }
        }else{//down to left
          try{
            uphelp(0);
            blocker(-2, -1, 0, -1, 0, 0, 0, 0);
            uphelp(1);
          }catch(Exception e){
            backup(1);
            rotate--;
          }
      }
      }else{
      if(rotate%2==0){//right to up
        try{
          uphelp(0);
          blocker(2, -1, 0, -1, 0, 0, 0, 0);
          uphelp(1);
        }catch(Exception e){
          backup(1);
          rotate--;
        }
      }else{//up to right
        try{
          uphelp(0);
          blocker(-2, 1, 0, 1, 0, 0, 0, 0);
          uphelp(1);
        }catch(Exception e){
          backup(1);
          rotate--;
        }
      }
      }
      }
      Display(1);
    }
    public static void uphelp(int request){
      if(request==0){
        tetris[block[0][0]][block[0][1]]=0;
        tetris[block[1][0]][block[1][1]]=0;
        tetris[block[2][0]][block[2][1]]=0;
        tetris[block[3][0]][block[3][1]]=0;
      }else{
        rotate++;
      for (int i = 0; i <4; i++) {
        int x = block[i][0]; // x coordinate
        int y = block[i][1]; // y coordinate
        tetris[x][y] = RandomNum;
      }
    }
    }
    public static void backup(int request){
      if(request==0){
        for(int i=0; i<4; i++){
          for(int j=0; j<2; j++)
            backblock[i][j]=block[i][j];
      }
      for(int i=0; i<25; i++){
        for(int j=0; j<20; j++)
        backtetris[i][j]=tetris[i][j];
      }
     }
    else{
      for(int i=0; i<4; i++){
        for(int j=0; j<2; j++)
        block[i][j]=backblock[i][j];
      }
      for(int i=0; i<25; i++){
        for(int j=0; j<20; j++)
        tetris[i][j]=backtetris[i][j];
      }
    }

    }
    public static void down(){
      backup(0);
      if(touch()!=true){
        try{
          tetris[block[0][0]][block[0][1]]=0;
          tetris[block[1][0]][block[1][1]]=0;
          tetris[block[2][0]][block[2][1]]=0;
          tetris[block[3][0]][block[3][1]]=0;
          block[0][0]++;
          block[1][0]++;
          block[2][0]++;
          block[3][0]++;
          for (int i = 0; i <4; i++) {
            int x = block[i][0]; // x coordinate
            int y = block[i][1]; // y coordinate
           tetris[x][y] = RandomNum;
          }
        } catch (Exception e) {
          RandomNum=RandomNumFF;
          leftright=leftrightFF;
          preview(); 
        }
      }else{
        leftright=leftrightFF;
      RandomNum=RandomNumFF;
      preview(); 
     }
     FunctionExe=false;
     Display(1);
     FunctionExe=false;
      }
    public static boolean touch(){//true means touched, stop; false means not touched, continue;
      boolean b0=true, b1=true, b2=true, b3=true;
      try{
      if((tetris[block[0][0]+1][block[0][1]]==0||tetris[block[0][0]+1][block[0][1]]==RandomNum)&&
      	(tetris[block[1][0]+1][block[1][1]]==0||tetris[block[1][0]+1][block[1][1]]==RandomNum)&&
      	(tetris[block[2][0]+1][block[2][1]]==0||tetris[block[2][0]+1][block[2][1]]==RandomNum)&&
      	(tetris[block[3][0]+1][block[3][1]]==0||tetris[block[3][0]+1][block[3][1]]==RandomNum))
      {
        message=message+"true ";
        if((block[0][0]+1==block[1][0]&&block[0][1]==block[1][1])||(block[0][0]+1==block[2][0]&&
        block[0][1]==block[2][1])||(block[0][0]+1==block[3][0]&&block[0][1]==block[3][1]))
        {//do not consider
        }else {// do consider
          if(tetris[block[0][0]+1][block[0][1]]!=0){return true;}
          else{b0=false;}
        }
        if((block[1][0]+1==block[0][0]&&block[0][1]==block[1][1])||(block[1][0]+1==block[2][0]&&
        block[1][1]==block[2][1])||(block[1][0]+1==block[3][0]&&block[1][1]==block[3][1]))
        {}else {
          if(tetris[block[1][0]+1][block[1][1]]!=0){return true;}
          else{b1=false;}
        }
       if((block[2][0]+1==block[0][0]&&block[2][1]==block[0][1])||(block[2][0]+1==block[1][0]&&
       block[2][1]==block[1][1])||(block[2][0]+1==block[3][0]&&block[2][1]==block[3][1]))
       {}else {
        if(tetris[block[2][0]+1][block[2][1]]!=0){return true;}
        else{b2=false;}
       }
       if((block[3][0]+1==block[0][0]&&block[0][1]==block[3][1])||(block[3][0]+1==block[1][0]&&
       block[1][1]==block[3][1])||(block[3][0]+1==block[2][0]&&block[2][1]==block[3][1]))
       {}else {
        
        if(tetris[block[3][0]+1][block[3][1]]!=0){return true;}
        else{b3=false;}
       }
       if(b0==false||b1==false||b2==false||b3==false){
        return false;
       }
      }
      else{
      return true;
      }
      }catch(Exception e){
      return true;}
      return true;
    }
    public static void left(){
      if(EdgeDetection(0)!=true){
      try{
        tetris[block[0][0]][block[0][1]]=0;
        tetris[block[1][0]][block[1][1]]=0;
        tetris[block[2][0]][block[2][1]]=0;
        tetris[block[3][0]][block[3][1]]=0;
        block[0][1]--;
        block[1][1]--;
        block[2][1]--;
        block[3][1]--;
        for (int i = 0; i <4; i++) {
          int x = block[i][0]; // x coordinate
          int y = block[i][1]; // y coordinate
          tetris[x][y] = RandomNum;
        }
      } catch (Exception e) {}
      Display(1);
    }
  }
    public static void right(){
      if(EdgeDetection(1)!=true){
      try{
        tetris[block[0][0]][block[0][1]]=0;
        tetris[block[1][0]][block[1][1]]=0;
        tetris[block[2][0]][block[2][1]]=0;
        tetris[block[3][0]][block[3][1]]=0;
        block[0][1]++;
        block[1][1]++;
        block[2][1]++;
        block[3][1]++;
        for (int i = 0; i <4; i++) {
          int x = block[i][0]; // x coordinate
          int y = block[i][1]; // y coordinate
          tetris[x][y] = RandomNum;
        }
      } catch (Exception e) {}
      Display(1);
    }
    }
    public static boolean EdgeDetection(int request){
      if(request==0){//left
        boolean b0=true, b1=true, b2=true, b3=true;
        try{
        if((tetris[block[0][0]][block[0][1]-1]==0||tetris[block[0][0]][block[0][1]-1]==RandomNum)&&
        (tetris[block[1][0]][block[1][1]-1]==0||tetris[block[1][0]][block[1][1]-1]==RandomNum)&&
        (tetris[block[2][0]][block[2][1]-1]==0||tetris[block[2][0]][block[2][1]-1]==RandomNum)&&
        (tetris[block[3][0]][block[3][1]-1]==0||tetris[block[3][0]][block[3][1]-1]==RandomNum))
        {
          if((block[0][0]==block[1][0]&&block[0][1]-1==block[1][1])||(block[0][0]==block[2][0]&&
          block[0][1]-1==block[2][1])||(block[0][0]==block[3][0]&&block[0][1]-1==block[3][1])){
          }else {
            if(tetris[block[0][0]][block[0][1]-1]!=0){return true;}
            else{b0=false;}
          }
          if((block[1][0]==block[0][0]&&block[1][1]-1==block[0][1])||(block[1][0]==block[2][0]&&
          block[1][1]-1==block[2][1])||(block[1][0]==block[3][0]&&block[1][1]-1==block[3][1])){
          }else {
            if(tetris[block[1][0]][block[1][1]-1]!=0){return true;}
            else{b1=false;}
          }
         if((block[2][0]==block[1][0]&&block[2][1]-1==block[0][1])||(block[2][0]==block[1][0]&&
         block[2][1]-1==block[1][1])||(block[2][0]==block[3][0]&&block[2][1]-1==block[3][1])){
        }else {
          if(tetris[block[2][0]][block[2][1]-1]!=0){return true;}
          else{b2=false;}
         }
         if((block[3][0]==block[1][0]&&block[3][1]-1==block[0][1])||(block[1][0]==block[3][0]&&
         block[3][1]-1==block[1][1])||(block[2][0]==block[3][0]&&block[3][1]-1==block[2][1])){
        }else {
          if(tetris[block[3][0]][block[3][1]-1]!=0){return true;}
          else{b3=false;}
         }
         if(b0==false||b1==false||b2==false||b3==false){
          return false;
         }
        }
        else{
        return true;
      }
      }catch(Exception e){
      return true;}
        return true;
      }
      else{//right
        boolean b0=true, b1=true, b2=true, b3=true;
        try{
        if((tetris[block[0][0]][block[0][1]+1]==0||tetris[block[0][0]][block[0][1]+1]==RandomNum)&&
        (tetris[block[1][0]][block[1][1]+1]==0||tetris[block[1][0]][block[1][1]+1]==RandomNum)&&
        (tetris[block[2][0]][block[2][1]+1]==0||tetris[block[2][0]][block[2][1]+1]==RandomNum)&&
        (tetris[block[3][0]][block[3][1]+1]==0||tetris[block[3][0]][block[3][1]+1]==RandomNum))
        {
          if((block[0][0]==block[1][0]&&block[0][1]+1==block[1][1])||(block[0][0]==block[2][0]&&
          block[0][1]+1==block[2][1])||(block[0][0]==block[3][0]&&block[0][1]+1==block[3][1])){
        }else {
            if(tetris[block[0][0]][block[0][1]+1]!=0){return true;}
            else{b0=false;}
          }
          if((block[1][0]==block[0][0]&&block[1][1]+1==block[0][1])||(block[1][0]==block[2][0]&&
          block[1][1]+1==block[2][1])||(block[1][0]==block[3][0]&&block[1][1]+1==block[3][1])){
        }else {
            if(tetris[block[1][0]][block[1][1]+1]!=0){return true;}
            else{b1=false;}
          }
         if((block[2][0]==block[1][0]&&block[2][1]+1==block[0][1])||(block[2][0]==block[1][0]&&
         block[2][1]+1==block[1][1])||(block[2][0]==block[3][0]&&block[2][1]+1==block[3][1])){
        }else {
          if(tetris[block[2][0]][block[2][1]+1]!=0){return true;}
          else{b2=false;}
         }
         if((block[3][0]==block[1][0]&&block[3][1]+1==block[0][1])||(block[1][0]==block[3][0]&&
         block[3][1]+1==block[1][1])||(block[2][0]==block[3][0]&&block[3][1]+1==block[2][1])){
        }else {
          if(tetris[block[3][0]][block[3][1]+1]!=0){return true;}
          else{b3=false;}
         }
         if(b0==false||b1==false||b2==false||b3==false){
          return false;
         }
        }
        else{
        return true;
      }
      }catch(Exception e){
      return true;}
        return true;
    }
  }
  public static void removeline(){
    FunctionExe=true;
    for(int i=24; i>3; i--){
      boolean check=true;
      for(int j=0; j<20; j++){
        if(tetris[i][j]==0){
          check=false;
          break;
        }
      }
      if(check==true){
        Score=Score+100;
        for(int j=0; j<20; j++)
        tetris[i][j]=-1;
        Display(1);try {Thread.sleep(100);} catch (InterruptedException e) {e.printStackTrace();}
        for(int j=0; j<20; j++)
        tetris[i][j]=0;
        Display(1);try {Thread.sleep(100);} catch (InterruptedException e) {e.printStackTrace();}
        for(int j=0; j<20; j++)
        tetris[i][j]=-1;
        Display(1);try {Thread.sleep(100);} catch (InterruptedException e) {e.printStackTrace();}
        for(int j=0; j<20; j++)
        tetris[i][j]=0;
        Display(1);try {Thread.sleep(100);} catch (InterruptedException e) {e.printStackTrace();}
        for(int k=i; k>3; k--){
          for(int j=0; j<20; j++)
            tetris[k][j]=tetris[k-1][j];
        }
        i++;
        Display(1);
      }
    }
    FunctionExe=false;
  }
}
