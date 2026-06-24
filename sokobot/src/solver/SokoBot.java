package solver;

import java.util.*;

public class SokoBot {
  private int width;
  private int height;
  /*
  stores size of sokoban map, and the map itself as a 2D array of characters. 
  LEGEND:
    '#' for walls
    '.' for goals
    '@' for the player
    '$' for boxes
  */

  /*
  boolean checks if there is a wall / goal at the position of a map,
  */
 
  // private 
  private boolean[][] walls;
  // private 
  boolean[][] goals;
  // private 
 private ArrayList<int[]> goalList;
  // private 
  private ArrayList<int[]> boxList;
  private boolean[][] deadZones;
  /*
  goals = is this tile goal?
  goalList = list of all goal positions
  */
  public String solveSokobanPuzzle(int width, int height, char[][] mapData, char[][] itemsData) {
    //items data: player and box
    //map data: wall and goal
    
    this.width = width;
    this.height = height;

    walls = new boolean[height][width];
    goals = new boolean[height][width];
    goalList = new ArrayList<>();
    boxList = new ArrayList<>();
    deadZones = new boolean[height][width];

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

    computeDeadZones();
    State start = new State(playerRow, playerCol, boxList, "", 0, 0);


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

    return AStar(start);
  }

  

  private static class State implements Comparable<State> {
  int playerRow;
  int playerCol;
  ArrayList<int[]> boxes;
  String path;
  int g; // moves so far
  int f; // g + h (priority)

  State(int playerRow, int playerCol, ArrayList<int[]> boxes, String path, int g, int f) {
    this.playerRow = playerRow;
    this.playerCol = playerCol;
    this.boxes = boxes;
    this.path = path;
    this.g = g;
    this.f = f;
  }

