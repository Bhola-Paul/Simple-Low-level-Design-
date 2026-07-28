
class Player{
    String id;
    String name;
    char symbol;
    Player(String id,String name,char symbol){
        this.id=id;
        this.name=name;
        this.symbol=symbol;
    }
}
class Board{
    char[][] cells=new char[3][3];
    Board(){
        for(int i=0;i<3;i++){
            for(int j=0;j<3;j++){
                cells[i][j]='-';
            }
        }
    }
    public boolean move(Player player,int row,int col){
        if(row<0 || col<0 || row>2 ||col>2 || cells[row][col]!='-'){
            System.out.println("Marking his cell is not valid");
            return false;
        }
        cells[row][col]=player.symbol;
        for(int i=0;i<3;i++){
            for(int j=0;j<3;j++){
                System.out.print(cells[i][j]+" ");
            }
            System.out.println();
        }
        System.out.println();
        if(hasWon(player)){
            System.out.println(player.name+" has won");
            return true;
        }
        if(isFull()){
            System.out.println("It's a draw");
            return true;
        }
        return true;
    }
    public boolean hasWon(Player player){
        for(int i=0;i<3;i++){
            if(cells[i][0]==cells[i][1] && cells[i][1]==cells[i][2] && (cells[i][0]==player.symbol)) return true;
            if(cells[0][i]==cells[1][i] && cells[1][i]==cells[2][i] && (cells[i][0]==player.symbol)) return true;
        }
        if(cells[0][0]==cells[1][1] && cells[2][2]==cells[1][1] && (cells[0][0]==player.symbol)) return true;
        if(cells[2][0]==cells[1][1] && cells[0][2]==cells[1][1] && (cells[2][0]==player.symbol)) return true;
        return false;
    }
    public boolean isFull(){
        for(int i=0;i<3;i++){
            for(int j=0;j<3;j++){
                if(cells[i][j]=='-') return false;
            }
        }
        return true;
    }
}
class TTT{
    Board board=new Board();
    Player[] players=new Player[2];
    int cur=0;
    TTT(Player[] players){
        this.players=players;
    }
    public void makeMove(int row,int col){
        boolean b=board.move(players[cur],row,col);
        if(b){
            if(cur==0) cur=1;
            else cur=0;
        }
    }
}

public class Game {
    public static void main(String[] args) {
        Player[] players=new Player[2];
        players[0]=new Player("1", "Bhola", 'O');
        players[1]=new Player("2", "Amit", 'X');
        TTT ttt=new TTT(players);
        ttt.makeMove(0, 0);
        ttt.makeMove(1, 2);
        ttt.makeMove(1, 1);
        ttt.makeMove(2, 0);
        ttt.makeMove(2, 2);
        // ttt.makeMove(0, 0);
        
    }
}
