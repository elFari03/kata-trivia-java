package trivia;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.LinkedHashMap;

// REFACTOR ME
public class Game implements IGame {
   ArrayList<Player> players = new ArrayList<>();
   private static final int BOARD_SIZE = 12;
   private static final int WINNING_COINS = 6;

   QuestionDeck deck = new QuestionDeck();

   int currentPlayer = 0;
   boolean isGettingOutForced;

   public Game() {

   }

   public boolean hasEnoughPlayers() {
      return (howManyPlayers() >= 2);
   }

   public boolean add(String playerName) {
    players.add(new Player(playerName));

    System.out.println(playerName + " was added");
    System.out.println("They are player number " + players.size());
    return true;
   }


   public int howManyPlayers() {
      return players.size();
   }

   public void roll(int roll) {
      Player player = getCurrentPlayerObject();

      System.out.println(player.getName() + " is the current player");
      System.out.println("They have rolled a " + roll);

      if (player.isInPenaltyBox()) {
         handlePenaltyBoxTurn(player, roll);
      } else {
         handleNormalTurn(player, roll);
      }
   }

   private void handleNormalTurn(Player player, int roll) {
      player.setPosition((player.getPosition() + roll) % BOARD_SIZE);
      
      if (player.getPosition() == 0) player.setPosition(BOARD_SIZE);

      System.out.println(player.getName() + "'s new location is " + player.getPosition());
      System.out.println("The category is " + currentCategory());
      askQuestion();
   }

   private void handlePenaltyBoxTurn(Player player, int roll) {
      if (roll % 2 != 0) {
         isGettingOutForced = true;
         System.out.println(player.getName() + " is getting out of the penalty box");
         handleNormalTurn(player, roll);
      } else {
         System.out.println(player.getName() + " is not getting out of the penalty box");
         isGettingOutForced = false;
      }
   }

   private void askQuestion() {
      System.out.println(deck.nextQuestion(currentCategory()));
   }


   private String currentCategory() {
      int pos = getCurrentPlayerObject().getPosition();
      if ((pos - 1) % 4 == 0) return "Pop";
      if ((pos - 1) % 4 == 1) return "Science";
      if ((pos - 1) % 4 == 2) return "Sports";
    return "Rock";
   }

   public boolean handleCorrectAnswer() {
      Player current = getCurrentPlayerObject();
      
      if (current.isInPenaltyBox()) {
         if (isGettingOutForced) {
               System.out.println("Answer was correct!!!!");
               current.addCoin();
               System.out.println(current.getName() + " now has " + current.getCoins() + " Gold Coins.");
               boolean winner = didPlayerWin();
               nextTurn();
               return winner;
         } else {
               nextTurn();
               return true;
         }
      } else {
         System.out.println("Answer was correct!!!!");
         current.addCoin();
         System.out.println(current.getName() + " now has " + current.getCoins() + " Gold Coins.");
         boolean winner = didPlayerWin();
         nextTurn();
         return winner;
      }
   }

   public boolean wrongAnswer() {
      Player current = getCurrentPlayerObject();
      System.out.println("Question was incorrectly answered");
      System.out.println(current.getName() + " was sent to the penalty box");
      current.setInPenaltyBox(true);

      nextTurn();
      return true;
   }


   private boolean didPlayerWin() {
      return !(getCurrentPlayerObject().getCoins() == WINNING_COINS);
   }
   

   private void nextTurn() {
    currentPlayer++;
    if (currentPlayer == players.size()) {
        currentPlayer = 0;
    }
   }

   private void movePlayer(Player player, int roll) {
      player.setPosition(player.getPosition() + roll);
      if (player.getPosition() > BOARD_SIZE) {
         player.setPosition(player.getPosition() - BOARD_SIZE);
      }

      System.out.println(player.getName() + "'s new location is " + player.getPosition());
      System.out.println("The category is " + currentCategory());
      askQuestion();
   }

   private Player getCurrentPlayerObject() {
      return players.get(currentPlayer);
   }

}

class Player {
    private final String name;
    private int position = 1;
    private int coins = 0;
    private boolean inPenaltyBox = false;

    public Player(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    
    public int getCoins() { return coins; }
    public void addCoin() { this.coins++; }
    
    public boolean isInPenaltyBox() { return inPenaltyBox; }
    public void setInPenaltyBox(boolean inPenaltyBox) { this.inPenaltyBox = inPenaltyBox; }
    
}

class QuestionDeck {
    private final Map<String, Queue<String>> questionsByCategory = new LinkedHashMap<>();

    public QuestionDeck() {
        questionsByCategory.put("Pop", new LinkedList<>());
        questionsByCategory.put("Science", new LinkedList<>());
        questionsByCategory.put("Sports", new LinkedList<>());
        questionsByCategory.put("Rock", new LinkedList<>());

        for (int i = 0; i < 50; i++) {
            questionsByCategory.get("Pop").add("Pop Question " + i);
            questionsByCategory.get("Science").add("Science Question " + i);
            questionsByCategory.get("Sports").add("Sports Question " + i);
            questionsByCategory.get("Rock").add("Rock Question " + i);
        }
    }

    public String nextQuestion(String category) {
        return questionsByCategory.get(category).poll();
    }
}