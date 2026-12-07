
package main;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

public final class GameSaveManager{
	
	//A long list used to store data in a file on close if recording set
	//to true
	private static StringBuilder gameData = new StringBuilder();
	private static final Path SAVE_FILE =
            Paths.get("peg-solitaire-save.txt");
    private static final String FILE_HEADER = "PEG_SOLITAIRE_RECORDING";

    private GameSaveManager() {
        // Prevent instantiation.
    }
    public static final void recordMove(int pegx, int pegy, int destx, int desty) {
    	gameData.append("#Move\n");
    	gameData.append("peg").append(" ").append(pegx).append(" ").append(pegy).append("\n");
    	gameData.append("dest").append(" ").append(destx).append(" ").append(desty).append("\n");
    }
    //Used to record the new board state after randomization has occured.
    public static final void recordBoardState(GameLogic game) {
    	
    	char[][] currentBoard = game.getBoard();
    	gameData.append("randomized table\n");
		for (char[] row : currentBoard) {
			gameData.append(new String(row)).append("\n");
		}
    }
    public static void saveGame(BoardType type,
            GameLogic game)  {
		StringBuilder contents = new StringBuilder();
		contents.append(FILE_HEADER).append("\n");
		contents.append(type.name()).append("\n");
		contents.append(game.getBoardSize()).append("\n");
		contents.append(game.isManual()).append("\n");
		contents.append(game.isRandomized()).append("\n");
		//Add moves/board randomization
		contents.append(gameData);
		
		try {
		Files.write(
		SAVE_FILE,
		contents.toString().getBytes(StandardCharsets.UTF_8)
		);}
		catch(IOException e){
			System.out.println("Error writing to file");
		}
	}
    public static List<String> loadGame() throws IOException {

        return Files.readAllLines(
                SAVE_FILE, StandardCharsets.UTF_8);
    }
    
}