  @Override
  public int compareTo(State other) {
    return Integer.compare(this.f, other.f);
  }
}

/*
is box on goal or not? self explanatory checker
box is basically stored like this: [row, col]
so boxes stores box, 
{ [box[0], box[1]]
  [box[0], box[1]]
  [box[0], box[1]]
  }
*/
private boolean isSolved(ArrayList<int[]> boxes) {
  for(int i = 0; i < boxes.size(); i++){
    int[] box = boxes.get(i);

    int row = box[0];
    int col = box[1];
    

    if (!goals[row][col]) {
      return false;
    }
  }

  return true;
}


/*
boundary checker for player and boxes, 
*/

private boolean isOutside(int row, int col){
  if (row < 0) return true;
  if (row >= height) return true;
  if (col < 0) return true;
  if (col >= width) return true;
  return false;

}


/*
return box index from row & col
*/
private int returnBoxIndex(ArrayList<int[]> boxes, int row, int col){
   for (int i = 0; i < boxes.size(); i++) {
    int[] box = boxes.get(i);

    if (box[0] == row && box[1] == col) {
      return i;
    }
  }

  return -1;
}


/*
playerRow = 2
playerCol = 3
boxes = [[1,4], [5,2]]
builds string key to be saved in visited hashset
*/
private String visitedStringBuilder(State state) {
  ArrayList<String> boxStrings = new ArrayList<>();

  for (int i = 0; i < state.boxes.size(); i++) {
    int[] box = state.boxes.get(i);
    boxStrings.add(box[0] + "," + box[1]);
  }

  Collections.sort(boxStrings);

  StringBuilder sb = new StringBuilder();

  sb.append(state.playerRow);
  sb.append(',');
  sb.append(state.playerCol);
  sb.append('|');

  for (int i = 0; i < boxStrings.size(); i++) {
    sb.append(boxStrings.get(i));
    sb.append('|');
  }

  return sb.toString();
}


private ArrayList<int[]> copyBoxes(ArrayList<int[]> boxes) {

  ArrayList<int[]> newBoxes = new ArrayList<>();

  for (int i = 0; i < boxes.size(); i++) {
    int[] box = boxes.get(i);

    newBoxes.add(new int[] {box[0], box[1]});

  }

  return newBoxes;
}


//gameplan since a bit confusing:
/*
2D MUTLIDIMENSIONAL ARRAY 
      COL 0 COL 1 COL 2
ROW 0 []    []    []
ROW 1 []    []    []
ROw 2 []    []    []

row change and col change:
 up = -1, 0
down = 1, 0
left = 0, -1
right = 0, 1
*/


private ArrayList<State> getPushMoves(State current) {
  ArrayList<State> result = new ArrayList<>();
  boolean[][] reachable = getReachable(current.playerRow, current.playerCol, current.boxes);

  int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
  char[] chars = {'u', 'd', 'l', 'r'};

  for (int i = 0; i < current.boxes.size(); i++) {
    int[] box = current.boxes.get(i);
    int boxRow = box[0];
    int boxCol = box[1];

    for (int d = 0; d < 4; d++) {
      int pushRow = directions[d][0];
      int pushCol = directions[d][1];

      // player must be on the opposite side of the push direction
      int playerNeedRow = boxRow - pushRow;
      int playerNeedCol = boxCol - pushCol;

      // where box will go
      int newBoxRow = boxRow + pushRow;
      int newBoxCol = boxCol + pushCol;

      if (isOutside(playerNeedRow, playerNeedCol)) continue;
      if (isOutside(newBoxRow, newBoxCol)) continue;
      if (walls[playerNeedRow][playerNeedCol]) continue;
      if (walls[newBoxRow][newBoxCol]) continue;
      if (!reachable[playerNeedRow][playerNeedCol]) continue;
      if (returnBoxIndex(current.boxes, newBoxRow, newBoxCol) != -1) continue;

      ArrayList<int[]> newBoxes = copyBoxes(current.boxes);
      newBoxes.get(i)[0] = newBoxRow;
      newBoxes.get(i)[1] = newBoxCol;

       // find walking path to push position
      String walkPath = getWalkPath(current.playerRow, current.playerCol, playerNeedRow, playerNeedCol, current.boxes);
      if (walkPath == null) continue;

      // player ends up where box was
      result.add(new State(boxRow, boxCol, newBoxes, current.path + walkPath + chars[d], current.g + 1, 0));
  }
  }
  return result;

}

private void computeDeadZones() {
  for (int row = 0; row < height; row++) {
    for (int col = 0; col < width; col++) {
      if (walls[row][col]) continue;
      if (goals[row][col]) continue;

      // check if this cell is a corner that can never be escaped
      boolean upWall = isWallOrOutside(row - 1, col);
      boolean downWall = isWallOrOutside(row + 1, col);
      boolean leftWall = isWallOrOutside(row, col - 1);
      boolean rightWall = isWallOrOutside(row, col + 1);

      if ((upWall || downWall) && (leftWall || rightWall)) {
        deadZones[row][col] = true;
      }
    }
  }
}
private String getWalkPath(int fromRow, int fromCol, int toRow, int toCol, ArrayList<int[]> boxes) {
  if (fromRow == toRow && fromCol == toCol) return "";

  boolean[][] visited = new boolean[height][width];
  String[][] pathTo = new String[height][width];
  Queue<int[]> queue = new LinkedList<>();

  visited[fromRow][fromCol] = true;
  pathTo[fromRow][fromCol] = "";
  queue.add(new int[]{fromRow, fromCol});

  int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
  char[] chars = {'u', 'd', 'l', 'r'};

  while (!queue.isEmpty()) {
    int[] cell = queue.remove();
    int row = cell[0];
    int col = cell[1];

    for (int d = 0; d < 4; d++) {
      int newRow = row + directions[d][0];
      int newCol = col + directions[d][1];

      if (isOutside(newRow, newCol)) continue;
      if (walls[newRow][newCol]) continue;
      if (visited[newRow][newCol]) continue;
      if (returnBoxIndex(boxes, newRow, newCol) != -1) continue;

      visited[newRow][newCol] = true;
      pathTo[newRow][newCol] = pathTo[row][col] + chars[d];
      queue.add(new int[]{newRow, newCol});

      if (newRow == toRow && newCol == toCol) return pathTo[newRow][newCol];
    }
  }

  return null;
}

private boolean[][] getReachable(int playerRow, int playerCol, ArrayList<int[]> boxes) {
  boolean[][] reachable = new boolean[height][width];
  Queue<int[]> queue = new LinkedList<>();

  reachable[playerRow][playerCol] = true;
  queue.add(new int[]{playerRow, playerCol});

  int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

  while (!queue.isEmpty()) {
    int[] cell = queue.remove();
    int row = cell[0];
    int col = cell[1];

    for (int[] dir : directions) {
      int newRow = row + dir[0];
      int newCol = col + dir[1];

      if (isOutside(newRow, newCol)) continue;
      if (walls[newRow][newCol]) continue;
      if (reachable[newRow][newCol]) continue;
      if (returnBoxIndex(boxes, newRow, newCol) != -1) continue;

      reachable[newRow][newCol] = true;
      queue.add(new int[]{newRow, newCol});
    }
  }

  return reachable;
}

private boolean isWallOrOutside(int row, int col) {
  if (isOutside(row, col)) {
    return true;
  }

  if (walls[row][col]) {
    return true;
  }

  return false;
}

private int heuristic(ArrayList<int[]> boxes) {
  int total = 0;
  boolean[] goalUsed = new boolean[goalList.size()];

  for (int[] box : boxes) {
    if (goals[box[0]][box[1]]) continue;

    int best = Integer.MAX_VALUE;
    int bestGoalIdx = -1;

    for (int i = 0; i < goalList.size(); i++) {
      if (goalUsed[i]) continue;
      int[] goal = goalList.get(i);
      int dist = Math.abs(box[0] - goal[0]) + Math.abs(box[1] - goal[1]);
      if (dist < best) {
        best = dist;
        bestGoalIdx = i;
      }
    }

    if (bestGoalIdx != -1) {
      goalUsed[bestGoalIdx] = true;
      total += best;
    }
  }

  return total;
}

private boolean hasDeadlock(ArrayList<int[]> boxes) {
  for (int i = 0; i < boxes.size(); i++) {
    int[] box = boxes.get(i);

    int row = box[0];
    int col = box[1];

        // If box is already on a goal, do not call it deadlocked
    if (goals[row][col]) {
      continue;
    }

    // if box is in a dead zone, it can never reach a goal
    if (deadZones[row][col]) {
      return true;
    }

    boolean upWall = isWallOrOutside(row - 1, col);
    boolean downWall = isWallOrOutside(row + 1, col);
    boolean leftWall = isWallOrOutside(row, col - 1);
    boolean rightWall = isWallOrOutside(row, col + 1);

    // corner deadlocks
    if (upWall && leftWall) {
      return true;
    }

    if (upWall && rightWall) {
      return true;
    }

    if (downWall && leftWall) {
      return true;
    }

    if (downWall && rightWall) {
      return true;
    }
  }

  return false;
}


private String AStar(State start) {
  PriorityQueue<State> queue = new PriorityQueue<>();
  Set<String> visited = new HashSet<>();

  start.f = heuristic(start.boxes);
  queue.add(start);

  while (!queue.isEmpty()) {
    State current = queue.remove();

    if (isSolved(current.boxes)) {
      System.out.println("Solution found: " + current.path);
      return current.path;
    }

    String currentKey = visitedStringBuilder(current);
    if (visited.contains(currentKey)) continue;
    visited.add(currentKey);

    ArrayList<State> pushMoves = getPushMoves(current);

    for (State next : pushMoves) {
      if (hasDeadlock(next.boxes)) continue;

      String key = visitedStringBuilder(next);
      if (visited.contains(key)) continue;

      next.f = heuristic(next.boxes);
      queue.add(next);
    }
  }

  return "";
}
}
