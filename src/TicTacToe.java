import java.io.Serializable;

public class TicTacToe implements Serializable {
    private final Player[][] board = new Player[3][3];
    private Player firstPlayer = Player.X;
    private Player currentPlayer = Player.X;
    private int xWins = 0;
    private int oWins = 0;
    private GameType gameType;

    public int getXWins() {
        return xWins;
    }

    public int getOWins() {
        return oWins;
    }

    public void setXWins(int xWins) {
        this.xWins = xWins;
    }

    public void setOWins(int oWins) {
        this.oWins = oWins;
    }

    public Player getFirstPlayer() {
        return firstPlayer;
    }

    public GameType getGameType() {
        return gameType;
    }

    public void setGameType(GameType gameType) {
        this.gameType = gameType;
    }

    public Player getPosition(int x, int y){
        if (x < 0 || x > 2 || y < 0 || y > 2){
            throw new IndexOutOfBoundsException();
        }
        return board[x][y];
    }

    public Player getCurrentPlayer(){
        return currentPlayer;
    }

    public void makeMove(int x, int y){
        if (getPosition(x, y) == null){
            board[x][y] = currentPlayer;
            switchPlayer();
        } else {
            throw new IllegalArgumentException("Spot has been already filled");
        }
    }

    public Player getWinner(){
        if ((board[0][0] == board[0][1] && board[0][1] == board[0][2] && board[0][0] != null) ||
                (board[0][0] == board[1][0] && board[1][0] == board[2][0] && board[0][0] != null) ||
                (board[0][0] == board[1][1] && board[1][1] == board[2][2] && board[0][0] != null)){
            return board[0][0];
        } else if (board[1][0] == board[1][1] && board[1][1] == board[1][2] && board[1][0] != null) {
            return board[1][0];
        } else if (board[2][0] == board[2][1] && board[2][1] == board[2][2] && board[2][0] != null) {
            return board[2][0];
        } else if (board[0][1] == board[1][1] && board[1][1] == board[2][1] && board[0][1] != null) {
            return board[0][1];
        } else if ((board[0][2] == board[1][2] && board[1][2] == board[2][2] && board[0][2] != null) ||
                (board[0][2] == board[1][1] && board[1][1] == board[2][0] && board[0][2] != null)) {
            return board[0][2];
        }
        for (int i = 0; i < 3; i++) { //need to check if there are empty boxes; if there's at least one, the game continues. Otherwise, it's a tie
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == null){
                    return null;
                }
            }
        }
        return Player.TIE; //in case it's a tie
    }

    public void newGame(boolean switchFirstPlayer){
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = null;
            }
        }
        if (switchFirstPlayer){
            if (firstPlayer == Player.X){
                firstPlayer = Player.O;
            } else {
                firstPlayer = Player.X;
            }
        }
    }

    public void switchPlayer(){
        if (currentPlayer.equals(Player.X)){
            currentPlayer = Player.O;
        } else {
            currentPlayer = Player.X;
        }
    }
}