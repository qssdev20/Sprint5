package main;

import javax.swing.*;
import java.io.IOException;
import java.awt.event.*;
import javax.swing.event.*;

import java.awt.Color;
import java.awt.Font;

public class Main {
	private static Color recordButtonColor = Color.WHITE;
	//interval used for randomizing the board setup during gameplay.
    private static final int RANDOMIZE_INTERVAL_MS = 9_400;
    //interval used for a move to be made in the automated gamemode after 500 ms
    private static final int AUTOMATIC_MOVE_INTERVAL_MS = 425;

    //timer objects for automated gamemode and game replay
    private static Timer autoTimer;
    //timer for randomizing board state in RANDOM mode
    private static Timer randomizeTimer;
    
    private static BoardType boardType = BoardType.ENGLISH;
    private static boolean manualMode = true;
    private static GameLogic game;
    private static Board board;
    
    private static boolean recordGame=false;
    
    //Called when starting a new game. The method instantiates and returns an object
    //of the GameLogic subclass corresponding to the specified BoardType and board 
    //size.    
    private static GameLogic createGame(BoardType type, int size) {
        switch (type) {
            case ENGLISH:
                return new EnglishGame(size);
            case DIAMOND:
                return new DiamondGame(size);
            case HEXAGON:
                return new HexagonGame(size);
            default:
                throw new IllegalArgumentException("Unsupported board type: " + type);
        }
    }
    
