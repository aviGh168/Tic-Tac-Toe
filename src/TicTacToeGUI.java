import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class TicTacToeGUI extends JFrame {
    private TicTacToe model;
    private final ArrayList<JButton> clickedButtons; //I need a way to keep track of the buttons, so I can clear them between games
    private final Font myBigFont;
    private final Random rand = new Random();
    private final JButton[][] buttons = new JButton[3][3];
    private boolean compWent = false;

    public TicTacToeGUI(){
        model = new TicTacToe();
        clickedButtons = new ArrayList<>();
        myBigFont = new Font("Arial", Font.BOLD, 100); //I looked up how to make the letters bigger and saw about this
        Font mySmallFont = new Font("Arial", Font.BOLD, 16);
        setTitle("Tic-Tac-Toe");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(500, 500);
        setResizable(false); //it's always good to play it safe

        //Found this online to have the window be in the center of the screen
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (screenSize.width - 500) / 2;
        int y = (screenSize.height - 500) / 2;
        setLocation(x, y);

        //JPanel statusPanel = new JPanel(new GridLayout(2,3, 5, 5));
        JPanel statusPanel = new JPanel(new GridLayout(1,3, 5, 5));
        JLabel currentPlayerSpot = new JLabel("Current Player: X");
        currentPlayerSpot.setFont(mySmallFont);
        statusPanel.add(currentPlayerSpot);
        JLabel xWinsSpot = new JLabel("Wins for X: " + model.getXWins());
        xWinsSpot.setFont(mySmallFont);
        statusPanel.add(xWinsSpot);
        JLabel oWinsSpot = new JLabel("Wins for O: " + model.getOWins());
        oWinsSpot.setFont(mySmallFont);
        statusPanel.add(oWinsSpot);
        add(statusPanel, BorderLayout.NORTH);

        JPanel bottomButtons = new JPanel(new GridLayout(1,2, 5, 5));
        JButton resetGame = new JButton("Reset Game");
        resetGame.setFont(mySmallFont);
        resetGame.addActionListener(e -> {
            basicReset(false);
            currentPlayerSpot.setText("Current Player: " + model.getCurrentPlayer());
            if (model.getGameType() == GameType.ManVsMachine && model.getFirstPlayer() == Player.O){
                compWent = true;
                compButton().doClick();
            }
        });
        bottomButtons.add(resetGame);
        JButton newSeries = new JButton("New Series");
        newSeries.setFont(mySmallFont);
        newSeries.addActionListener(e -> {
            boolean restore = startMessage();
            if (restore){
                restoreScreen(currentPlayerSpot, xWinsSpot, oWinsSpot);
            } else {
                basicReset(true);
                currentPlayerSpot.setText("Current Player: X");
                model.setXWins(0);
                xWinsSpot.setText("Wins for X: " + model.getXWins());
                model.setOWins(0);
                oWinsSpot.setText("Wins for O: " + model.getOWins());
            }
        });
        bottomButtons.add(newSeries);
        add(bottomButtons, BorderLayout.SOUTH);

        JPanel grid = new JPanel(new GridLayout(3,3,5,5));
        add(grid, BorderLayout.CENTER);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                JButton b = new JButton();
                buttons[i][j] = b;
                grid.add(b);
                int finalI = i;
                int finalJ = j;
                b.addActionListener(e -> {
                    try{
                        Player currentPlayer = model.getCurrentPlayer(); //makeMove switches the player, but I need this player to set the button text
                        model.makeMove(finalI, finalJ);
                        b.setFont(myBigFont);
                        b.setText(currentPlayer.toString());
                        clickedButtons.add(b);
                        Player winner = model.getWinner();
                        if (winner != null && winner != Player.TIE){
                            JOptionPane.showMessageDialog(grid, "Winner: " + winner);
                            if (winner == Player.X){
                                model.setXWins(model.getXWins() + 1);
                                xWinsSpot.setText("Wins for X: " + model.getXWins());
                            } else {
                                model.setOWins(model.getOWins() + 1);
                                oWinsSpot.setText("Wins for O: " + model.getOWins());
                            }
                            basicReset(true);
                        } else if (winner == Player.TIE) {
                            JOptionPane.showMessageDialog(grid, "Who would've thought? A game of tic tac toe ended in a tie!");
                            basicReset(true);
                        }
                        currentPlayer = model.getCurrentPlayer(); //once I have the variable in existence, I might as well use to save space in the next few lines
                        if (clickedButtons.isEmpty() && currentPlayer != model.getFirstPlayer()){ //I need this to ensure that the 1st player constantly switches off. This helps make sure that everything is lined up correctly
                            model.switchPlayer();
                            currentPlayer = model.getCurrentPlayer();
                        }
                        currentPlayerSpot.setText("Current Player: " + currentPlayer);
                        if (model.getGameType() == GameType.ManVsMachine && !compWent && currentPlayer == Player.O){
                            compWent = true;
                            compButton().doClick();
                        }
                        compWent = false;
                    } catch (IllegalArgumentException ex) {
                        JOptionPane.showMessageDialog(grid, ex.getMessage());
                    }
                });
            }
        }

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int saveOption = JOptionPane.showConfirmDialog(grid, "Would you like to save before closing?", "Tic-Tac-Toe", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
                switch (saveOption){
                    case JOptionPane.YES_OPTION:
                        String filepath = "savedGame.dat";

                        try { //I initially had it as try-with-resources, but then the program would close before it fully wrote the file. So I switched it to close the object output stream manually and now it works
                            FileOutputStream fileOut = new FileOutputStream(filepath);
                            BufferedOutputStream bufferOut = new BufferedOutputStream(fileOut);
                            ObjectOutputStream objectOut = new ObjectOutputStream(bufferOut);

                            objectOut.writeObject(model);
                            System.out.println("Game saved successfully");
                            objectOut.close();
                            System.exit(0);
                        }
                        catch (IOException e1){
                            JOptionPane.showMessageDialog(grid, "An error has occurred while attempting to save the game:\n" + e1.getMessage(), "Tic-Tac-Toe", JOptionPane.WARNING_MESSAGE);
                        }
                        break;
                    case JOptionPane.NO_OPTION:
                        System.exit(0);
                        break;
                    case JOptionPane.CANCEL_OPTION:
                        break;
                }
            }
        });

        setVisible(true);

        boolean restore = startMessage();
        if (restore){
            restoreScreen(currentPlayerSpot, xWinsSpot, oWinsSpot);
        }
    }

    private void restoreScreen(JLabel cpSpot, JLabel xWins, JLabel oWins){
        clickedButtons.clear();
        cpSpot.setText("Current Player: " + model.getCurrentPlayer());
        xWins.setText("Wins for X: " + model.getXWins());
        oWins.setText("Wins for O: " + model.getOWins());
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                Player txt = model.getPosition(i,j);
                JButton b = buttons[i][j];
                if (txt != null){
                    b.setText(txt.toString());
                    b.setFont(myBigFont);
                    clickedButtons.add(b);
                }
            }
        }
    }

    private void basicReset(boolean switchFirstPlayer){
        model.newGame(switchFirstPlayer);
        for (JButton button : clickedButtons){
            button.setText("");
        }
        clickedButtons.clear();
    }

    private JButton compButton(){
        int x;
        int y;
        do {
            x = rand.nextInt(3);
            y = rand.nextInt(3);
        } while (model.getPosition(x, y) != null);
        return buttons[x][y];
    }

    private boolean startMessage(){
        String filePath = "savedGame.dat";
        File file = new File(filePath);
        int restoreGame = 1;
        if (file.exists()){
            restoreGame = JOptionPane.showConfirmDialog(this, "Would you like to continue your previous saved game?", "Tic-Tac-Toe", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        }
        if (!file.exists() || restoreGame == JOptionPane.NO_OPTION){
            Object[] options = {"Man vs. Man", "Man vs. Machine"};
            int choice = JOptionPane.showOptionDialog(this, "How would you like to play", "Tic-Tac-Toe", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, null);
            if (choice == 1){
                model.setGameType(GameType.ManVsMachine);
            } else {
                model.setGameType(GameType.ManVsMan);
            }
            if (model.getCurrentPlayer() == Player.O){
                model.switchPlayer();
            }
        } else {
            if (restoreGame == JOptionPane.YES_OPTION){
                try(
                        FileInputStream fileIn = new FileInputStream(filePath);
                        BufferedInputStream bufferIn = new BufferedInputStream(fileIn);
                        ObjectInputStream objectIn = new ObjectInputStream(bufferIn)
                ){
                    model = (TicTacToe) objectIn.readObject();
                } catch (IOException | ClassNotFoundException e) {
                    JOptionPane.showMessageDialog(this, "An error has occurred while attempting to restore the game:\n" + e.getMessage(), "Tic-Tac-Toe", JOptionPane.WARNING_MESSAGE);
                }
                /*
                   TODO might have to redo the whole thing to be exactly as he specified
                    - Probably also have to put computer's turn into model
                 */
                return true;
            }
        }
        return false;
    }
}