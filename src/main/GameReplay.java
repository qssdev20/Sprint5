package main;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class GameReplay {
	
	//List of strings(each row within the recording file.)
	private List<String> recording;
	
	//Start at the first action in the game recording. i.e.,
	//"#Move" or "BOARD RANDOMIZATION"
	private int currentIndex = 5;
	
	//Will be assigned an appropriate board type/size based on header in text file of recorded game
    private GameLogic game;
    private boolean manualMode;

    public GameLogic getGame() {
        return game;
    }

    public boolean isManualMode() {
        return manualMode;
    }
    public boolean hasMoreSteps() {
    	return currentIndex <= recording.size();
    }

public boolean step() {

    // Check whether recording has finished
    if (currentIndex >= recording.size()) {
        return false;
    }

    String instruction = recording.get(currentIndex).trim();

    // HANDLE RECORDED MOVE
    if (instruction.equals("#Move")) {

        if (currentIndex + 2 >= recording.size()) {
            throw new IllegalStateException("Incomplete recorded move.");
        }

        String[] peg = recording.get(currentIndex + 1).trim().split("\\s+");
        String[] dest = recording.get(currentIndex + 2).trim().split("\\s+");

        int sourceRow = Integer.parseInt(peg[1]);
        int sourceCol = Integer.parseInt(peg[2]);

        int destRow = Integer.parseInt(dest[1]);
        int destCol = Integer.parseInt(dest[2]);

        boolean success = game.applyRecordedMove(
                sourceRow, sourceCol, destRow, destCol);

        if (!success) {
            throw new IllegalStateException("Recorded move is invalid.");
        }

        // Advance past all three lines
        currentIndex += 3;

        return true;
    }

    // HANDLE RANDOMIZED BOARD
    else if (instruction.equals("randomized table")) {

        int rows = game.getRowCount();

        char[][] newBoard = new char[rows][];

        // Read each row of the randomized board
        for (int i = 0; i < rows; i++) {

            if (currentIndex + 1 + i >= recording.size()) {
                throw new IllegalStateException("Incomplete randomized board.");
            }

            newBoard[i] = recording.get(currentIndex + 1 + i).toCharArray();
        }

        game.setRecordedBoardState(newBoard);

        // Advance past the instruction and all board rows
        currentIndex += rows + 1;

        return true;
    }

    else {
        throw new IllegalStateException(
                "Unknown recording instruction: " + instruction);
    }
}

    public GameReplay() throws IOException {

        recording = GameSaveManager.loadGame();

        String boardType = recording.get(1);
        int boardSize = Integer.parseInt(recording.get(2));
        manualMode = Boolean.parseBoolean(recording.get(3));
        boolean isRandomized = Boolean.parseBoolean(recording.get(4));
        switch (boardType) {

        case "ENGLISH":
            game = new EnglishGame(boardSize);
            break;

        case "DIAMOND":
            game = new DiamondGame(boardSize);
            break;

        case "HEXAGON":
            game = new HexagonGame(boardSize);
            break;

        default:
            throw new IOException("Unknown board type.");
        }
        
    }
    
}