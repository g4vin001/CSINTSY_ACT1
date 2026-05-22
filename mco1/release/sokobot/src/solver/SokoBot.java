package solver;

import java.util.ArrayList;

public class SokoBot {
  private int width;
  private int height;

  /*
  boolean checks if there is a wall / goal at the position of a map,
  */
  private boolean[][] walls;
  private boolean[][] goals;
  private ArrayList<int[]> goalList;
  private ArrayList<int[]> boxList;

  public String solveSokobanPuzzle(int width, int height, char[][] mapData, char[][] itemsData) {
    this.width = width;
    this.height = height;

    walls = new boolean[height][width];
    goals = new boolean[height][width];
    goalList = new ArrayList<>();
    boxList = new ArrayList<>();

    int playerRow = -1;
    int playerCol = -1;

    for (int row = 0; row < height; row++) {
      for (int col = 0; col < width; col++) {

        if (mapData[row][col] == '#') {
          walls[row][col] = true;
        }

        if (mapData[row][col] == '.') {
          goals[row][col] = true;
          goalList.add(new int[] {row, col});
        }

        if (itemsData[row][col] == '@') {
          playerRow = row;
          playerCol = col;
        }

        if (itemsData[row][col] == '$') {
          boxList.add(new int[] {row, col});
        }
      }
    }

    State start = new State(playerRow, playerCol, boxList, "");

    System.out.println("Player: " + start.playerRow + ", " + start.playerCol);
    System.out.println("Number of boxes: " + start.boxes.size());
    System.out.println("Number of goals: " + goalList.size());

    for (int i = 0; i < start.boxes.size(); i++) {
      int[] box = start.boxes.get(i);
      System.out.println("Box " + i + ": " + box[0] + ", " + box[1]);
    }

    for (int i = 0; i < goalList.size(); i++) {
      int[] goal = goalList.get(i);
      System.out.println("Goal " + i + ": " + goal[0] + ", " + goal[1]);
    }

    return "";
  }

  private static class State {
  int playerRow;
  int playerCol;
  ArrayList<int[]> boxes;
  String path;

  State(int playerRow, int playerCol, ArrayList<int[]> boxes, String path) {
    this.playerRow = playerRow;
    this.playerCol = playerCol;
    this.boxes = boxes;
    this.path = path;
  }
  
}

}


