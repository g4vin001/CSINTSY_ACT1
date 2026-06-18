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

    return BFS(start);
  }

  

  private static class State {
  int playerRow;
  int playerCol;
  int playerMoves;
  ArrayList<int[]> boxes;
  String path;

  State(int playerRow, int playerCol, ArrayList<int[]> boxes, String path) {
    this.playerRow = playerRow;
    this.playerCol = playerCol;
    this.boxes = boxes;
    this.path = path;
    this.playerMoves = 0;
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

//might be obsolete with linkedlist ???
private boolean sameState(State a, State b) {

    if (a.playerRow != b.playerRow) return false;
    if (a.playerCol != b.playerCol) return false;

    if (a.boxes.size() != b.boxes.size()) return false;

    for (int i = 0; i < a.boxes.size(); i++) {
        int[] boxA = a.boxes.get(i);
        int[] boxB = b.boxes.get(i);

        if (boxA[0] != boxB[0]) return false;
        if (boxA[1] != boxB[1]) return false;
    }

    return true;
}

private boolean alreadyVisited(LinkedList<State> visited, State newState) {
    for (State oldState : visited) {
        if (sameState(oldState, newState)) {
            return true;
        }
    }

    return false;
}

/*
playerRow = 2
playerCol = 3
boxes = [[1,4], [5,2]]
builds string key to be saved in visited hashset
*/
private String visitedStringBuilder(State state) {
  StringBuilder sb = new StringBuilder("" + state.playerRow + state.playerCol);
  sb.append(state.playerRow);
  sb.append(',');
  sb.append(state.playerCol);
  sb.append('|');
  for (int i = 0; i < state.boxes.size(); i++) {
    int[] box = state.boxes.get(i);
    sb.append(box[0]);
    sb.append(',');
    sb.append(box[1]);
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


private State tryMove(State current, int rowChange, int colChange, char moveChar){

  int nextPlrCol = current.playerCol + colChange;
  int nextPlrRow = current.playerRow + rowChange;

  int boxIndex = returnBoxIndex(current.boxes, nextPlrRow, nextPlrCol);

  if (isOutside(nextPlrRow, nextPlrCol)) {
    return null;
  }

  // invalid move if wall
  if (walls[nextPlrRow][nextPlrCol]) {
    return null;
  }

  if (boxIndex == -1) {
    ArrayList<int[]> newBoxes = copyBoxes(current.boxes);
    return new State(nextPlrRow, nextPlrCol, newBoxes, current.path + moveChar);
  }

  int nextBoxPushCol = nextPlrCol + colChange;
  int nextBoxPushRow = nextPlrRow + rowChange;

  if(isOutside(nextBoxPushRow, nextBoxPushCol)) {
    return null;
  }


  if(walls[nextBoxPushRow][nextBoxPushCol]) {
    return null;
  }


  if(walls[nextBoxPushRow][nextBoxPushCol]) {
    return null;
  }

  //dont push box into another box logic
  if(returnBoxIndex(current.boxes, nextBoxPushRow, nextBoxPushCol) != -1) {
    return null;
  }

  ArrayList<int[]> newBoxes = copyBoxes(current.boxes);
  int[] pushedBox = newBoxes.get(boxIndex);
  pushedBox[0] = nextBoxPushRow;
  pushedBox[1] = nextBoxPushCol;

  return new State(nextPlrRow, nextPlrCol, newBoxes, current.path + moveChar);
}
/*
***** FLOW OF BFS BELOW ******
create start State

create queue
create visited set

put start State into queue
put start State key into visited

while queue is not empty:
    current = remove first State from queue

    if current is solved:
        return current.path

    try moving up
    try moving down
    try moving left
    try moving right

    for each valid new State:
        make a key for it
        if key is not visited:
            add it to queue
            add key to visited

return ""

 additional notes: 
 
*/


/*

    // BFS for a single connected component
    static void bfsConnected(ArrayList<ArrayList<Integer>> adj, int src, boolean[] visited, ArrayList<Integer> res) {
        Queue<Integer> q = new LinkedList<>();
        visited[src] = true;
        q.add(src);

        while (!q.isEmpty()) {
            int curr = q.poll();
            res.add(curr);

            // visit all the unvisited
            // neighbours of current node
            
            for (int x : adj.get(curr)) { //For every neighbor of the current node,
                if (!visited[x]) { if not visited
                    visited[x] = true; make visited true
                    q.add(x); then add to the queue list
                }
            }
        }
    }

    // BFS for all components (handles disconnected graphs)
    static ArrayList<Integer> bfs(ArrayList<ArrayList<Integer>> adj) {
        int V = adj.size();
        boolean[] visited = new boolean[V];
        ArrayList<Integer> res = new ArrayList<>();

        for (int i = 0; i < V; i++) {
            if (!visited[i])
                bfsConnected(adj, i, visited, res);
        }
        return res;
    }
*/
// 

private boolean deadlockCond(){


  return false;
}


private String BFS(State start) {
  Queue<State> queue = new LinkedList<>(); // linkedlist better for these kinds of things, arraylist better for searching or what not
  LinkedList<State> visited = new LinkedList<>();
  // Set<String> visited = new HashSet<>();

  queue.add(start);
  visited.add(start);
  
  while(queue.isEmpty() == false){
    //note to self, bfs always removes first from linkedlist, dfs always removes last from linkedlist
    State current = queue.remove();
    State up = tryMove(current, -1, 0, 'u');
    State down = tryMove(current, 1, 0, 'd');
    State left = tryMove(current, 0, -1, 'l');
    State right = tryMove(current, 0, 1, 'r');

      // res.add(curr) 
      if (isSolved(current.boxes)) {
      return current.path;
    }

    if (up != null && alreadyVisited(visited, up) == false) {
    queue.add(up);
    visited.add(up);
    }

    if (down != null && alreadyVisited(visited, down) == false) {
      queue.add(down);
      visited.add(down);
    }

    if (left != null && alreadyVisited(visited, left) == false) {
      queue.add(left);
      visited.add(left);
    }

    if (right != null && alreadyVisited(visited, right) == false) {
      queue.add(right);
      visited.add(right);
    }
    
  }

  return "";
}

}