    //Stop timers for automated moves and board randomization if they exist.
    private static void stopTimers() {
        if (autoTimer != null) {
            autoTimer.stop();
            autoTimer = null;
        }
        if (randomizeTimer != null) {
            randomizeTimer.stop();
            randomizeTimer = null;
        }
    }
    //This method lauches the game with randomization activated or not.
    //This method also takes in the different visual components from the start menu
    //in order to make them invisible during gameplay.
    private static void launchGame(boolean randomizeDuringGame, 
    		boolean isReplay
    		,JComponent... setupControls) {
    	
        stopTimers();
      
        //If the user launched a recorded game then get board from
        //start of recording file (not the board on the main menu).
        if(isReplay) {
        	//Create timer to repeat moves every x seconds/randomize table
        	System.out.println("init replay table:");
        	//Stores data of recorded game: used to construct 
        	//an automated game that only makes moves recorded in the 
        	//file
        	GameReplay gameReplay;
        	try {
        		gameReplay = new GameReplay();
        		game = gameReplay.getGame();
        		
        		char[][] arr = game.getBoard();
        		for(int i=0;i<arr.length;i++) {
        			for(int j=0;j<arr.length;j++) {
        				System.out.print(arr[i][j]);}
        			System.out.println();
        			}
        		
        		board.repaint();
        		board.resetGameOverMessage();
        	}
        	catch(Exception e) {
        		System.out.println(""
        				+ "Invalid recording/no recorded game present");
        		return;
        	}
        	
        	board.setGame(game);
        	//If playing a game(manual/automatic) then start chosen game.
            //Do not allow manual play or board to be randomized.
        	game.startGame(false, false);
            board.resetGameOverMessage();
        	//Make main menu UI invisible
            for (JComponent control : setupControls) {
                control.setVisible(false);
            }
          //Start timer to make move/randomize table
            //every x seconds based on recorded game.
            autoTimer = new Timer(
            		AUTOMATIC_MOVE_INTERVAL_MS-10, event -> 
            {
            	//If game ended, then stop automated moves.
                if (!game.isStarted()) {
                    stopTimers();
                    return;
                }
                
                gameReplay.step();
                System.out.println("step");
                board.repaint();
                if (game.isGameOver()||!gameReplay.hasMoreSteps()) {
                    stopTimers();
                    board.showGameOverMessageIfNeeded();
                }
            });
            autoTimer.start();
        	return;
        }
        
        //If randomizeDuringGame = true, then start a timer to randomize the board
        //every RANDOMIZE_INTERVAL_MS.
        if (randomizeDuringGame) {
            randomizeTimer = new Timer(RANDOMIZE_INTERVAL_MS, event -> {
                if (!game.isStarted()) {
                    stopTimers();
                    return;
                }
                game.randomize();
                board.repaint();
                //If the game has ended, then stop timer for board randomization.
                if (game.isGameOver()) {
                    stopTimers();
                    board.showGameOverMessageIfNeeded();
                }
            });
            randomizeTimer.start();
        }
        //If user had selected "Start" or "Random" in automatic mode, then set the timer
        //To invoke automated moves every AUTOMATIC_MOVE_INTERVAL_MS.
        if (!manualMode) {
            autoTimer = new Timer(AUTOMATIC_MOVE_INTERVAL_MS, event -> {
            	//If game ended, then stop automated moves.
                if (!game.isStarted()) {
                    stopTimers();
                    return;
                }

                game.randomMove();
                board.repaint();
                if (game.isGameOver()) {
                    stopTimers();
                    board.showGameOverMessageIfNeeded();
                }
            });
            autoTimer.start();
        }
        //Make main menu UI invisible
        for (JComponent control : setupControls) {
            control.setVisible(false);
        }
      //If playing a game(manual/automatic) then start chosen game.
        game.startGame(manualMode, randomizeDuringGame);
        board.resetGameOverMessage();
        board.repaint();
    }


public static void main(String[] args) {
	//Default board English board of size 7.
	game = new EnglishGame(7);
    int initialSize = game.getBoardSize();

    JFrame window = new JFrame("Peg Solitaire");
    window.setSize(800, 600);
    window.setLayout(null);
    window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
    window.addWindowListener(new WindowAdapter() {
        @Override
        public void windowClosing(WindowEvent e) {
        	if(recordGame) {
            GameSaveManager.saveGame(boardType, game);
        	}
            stopTimers();
            window.dispose();
        }
    });
    
    board = new Board(game);
    board.setBounds(200, 90, 390, 390);
    window.add(board);
    
    

    // Board type selection.
    JLabel boardTypeLabel = new JLabel("Board Type");
    boardTypeLabel.setFont(new Font("Arial", Font.BOLD, 18));
    boardTypeLabel.setBounds(20, 20, 200, 25);
    window.add(boardTypeLabel);

    JRadioButton english = new JRadioButton(
            "English", boardType == BoardType.ENGLISH);

    JRadioButton hexagon = new JRadioButton(
            "Hexagon", boardType == BoardType.HEXAGON);

    JRadioButton diamond = new JRadioButton(
            "Diamond", boardType == BoardType.DIAMOND);

    ButtonGroup boardTypeGroup = new ButtonGroup();
    boardTypeGroup.add(english);
    boardTypeGroup.add(hexagon);
    boardTypeGroup.add(diamond);

    english.setBounds(10, 70, 125, 26);
    hexagon.setBounds(10, 110, 125, 26);
    diamond.setBounds(10, 150, 125, 26);

    Font optionFont = new Font("Arial", Font.PLAIN, 18);

    english.setFont(optionFont);
    hexagon.setFont(optionFont);
    diamond.setFont(optionFont);

    window.add(english);
    window.add(hexagon);
    window.add(diamond);
    
    //Toggle for recording gameplay
    JCheckBox toggle = new JCheckBox("Record Game");
    toggle.setFont(new Font("Arial", Font.BOLD, 18));
    toggle.addActionListener(e -> {
        if (toggle.isSelected()) {
            System.out.println("Feature ON");
            recordButtonColor = Color.RED;
            toggle.setBackground(recordButtonColor);
            recordGame = true;
            
            		
        } else {
        	recordButtonColor = Color.WHITE;
            System.out.println("Feature OFF");
            toggle.setBackground(recordButtonColor);
        }
    });
    toggle.setBounds(10, 200, 150, 40);
   
    window.add(toggle);

    // Board size selection.
    JLabel boardSizeLabel = new JLabel("Board Size:");
    boardSizeLabel.setBounds(600, 20, 80, 25);
    window.add(boardSizeLabel);

    JTextField boardSizeField =
            new JTextField(String.valueOf(initialSize));

    boardSizeField.setBounds(680, 20, 80, 25);
    window.add(boardSizeField);

    JLabel errorLabel = new JLabel("");
    errorLabel.setBounds(560, 55, 220, 25);
    errorLabel.setForeground(Color.RED);
    window.add(errorLabel);
    
    //Create a Runnable to be executed by thread
    Runnable refreshSelectedGame = () -> {
        try {
            int size = Integer.parseInt(
                    boardSizeField.getText().trim());

            if (size != 5 && size != 7 && size != 9) {
                errorLabel.setText(
                        "Board size must be 5, 7, or 9.");
                return;
            }

            GameLogic replacement =
                    createGame(boardType, size);

            game = replacement;
            board.setGame(game);
            errorLabel.setText("");

        } catch (NumberFormatException exception) {
            errorLabel.setText("Enter an integer.");
        }
    };

    boardSizeField.getDocument().addDocumentListener(
            new DocumentListener() {
        //This method is invoked when text is removed/inserted/updated
        private void validateAndRefresh() {
            refreshSelectedGame.run();
        }

        @Override
        public void insertUpdate(DocumentEvent event) {
            validateAndRefresh();
        }

        @Override
        public void removeUpdate(DocumentEvent event) {
            validateAndRefresh();
        }

        @Override
        public void changedUpdate(DocumentEvent event) {
            validateAndRefresh();
        }
    });

    english.addActionListener(event -> {
        boardType = BoardType.ENGLISH;
        refreshSelectedGame.run();
    });

    hexagon.addActionListener(event -> {
        boardType = BoardType.HEXAGON;
        refreshSelectedGame.run();
    });

    diamond.addActionListener(event -> {
        boardType = BoardType.DIAMOND;
        refreshSelectedGame.run();
    });

    // Game mode selection.
    JLabel gameModeLabel = new JLabel("Game Mode");
    gameModeLabel.setFont(new Font("Arial", Font.BOLD, 18));
    gameModeLabel.setBounds(630, 250, 125, 26);
    window.add(gameModeLabel);

    JRadioButton manual =
            new JRadioButton("Manual", manualMode);

    JRadioButton automatic =
            new JRadioButton("Automatic", !manualMode);

    ButtonGroup modeGroup = new ButtonGroup();
    modeGroup.add(manual);
    modeGroup.add(automatic);

    manual.setBounds(630, 295, 125, 26);
    automatic.setBounds(630, 335, 125, 26);

    manual.setFont(optionFont);
    automatic.setFont(optionFont);

    window.add(manual);
    window.add(automatic);

    manual.addActionListener(event -> manualMode = true);
    automatic.addActionListener(event -> manualMode = false);

    // Game controls.
    JButton replay = new JButton("Replay");
    replay.setBounds(600,420, 120,35);
    window.add(replay);
    
    JButton randomizeButton = new JButton("Randomize");
    randomizeButton.setBounds(600, 460, 120, 35);
    window.add(randomizeButton);

    JButton startButton = new JButton("Start Game");
    startButton.setBounds(600, 500, 120, 35);
    window.add(startButton);
    //NOTE: the values english/hexagon/diamond are the buttons used to select the 
    //board type. they are NOT the actual boards to display
    JComponent[] setupControls = {
        english, hexagon, diamond, boardTypeLabel,
        boardSizeLabel, boardSizeField, errorLabel,
        gameModeLabel, manual, automatic,
        randomizeButton, startButton,replay,toggle
    };

    startButton.addActionListener(
            event -> launchGame(false, false,setupControls));

    randomizeButton.addActionListener(
            event -> launchGame(true, false,setupControls));
    
    replay.addActionListener(
    		//First argument doesn't matter(T/F) because the second
    		//arguments tells the program to load game from recording
    		//So the launch game will set automatic/manual mode based on
    		//recorded file.
    		event -> launchGame(false, true, setupControls));
    
    window.setLocationRelativeTo(null);
    window.setVisible(true);
}
}
